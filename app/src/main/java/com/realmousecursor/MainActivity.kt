
package com.realmousecursor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CursorHome()
                }
            }
        }
    }
}

@Composable
fun CursorHome() {
    var selectedSize by remember { mutableFloatStateOf(32f) }
    var status by remember {
        mutableStateOf("Shizuku connection not checked")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Real Mouse Cursor",
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Customize your physical mouse pointer")

        Spacer(modifier = Modifier.height(32.dp))

        Text("Cursor size: ${selectedSize.toInt()}")

        Slider(
            value = selectedSize,
            onValueChange = { selectedSize = it },
            valueRange = 16f..64f
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                status = "Shizuku integration is not configured yet"
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Connect Shizuku")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = status,
            fontSize = 14.sp
        )
    }
}

