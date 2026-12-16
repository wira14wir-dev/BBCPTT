package com.bbcts3.ptt.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bbcts3.ptt.model.*
import com.bbcts3.ptt.network.Ts3ClientEngine
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class Bbcts3ViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("bbcts3_prefs", Context.MODE_PRIVATE)

    // Navigasi Utama
    var currentMainTab by mutableStateOf(0)
    var settingsSubPage by mutableStateOf<String?>(null)

    // Status Koneksi & Server
    var isConnected by mutableStateOf(false)
    var connectionStatusText by mutableStateOf("Offline")
    var isTalking by mutableStateOf(false)

    val savedServers = mutableStateListOf<Ts3ServerConfig>()
    var selectedServer by mutableStateOf<Ts3ServerConfig?>(null)
    var defaultServerId by mutableStateOf<String?>(null)

    // Daftar Channel & Pengguna
    val channels = mutableStateListOf(
        Ts3Channel(1, "Channel Utama", 0, "Opus Voice")
    )
    var activeChannelId by mutableStateOf(1)
    val onlineUsers = mutableStateListOf<Ts3User>()

    val messages = mutableStateListOf(
        ActivityLog("Siap", "Selamat datang di jaringan radio digital BBCTS3."),
        ActivityLog("Info", "Tambahkan server TS3 lalu tekan tombol Power untuk terhubung.")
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

    init {
        loadServersFromStorage()
    }

    private fun loadServersFromStorage() {
        val raw = prefs.getString("saved_servers_json", null)
        defaultServerId = prefs.getString("default_server_id", null)
        val lastSelectedId = prefs.getString("selected_server_id", null)

        savedServers.clear()
        if (raw != null) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    savedServers.add(
                        Ts3ServerConfig(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            host = obj.getString("host"),
                            port = obj.optInt("port", 9987),
                            nickname = obj.optString("nickname", "BBCTS3_User"),
                            channelName = obj.optString("channelName", ""),
                            password = obj.optString("password", "")
                        )
                    )
                }
            } catch (_: Exception) {}
        }

        if (savedServers.isEmpty()) {
            savedServers.add(
                Ts3ServerConfig("1", "TeamSpeak Public", "voice.teamspeak.com", 9987, "BBCTS3_User", "")
            )
            persistServers()
        }

        selectedServer = savedServers.find { it.id == lastSelectedId }
            ?: savedServers.find { it.id == defaultServerId }
            ?: savedServers.firstOrNull()
    }

    fun persistServers() {
        val arr = JSONArray()
        savedServers.forEach { srv ->
            val obj = JSONObject().apply {
                put("id", srv.id)
                put("name", srv.name)
                put("host", srv.host)
                put("port", srv.port)
                put("nickname", srv.nickname)
                put("channelName", srv.channelName)
                put("password", srv.password)
            }
            arr.put(obj)
        }
        prefs.edit()
            .putString("saved_servers_json", arr.toString())
            .putString("default_server_id", defaultServerId)
            .putString("selected_server_id", selectedServer?.id)
            .apply()
    }

    fun selectServer(srv: Ts3ServerConfig) {
        selectedServer = srv
        persistServers()
    }

    fun toggleDefaultServer(srvId: String) {
        defaultServerId = if (defaultServerId == srvId) null else srvId
        persistServers()
    }

    fun addServer(name: String, host: String, port: Int, nick: String, channel: String, password: String = "") {
        val newSrv = Ts3ServerConfig(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { host.trim() },
            host = host.trim(),
            port = port,
            nickname = nick.trim().ifBlank { "BBCTS3_User" },
            channelName = channel.trim(),
            password = password
        )
        savedServers.add(newSrv)
        selectedServer = newSrv
        persistServers()
    }

    fun updateServer(id: String, name: String, host: String, port: Int, nick: String, channel: String, password: String = "") {
        val idx = savedServers.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val updated = Ts3ServerConfig(
                id = id,
                name = name.trim().ifBlank { host.trim() },
                host = host.trim(),
                port = port,
                nickname = nick.trim().ifBlank { "BBCTS3_User" },
                channelName = channel.trim(),
                password = password
            )
            savedServers[idx] = updated
            if (selectedServer?.id == id) {
                selectedServer = updated
            }
            persistServers()
        }
    }

    fun deleteServer(id: String) {
        savedServers.removeAll { it.id == id }
        if (defaultServerId == id) defaultServerId = null
        if (selectedServer?.id == id) {
            selectedServer = savedServers.firstOrNull()
        }
        persistServers()
    }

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
            val target = selectedServer ?: savedServers.firstOrNull() ?: return
            selectedServer = target
            persistServers()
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

    fun regenerateIdentity() {
        uniqueId = engine.generateIdentity()
    }
}
