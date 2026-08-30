package com.example.espnav.ble

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothProfile
import android.content.Context

enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED
}

class BleConnection(
    private val context: Context,
    private val device: BluetoothDevice
) {

    private var bluetoothGatt: BluetoothGatt? = null

    var onConnectionStateChanged:
            ((ConnectionState) -> Unit)? = null

    fun connect() {

        onConnectionStateChanged?.invoke(
            ConnectionState.CONNECTING
        )

        bluetoothGatt =
            device.connectGatt(
                context,
                false,
                gattCallback
            )
    }

    fun disconnect() {

        bluetoothGatt?.disconnect()

        bluetoothGatt?.close()

        bluetoothGatt = null

        onConnectionStateChanged?.invoke(
            ConnectionState.DISCONNECTED
        )
    }

    private val gattCallback =
        object : BluetoothGattCallback() {

            override fun onConnectionStateChange(
                gatt: BluetoothGatt,
                status: Int,
                newState: Int
            ) {

                if (
                    status == BluetoothGatt.GATT_SUCCESS &&
                    newState == BluetoothProfile.STATE_CONNECTED
                ) {

                    onConnectionStateChanged?.invoke(
                        ConnectionState.CONNECTED
                    )

                } else {

                    onConnectionStateChanged?.invoke(
                        ConnectionState.DISCONNECTED
                    )
                }
            }
        }
}

