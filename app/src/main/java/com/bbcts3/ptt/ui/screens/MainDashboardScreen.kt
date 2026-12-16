package com.bbcts3.ptt.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bbcts3.ptt.ui.components.NavyActionPill
import com.bbcts3.ptt.ui.components.NavyCard
import com.bbcts3.ptt.ui.components.NavyScreenContainer
import com.bbcts3.ptt.ui.theme.*
import com.bbcts3.ptt.viewmodel.Bbcts3ViewModel

@Composable
fun MainDashboardScreen(vm: Bbcts3ViewModel) {
    NavyScreenContainer {
        // HEADER: Logo BBCTS3 + Status Offline/Online + Tombol Power
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(NavyCardElevated)
                    .border(1.5.dp, CyanAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CellTower,
                    contentDescription = "Logo",
                    tint = CyanAccent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "BBCTS3",
                    color = CyanAccent,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "RADIO DIGITAL • PUSH TO TALK",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                )
            }

            // Status Indikator & Power Button
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(end = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (vm.isConnected) SuccessGreen else TextSecondary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (vm.isConnected) "Online" else "Offline",
                        color = if (vm.isConnected) SuccessGreen else TextSecondary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = vm.selectedServer?.name ?: "Pilih server",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { vm.settingsSubPage = "servers" }
                )
            }

            // Tombol Power Kuning/Hijau
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (vm.isConnected) SuccessGreen.copy(alpha = 0.2f) else NavyCardElevated)
                    .border(
                        2.dp,
                        if (vm.isConnected) SuccessGreen else AmberWarning,
                        CircleShape
                    )
                    .clickable { vm.toggleConnection() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = "Power",
                    tint = if (vm.isConnected) SuccessGreen else AmberWarning,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // TAB BAR NAVIGASI: Beranda | Channel | Pengguna | Pesan | Pengaturan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val tabs = listOf(
                Pair("Beranda", Icons.Default.Home),
                Pair("Channel", Icons.Default.CellTower),
                Pair("Pengguna", Icons.Default.Group),
                Pair("Pesan", Icons.Default.Email),
                Pair("Pengaturan", Icons.Default.Settings)
            )
            tabs.forEachIndexed { index, pair ->
                val selected = vm.currentMainTab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) ElectricBlue.copy(alpha = 0.35f) else NavyCardSurface)
                        .border(
                            1.dp,
                            if (selected) CyanAccent else NavyBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            if (index == 4) {
                                vm.settingsSubPage = null
                            }
                            vm.currentMainTab = index
                        }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = pair.second,
                        contentDescription = pair.first,
                        tint = if (selected) CyanAccent else TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = pair.first,
                        color = if (selected) CyanAccent else TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // KONTEN SESUAI TAB AKTIF
        Box(modifier = Modifier.weight(1f).padding(horizontal = 14.dp)) {
            when (vm.currentMainTab) {
                0 -> BerandaTabContent(vm)
                1 -> ChannelTabContent(vm)
                2 -> PenggunaTabContent(vm)
                3 -> PesanTabContent(vm)
                4 -> SettingsMenuScreen(vm)
            }
        }

        // PANEL BAWAH: Status Server + Tombol PTT
        if (vm.currentMainTab in 0..2) {
            BottomPttControlDeck(vm)
        }
    }
}

