
package com.realmousecursor

import android.content.Context
import android.hardware.input.InputManager
import android.os.Build
import android.view.PointerIcon
import java.lang.reflect.Method

object PointerTest {

    data class Result(
        val sdk: Int,
        val inputManagerFound: Boolean,
        val pointerIconFound: Boolean,
        val customPointerMethodFound: Boolean,
        val details: String
    )

    fun inspect(context: Context): Result {
        val managerFound = try {
            context.getSystemService(Context.INPUT_SERVICE)
                is InputManager
        } catch (e: Exception) {
            false
        }

        val iconFound = try {
            PointerIcon::class.java
                .getDeclaredMethod("getSystemIcon", Context::class.java, Int::class.javaPrimitiveType)
            true
        } catch (e: Exception) {
            false
        }

        val customMethod = findCustomPointerMethod()

        return Result(
            sdk = Build.VERSION.SDK_INT,
            inputManagerFound = managerFound,
            pointerIconFound = iconFound,
            customPointerMethodFound = customMethod != null,
            details = customMethod?.toGenericString()
                ?: "No public custom pointer method found"
        )
    }

    private fun findCustomPointerMethod(): Method? {
        return try {
            InputManager::class.java.methods.firstOrNull {
                it.name.contains("CustomPointer", ignoreCase = true) ||
                    it.name.contains("PointerIcon", ignoreCase = true)
            }
        } catch (e: Exception) {
            null
        }
    }
}
