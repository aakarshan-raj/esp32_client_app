package com.example.espnav.ui.screens.components

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ScanButton(
    scanning: Boolean,
    hasPermissions: () -> Boolean,
    onRequestPermissions: () -> Unit,
    onScan: () -> Unit
) {

    Button(
        enabled = !scanning,

        onClick = {

            if (!hasPermissions()) {

                onRequestPermissions()

                return@Button
            }

            onScan()
        }
    ) {
        Text(
            if (scanning) {
                "Scanning..."
            } else {
                "Scan Devices"
            }
        )
    }
}
