
package com.realmousecursor

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rikka.shizuku.Shizuku

private val Navy = Color(0xFF080F20)
private val Panel = Color(0xFF111D33)
private val PanelSelected = Color(0xFF172D4D)
private val ElectricBlue = Color(0xFF168BFF)
private val Silver = Color(0xFFD8E2F0)
private val Muted = Color(0xFF8FA2BC)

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
            RealMouseCursorApp(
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
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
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
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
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
    Color(0xFFFF4D5E),
    Color(0xFF168BFF),
    Color(0xFFB56CFF),
    Color(0xFF42D392),
    Color(0xFFFFD84D),
    Color(0xFF35D5E8)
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
fun RealMouseCursorApp(
    shizukuStatus: String,
    shizukuGranted: Boolean,
    onConnect: () -> Unit
) {
    var selectedStyle by remember { mutableStateOf("Classic Arrow") }
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    var cursorSize by remember { mutableFloatStateOf(32f) }
    var outlineEnabled by remember { mutableStateOf(true) }
    var whiteOutline by remember { mutableStateOf(false) }
    var applyMessage by remember { mutableStateOf("") }

    val selectedColor = cursorColors[selectedColorIndex]

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = ElectricBlue,
            onPrimary = Color.White,
            background = Navy,
            surface = Panel,
            onSurface = Silver
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0D1C35), Navy, Color(0xFF070B15))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ImageHeader()

                Spacer(Modifier.height(22.dp))

                PreviewCard(
                    style = selectedStyle,
                    color = selectedColor,
                    size = cursorSize,
                    outlineEnabled = outlineEnabled,
                    whiteOutline = whiteOutline
                )

                Spacer(Modifier.height(24.dp))

                SectionTitle("CURSOR STYLE", "Choose your pointer design")

                cursorStyles.forEach { style ->
                    StyleOption(
                        title = style,
                        selected = selectedStyle == style,
                        onClick = {
                            selectedStyle = style
                            applyMessage = ""
                        }
                    )
                }

                Spacer(Modifier.height(22.dp))

                SectionTitle("CURSOR COLOR", "Select a color for your pointer")

                Text(
                    cursorColorNames[selectedColorIndex],
                    color = Silver,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(13.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    cursorColors.forEachIndexed { index, color ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selectedColorIndex == index) 3.dp else 1.dp,
                                    color = if (selectedColorIndex == index)
                                        ElectricBlue else Color(0xFF52627A),
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedColorIndex = index
                                    applyMessage = ""
                                }
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                SectionTitle("CURSOR SIZE", "Adjust pointer dimensions")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SIZE", color = Muted, fontSize = 12.sp)
                    Text(
                        "${cursorSize.toInt()} px",
                        color = Silver,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Slider(
                    value = cursorSize,
                    onValueChange = {
                        cursorSize = it
                        applyMessage = ""
                    },
                    valueRange = 16f..64f,
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricBlue,
                        activeTrackColor = ElectricBlue,
                        inactiveTrackColor = Color(0xFF34445D)
                    )
                )

                Spacer(Modifier.height(18.dp))

                SectionTitle("OUTLINE SETTINGS", "Fine-tune pointer visibility")

                SettingRow(
                    title = "Enable Outline",
                    checked = outlineEnabled,
                    onCheckedChange = {
                        outlineEnabled = it
                        applyMessage = ""
                    }
                )

                SettingRow(
                    title = "White Outline",
                    checked = whiteOutline,
                    onCheckedChange = {
                        whiteOutline = it
                        applyMessage = ""
                    }
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        applyMessage =
                            "Preview updated. System pointer application is not implemented yet."
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue
                    )
                ) {
                    Text(
                        "APPLY SETTINGS",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                if (applyMessage.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        applyMessage,
                        color = Color(0xFFFFD27A),
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(26.dp))

                ShizukuCard(
                    status = shizukuStatus,
                    granted = shizukuGranted,
                    onConnect = onConnect
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    "REAL MOUSE CURSOR  •  VERSION 1.0",
                    color = Color(0xFF65758D),
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                )
            }
        }
    }
}

@Composable
private fun ImageHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(id = R.drawable.rmc_in_app_logo),
            contentDescription = "Real Mouse Cursor logo",
            modifier = Modifier
                .height(116.dp)
                .width(124.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "REAL MOUSE CURSOR",
            color = Silver,
            fontSize = 23.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.4.sp
        )

        Text(
            "PRECISION • CONTROL • STYLE",
            color = ElectricBlue,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.8.sp
        )
    }
}

@Composable
private fun PreviewCard(
    style: String,
    color: Color,
    size: Float,
    outlineEnabled: Boolean,
    whiteOutline: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Panel.copy(alpha = 0.96f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color(0xFF29466B)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "LIVE PREVIEW",
                color = ElectricBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF172943), Color(0xFF0B1425))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                val glyph = when (style) {
                    "Hand Pointer" -> "☝"
                    "Crosshair" -> "✛"
                    "Glow Dot" -> "●"
                    "Diamond" -> "◆"
                    "Neon Arrow" -> "➤"
                    else -> "➤"
                }

                Text(
                    text = glyph,
                    color = if (outlineEnabled && whiteOutline) Color.White else color,
                    fontSize = size.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                style,
                color = Silver,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Text(
                "${size.toInt()} px  •  ${if (outlineEnabled) "Outline ON" else "Outline OFF"}",
                color = Muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        Text(
            title,
            color = Silver,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        Spacer(Modifier.height(3.dp))
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun StyleOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (selected) PanelSelected else Panel)
            .border(
                1.dp,
                if (selected) ElectricBlue.copy(alpha = 0.8f)
                else Color(0xFF26364D),
                RoundedCornerShape(13.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = if (selected) Color.White else Silver,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )

        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = ElectricBlue,
                unselectedColor = Muted
            )
        )
    }
}

@Composable
private fun SettingRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Panel)
            .padding(horizontal = 15.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = Silver,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue,
                uncheckedThumbColor = Silver,
                uncheckedTrackColor = Color(0xFF34445D)
            )
        )
    }
}

@Composable
private fun ShizukuCard(
    status: String,
    granted: Boolean,
    onConnect: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Panel,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Color(0xFF29466B)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                "SHIZUKU CONNECTION",
                color = ElectricBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(
                            if (granted) Color(0xFF42D392)
                            else Color(0xFFFFB74D)
                        )
                )

                Spacer(Modifier.width(9.dp))

                Text(
                    status,
                    color = Silver,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(15.dp))

            OutlinedButton(
                onClick = onConnect,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(49.dp),
                shape = RoundedCornerShape(13.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    ElectricBlue
                )
            ) {
                Text(
                    if (granted) "CHECK CONNECTION" else "CONNECT SHIZUKU",
                    color = Silver,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
