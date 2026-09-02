package com.example.espnav.ble

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log
import java.util.UUID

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

    private var rxCharacteristic: BluetoothGattCharacteristic? = null
    private var txCharacteristic: BluetoothGattCharacteristic? = null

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

    fun send(message: String){
        val characteristic = rxCharacteristic ?: return

        characteristic.value = message.toByteArray(Charsets.UTF_8)

        bluetoothGatt?.writeCharacteristic(characteristic)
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

                        if(service.uuid == NUS_UUID){
                            for(characteristic in service.characteristics) {
                            if(characteristic.uuid == RX_UUID){
                                rxCharacteristic = characteristic
                            }
                            if(characteristic.uuid == TX_UUID){
                                txCharacteristic = characteristic

                                gatt.setCharacteristicNotification(
                                    txCharacteristic,
                                    true
                                )

                                val descriptor =
                                    txCharacteristic!!.getDescriptor(
                                        UUID.fromString(
                                            "00002902-0000-1000-8000-00805f9b34fb"
                                        )
                                    )

                                descriptor?.value =
                                    BluetoothGattDescriptor
                                        .ENABLE_NOTIFICATION_VALUE

                                descriptor?.let {
                                    gatt.writeDescriptor(it)
                                }


                            }
                    }
                        }
                    }
                }
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {

                if (characteristic.uuid == TX_UUID) {

                    val data = characteristic.value

                    Log.d(
                        "BLE",
                        "Received: ${String(data)}"
                    )
                }
            }
        }

}

