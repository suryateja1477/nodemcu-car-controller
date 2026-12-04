package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.White
                ) { innerPadding ->
                    CarControllerApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CarControllerApp(modifier: Modifier = Modifier) {
    var ipAddress by remember { mutableStateOf("192.168.4.1") }
    var speedValue by remember { mutableStateOf(0.5f) }
    val isValidIp = remember(ipAddress) { CarApiClient.isValidLocalIpAddress(ipAddress) }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // TOP APP BAR
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF222222))
                .padding(16.dp)
        ) {
            Text(
                text = "NodeMCU_Car",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // IP ADDRESS SECTION
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "IP Address",
                fontSize = 14.sp,
                color = Color.Gray
            )
            BasicTextField(
                value = ipAddress,
                onValueChange = { ipAddress = it.replace("\n", "") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done
                ),
                textStyle = TextStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isValidIp) Color.Black else Color(0xFFB00020),
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .padding(top = 4.dp)
                    .testTag("ip_address_input")
            )
            if (!isValidIp) {
                Text(
                    text = "Enter a local IPv4 address (e.g. 192.168.4.1)",
                    fontSize = 12.sp,
                    color = Color(0xFFB00020),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // DIRECTION CONTROL PAD
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxFromHeight = (maxHeight - 24.dp) / 3
            val maxFromWidth = (maxWidth - 24.dp) / 3
            val buttonSize = minOf(maxFromHeight, maxFromWidth, 96.dp).coerceAtLeast(56.dp)
            DpadController(ipAddress = ipAddress, buttonSize = buttonSize)
        }

        // SPEED BAR
        Slider(
            value = speedValue,
            onValueChange = { speedValue = it },
            valueRange = 0f..1f,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .testTag("speed_slider"),
            colors = SliderDefaults.colors(
                thumbColor = Color.Gray,
                activeTrackColor = Color.Gray,
                inactiveTrackColor = Color.LightGray
            )
        )
    }
}

@Composable
fun DpadController(ipAddress: String, buttonSize: androidx.compose.ui.unit.Dp = 96.dp) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Row 1: ul, u, ur
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DpadButton(drawableId = R.drawable.ul, ipAddress = ipAddress, command = "G", description = "Forward Left", buttonSize = buttonSize)
            DpadButton(drawableId = R.drawable.u, ipAddress = ipAddress, command = "F", description = "Forward", buttonSize = buttonSize)
            DpadButton(drawableId = R.drawable.ur, ipAddress = ipAddress, command = "I", description = "Forward Right", buttonSize = buttonSize)
        }

        // Row 2: l, s1, r
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DpadButton(drawableId = R.drawable.l, ipAddress = ipAddress, command = "L", description = "Turn Left", buttonSize = buttonSize)
            StopButton(drawableId = R.drawable.s1, ipAddress = ipAddress, command = "S", description = "Stop", buttonSize = buttonSize)
            DpadButton(drawableId = R.drawable.r, ipAddress = ipAddress, command = "R", description = "Turn Right", buttonSize = buttonSize)
        }

        // Row 3: ld, d, rd
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DpadButton(drawableId = R.drawable.ld, ipAddress = ipAddress, command = "H", description = "Backward Left", buttonSize = buttonSize)
            DpadButton(drawableId = R.drawable.d, ipAddress = ipAddress, command = "B", description = "Backward", buttonSize = buttonSize)
            DpadButton(drawableId = R.drawable.rd, ipAddress = ipAddress, command = "J", description = "Backward Right", buttonSize = buttonSize)
        }
    }
}

@Composable
fun StopButton(
    drawableId: Int,
    ipAddress: String,
    command: String,
    description: String = "Stop",
    buttonSize: androidx.compose.ui.unit.Dp = 96.dp
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(buttonSize)
            .testTag("stop_button")
            .pointerInput(ipAddress, command) {
                awaitEachGesture {
                    awaitFirstDown()
                    isPressed = true
                    try {
                        CarApiClient.sendCommand(ipAddress, command)
                        waitForUpOrCancellation()
                    } finally {
                        isPressed = false
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableId),
            contentDescription = description,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (isPressed) 0.9f else 1.0f
                    scaleY = if (isPressed) 0.9f else 1.0f
                    alpha = if (isPressed) 0.7f else 1.0f
                }
        )
    }
}

@Composable
fun DpadButton(
    drawableId: Int,
    ipAddress: String,
    command: String,
    description: String = command,
    buttonSize: androidx.compose.ui.unit.Dp = 96.dp
) {
    val scope = rememberCoroutineScope()
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(buttonSize)
            .testTag("dpad_button_$command")
            .pointerInput(ipAddress, command) {
                awaitEachGesture {
                    awaitFirstDown()
                    isPressed = true

                    val pressJob = scope.launch {
                        while (true) {
                            CarApiClient.sendCommand(ipAddress, command)
                            delay(200)
                        }
                    }

                    try {
                        waitForUpOrCancellation()
                    } finally {
                        pressJob.cancel()
                        isPressed = false
                        CarApiClient.sendCommand(ipAddress, "S")
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableId),
            contentDescription = description,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (isPressed) 0.9f else 1.0f
                    scaleY = if (isPressed) 0.9f else 1.0f
                    alpha = if (isPressed) 0.7f else 1.0f
                }
        )
    }
}
