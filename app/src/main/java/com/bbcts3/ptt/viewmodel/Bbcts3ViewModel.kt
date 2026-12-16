package com.bbcts3.ptt.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bbcts3.ptt.model.*
import com.bbcts3.ptt.network.Ts3ClientEngine
import java.text.SimpleDateFormat
import java.util.*

class Bbcts3ViewModel : ViewModel() {

    // Navigasi Utama
    var currentMainTab by mutableStateOf(0)
    var settingsSubPage by mutableStateOf<String?>(null)

    // Status Koneksi & Server
    var isConnected by mutableStateOf(false)
    var connectionStatusText by mutableStateOf("Offline")
    var isTalking by mutableStateOf(false)

    val savedServers = mutableStateListOf(
        Ts3ServerConfig("1", "TeamSpeak Public", "voice.teamspeak.com", 9987, "BBCTS3_User", ""),
        Ts3ServerConfig("2", "Desa Adat", "103.150.10.22", 9987, "Bli_Made", "Balai Banjar Utama"),
        Ts3ServerConfig("3", "Server Lokal LAN", "192.168.1.100", 9987, "Admin_Posko", "Posko Induk")
    )
    var selectedServer by mutableStateOf<Ts3ServerConfig?>(savedServers.first())
    var defaultServerId by mutableStateOf<String?>(null)

    // Daftar Channel & Pengguna (diperbarui otomatis saat terhubung ke server TS3)
    val channels = mutableStateListOf(
        Ts3Channel(1, "Channel Utama", 0, "Opus Voice")
    )
    var activeChannelId by mutableStateOf(1)

    val onlineUsers = mutableStateListOf<Ts3User>()

    val messages = mutableStateListOf(
        ActivityLog("13:30", "Selamat datang di jaringan radio digital BBCTS3."),
        ActivityLog("13:32", "Tambahkan server TS3 lalu tekan tombol Power untuk terhubung.")
    )
    val connectionLogs = mutableStateListOf<String>()

    // Pengaturan: Koneksi
    var autoConnect by mutableStateOf(false)
    var startOnBoot by mutableStateOf(false)
    var autoReconnect by mutableStateOf(true)
    var simulationMode by mutableStateOf(false)
    var uniqueId by mutableStateOf("hMmSuek1jzQf9tl5Wvomctg6daQ=")
    var identityBackup by mutableStateOf("V1::BBCTS3_SECRET_KEY_99812398123")

    // Pengaturan: Suara
    var micSensitivity by mutableFloatStateOf(0.30f)
    var rxVolume by mutableFloatStateOf(0.70f)
    var audioQuality by mutableStateOf(AudioQuality.HD)
    var noiseSuppression by mutableStateOf(true)
    var micCompressor by mutableStateOf(true)
    var micSquelch by mutableFloatStateOf(0.0f)
    var clearVoice by mutableStateOf(true)
    var bassLevel by mutableFloatStateOf(0.40f)
    var rxSquelch by mutableFloatStateOf(0.0f)

    // Pengaturan: Bicara & Tombol
    var onScreenPttEnabled by mutableStateOf(true)
    var screenTalkMode by mutableStateOf(PttTriggerMode.HOLD)
    var floatingPtt by mutableStateOf(false)
    var pttButtonStyle by mutableStateOf(PttButtonStyle.CAPSULE)
    var hardwareButtonPaired by mutableStateOf(false)
    var hardwareTalkMode by mutableStateOf(PttTriggerMode.HOLD)
    var bluetoothHeadsetPtt by mutableStateOf(false)
    var rogerBeepEnabled by mutableStateOf(true)
    var toneType by mutableStateOf(ToneType.CLASSIC)

    // Pengaturan: Tampilan
    var screenOrientation by mutableStateOf("Otomatis")
    var screenKeepOn by mutableStateOf(ScreenKeepOn.ALWAYS)
    var wakeScreenOnVoice by mutableStateOf(false)
    var joinLeaveNotice by mutableStateOf(true)
    var displayMode by mutableStateOf(DisplayMode.AUTO)
    var htFontSize by mutableStateOf(HtFontSize.LARGE)

    private val engine = Ts3ClientEngine(
        onLog = { msg ->
            val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            connectionLogs.add(0, "[$time] $msg")
            messages.add(0, ActivityLog(time, msg))
        },
        onConnectionStateChanged = { connected, status ->
            isConnected = connected
            connectionStatusText = status
        },
        onServerDataSynced = { serverChannels, serverUsers ->
            if (serverChannels.isNotEmpty()) {
                channels.clear()
                channels.addAll(serverChannels)
                if (channels.none { it.id == activeChannelId }) {
                    activeChannelId = channels.first().id
                }
            }
            onlineUsers.clear()
            onlineUsers.addAll(serverUsers)
        }
    )

    fun toggleConnection() {
        if (isConnected) {
            engine.disconnect()
            isTalking = false
        } else {
            val target = selectedServer ?: savedServers.first()
            selectedServer = target
            engine.connect(target, simulationMode, viewModelScope)
        }
    }

    fun onPttPress() {
        if (!isConnected) return
        if (screenTalkMode == PttTriggerMode.HOLD) {
            isTalking = true
            engine.startPtt(rogerBeepEnabled, viewModelScope)
        } else {
            isTalking = !isTalking
            if (isTalking) engine.startPtt(rogerBeepEnabled, viewModelScope)
            else engine.stopPtt(rogerBeepEnabled)
        }
    }

    fun onPttRelease() {
        if (!isConnected) return
        if (screenTalkMode == PttTriggerMode.HOLD && isTalking) {
            isTalking = false
            engine.stopPtt(rogerBeepEnabled)
        }
    }

    fun addServer(name: String, host: String, port: Int, nick: String, channel: String) {
        val newSrv = Ts3ServerConfig(
            id = UUID.randomUUID().toString(),
            name = name.ifBlank { host },
            host = host,
            port = port,
            nickname = nick.ifBlank { "BBCTS3_User" },
            channelName = channel
        )
        savedServers.add(newSrv)
        selectedServer = newSrv
    }

    fun regenerateIdentity() {
        uniqueId = engine.generateIdentity()
    }
}
