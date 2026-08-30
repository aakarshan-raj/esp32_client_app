package com.example.espnav.ui.screens.components
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.espnav.model.BleDevice

@Composable
fun BleDeviceCard(
    device: BleDevice,
    onConnect: (BleDevice) -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {

                Text(
                    device.name,
                    fontWeight = FontWeight.Bold
                )

                Text(device.address)

                Text("RSSI: ${device.rssi}")
            }

            Button(
                onClick = {onConnect(device)}
            ) {
                Text("Connect")
            }
        }
    }
}