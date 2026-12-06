
package com.realmousecursor

class CursorUserService : ICursorService.Stub() {

    override fun getServiceVersion(): Int {
        return 1
    }

    override fun isServiceAlive(): Boolean {
        return true
    }

    override fun destroy() {
        System.exit(0)
    }
}
