
package com.realmousecursor

import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import rikka.shizuku.Shizuku

object CursorServiceConnection {

    private var service: ICursorService? = null

    private val connection = object : ServiceConnection {

        override fun onServiceConnected(
            name: ComponentName?,
            binder: IBinder?
        ) {
            service = ICursorService.Stub.asInterface(binder)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
        }
    }

    fun connect() {
        val args = Shizuku.UserServiceArgs(
            ComponentName(
                "com.realmousecursor",
                CursorUserService::class.java.name
            )
        )
            .daemon(false)
            .tag("RealMouseCursorService")
            .version(1)
            .processNameSuffix("cursor")

        Shizuku.bindUserService(args, connection)
    }

    fun isConnected(): Boolean {
        return try {
            service?.isServiceAlive() == true
        } catch (e: Exception) {
            false
        }
    }

    fun getVersion(): Int {
        return service?.getServiceVersion() ?: -1
    }
}
