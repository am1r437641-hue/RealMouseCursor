
package com.realmousecursor

import android.app.Service
import android.content.Intent
import android.os.IBinder

class CursorUserService : Service() {

    private val serviceBinder = object : ICursorService.Stub() {

        override fun getServiceVersion(): Int {
            return 1
        }

        override fun isServiceAlive(): Boolean {
            return true
        }
    }

    override fun onBind(intent: Intent?): IBinder {
        return serviceBinder
    }
}
