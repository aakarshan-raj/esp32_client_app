package com.example.espnav

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.espnav.ui.theme.EspNavTheme
import com.example.espnav.ble.BleScanner

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.espnav.ui.screens.MainScreen

class MainActivity : ComponentActivity() {

    private val bluetoothPermissionLauncher = registerForActivityResult( ActivityResultContracts.RequestMultiplePermissions() ) {}

    private fun hasBluetoothPermissions(): Boolean {

        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.BLUETOOTH_SCAN
        ) == PackageManager.PERMISSION_GRANTED &&

                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED
    }

    private lateinit var bleScanner: BleScanner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        bleScanner = BleScanner(this)

        setContent {
            EspNavTheme {

                MainScreen(
                    bleScanner = bleScanner,
                    onRequestPermissions = {
                        bluetoothPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.BLUETOOTH_SCAN,
                                Manifest.permission.BLUETOOTH_CONNECT,
                            )
                        )
                    },
                    hasPermissions = {
                        hasBluetoothPermissions()
                    }
                )
            }
        }
    }
}
