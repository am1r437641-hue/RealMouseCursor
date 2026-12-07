
package com.realmousecursor

import android.content.Context
import android.hardware.input.InputManager
import android.os.Build
import android.view.PointerIcon

object PointerTest {

    data class Result(
        val sdk: Int,
        val inputManagerFound: Boolean,
        val pointerIconFound: Boolean,
        val customPointerMethodFound: Boolean,
        val details: String
    )

    fun inspect(context: Context): Result {

        val inputService = try {
            context.getSystemService(Context.INPUT_SERVICE)
        } catch (e: Exception) {
            null
        }

        val managerFound: Boolean =
            inputService is InputManager

        val iconFound: Boolean = try {
            PointerIcon::class.java.getDeclaredMethod(
                "getSystemIcon",
                Context::class.java,
                Int::class.javaPrimitiveType
            )
            true
        } catch (e: Exception) {
            false
        }

        val customMethod = try {
            InputManager::class.java.methods.firstOrNull { method ->
                method.name.contains("CustomPointer", ignoreCase = true) ||
                    method.name.contains("PointerIcon", ignoreCase = true)
            }
        } catch (e: Exception) {
            null
        }

        val customFound: Boolean = customMethod != null

        val methodDetails: String =
            customMethod?.toGenericString()
                ?: "No public custom pointer method found"

        return Result(
            sdk = Build.VERSION.SDK_INT,
            inputManagerFound = managerFound,
            pointerIconFound = iconFound,
            customPointerMethodFound = customFound,
            details = methodDetails
        )
    }
}
