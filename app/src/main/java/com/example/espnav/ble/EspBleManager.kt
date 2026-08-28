package com.example.espnav.ble
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.util.Log
import no.nordicsemi.android.ble.BleManager

class EspBleManager(
    context: Context
) : BleManager(context) {

    override fun getGattCallback()
            : BleManagerGattCallback {

        return ManagerCallback()
    }

    private inner class
    ManagerCallback
        : BleManagerGattCallback() {

        override fun initialize() {

            Log.d(
                "BLE",
                "Initializing"
            )
        }

        override fun isRequiredServiceSupported(
            gatt:
            android.bluetooth.BluetoothGatt
        ): Boolean {

            Log.d(
                "BLE",
                "Checking services"
            )

            return true
        }

        override fun onServicesInvalidated() {

            Log.d(
                "BLE",
                "Services invalidated"
            )
        }
    }
}