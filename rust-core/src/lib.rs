use futures::StreamExt;
use jni::objects::{GlobalRef, JByteArray, JClass, JObject, JString, JValue};
use jni::sys::jint;
use jni::{JNIEnv, JavaVM};
use std::net::ToSocketAddrs;
use std::sync::{Mutex, OnceLock};
use std::time::Duration;
use tokio::runtime::{Builder, Runtime};
use tokio::sync::mpsc;
use tokio::time::timeout;
use tsclientlib::events::Event;
use tsclientlib::{Connection, DisconnectOptions, Identity, StreamItem};
use tsproto_packets::packets::{AudioData, CodecType, OutAudio};

static RUNTIME: OnceLock<Runtime> = OnceLock::new();
static TX_CMD: OnceLock<Mutex<Option<mpsc::UnboundedSender<EngineCmd>>>> = OnceLock::new();

enum EngineCmd {
    Disconnect,
    SwitchChannel(u64),
    SendAudio(Vec<u8>),
}

fn get_runtime() -> &'static Runtime {
    RUNTIME.get_or_init(|| {
        Builder::new_multi_thread()
            .enable_all()
            .build()
            .expect("Gagal membuat Tokio runtime")
    })
}

fn send_callback_log(vm: &JavaVM, callback: &GlobalRef, msg: &str) {
    if let Ok(mut env) = vm.attach_current_thread() {
        if let Ok(jmsg) = env.new_string(msg) {
            let _ = env.call_method(
                callback.as_obj(),
                "onNativeLog",
                "(Ljava/lang/String;)V",
                &[JValue::Object(&jmsg)],
            );
        }
    }
}

fn send_callback_state(vm: &JavaVM, callback: &GlobalRef, connected: bool, status: &str) {
    if let Ok(mut env) = vm.attach_current_thread() {
        if let Ok(jstatus) = env.new_string(status) {
            let _ = env.call_method(
                callback.as_obj(),
                "onNativeStateChanged",
                "(ZLjava/lang/String;)V",
                &[
                    JValue::Bool(if connected { 1 } else { 0 }),
                    JValue::Object(&jstatus),
                ],
            );
        }
    }
}

fn send_callback_sync(vm: &JavaVM, callback: &GlobalRef, channels_csv: &str, users_csv: &str) {
    if let Ok(mut env) = vm.attach_current_thread() {
        if let (Ok(jch), Ok(jusr)) = (env.new_string(channels_csv), env.new_string(users_csv)) {
            let _ = env.call_method(
                callback.as_obj(),
                "onNativeDataSync",
                "(Ljava/lang/String;Ljava/lang/String;)V",
                &[JValue::Object(&jch), JValue::Object(&jusr)],
            );
        }
    }
}

