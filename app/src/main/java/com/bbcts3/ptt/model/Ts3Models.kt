package com.bbcts3.ptt.model

data class Ts3ServerConfig(
    val id: String = "default",
    val name: String = "Desa Adat",
    val host: String = "ts3.example.com",
    val port: Int = 9987,
    val nickname: String = "Operator-01",
    val channelName: String = "Channel Utama",
    val password: String = ""
)

data class Ts3Channel(
    val id: Int,
    val name: String,
    val userCount: Int,
    val codec: String = "Opus 64 kbps"
)

data class Ts3User(
    val id: Int,
    val nickname: String,
    val channelId: Int,
    val isTalking: Boolean = false,
    val isAdmin: Boolean = false
)

data class ActivityLog(
    val timestamp: String,
    val message: String,
    val type: String = "INFO"
)

enum class PttTriggerMode(val label: String) {
    HOLD("Tahan"),
    TAP("Ketuk")
}

enum class PttButtonStyle(val label: String) {
    CAPSULE("Kapsul"),
    BLOCK("Blok"),
    SLIM("Slim")
}

enum class AudioQuality(val label: String, val bitrate: String) {
    HEMAT("Hemat", "Opus 16 kbps"),
    SEIMBANG("Seimbang", "Opus 24 kbps"),
    JERNIH("Jernih", "Opus 40 kbps"),
    HD("HD", "Opus 64 kbps")
}

enum class ScreenKeepOn(val label: String) {
    SYSTEM("Ikuti sistem"),
    ALWAYS("Selalu"),
    MIN_5("5 menit"),
    MIN_10("10 menit"),
    MIN_30("30 menit")
}

enum class DisplayMode(val label: String) {
    AUTO("Otomatis"),
    HT("HT (tombol fisik)"),
    NORMAL("Normal")
}

enum class HtFontSize(val label: String) {
    SMALL("Kecil"),
    MEDIUM("Sedang"),
    LARGE("Besar"),
    XLARGE("Sangat besar"),
    GIANT("Raksasa")
}

enum class ToneType(val label: String) {
    CLASSIC("Klasik"),
    SOFT("Lembut"),
    PIP("Pip")
}
