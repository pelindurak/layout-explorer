package com.example.layoutexplorer.content

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.layoutexplorer.scene.SpikeStack
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import com.pico.spatial.ui.foundation.material.backgroundMaterial
import com.pico.spatial.ui.platform.Material

private const val TAG = "Spike"
private const val PANEL = "panel"
private val SPACINGS_MM = listOf(2, 5, 10, 20, 40, 80)
private val YAWS = listOf(0, 25, 45, 65)

/** Selection spike: pick one of 20 stacked layers with the pointer. */
@Composable
fun HomeStage() {
    val context = LocalContext.current
    val stack = remember { SpikeStack() }
    var spacingMm by remember { mutableStateOf(20) }
    var yaw by remember { mutableStateOf(45) }
    var nested by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Int?>(null) }
    DisposableEffect(stack) { onDispose { stack.destroy() } }

    SpatialView(
        modifier =
            Modifier.pointerInput(stack) {
                detectSpatialTapGesture(
                    context,
                    targetedToEntity = TargetEntity.any { stack.numberOf(it) != null },
                ) { tap ->
                    stack.numberOf(tap.targetEntity)?.let {
                        stack.select(it)
                        selected = it
                        Log.i(TAG, "selected=$it spacingMm=$spacingMm yaw=$yaw nested=$nested")
                    }
                }
            },
        attachments = {
            AttachmentPanel(id = PANEL) {
                Column(
                    modifier = Modifier.backgroundMaterial(true, Material.Thick).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = selected?.let { "Selected layer $it" } ?: "Nothing selected",
                        style = PicoTheme.typography.titleLarge,
                    )
                    Text("Spacing: $spacingMm mm")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SPACINGS_MM.forEach { mm ->
                            Button(onClick = { spacingMm = mm }) { Text("$mm") }
                        }
                    }
                    Text("Turn: $yaw degrees")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        YAWS.forEach { degrees ->
                            Button(onClick = { yaw = degrees }) { Text("$degrees") }
                        }
                    }
                    Button(onClick = { nested = !nested }) {
                        Text(if (nested) "Layers: nested" else "Layers: same size")
                    }
                }
            }
        },
        initial = { content, attachments ->
            stack.arrange(spacingMm / 1000f, yaw.toFloat(), nested)
            content.addEntity(stack.root)
            attachments.entity(PANEL)?.let { panel ->
                panel.components[TransformComponent::class.java]?.setPosition(
                    Vector3(0.6f, 1.35f, -1.3f)
                )
                content.addEntity(panel)
            }
        },
        update = { _, _ -> stack.arrange(spacingMm / 1000f, yaw.toFloat(), nested) },
    )
}
