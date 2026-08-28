package com.example.espnav.ble

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log

class BleConnection(
    private val context: Context,
    private val onStatusChanged:
        (String) -> Unit
) {

    private var bluetoothGatt:
            BluetoothGatt? = null

    fun connect(
        device: BluetoothDevice
    ) {

        onStatusChanged(
            "Connecting..."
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
    }

    private val gattCallback =
        object : BluetoothGattCallback() {

            override fun
                    onConnectionStateChange(
                gatt: BluetoothGatt,
                status: Int,
                newState: Int
            ) {

                if (
                    newState ==
                    BluetoothProfile
                        .STATE_CONNECTED
                ) {

                    Log.d(
                        "BLE",
                        "Connected"
                    )

                    onStatusChanged(
                        "Discovering services..."
                    )

                    gatt.discoverServices()
                }

                else if (
                    newState ==
                    BluetoothProfile
                        .STATE_DISCONNECTED
                ) {

                    onStatusChanged(
                        "Disconnected"
                    )
                }
            }

            override fun
                    onServicesDiscovered(
                gatt: BluetoothGatt,
                status: Int
            ) {

                Log.d(
                    "BLE",
                    "Services discovered"
                )

                gatt.services
                    .forEach {

                        Log.d(
                            "BLE",
                            "Service: ${it.uuid}"
                        )
                    }

                onStatusChanged(
                    "Connected"
                )
            }
        }
}