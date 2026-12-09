package com.findtrack.app.ble

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.ParcelUuid
import androidx.core.content.ContextCompat
import java.util.UUID

/**
 * Advertises this phone as a FindTrack phone, so another phone running the app
 * can find it. Off by default: the user turns it on in Settings.
 *
 * Best effort only. Without the Bluetooth advertise permission, without
 * hardware support, or on a phone that limits advertising, [start] returns
 * false and everything else keeps working.
 */
class PeerAdvertiser(context: Context) {

    private val appContext = context.applicationContext
    private val adapter: BluetoothAdapter? =
        (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    private var callback: AdvertiseCallback? = null

    val isAdvertising: Boolean get() = callback != null

    /** Starts advertising; true when the phone accepted the request. */
    fun start(): Boolean {
        if (callback != null) return true
        val bt = adapter ?: return false
        if (!bt.isEnabled) return false

        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Manifest.permission.BLUETOOTH_ADVERTISE
        } else {
            Manifest.permission.ACCESS_FINE_LOCATION
        }
        if (ContextCompat.checkSelfPermission(appContext, permission) !=
            PackageManager.PERMISSION_GRANTED
        ) return false

        val advertiser = try {
            bt.bluetoothLeAdvertiser
        } catch (_: SecurityException) {
            null
        } ?: return false

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
            .setConnectable(false)
            .setTimeout(0)
            .build()

        val data = AdvertiseData.Builder()
            .addServiceUuid(ParcelUuid(UUID.fromString(PeerDetect.SERVICE_UUID)))
            .setIncludeDeviceName(true)
            .build()

        val cb = object : AdvertiseCallback() {
            override fun onStartFailure(errorCode: Int) {
                callback = null
            }
        }
        return try {
            advertiser.startAdvertising(settings, data, cb)
            callback = cb
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalStateException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    /** Stops advertising. Safe to call when not advertising. */
    fun stop() {
        val cb = callback ?: return
        callback = null
        try {
            adapter?.bluetoothLeAdvertiser?.stopAdvertising(cb)
        } catch (_: SecurityException) {
        } catch (_: IllegalStateException) {
        } catch (_: Exception) {
        }
    }
}
