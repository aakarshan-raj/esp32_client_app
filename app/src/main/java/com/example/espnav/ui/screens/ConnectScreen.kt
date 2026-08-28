package com.example.espnav.ui.screens

import android.bluetooth.BluetoothAdapter
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.espnav.ble.EspBleManager

@Composable
fun ConnectScreen(
    deviceName: String,
    deviceAddress: String
){

    val context =
        LocalContext.current

    val manager =
        remember {
            EspBleManager(
                context
            )
        }

    var status by remember {
        mutableStateOf(
            "Connecting..."
        )
    }

    LaunchedEffect(Unit) {

        val bluetoothDevice =
            BluetoothAdapter
                .getDefaultAdapter()
                .getRemoteDevice(deviceAddress)

        manager.connect(bluetoothDevice)
            .timeout(10000)
            .retry(3, 100)
            .done {
                status = "Connected"
            }
            .fail { _, code ->
                status = "Failed ($code)"
            }
            .enqueue()
    }
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(32.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {
        Text(
            text = "ESP32 Device",
            style = MaterialTheme
                .typography
                .headlineMedium
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )
        Text(deviceName)
        Text(deviceAddress)
    }
}