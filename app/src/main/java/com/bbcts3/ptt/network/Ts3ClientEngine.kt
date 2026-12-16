package com.bbcts3.ptt.network

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.util.Base64
import com.bbcts3.ptt.model.Ts3Channel
import com.bbcts3.ptt.model.Ts3ServerConfig
import com.bbcts3.ptt.model.Ts3User
import kotlinx.coroutines.*
import java.security.SecureRandom

class Ts3ClientEngine(
    private val onLog: (String) -> Unit,
    private val onConnectionStateChanged: (Boolean, String) -> Unit,
    private val onServerDataSynced: (List<Ts3Channel>, List<Ts3User>) -> Unit = { _, _ -> }
) {
    private var job: Job? = null
    private var isTransmitting = false
    private var audioRecord: AudioRecord? = null

    companion object {
        private var nativeLoaded = false

        init {
            try {
                System.loadLibrary("bbcts3_core")
                nativeLoaded = true
            } catch (_: UnsatisfiedLinkError) {
                nativeLoaded = false
            }
        }
    }

    private external fun nativeConnect(
        host: String,
        port: Int,
        nickname: String,
        channel: String,
        password: String,
        callback: Ts3ClientEngine
    )

    private external fun nativeDisconnect()
    private external fun nativeSendAudio(data: ByteArray)

    // Callback yang dipanggil langsung dari mesin protokol TS3 Rust (JNI)
    @Suppress("unused")
    fun onNativeLog(msg: String) {
        onLog(msg)
    }

    @Suppress("unused")
    fun onNativeStateChanged(connected: Boolean, status: String) {
        onConnectionStateChanged(connected, status)
    }

    @Suppress("unused")
    fun onNativeDataSync(channelsCsv: String, usersCsv: String) {
        val parsedChannels = channelsCsv.split("|").mapNotNull { row ->
            val parts = row.split(";")
            if (parts.size >= 3) {
                Ts3Channel(
                    id = parts[0].toIntOrNull() ?: 1,
                    name = parts[1],
                    userCount = parts[2].toIntOrNull() ?: 0,
                    codec = "Opus Voice"
                )
            } else null
        }

        val parsedUsers = usersCsv.split("|").mapNotNull { row ->
            val parts = row.split(";")
            if (parts.size >= 3) {
                Ts3User(
                    id = parts[0].toIntOrNull() ?: 0,
                    nickname = parts[1],
                    channelId = parts[2].toIntOrNull() ?: 1,
                    isTalking = false,
                    isAdmin = false
                )
            } else null
        }

        onServerDataSynced(parsedChannels, parsedUsers)
    }

    fun generateIdentity(): String {
        val bytes = ByteArray(20)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun connect(config: Ts3ServerConfig, simulationMode: Boolean, scope: CoroutineScope) {
        disconnect()
        job = scope.launch(Dispatchers.IO) {
            try {
                onLog("Menyiapkan koneksi ke ${config.host}:${config.port} (${config.name})...")
                if (simulationMode) {
                    delay(800)
                    onLog("[SIMULASI] Handshake TS3 berhasil sebagai ${config.nickname}")
                    onConnectionStateChanged(true, "Terhubung (Simulasi)")
                    return@launch
                }

                if (!nativeLoaded) {
                    onLog("ERROR: Pustaka native libbbcts3_core.so tidak ditemukan di APK.")
                    onConnectionStateChanged(false, "Offline")
                    return@launch
                }

                nativeConnect(
                    host = config.host.trim(),
                    port = config.port,
                    nickname = config.nickname.ifBlank { "BBCTS3_User" },
                    channel = config.channelName,
                    password = config.password,
                    callback = this@Ts3ClientEngine
                )
            } catch (e: Exception) {
                onLog("Gagal terhubung: ${e.message}")
                onConnectionStateChanged(false, "Offline")
            }
        }
    }

    fun startPtt(playTone: Boolean, scope: CoroutineScope) {
        if (isTransmitting) return
        isTransmitting = true
        if (playTone) {
            playBeep(ToneGenerator.TONE_PROP_BEEP)
        }
        onLog("PTT AKTIF: Mengirim suara ke server TS3...")
        scope.launch(Dispatchers.IO) {
            try {
                val sampleRate = 48000
                val minBuf = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBuf > 0) {
                    audioRecord = AudioRecord(
                        MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                        sampleRate,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        minBuf
                    )
                    audioRecord?.startRecording()
                    val audioBuf = ByteArray(960)
                    while (isTransmitting && isActive) {
                        val read = audioRecord?.read(audioBuf, 0, audioBuf.size) ?: 0
                        if (read > 0 && nativeLoaded) {
                            nativeSendAudio(audioBuf.copyOf(read))
                        }
                    }
                }
            } catch (_: SecurityException) {
                onLog("Izin mikrofon belum diberikan.")
            } catch (_: Exception) {
            }
        }
    }

    fun stopPtt(playTone: Boolean) {
        if (!isTransmitting) return
        isTransmitting = false
        try {
            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
        } catch (_: Exception) {}
        if (playTone) {
            playBeep(ToneGenerator.TONE_PROP_ACK)
        }
        onLog("PTT SELESAI.")
    }

    private fun playBeep(tone: Int) {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_VOICE_CALL, 80)
            tg.startTone(tone, 120)
        } catch (_: Exception) {}
    }

    fun disconnect() {
        stopPtt(false)
        job?.cancel()
        if (nativeLoaded) {
            try {
                nativeDisconnect()
            } catch (_: Exception) {}
        }
        onConnectionStateChanged(false, "Offline")
    }
}
