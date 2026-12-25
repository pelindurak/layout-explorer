package com.example.layoutexplorer.scene

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.HoverEffectComponent
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3

private const val LAYER_COUNT = 20
private const val WIDTH_M = 0.45f
private const val HEIGHT_M = 1.0f
// Each layer in front is this fraction smaller than the one behind it, when nested.
private const val NEST_SHRINK = 0.04f

/**
 * Spike only: 20 numbered quads stacked in depth. Layer 1 is at the back, layer 20 at the front.
 * All calls must be on the main thread.
 */
class SpikeStack {
    val root = Entity()

    private val materials = ArrayList<UnlitMaterial>()
    private val textures = ArrayList<TextureResource>()
    private val selectedTextures = ArrayList<TextureResource>()
    private val layers = ArrayList<Entity>()
    private var selected: Int? = null

    init {
        for (i in 0 until LAYER_COUNT) {
            val texture = globalTexture(i + 1, selected = false)
            val material = UnlitMaterial.create().apply { setBaseColorTexture(texture) }
            val layer = ModelEntity(MeshResource.createPlane(WIDTH_M, HEIGHT_M, 0f), material)
            layer.components.set(
                CollisionComponent(
                    collisionShape =
                        listOf(ShapeResource.createBox(Vector3(WIDTH_M, HEIGHT_M, 0.001f))),
                    physicsMaterial = PhysicsMaterialResource(),
                )
            )
            layer.components.set(InteractableComponent())
            layer.components.set(HoverEffectComponent())
            textures.add(texture)
            selectedTextures.add(globalTexture(i + 1, selected = true))
            materials.add(material)
            layers.add(layer)
            root.addChild(layer)
        }
    }

    /** Returns the 1-based number of [entity], or null if it is not a layer. */
    fun numberOf(entity: Entity?): Int? {
        val index = layers.indexOfFirst { it.id == entity?.id }
        return if (index < 0) null else index + 1
    }

    fun select(number: Int) {
        selected?.let { materials[it - 1].setBaseColorTexture(textures[it - 1]) }
        materials[number - 1].setBaseColorTexture(selectedTextures[number - 1])
        selected = number
    }

    fun arrange(spacingM: Float, yawDegrees: Float, nested: Boolean) {
        root.components[TransformComponent::class.java]?.apply {
            setPosition(Vector3(0f, 1.5f, -1.5f))
            setEulerAngles(EulerAngles(0f, yawDegrees, 0f))
        }
        layers.forEachIndexed { i, layer ->
            val scale = if (nested) 1f - NEST_SHRINK * i else 1f
            layer.components[TransformComponent::class.java]?.apply {
                setPosition(Vector3(0f, 0f, (i - (LAYER_COUNT - 1) / 2f) * spacingM))
                setScaleVector(Vector3(scale, scale, 1f))
            }
        }
    }

    fun destroy() {
        root.destroy(true)
        (textures + selectedTextures).forEach { it.close() }
    }

    // Global, because a material releases the texture it is swapped away from, and select()
    // swaps the same textures back in later.
    private fun globalTexture(number: Int, selected: Boolean): TextureResource =
        TextureResource.create(layerBitmap(number, selected)).apply { toGlobal() }

    private fun layerBitmap(number: Int, selected: Boolean): Bitmap {
        val w = 450
        val h = 1000
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val hue = (number * 137) % 360
        canvas.drawColor(
            if (selected) Color.WHITE else Color.HSVToColor(floatArrayOf(hue.toFloat(), 0.7f, 0.85f))
        )
        val paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
                textSize = 220f
            }
        canvas.drawText("$number", w / 2f, h / 2f + 80f, paint)
        paint.textSize = 40f
        // Small numbers on the edges, so a layer can still be identified when only its rim shows.
        canvas.drawText("$number", w / 2f, 34f, paint)
        canvas.drawText("$number", w / 2f, h - 6f, paint)
        canvas.drawText("$number", 26f, h * (number / (LAYER_COUNT + 1f)), paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = if (selected) 24f else 4f
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        return bitmap
    }
}
