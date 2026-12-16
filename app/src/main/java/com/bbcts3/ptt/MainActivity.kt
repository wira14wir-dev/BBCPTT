package com.bbcts3.ptt

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bbcts3.ptt.service.Ts3PttService
import com.bbcts3.ptt.ui.screens.*
import com.bbcts3.ptt.ui.theme.Bbcts3NavyTheme
import com.bbcts3.ptt.viewmodel.Bbcts3ViewModel

class MainActivity : ComponentActivity() {

    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        requestPermissions.launch(perms.toTypedArray())

        // Jalankan Foreground Service agar koneksi PTT tetap stabil saat layar mati
        val serviceIntent = Intent(this, Ts3PttService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        setContent {
            Bbcts3NavyTheme {
                val vm: Bbcts3ViewModel = viewModel()
                when (vm.settingsSubPage) {
                    "koneksi" -> ConnectionSettingsScreen(vm)
                    "suara" -> AudioSettingsScreen(vm)
                    "bicara" -> TalkAndButtonSettingsScreen(vm)
                    "tampilan" -> DisplaySettingsScreen(vm)
                    "servers" -> ServerListScreen(vm)
                    "logs" -> LogsAndAboutScreen(vm, isAbout = false)
                    "tentang" -> LogsAndAboutScreen(vm, isAbout = true)
                    else -> MainDashboardScreen(vm)
                }
            }
        }
    }
}
