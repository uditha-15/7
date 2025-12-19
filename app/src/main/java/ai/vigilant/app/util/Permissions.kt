package ai.vigilant.app.util

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object Permissions {
    val REQUIRED = buildList {
        add(Manifest.permission.RECORD_AUDIO)
        add(Manifest.permission.ACCESS_FINE_LOCATION)
        add(Manifest.permission.ACCESS_COARSE_LOCATION)
        add(Manifest.permission.ACTIVITY_RECOGNITION)
        add(Manifest.permission.BODY_SENSORS)
        add(Manifest.permission.SEND_SMS)
        if (Build.VERSION.SDK_INT >= 29) add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
    }.toTypedArray()
    
    val BLE_PERMISSIONS = buildList {
        add(Manifest.permission.BLUETOOTH)
        add(Manifest.permission.BLUETOOTH_ADMIN)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            add(Manifest.permission.BLUETOOTH_SCAN)
            add(Manifest.permission.BLUETOOTH_CONNECT)
        }
    }.toTypedArray()
    
    val ALL_PERMISSIONS = REQUIRED + BLE_PERMISSIONS

    fun hasAll(activity: Activity): Boolean = ALL_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(activity, it) == PackageManager.PERMISSION_GRANTED
    }
    
    fun hasRequired(activity: Activity): Boolean = REQUIRED.all {
        ContextCompat.checkSelfPermission(activity, it) == PackageManager.PERMISSION_GRANTED
    }

    fun request(activity: Activity, reqCode: Int) {
        ActivityCompat.requestPermissions(activity, ALL_PERMISSIONS, reqCode)
    }
    
    fun requestRequired(activity: Activity, reqCode: Int) {
        ActivityCompat.requestPermissions(activity, REQUIRED, reqCode)
    }
    
    fun requestBle(activity: Activity, reqCode: Int) {
        ActivityCompat.requestPermissions(activity, BLE_PERMISSIONS, reqCode)
    }
}
