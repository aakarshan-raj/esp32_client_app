package com.example.espnav.ble

import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.util.Log
import com.example.espnav.model.BleDevice
import java.util.UUID

class BleScanner(
    context: Context
) {

    private val NUS_UUID =
        UUID.fromString("6E400001-B5A3-F393-E0A9-E50E24DCCA9E")

    private val bluetoothManager =
        context.getSystemService(
            Context.BLUETOOTH_SERVICE
        ) as BluetoothManager

    private val bluetoothAdapter =
        bluetoothManager.adapter

    private val scanner: BluetoothLeScanner =
        bluetoothAdapter.bluetoothLeScanner

    private val handler =
        Handler(Looper.getMainLooper())

    private val discoveredDevices =
        mutableMapOf<String, BleDevice>()

    private var callback:
            ((List<BleDevice>) -> Unit)? = null

    private val scanCallback =
        object : ScanCallback() {

            override fun onScanResult(
                callbackType: Int,
                result: ScanResult
            ) {

                val device = result.device

                val bleDevice =
                    BleDevice(
                        name =
                            device.name
                                ?: "Unknown",
                        address =
                            device.address,
                        rssi =
                            result.rssi,
                        bluetoothDevice = device
                    )

                discoveredDevices[
                    device.address
                ] = bleDevice

                callback?.invoke(
                    discoveredDevices
                        .values
                        .toList()
                )
            }
        }

    fun startScan(
        onDevicesUpdated:
            (List<BleDevice>) -> Unit
    ) {

        callback = onDevicesUpdated

        discoveredDevices.clear()
        val filter = ScanFilter.Builder()
            .setServiceUuid(
                ParcelUuid(NUS_UUID)
            )
            .build()

        scanner.startScan(listOf(filter), ScanSettings.Builder().build(), scanCallback)

        handler.postDelayed({

            stopScan()

        }, 10000)
    }

    fun stopScan() {

        scanner.stopScan(scanCallback)
    }
}