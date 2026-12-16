package com.bbcts3.ptt.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bbcts3.ptt.model.*
import com.bbcts3.ptt.ui.components.*
import com.bbcts3.ptt.ui.theme.*
import com.bbcts3.ptt.viewmodel.Bbcts3ViewModel

@Composable
fun SettingsMenuScreen(vm: Bbcts3ViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Pengaturan",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        SettingsItemCard(
            icon = Icons.Default.Mic,
            title = "Bicara & tombol",
            subtitle = "${vm.screenTalkMode.label} • ${if (vm.hardwareButtonPaired) "tombol fisik terpasang" else "tombol fisik belum dipasang"}",
            onClick = { vm.settingsSubPage = "bicara" }
        )

        SettingsItemCard(
            icon = Icons.Default.GraphicEq,
            title = "Suara",
            subtitle = "Mikrofon ${(vm.micSensitivity * 100).toInt()}% • Volume ${(vm.rxVolume * 100).toInt()}%",
            onClick = { vm.settingsSubPage = "suara" }
        )

        SettingsItemCard(
            icon = Icons.Default.Smartphone,
            title = "Tampilan",
            subtitle = "${vm.screenOrientation} • layar: ${vm.screenKeepOn.label.lowercase()}",
            onClick = { vm.settingsSubPage = "tampilan" }
        )

        SettingsItemCard(
            icon = Icons.Default.CellTower,
            title = "Koneksi",
            subtitle = if (vm.simulationMode) "Mode simulasi" else "Server asli",
            onClick = { vm.settingsSubPage = "koneksi" }
        )

        SettingsItemCard(
            icon = Icons.Default.Info,
            title = "Tentang & lisensi",
            subtitle = "Versi 2.12.2 • Lisensi: Aktif (BBCTS3 Navy)",
            onClick = { vm.settingsSubPage = "tentang" }
        )
    }
}

@Composable
private fun SettingsItemCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = NavyCardSurface,
        border = BorderStroke(1.dp, NavyBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(NavyCardElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = CyanAccent)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, color = TextSecondary, fontSize = 13.sp)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}

