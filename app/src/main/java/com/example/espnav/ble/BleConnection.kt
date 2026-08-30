package com.example.espnav.ble

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log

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

                    gatt.discoverServices()

                } else {

                    onConnectionStateChanged?.invoke(
                        ConnectionState.DISCONNECTED
                    )
                }
            }

            override fun onServicesDiscovered(
                gatt: BluetoothGatt,
                status: Int
            ) {

                if (status == BluetoothGatt.GATT_SUCCESS) {
                    Log.d("BLE", "Services discovered:")

                    for (service in gatt.services) {
                        Log.d(
                            "BLE",
                            "Service: ${service.uuid}"
                        )

                        for (characteristic in service.characteristics) {

                            Log.d(
                                "BLE",
                                "    Characteristic: ${characteristic.uuid}"
                            )
                        }
                    }



                }
            }
        }

}

