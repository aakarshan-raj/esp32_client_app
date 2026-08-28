package com.example.espnav.model
import android.bluetooth.BluetoothDevice
data class BleDevice(
    val name: String,
    val address: String,
    val rssi: Int,
    val bluetoothDevice: BluetoothDevice
)