@Composable
fun ConnectionSettingsScreen(vm: Bbcts3ViewModel) {
    val context = LocalContext.current
    NavyScreenContainer {
        NavyTopBar(title = "Koneksi") { vm.settingsSubPage = null }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                NavyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Server default", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            val defName = vm.savedServers.find { it.id == vm.defaultServerId }?.name
                                ?: "Belum dipilih (memakai server terakhir)."
                            Text(
                                text = defName + "\n" + "Pilih lewat ikon pin di Daftar server",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                        NavyActionPill(text = "Pilih") { vm.settingsSubPage = "servers" }
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavyToggleRow(
                        title = "Sambung otomatis",
                        subtitle = "Hubungkan ke server default saat BBCTS3 dibuka",
                        checked = vm.autoConnect,
                        onCheckedChange = { vm.autoConnect = it }
                    )

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavyToggleRow(
                        title = "Nyala saat perangkat dihidupkan",
                        subtitle = "Setelah HP/HT menyala, BBCTS3 terbuka dan menyambung ke server default sendiri",
                        checked = vm.startOnBoot,
                        onCheckedChange = { vm.startOnBoot = it }
                    )

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Bebaskan dari penghemat baterai", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Disarankan. Tanpa ini Android bisa membekukan koneksi saat layar mati lama, sehingga BBCTS3 terputus diam-diam.",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                        NavyActionPill(text = "Izinkan") {
                            try {
                                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Buka Pengaturan Baterai Android", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavyToggleRow(
                        title = "Sambung ulang",
                        subtitle = "Bila server/jaringan putus, BBCTS3 menyambung lagi sendiri tanpa batas (juga saat layar mati dan saat pindah WiFi/data seluler), lalu kembali ke channel terakhir.",
                        checked = vm.autoReconnect,
                        onCheckedChange = { vm.autoReconnect = it }
                    )
                }
            }

            item {
                NavyCard {
                    NavyToggleRow(
                        title = "Mode simulasi",
                        subtitle = "Uji tampilan tanpa server (tidak ada suara sungguhan). Matikan untuk terhubung ke server TS3 asli.",
                        checked = vm.simulationMode,
                        onCheckedChange = { vm.simulationMode = it }
                    )
                }
            }

            item {
                NavyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ID Unik saya", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(vm.uniqueId, color = TextSecondary, fontSize = 13.sp)
                        }
                        NavyActionPill(text = "Salin") {
                            copyToClipboard(context, "TS3 Unique ID", vm.uniqueId)
                        }
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Cadangkan identity", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "RAHASIA. Simpan di tempat aman; pemegangnya mendapat hak admin Anda",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                        NavyActionPill(text = "Salin") {
                            copyToClipboard(context, "TS3 Identity", vm.identityBackup)
                        }
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pulihkan identity", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Salin teks cadangan dulu, lalu ketuk", color = TextSecondary, fontSize = 13.sp)
                        }
                        NavyActionPill(text = "Tempel") {
                            vm.regenerateIdentity()
                            Toast.makeText(context, "Identity berhasil dipulihkan", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }

            item {
                NavyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Log koneksi", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Catatan teknis untuk diagnosa bila koneksi atau suara bermasalah", color = TextSecondary, fontSize = 13.sp)
                        }
                        NavyActionPill(text = "Buka") { vm.settingsSubPage = "logs" }
                    }
                }
            }

            item {
                NavyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sesi saat ini", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (vm.isConnected) "Terhubung ke ${vm.selectedServer?.name}" else "Tidak ada sesi aktif",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                        NavyActionPill(
                            text = "Putuskan",
                            borderColor = DangerRed,
                            textColor = DangerRed
                        ) {
                            if (vm.isConnected) vm.toggleConnection()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioSettingsScreen(vm: Bbcts3ViewModel) {
    NavyScreenContainer {
        NavyTopBar(title = "Suara") { vm.settingsSubPage = null }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                NavyCard {
                    NavySliderItem(
                        title = "Sensitivitas mikrofon",
                        valueLabel = "${(vm.micSensitivity * 100).toInt()}%",
                        value = vm.micSensitivity,
                        onValueChange = { vm.micSensitivity = it }
                    )
                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 8.dp))
                    NavySliderItem(
                        title = "Volume penerimaan",
                        valueLabel = "${(vm.rxVolume * 100).toInt()}%",
                        value = vm.rxVolume,
                        onValueChange = { vm.rxVolume = it }
                    )
                }
            }

            item {
                NavyCard {
                    Text("Kualitas suara kirim", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Hemat 16, Seimbang 24, Jernih 40, HD 64 kbps. Makin tinggi makin jernih tapi makin banyak memakai data.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(AudioQuality.HEMAT, AudioQuality.SEIMBANG, AudioQuality.JERNIH).forEach { q ->
                            NavySelectableChip(
                                text = q.label,
                                selected = vm.audioQuality == q,
                                modifier = Modifier.weight(1f)
                            ) { vm.audioQuality = q }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    NavySelectableChip(
                        text = AudioQuality.HD.label,
                        selected = vm.audioQuality == AudioQuality.HD,
                        modifier = Modifier.fillMaxWidth(0.32f)
                    ) { vm.audioQuality = AudioQuality.HD }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavyToggleRow(
                        title = "Pereda bising",
                        subtitle = "Kurangi suara latar pada mikrofon",
                        checked = vm.noiseSuppression,
                        onCheckedChange = { vm.noiseSuppression = it }
                    )

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavyToggleRow(
                        title = "Mikrofon bersih & kuat",
                        subtitle = "Saring dengung, ratakan volume (kompresor), cegah suara pecah",
                        checked = vm.micCompressor,
                        onCheckedChange = { vm.micCompressor = it }
                    )

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavySliderItem(
                        title = "SQL mikrofon",
                        valueLabel = if (vm.micSquelch < 0.05f) "Mati" else "${(vm.micSquelch * 100).toInt()}%",
                        value = vm.micSquelch,
                        onValueChange = { vm.micSquelch = it }
                    )
                }
            }

            item {
                NavyCard {
                    NavyToggleRow(
                        title = "Suara jernih",
                        subtitle = "Saring dengung + tonjolkan kejelasan ucapan pada suara masuk",
                        checked = vm.clearVoice,
                        onCheckedChange = { vm.clearVoice = it }
                    )
                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 10.dp))
                    NavySliderItem(
                        title = "Bass",
                        valueLabel = "${(vm.bassLevel * 100).toInt()}%",
                        value = vm.bassLevel,
                        onValueChange = { vm.bassLevel = it }
                    )
                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 10.dp))
                    NavySliderItem(
                        title = "SQL penerimaan",
                        valueLabel = if (vm.rxSquelch < 0.05f) "Mati" else "${(vm.rxSquelch * 100).toInt()}%",
                        value = vm.rxSquelch,
                        onValueChange = { vm.rxSquelch = it }
                    )
                }
            }
        }
    }
}

