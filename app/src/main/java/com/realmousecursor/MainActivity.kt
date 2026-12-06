
package com.realmousecursor

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    companion object {
        private const val REQUEST_CODE = 1001
    }

    private var shizukuStatus by mutableStateOf("Checking Shizuku...")
    private var shizukuGranted by mutableStateOf(false)

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == REQUEST_CODE) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    shizukuGranted = true
                    shizukuStatus = "Shizuku permission granted"
                } else {
                    shizukuGranted = false
                    shizukuStatus = "Shizuku permission denied"
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Shizuku.addRequestPermissionResultListener(permissionListener)

        setContent {
            CursorApp(
                shizukuStatus = shizukuStatus,
                shizukuGranted = shizukuGranted,
                onConnect = { connectShizuku() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshShizukuStatus()
    }

    private fun refreshShizukuStatus() {
        if (!Shizuku.pingBinder()) {
            shizukuGranted = false
            shizukuStatus = "Shizuku service is not running"
            return
        }

        try {
            shizukuGranted =
                Shizuku.checkSelfPermission() ==
                    PackageManager.PERMISSION_GRANTED

            shizukuStatus = if (shizukuGranted) {
                "Connected - Permission granted"
            } else {
                "Connected - Permission required"
            }
        } catch (e: Exception) {
            shizukuGranted = false
            shizukuStatus = "Unable to check permission"
        }
    }

    private fun connectShizuku() {
        if (!Shizuku.pingBinder()) {
            shizukuStatus = "Start Shizuku service first"
            shizukuGranted = false
            return
        }

        try {
            if (Shizuku.checkSelfPermission() ==
                PackageManager.PERMISSION_GRANTED
            ) {
                shizukuGranted = true
                shizukuStatus = "Connected - Permission granted"
            } else {
                shizukuStatus = "Waiting for permission..."
                Shizuku.requestPermission(REQUEST_CODE)
            }
        } catch (e: Exception) {
            shizukuStatus = "Connection error: ${e.message}"
        }
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }
}

private val cursorColors = listOf(
    Color.White,
    Color.Black,
    Color.Red,
    Color.Blue,
    Color(0xFF9C27B0),
    Color(0xFF4CAF50),
    Color(0xFFFFEB3B),
    Color(0xFF00BCD4)
)

private val cursorColorNames = listOf(
    "White", "Black", "Red", "Blue",
    "Purple", "Green", "Yellow", "Cyan"
)

private val cursorStyles = listOf(
    "Classic Arrow",
    "Neon Arrow",
    "Hand Pointer",
    "Crosshair",
    "Glow Dot",
    "Diamond"
)

@Composable
fun CursorApp(
    shizukuStatus: String,
    shizukuGranted: Boolean,
    onConnect: () -> Unit
) {
    var selectedStyle by remember { mutableStateOf("Classic Arrow") }
    var selectedColor by remember { mutableStateOf(Color.White) }
    var selectedColorName by remember { mutableStateOf("White") }
    var cursorSize by remember { mutableFloatStateOf(32f) }
    var outlineEnabled by remember { mutableStateOf(true) }
    var whiteOutline by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF7C4DFF),
            background = Color(0xFF101116),
            surface = Color(0xFF1B1D25)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF101116))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "REAL MOUSE CURSOR",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(6.dp))

            Text(
                "Customize your mouse pointer",
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1B1D25)
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("LIVE PREVIEW", color = Color.Gray)

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = when (selectedStyle) {
                            "Hand Pointer" -> "☝"
                            "Crosshair" -> "✛"
                            "Glow Dot" -> "●"
                            "Diamond" -> "◆"
                            else -> "➤"
                        },
                        color = selectedColor,
                        fontSize = cursorSize.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        selectedStyle,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            SectionTitle("CURSOR STYLE")

            cursorStyles.forEach { style ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selectedStyle == style)
                                Color(0xFF302653)
                            else Color(0xFF1B1D25)
                        )
                        .clickable { selectedStyle = style }
                        .padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        style,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    RadioButton(
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style }
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            SectionTitle("CURSOR COLOR")

            Text(
                selectedColorName,
                color = Color.LightGray,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                cursorColors.forEachIndexed { index, color ->
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selectedColor == color) 3.dp else 1.dp,
                                color = if (selectedColor == color)
                                    Color(0xFF7C4DFF)
                                else Color.Gray,
                                shape = CircleShape
                            )
                            .clickable {
                                selectedColor = color
                                selectedColorName = cursorColorNames[index]
                            }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            SectionTitle("CURSOR SIZE")

            Text(
                "${cursorSize.toInt()} px",
                color = Color.White,
                fontSize = 18.sp
            )

            Slider(
                value = cursorSize,
                onValueChange = { cursorSize = it },
                valueRange = 16f..64f
            )

            Spacer(Modifier.height(16.dp))

            SectionTitle("OUTLINE SETTINGS")

            SettingRow(
                title = "Enable Outline",
                checked = outlineEnabled,
                onCheckedChange = { outlineEnabled = it }
            )

            SettingRow(
                title = "White Outline",
                checked = whiteOutline,
                onCheckedChange = { whiteOutline = it }
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "APPLY SETTINGS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1B1D25)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "SHIZUKU CONNECTION",
                        color = Color(0xFFB69CFF),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        shizukuStatus,
                        color = if (shizukuGranted)
                            Color(0xFF4CAF50)
                        else Color.LightGray,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = onConnect,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (shizukuGranted)
                                "CHECK CONNECTION"
                            else
                                "CONNECT SHIZUKU"
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        title,
        color = Color(0xFFB69CFF),
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
    )
}

@Composable
fun SettingRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
