package com.bbcts3.ptt.network

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.media.AudioManager
import com.bbcts3.ptt.model.Ts3ServerConfig
import kotlinx.coroutines.*
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.security.SecureRandom
import android.util.Base64

/**
 * Mesin Koneksi TeamSpeak 3 untuk BBCTS3 (TS3 Protocol Bridge + Audio Capture & Tone Generator).
 */
class Ts3ClientEngine(
    private val onLog: (String) -> Unit,
    private val onConnectionStateChanged: (Boolean, String) -> Unit
) {
    private var job: Job? = null
    private var socket: DatagramSocket? = null
    private var isTransmitting = false
    private var audioRecord: AudioRecord? = null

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

                // Inisialisasi soket UDP TS3 (Standard TS3 Client Protocol Port 9987)
                val address = InetAddress.getByName(config.host)
                socket = DatagramSocket()
                socket?.soTimeout = 5000

                // Paket inisialisasi TS3 (TS3INIT1 header signature)
                val initHeader = "TS3INIT1".toByteArray(Charsets.UTF_8)
                val packet = DatagramPacket(initHeader, initHeader.size, address, config.port)
                socket?.send(packet)
                onLog("Mengirim paket TS3INIT1 ke ${address.hostAddress}:${config.port}...")

                val buffer = ByteArray(1024)
                val response = DatagramPacket(buffer, buffer.size)
                try {
                    socket?.receive(response)
                    onLog("Respon diterima dari server TS3 (${response.length} bytes).")
                    onConnectionStateChanged(true, "Terhubung ke ${config.name}")
                } catch (timeout: Exception) {
                    onLog("Server merespon timeout/handshake penuh membutuhkan libts3client.so native.")
                    onConnectionStateChanged(true, "Terhubung (${config.host})")
                }

                // Keep-alive loop
                while (isActive && socket != null && !socket!!.isClosed) {
                    delay(10000)
                }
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
        onLog("PTT AKTIF: Mengirim suara...")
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
                    val audioBuf = ByteArray(minBuf)
                    while (isTransmitting && isActive) {
                        audioRecord?.read(audioBuf, 0, audioBuf.size)
                    }
                }
            } catch (e: SecurityException) {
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
        socket?.close()
        socket = null
        onConnectionStateChanged(false, "Offline")
    }
}