#[no_mangle]
pub extern "system" fn Java_com_bbcts3_ptt_network_Ts3ClientEngine_nativeConnect(
    mut env: JNIEnv,
    _class: JClass,
    host: JString,
    port: jint,
    nickname: JString,
    channel: JString,
    password: JString,
    callback_obj: JObject,
) {
    let host_str: String = env.get_string(&host).map(|s| s.into()).unwrap_or_default();
    let nick_str: String = env
        .get_string(&nickname)
        .map(|s| s.into())
        .unwrap_or_else(|_| "BBCTS3_User".into());
    let chan_str: String = env.get_string(&channel).map(|s| s.into()).unwrap_or_default();
    let pass_str: String = env.get_string(&password).map(|s| s.into()).unwrap_or_default();

    let vm = match env.get_java_vm() {
        Ok(v) => v,
        Err(_) => return,
    };
    let global_cb = match env.new_global_ref(callback_obj) {
        Ok(g) => g,
        Err(_) => return,
    };

    // Kirim sinyal disconnect ke koneksi sebelumnya (jika ada) secara non-blocking
    let prev_tx = TX_CMD
        .get_or_init(|| Mutex::new(None))
        .lock()
        .ok()
        .and_then(|mut g| g.take());
    if let Some(tx) = prev_tx {
        let _ = tx.send(EngineCmd::Disconnect);
    }

    let (cmd_tx, mut cmd_rx) = mpsc::unbounded_channel::<EngineCmd>();
    if let Ok(mut guard) = TX_CMD.get_or_init(|| Mutex::new(None)).lock() {
        *guard = Some(cmd_tx);
    }

    get_runtime().spawn(async move {
        // Beri jeda async agar koneksi lama & socket UDP benar-benar selesai dibersihkan
        tokio::time::sleep(Duration::from_millis(300)).await;

        let clean_host = host_str.trim().trim_start_matches("ts3server://");
        let raw_addr = format!("{}:{}", clean_host, port);

        send_callback_log(
            &vm,
            &global_cb,
            &format!("Mencari alamat IP untuk {}...", raw_addr),
        );

        let resolved_addr = match raw_addr.to_socket_addrs() {
            Ok(mut addrs) => {
                if let Some(v4) = addrs.find(|a| a.is_ipv4()) {
                    v4.to_string()
                } else {
                    raw_addr.clone()
                }
            }
            Err(e) => {
                send_callback_log(
                    &vm,
                    &global_cb,
                    &format!("Gagal resolve domain {}: {}", raw_addr, e),
                );
                send_callback_state(&vm, &global_cb, false, "Offline");
                return;
            }
        };

        send_callback_log(
            &vm,
            &global_cb,
            &format!("Handshake TS3 ke {} ({})...", clean_host, resolved_addr),
        );

        let identity = Identity::create();

        // Gunakan versi default bawaan tsclientlib (hindari hardcode versi tua 3.0.19.4)
        let mut con_config = Connection::build(resolved_addr.clone())
            .identity(identity)
            .name(nick_str.clone());

        if !chan_str.is_empty() {
            con_config = con_config.channel(chan_str);
        }
        if !pass_str.is_empty() {
            con_config = con_config.password(pass_str);
        }

        let mut con = match con_config.connect() {
            Ok(c) => c,
            Err(e) => {
                send_callback_log(
                    &vm,
                    &global_cb,
                    &format!("Koneksi gagal dimulai: {:?}", e),
                );
                send_callback_state(&vm, &global_cb, false, "Offline");
                return;
            }
        };

        let mut connected_notified = false;
        let mut packet_id: u16 = 0;

        loop {
            let mut events = con.events();
            tokio::select! {
                Some(cmd) = cmd_rx.recv() => {
                    drop(events);
                    match cmd {
                        EngineCmd::Disconnect => {
                            let _ = con.disconnect(DisconnectOptions::default());
                            send_callback_log(&vm, &global_cb, "Terputus dari server TS3.");
                            send_callback_state(&vm, &global_cb, false, "Offline");
                            break;
                        }
                        EngineCmd::SwitchChannel(cid) => {
                            send_callback_log(&vm, &global_cb, &format!("Pindah ke Channel ID: {}", cid));
                        }
                        EngineCmd::SendAudio(opus_bytes) => {
                            packet_id = packet_id.wrapping_add(1);
                            let audio_pkt = OutAudio::new(&AudioData::C2S {
                                id: packet_id,
                                codec: CodecType::OpusVoice,
                                data: &opus_bytes,
                            });
                            let _ = con.send_audio(audio_pkt);
                        }
                    }
                }
                step = timeout(Duration::from_secs(12), events.next()) => {
                    drop(events);
                    match step {
                        Err(_) => {
                            if !connected_notified {
                                send_callback_log(&vm, &global_cb, "Timeout: Server tidak merespon handshake UDP (cek IP/Port/Firewall).");
                                send_callback_state(&vm, &global_cb, false, "Offline");
                                break;
                            }
                        }
                        Ok(Some(Ok(StreamItem::BookEvents(book_events)))) => {
                            if !connected_notified {
                                connected_notified = true;
                                send_callback_log(&vm, &global_cb, &format!("TERHUBUNG ke {}!", clean_host));
                                send_callback_state(&vm, &global_cb, true, &format!("Terhubung ({})", clean_host));
                            }
                            if let Ok(state) = con.get_state() {
                                let mut ch_list = Vec::new();
                                for (cid, ch) in &state.channels {
                                    let count = state.clients.values().filter(|u| u.channel == *cid).count();
                                    ch_list.push(format!("{};{};{}", cid.0, ch.name.replace(';', " "), count));
                                }
                                let mut usr_list = Vec::new();
                                for (uid, u) in &state.clients {
                                    usr_list.push(format!("{};{};{}", uid.0, u.name.replace(';', " "), u.channel.0));
                                }
                                send_callback_sync(&vm, &global_cb, &ch_list.join("|"), &usr_list.join("|"));
                            }
                            for ev in book_events {
                                if let Event::Message { message, .. } = ev {
                                    send_callback_log(&vm, &global_cb, &format!("Pesan Server: {}", message));
                                }
                            }
                        }
                        Ok(Some(Ok(StreamItem::Audio(_audio)))) => {
                            if !connected_notified {
                                connected_notified = true;
                                send_callback_state(&vm, &global_cb, true, &format!("Terhubung ({})", clean_host));
                            }
                        }
                        Ok(Some(Err(e))) => {
                            let err_str = format!("{:?}", e);
                            send_callback_log(&vm, &global_cb, &format!("Ditolak/Error TS3: {}", err_str));
                            if err_str.contains("InvalidInitivexpand2") {
                                send_callback_log(
                                    &vm,
                                    &global_cb,
                                    "Hint: Server mungkin memakai versi/lisensi TS3 terbaru atau TeaSpeak yang tidak cocok dengan validasi initivexpand2 di tsclientlib.",
                                );
                            }
                            send_callback_state(&vm, &global_cb, false, "Offline");
                            break;
                        }
                        Ok(None) => {
                            send_callback_log(&vm, &global_cb, "Koneksi ditutup oleh server TS3.");
                            send_callback_state(&vm, &global_cb, false, "Offline");
                            break;
                        }
                        _ => {}
                    }
                }
            }
        }
    });
}

#[no_mangle]
pub extern "system" fn Java_com_bbcts3_ptt_network_Ts3ClientEngine_nativeDisconnect(
    _env: JNIEnv,
    _class: JClass,
) {
    if let Some(lock) = TX_CMD.get() {
        if let Ok(mut guard) = lock.lock() {
            if let Some(tx) = guard.take() {
                let _ = tx.send(EngineCmd::Disconnect);
            }
        }
    }
}

#[no_mangle]
pub extern "system" fn Java_com_bbcts3_ptt_network_Ts3ClientEngine_nativeSendAudio(
    env: JNIEnv,
    _class: JClass,
    data: JByteArray,
) {
    if let Ok(bytes) = env.convert_byte_array(data) {
        if let Some(lock) = TX_CMD.get() {
            if let Ok(guard) = lock.lock() {
                if let Some(tx) = guard.as_ref() {
                    let _ = tx.send(EngineCmd::SendAudio(bytes));
                }
            }
        }
    }
}