@Composable
fun TalkAndButtonSettingsScreen(vm: Bbcts3ViewModel) {
    val context = LocalContext.current
    NavyScreenContainer {
        NavyTopBar(title = "Bicara & tombol") { vm.settingsSubPage = null }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                NavyCard {
                    NavyToggleRow(
                        title = "Tombol PTT di layar",
                        subtitle = "Matikan bila memakai tombol fisik agar layar lebih lega",
                        checked = vm.onScreenPttEnabled,
                        onCheckedChange = { vm.onScreenPttEnabled = it }
                    )

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Text("Cara bicara di layar", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Tahan: bicara selama ditekan. Ketuk: ketuk sekali mulai, ketuk lagi berhenti.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(PttTriggerMode.HOLD, PttTriggerMode.TAP).forEach { mode ->
                            NavySelectableChip(
                                text = mode.label,
                                selected = vm.screenTalkMode == mode,
                                modifier = Modifier.weight(1f)
                            ) { vm.screenTalkMode = mode }
                        }
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavyToggleRow(
                        title = "Tombol PTT melayang",
                        subtitle = "Bulatan PTT yang tetap tampil di atas WhatsApp, Facebook, email, dll. saat BBCTS3 di latar.",
                        checked = vm.floatingPtt,
                        onCheckedChange = { vm.floatingPtt = it }
                    )

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Text("Gaya tombol PTT", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Kapsul: lebar dan ringkas. Blok: persegi besar. Slim: bilah tipis untuk hemat ruang.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(PttButtonStyle.CAPSULE, PttButtonStyle.BLOCK, PttButtonStyle.SLIM).forEach { style ->
                            NavySelectableChip(
                                text = style.label,
                                selected = vm.pttButtonStyle == style,
                                modifier = Modifier.weight(1f)
                            ) { vm.pttButtonStyle = style }
                        }
                    }
                }
            }

            item {
                NavyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text("Tombol fisik", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (vm.hardwareButtonPaired) "Tombol PTT samping HT/HP terpasang."
                                else "Belum dipasang. Pasangkan tombol samping perangkat sebagai PTT.",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                        NavyActionPill(text = if (vm.hardwareButtonPaired) "Terpasang" else "Pasangkan") {
                            vm.hardwareButtonPaired = !vm.hardwareButtonPaired
                            Toast.makeText(context, "Status tombol fisik diperbarui", Toast.LENGTH_SHORT).show()
                        }
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Text("Cara bicara tombol fisik", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Berlaku untuk tombol fisik yang terpasang", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(PttTriggerMode.HOLD, PttTriggerMode.TAP).forEach { mode ->
                            NavySelectableChip(
                                text = mode.label,
                                selected = vm.hardwareTalkMode == mode,
                                modifier = Modifier.weight(1f)
                            ) { vm.hardwareTalkMode = mode }
                        }
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavyToggleRow(
                        title = "Tombol headset / Bluetooth",
                        subtitle = "Tombol play-pause headset atau remote Bluetooth menjadi PTT ketuk (tekan mulai, tekan lagi selesai).",
                        checked = vm.bluetoothHeadsetPtt,
                        onCheckedChange = { vm.bluetoothHeadsetPtt = it }
                    )
                }
            }

            item {
                NavyCard {
                    NavyToggleRow(
                        title = "Bunyi mulai dan selesai",
                        subtitle = "Nada pendek sebagai penanda giliran bicara",
                        checked = vm.rogerBeepEnabled,
                        onCheckedChange = { vm.rogerBeepEnabled = it }
                    )
                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))
                    Text("Jenis bunyi", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(ToneType.CLASSIC, ToneType.SOFT, ToneType.PIP).forEach { tone ->
                            NavySelectableChip(
                                text = tone.label,
                                selected = vm.toneType == tone,
                                modifier = Modifier.weight(1f)
                            ) { vm.toneType = tone }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DisplaySettingsScreen(vm: Bbcts3ViewModel) {
    NavyScreenContainer {
        NavyTopBar(title = "Tampilan") { vm.settingsSubPage = null }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                NavyCard {
                    Text("Orientasi layar", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Otomatis mengikuti posisi perangkat", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Otomatis", "Tegak", "Mendatar").forEach { ori ->
                            NavySelectableChip(
                                text = ori,
                                selected = vm.screenOrientation == ori,
                                modifier = Modifier.weight(1f)
                            ) { vm.screenOrientation = ori }
                        }
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Text("Layar menyala", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Berapa lama layar tetap menyala sejak terakhir dipakai. Saat layar mati, BBCTS3 tetap tersambung.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(ScreenKeepOn.SYSTEM, ScreenKeepOn.ALWAYS, ScreenKeepOn.MIN_5).forEach { opt ->
                            NavySelectableChip(
                                text = opt.label,
                                selected = vm.screenKeepOn == opt,
                                modifier = Modifier.weight(1f)
                            ) { vm.screenKeepOn = opt }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(ScreenKeepOn.MIN_10, ScreenKeepOn.MIN_30).forEach { opt ->
                            NavySelectableChip(
                                text = opt.label,
                                selected = vm.screenKeepOn == opt,
                                modifier = Modifier.weight(1f)
                            ) { vm.screenKeepOn = opt }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavyToggleRow(
                        title = "Nyalakan layar saat ada suara",
                        subtitle = "Layar menyala sebentar saat ada yang bicara, supaya terlihat siapa.",
                        checked = vm.wakeScreenOnVoice,
                        onCheckedChange = { vm.wakeScreenOnVoice = it }
                    )

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    NavyToggleRow(
                        title = "Info masuk / keluar",
                        subtitle = "Pemberitahuan singkat saat ada yang masuk atau keluar channel ini.",
                        checked = vm.joinLeaveNotice,
                        onCheckedChange = { vm.joinLeaveNotice = it }
                    )

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Text("Mode tampilan", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "HT: layar kecil tanpa sentuh, dikendalikan tombol fisik.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            com.bbcts3.ptt.model.DisplayMode.AUTO,
                            com.bbcts3.ptt.model.DisplayMode.HT,
                            com.bbcts3.ptt.model.DisplayMode.NORMAL
                        ).forEach { m ->
                            NavySelectableChip(
                                text = m.label,
                                selected = vm.displayMode == m,
                                modifier = Modifier.weight(1f)
                            ) { vm.displayMode = m }
                        }
                    }

                    HorizontalDivider(color = NavyBorder, modifier = Modifier.padding(vertical = 12.dp))

                    Text("Ukuran huruf mode HT", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(HtFontSize.SMALL, HtFontSize.MEDIUM, HtFontSize.LARGE).forEach { f ->
                            NavySelectableChip(
                                text = f.label,
                                selected = vm.htFontSize == f,
                                modifier = Modifier.weight(1f)
                            ) { vm.htFontSize = f }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(HtFontSize.XLARGE, HtFontSize.GIANT).forEach { f ->
                            NavySelectableChip(
                                text = f.label,
                                selected = vm.htFontSize == f,
                                modifier = Modifier.weight(1f)
                            ) { vm.htFontSize = f }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ServerListScreen(vm: Bbcts3ViewModel) {
    var showAddDialog by remember { mutableStateOf(false) }

    NavyScreenContainer {
        NavyTopBar(title = "Daftar Server TS3") { vm.settingsSubPage = null }
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            NavyActionPill(text = "+ Tambah Server TS3") { showAddDialog = true }
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(vm.savedServers) { srv ->
                    val isSelected = vm.selectedServer?.id == srv.id
                    val isDefault = vm.defaultServerId == srv.id
                    NavyCard(
                        modifier = Modifier.clickable {
                            vm.selectedServer = srv
                            vm.settingsSubPage = null
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(srv.name, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text("${srv.host}:${srv.port} • Nick: ${srv.nickname}", color = TextSecondary, fontSize = 13.sp)
                                if (isSelected) {
                                    Text("Server Dipilih", color = SuccessGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(onClick = {
                                vm.defaultServerId = if (isDefault) null else srv.id
                            }) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Pin Default",
                                    tint = if (isDefault) AmberWarning else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var host by remember { mutableStateOf("") }
        var port by remember { mutableStateOf("9987") }
        var nick by remember { mutableStateOf("BBCTS3_User") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = NavyCardSurface,
            title = { Text("Tambah Server TeamSpeak 3", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Label Server") })
                    OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("Alamat IP / Domain TS3") })
                    OutlinedTextField(value = port, onValueChange = { port = it }, label = { Text("Port (Default 9987)") })
                    OutlinedTextField(value = nick, onValueChange = { nick = it }, label = { Text("Nickname Anda") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (host.isNotBlank()) {
                        vm.addServer(name, host, port.toIntOrNull() ?: 9987, nick, "Channel Utama")
                        showAddDialog = false
                    }
                }) {
                    Text("Simpan", color = CyanAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun LogsAndAboutScreen(vm: Bbcts3ViewModel, isAbout: Boolean) {
    NavyScreenContainer {
        NavyTopBar(title = if (isAbout) "Tentang & lisensi" else "Log koneksi") {
            vm.settingsSubPage = null
        }
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            if (isAbout) {
                NavyCard {
                    Text("BBCTS3 Radio Digital PTT", color = CyanAccent, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Versi: 2.12.2 (Tema Biru Dongker)", color = TextPrimary, fontSize = 14.sp)
                    Text("Protokol: TeamSpeak 3 UDP / Opus Audio Bridge", color = TextSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "Aplikasi Push-to-Talk (PTT) BBCTS3 untuk komunikasi grup cepat ala HT menggunakan server TeamSpeak 3.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                NavyCard(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(vm.connectionLogs) { line ->
                            Text(line, color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label disalin", Toast.LENGTH_SHORT).show()
}
