package com.example.util

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

data class BluetoothHeadsetStatus(
    val isConnected: Boolean = false,
    val deviceName: String? = null
)

object BluetoothHeadsetMonitor {
    fun currentStatus(context: Context): BluetoothHeadsetStatus {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return BluetoothHeadsetStatus()
        val outputs = try {
            audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        } catch (_: Exception) {
            emptyArray()
        }
        val btDevice = outputs.firstOrNull { isBluetoothAudioOutput(it.type) }
        return if (btDevice != null) {
            val label = btDevice.productName?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            BluetoothHeadsetStatus(isConnected = true, deviceName = label)
        } else {
            BluetoothHeadsetStatus(isConnected = false, deviceName = null)
        }
    }

    private fun isBluetoothAudioOutput(type: Int): Boolean {
        if (type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) {
            return true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (type == AudioDeviceInfo.TYPE_BLE_HEADSET || type == AudioDeviceInfo.TYPE_BLE_SPEAKER) {
                return true
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (type == AudioDeviceInfo.TYPE_BLE_BROADCAST) {
                return true
            }
        }
        return false
    }
}

@Composable
fun rememberBluetoothHeadsetStatus(): BluetoothHeadsetStatus {
    val context = LocalContext.current
    var status by remember(context) {
        mutableStateOf(BluetoothHeadsetMonitor.currentStatus(context))
    }

    DisposableEffect(context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                status = BluetoothHeadsetMonitor.currentStatus(context)
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                status = BluetoothHeadsetMonitor.currentStatus(context)
            }
        }
        status = BluetoothHeadsetMonitor.currentStatus(context)
        audioManager?.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))
        onDispose {
            audioManager?.unregisterAudioDeviceCallback(callback)
        }
    }
    return status
}
