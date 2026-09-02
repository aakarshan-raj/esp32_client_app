package com.example.espnav.ui.screens

import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.espnav.ble.BleConnection
import com.example.espnav.ble.ConnectionState
import com.example.espnav.model.BleDevice

@Composable
fun ConnectScreen(
    device: BleDevice?
) {

    if (device == null) {
        Text("No device selected")
        return
    }

    var connectionState by remember {
        mutableStateOf(ConnectionState.DISCONNECTED)
    }

    val context = LocalContext.current

    val connection = remember(device) {
        BleConnection(
            context = context,
            device = device.bluetoothDevice
        )
    }

    DisposableEffect(connection) {

        connection.onConnectionStateChanged = {
            connectionState = it
        }

        onDispose {
            connection.disconnect()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = device.name,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(device.address)

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text = connectionState.name
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(
            enabled = connectionState != ConnectionState.CONNECTING,
            onClick = {
                connection.connect()
            }
        ) {
            Text("Connect")
        }
        Button(
            enabled = connectionState == ConnectionState.CONNECTED,
            onClick = {
                connection.send("Hello from app")
            }
        ) {
            Text("Send Data to esp32")
        }
    }
}

