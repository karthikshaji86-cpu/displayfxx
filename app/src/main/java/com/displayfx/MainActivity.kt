package com.displayfx

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DisplayFxTheme {
                DisplayFxScreen(
                    hasWritePermission = { Settings.System.canWrite(this) },
                    requestWritePermission = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_WRITE_SETTINGS,
                            Uri.parse("package:$packageName")
                        )
                        startActivity(intent)
                    },
                    setBrightness = { value ->
                        if (Settings.System.canWrite(this)) {
                            Settings.System.putInt(
                                contentResolver,
                                Settings.System.SCREEN_BRIGHTNESS,
                                (value.coerceIn(0f, 1f) * 255).toInt()
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun DisplayFxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF9B8CFF),
            background = Color(0xFF090A10),
            surface = Color(0xFF151722)
        ),
        content = content
    )
}

@Composable
private fun DisplayFxScreen(
    hasWritePermission: () -> Boolean,
    requestWritePermission: () -> Unit,
    setBrightness: (Float) -> Unit
) {
    var brightness by remember { mutableFloatStateOf(0.72f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var warmth by remember { mutableFloatStateOf(0.5f) }
    var permissionGranted by remember { mutableStateOf(hasWritePermission()) }

    val previewMatrix = remember(contrast, saturation, warmth) {
        makeColorMatrix(contrast, saturation, warmth)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 26.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text("DisplayFX", style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold, color = Color.White)
            Text("Make your screen feel yours", color = Color(0xFFAAAFC2))

            PreviewPanel(previewMatrix)

            Text("DISPLAY CONTROLS", color = Color(0xFF9B8CFF),
                style = MaterialTheme.typography.labelLarge)

            SliderControl("Brightness", brightness, "${(brightness * 100).toInt()}%",
                0f..1f, onValueChange = {
                    brightness = it
                    if (permissionGranted) setBrightness(it)
                })

            SliderControl("Contrast", contrast, "${"%.2f".format(contrast)}x",
                0.5f..1.8f, onValueChange = { contrast = it })

            SliderControl("Saturation", saturation, "${(saturation * 100).toInt()}%",
                0f..2f, onValueChange = { saturation = it })

            SliderControl("Warmth", warmth, if (warmth < .5f) "Cool" else "Warm",
                0f..1f, onValueChange = { warmth = it })

            Spacer(Modifier.weight(1f))

            if (!permissionGranted) {
                Button(
                    onClick = requestWritePermission,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Allow system brightness control") }
                Text(
                    "Android requires permission before DisplayFX can change system brightness.",
                    color = Color(0xFFAAAFC2),
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Text("System brightness control enabled",
                    color = Color(0xFF83D6A2),
                    style = MaterialTheme.typography.bodySmall)
            }

            OutlinedButton(
                onClick = {
                    brightness = 0.72f
                    contrast = 1f
                    saturation = 1f
                    warmth = 0.5f
                    if (permissionGranted) setBrightness(brightness)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) { Text("Reset adjustments") }
        }
    }

    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                permissionGranted = hasWritePermission()
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}

@Composable
private fun PreviewPanel(matrix: ColorMatrix) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF171A27))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("LIVE PREVIEW", color = Color(0xFFAAAFC2),
            style = MaterialTheme.typography.labelMedium)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .graphicsLayer { colorFilter = ColorFilter.colorMatrix(matrix) },
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Color(0xFFFA5B67), Color(0xFFFFC857),
                Color(0xFF51D6A4), Color(0xFF5D9CFF),
                Color(0xFFAE7BFF)
            ).forEach { color ->
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(color)
                )
            }
        }
        Text("Preview changes apply inside this sample only. Global color grading is restricted by Android.",
            color = Color(0xFFAAAFC2), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SliderControl(
    title: String,
    value: Float,
    valueLabel: String,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, modifier = Modifier.weight(1f),
                color = Color.White, style = MaterialTheme.typography.bodyLarge)
            Text(valueLabel, color = Color(0xFFAAAFC2),
                style = MaterialTheme.typography.bodyMedium)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

private fun makeColorMatrix(contrast: Float, saturation: Float, warmth: Float): ColorMatrix {
    val sat = ColorMatrix().apply { setToSaturation(saturation) }
    val c = contrast
    val translate = 128f * (1f - c)
    val contrastMatrix = ColorMatrix(
        floatArrayOf(
            c, 0f, 0f, 0f, translate,
            0f, c, 0f, 0f, translate,
            0f, 0f, c, 0f, translate,
            0f, 0f, 0f, 1f, 0f
        )
    )
    val warm = (warmth - 0.5f) * 50f
    val warmthMatrix = ColorMatrix(
        floatArrayOf(
            1f, 0f, 0f, 0f, warm,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, -warm,
            0f, 0f, 0f, 1f, 0f
        )
    )
    return ColorMatrix().apply {
        set(sat)
        timesAssign(contrastMatrix)
        timesAssign(warmthMatrix)
    }
}
