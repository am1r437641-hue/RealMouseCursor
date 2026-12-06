
package com.realmousecursor

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuManager {

    fun isAvailable(): Boolean {
        return Shizuku.pingBinder()
    }

    fun hasPermission(): Boolean {
        if (!isAvailable()) return false

        return Shizuku.checkSelfPermission() ==
            PackageManager.PERMISSION_GRANTED
    }

    fun requestPermission(requestCode: Int) {
        if (isAvailable() && !hasPermission()) {
            Shizuku.requestPermission(requestCode)
        }
    }
}