@Composable
private fun BerandaTabContent(vm: Bbcts3ViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // KARTU STATUS KONEKSI UTAMA
        NavyCard(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (vm.isConnected) SuccessGreen else TextSecondary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (vm.isConnected) "TERHUBUNG KE SERVER" else "BELUM TERHUBUNG",
                    color = if (vm.isConnected) SuccessGreen else TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (vm.isConnected) {
                    Text(
                        text = vm.selectedServer?.name ?: "Server TS3",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val ch = vm.channels.find { it.id == vm.activeChannelId }?.name ?: "Channel Utama"
                    Text(
                        text = "Channel: $ch",
                        color = CyanAccent,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    NavyActionPill(text = "Ganti server  >") {
                        vm.settingsSubPage = "servers"
                    }
                } else {
                    Text(
                        text = "—",
                        color = TextSecondary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    NavyActionPill(text = "Pilih server  >") {
                        vm.settingsSubPage = "servers"
                    }
                }
            }
        }

        // KARTU AKTIVITAS TERBARU
        NavyCard(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = CyanAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AKTIVITAS TERBARU",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
                NavyActionPill(text = "Semua  >") {
                    vm.currentMainTab = 3
                }
            }

            if (!vm.isConnected && vm.messages.size <= 2) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Belum terhubung", color = TextSecondary, fontSize = 14.sp)
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(vm.messages.take(4)) { log ->
                        Text(
                            text = "[${log.timestamp}] ${log.message}",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelTabContent(vm: Bbcts3ViewModel) {
    NavyCard(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "DAFTAR CHANNEL TS3",
            color = CyanAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.channels) { ch ->
                val isSelected = vm.activeChannelId == ch.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) ElectricBlue.copy(alpha = 0.3f) else NavyBackgroundTop)
                        .border(1.dp, if (isSelected) CyanAccent else NavyBorder, RoundedCornerShape(12.dp))
                        .clickable { vm.activeChannelId = ch.id }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CellTower, contentDescription = null, tint = CyanAccent)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ch.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${ch.userCount} pengguna • ${ch.codec}", color = TextSecondary, fontSize = 12.sp)
                    }
                    if (isSelected) {
                        Text("AKTIF", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PenggunaTabContent(vm: Bbcts3ViewModel) {
    NavyCard(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "PENGGUNA DI CHANNEL",
            color = CyanAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.onlineUsers) { user ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavyBackgroundTop)
                        .border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (user.isTalking || (user.id == 1 && vm.isTalking)) SuccessGreen else CyanAccent)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(user.nickname, color = TextPrimary, modifier = Modifier.weight(1f), fontSize = 15.sp)
                    if (user.isAdmin) {
                        Text("ADMIN", color = AmberWarning, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PesanTabContent(vm: Bbcts3ViewModel) {
    NavyCard(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "RIWAYAT PESAN & LOG AKTIVITAS",
            color = CyanAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.messages) { msg ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(NavyBackgroundTop)
                        .padding(10.dp)
                ) {
                    Text(msg.timestamp, color = CyanAccent, fontSize = 11.sp)
                    Text(msg.message, color = TextPrimary, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun BottomPttControlDeck(vm: Bbcts3ViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // KIRI: Kartu Status Server & Volume Penerimaan
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(165.dp),
            shape = RoundedCornerShape(18.dp),
            color = NavyCardSurface,
            border = BorderStroke(1.dp, NavyBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { vm.settingsSubPage = "servers" },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Status Server",
                            color = SuccessGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = vm.selectedServer?.name ?: "Pilih server",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Text(
                    text = if (vm.isConnected) "Online" else "Offline",
                    color = if (vm.isConnected) SuccessGreen else TextSecondary,
                    fontSize = 13.sp
                )

                // Badge Codec Opus 64 kbps
                Surface(
                    shape = CircleShape,
                    color = NavyBackgroundTop,
                    border = BorderStroke(1.dp, AmberWarning)
                ) {
                    Text(
                        text = vm.audioQuality.bitrate,
                        color = AmberWarning,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                // Slider Volume Cepat
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Slider(
                        value = vm.rxVolume,
                        onValueChange = { vm.rxVolume = it },
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = CyanAccent
                        )
                    )
                    Text(
                        text = "${(vm.rxVolume * 100).toInt()}%",
                        color = TextPrimary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // KANAN: Kartu Channel & Tombol Push-To-Talk (PTT)
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(165.dp),
            shape = RoundedCornerShape(18.dp),
            color = NavyCardSurface,
            border = BorderStroke(1.dp, NavyBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { vm.currentMainTab = 1 },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CHANNEL",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        val activeCh = vm.channels.find { it.id == vm.activeChannelId }?.name ?: "—"
                        Text(
                            text = if (vm.isConnected) activeCh else "—",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }

                // TOMBOL KAPSUL PTT BESAR
                val pttBg = when {
                    !vm.isConnected -> NavyCardElevated
                    vm.isTalking -> DangerRed.copy(alpha = 0.85f)
                    else -> ElectricBlue.copy(alpha = 0.45f)
                }
                val pttBorder = when {
                    !vm.isConnected -> NavyBorder
                    vm.isTalking -> DangerRed
                    else -> CyanAccent
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .clip(CircleShape)
                        .background(pttBg)
                        .border(1.5.dp, pttBorder, CircleShape)
                        .pointerInput(vm.isConnected, vm.screenTalkMode) {
                            detectTapGestures(
                                onPress = {
                                    vm.onPttPress()
                                    tryAwaitRelease()
                                    vm.onPttRelease()
                                }
                            )
                        }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(if (vm.isTalking) DangerRed else NavyCardSurface)
                                .border(1.dp, pttBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "PTT Mic",
                                tint = if (vm.isConnected) Color.White else CyanAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = when {
                                !vm.isConnected -> "BELUM
TERHUBUNG"
                                vm.isTalking -> "BICARA..."
                                else -> "TEKAN
BICARA"
                            },
                            color = if (vm.isConnected) Color.White else CyanAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
