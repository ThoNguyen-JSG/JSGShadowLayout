package com.jsg.shadowlayout.render

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import com.jsg.shadowlayout.render.SglBlendMode
import com.jsg.shadowlayout.render.SuperellipsePath
import com.jsg.shadowlayout.config.CornerRadiusConfig
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin


class GradientRenderer(private val pathBuilder: SuperellipsePath = SuperellipsePath()) {

    companion object {
        private const val MAX_BITMAP_DIMENSION = 2048
    }

    private val shaderCache = mutableMapOf<Int, ShaderCacheEntry>()
    private var isDirty = true

    // Reusable objects to avoid per-frame allocations
    private val reusableBounds = RectF()
    private val reusablePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun markDirty() {
        isDirty = true
    }

    fun clearDirtyFlag() {
        isDirty = false
    }

    fun getClipPath(viewWidth: Int, viewHeight: Int, cornerConfig: CornerRadiusConfig): Path {
        reusableBounds.set(0f, 0f, viewWidth.toFloat(), viewHeight.toFloat())
        return pathBuilder.getOrBuildPath(reusableBounds, cornerConfig)
    }

    fun drawGradients(
        canvas: Canvas,
        viewWidth: Int,
        viewHeight: Int,
        gradients: List<GradientConfig>,
        cornerConfig: CornerRadiusConfig,
        isEditMode: Boolean
    ) {
        if (viewWidth <= 0 || viewHeight <= 0 || gradients.isEmpty()) return
        reusableBounds.set(0f, 0f, viewWidth.toFloat(), viewHeight.toFloat())
        val clipPath = pathBuilder.getOrBuildPath(reusableBounds, cornerConfig, isEditMode)

        gradients.forEachIndexed { index, config ->
            val shader = getOrCreateShader(index, config, viewWidth, viewHeight, isEditMode)
                ?: return@forEachIndexed

            reusablePaint.reset()
            reusablePaint.isAntiAlias = true
            reusablePaint.shader = shader
            reusablePaint.alpha = (config.clampedOpacity * 255).toInt()
            // Only set xfermode for non-default blend modes; SRC_OVER is Canvas default
            if (config.blendMode != SglBlendMode.SRC_OVER) {
                reusablePaint.xfermode = config.blendMode.toXfermode()
            }

            canvas.drawPath(clipPath, reusablePaint)
        }
    }

    fun drawSolidBackground(
        canvas: Canvas,
        viewWidth: Int,
        viewHeight: Int,
        color: Int,
        cornerConfig: CornerRadiusConfig
    ) {
        if (viewWidth <= 0 || viewHeight <= 0) return
        reusableBounds.set(0f, 0f, viewWidth.toFloat(), viewHeight.toFloat())
        val clipPath = pathBuilder.getOrBuildPath(reusableBounds, cornerConfig, isEditMode = false)

        reusablePaint.reset()
        reusablePaint.isAntiAlias = true
        reusablePaint.color = color
        canvas.drawPath(clipPath, reusablePaint)
    }

    private fun getOrCreateShader(
        index: Int, config: GradientConfig, width: Int, height: Int, isEditMode: Boolean
    ): Shader? {
        val existing = shaderCache[index]
        if (existing != null && !isDirty && existing.config == config &&
            existing.width == width && existing.height == height
        ) {
            return existing.shader
        }

        // Recycle old bitmaps if replacing
        existing?.recycleBitmaps()

        var offscreenBitmap: Bitmap? = null
        val shader = when (config.type) {
            GradientType.LINEAR -> createLinearGradient(config, width.toFloat(), height.toFloat())
            GradientType.RADIAL -> createRadialGradient(config, width.toFloat(), height.toFloat())
            GradientType.SWEEP -> createSweepGradient(config, width.toFloat(), height.toFloat())
            GradientType.DIAMOND -> {
                if (isEditMode) {
                    createRadialGradient(config, width.toFloat(), height.toFloat())
                } else {
                    offscreenBitmap = createDiamondBitmap(config, width, height)
                    BitmapShader(offscreenBitmap!!, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                }
            }
        }

        shaderCache[index] = ShaderCacheEntry(shader, config, width, height, offscreenBitmap)
        return shader
    }

    private fun createLinearGradient(config: GradientConfig, w: Float, h: Float): LinearGradient {
        val colors = config.safeColors.toIntArray()
        val positions = config.safePositions?.toFloatArray()

        val (x0, y0, x1, y1) = if (config.useHandlePoints) {
            floatArrayOf(config.startX * w, config.startY * h, config.endX * w, config.endY * h)
        } else {
            angleToPoints(config.angle, w, h)
        }

        val gradient = LinearGradient(x0, y0, x1, y1, colors, positions, Shader.TileMode.CLAMP)

        if (config.rotation != 0f && !config.useHandlePoints) {
            val matrix = Matrix()
            matrix.setRotate(config.rotation, w / 2f, h / 2f)
            gradient.setLocalMatrix(matrix)
        }

        return gradient
    }

    /**
     * Creates a radial gradient using native [android.graphics.RadialGradient] with Matrix
     * scaling for elliptical shapes and rotation support.
     */
    private fun createRadialGradient(config: GradientConfig, w: Float, h: Float): Shader {
        val colors = config.safeColors.toIntArray()
        val positions = config.safePositions?.toFloatArray()

        val cx = config.centerX * w
        val cy = config.centerY * h
        val rx = (config.radiusX * w).coerceAtLeast(1f)
        val ry = (config.radiusY * h).coerceAtLeast(1f)
        val radius = max(rx, ry)

        val gradient = android.graphics.RadialGradient(
            cx, cy, radius, colors, positions, Shader.TileMode.CLAMP
        )

        if (rx != ry || config.rotation != 0f) {
            val matrix = Matrix()
            if (rx != ry) {
                matrix.setScale(rx / radius, ry / radius, cx, cy)
            }
            if (config.rotation != 0f) {
                matrix.postRotate(config.rotation, cx, cy)
            }
            gradient.setLocalMatrix(matrix)
        }

        return gradient
    }

    private fun createSweepGradient(config: GradientConfig, w: Float, h: Float): SweepGradient {
        val colors = config.safeColors.toIntArray()
        val positions = config.safePositions?.toFloatArray()
        val cx = config.centerX * w
        val cy = config.centerY * h

        val gradient = SweepGradient(cx, cy, colors, positions)

        if (config.rotation != 0f) {
            val matrix = Matrix()
            matrix.setRotate(config.rotation, cx, cy)
            gradient.setLocalMatrix(matrix)
        }

        return gradient
    }

    /** Pre-renders diamond gradient to bitmap. Caller is responsible for lifecycle. */
    private fun createDiamondBitmap(config: GradientConfig, width: Int, height: Int): Bitmap {
        val bmpW = width.coerceAtMost(MAX_BITMAP_DIMENSION)
        val bmpH = height.coerceAtMost(MAX_BITMAP_DIMENSION)
        val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
        val colors = config.safeColors.toIntArray()
        val positions = config.safePositions?.toFloatArray()
            ?: FloatArray(colors.size) { it.toFloat() / (colors.size - 1) }

        val cx = config.centerX * bmpW
        val cy = config.centerY * bmpH
        val rx = (config.radiusX * bmpW).coerceAtLeast(1f)
        val ry = (config.radiusY * bmpH).coerceAtLeast(1f)
        val cosR = cos(Math.toRadians(config.rotation.toDouble())).toFloat()
        val sinR = sin(Math.toRadians(config.rotation.toDouble())).toFloat()

        val pixels = IntArray(bmpW * bmpH)
        for (y in 0 until bmpH) {
            for (x in 0 until bmpW) {
                var dx = x.toFloat() - cx
                var dy = y.toFloat() - cy
                if (config.rotation != 0f) {
                    val rdx = dx * cosR + dy * sinR
                    val rdy = -dx * sinR + dy * cosR
                    dx = rdx
                    dy = rdy
                }
                val dist = max(abs(dx) / rx, abs(dy) / ry).coerceIn(0f, 1f)
                pixels[y * bmpW + x] = interpolateColor(dist, colors, positions)
            }
        }
        bitmap.setPixels(pixels, 0, bmpW, 0, 0, bmpW, bmpH)
        return bitmap
    }

    private fun angleToPoints(angleDeg: Float, w: Float, h: Float): FloatArray {
        val rad = Math.toRadians(angleDeg.toDouble())
        val cos = cos(rad).toFloat()
        val sin = sin(rad).toFloat()
        val cx = w / 2f
        val cy = h / 2f
        val halfDiag = (abs(cos) * w + abs(sin) * h) / 2f
        return floatArrayOf(
            cx - cos * halfDiag, cy - sin * halfDiag,
            cx + cos * halfDiag, cy + sin * halfDiag
        )
    }

    private fun interpolateColor(pos: Float, colors: IntArray, positions: FloatArray): Int {
        if (pos <= positions[0]) return colors[0]
        if (pos >= positions[positions.size - 1]) return colors[colors.size - 1]

        for (i in 0 until positions.size - 1) {
            if (pos >= positions[i] && pos <= positions[i + 1]) {
                val fraction = (pos - positions[i]) / (positions[i + 1] - positions[i])
                return lerpColor(colors[i], colors[i + 1], fraction)
            }
        }
        return colors.last()
    }

    private fun lerpColor(c1: Int, c2: Int, fraction: Float): Int {
        val a = lerp(Color.alpha(c1), Color.alpha(c2), fraction)
        val r = lerp(Color.red(c1), Color.red(c2), fraction)
        val g = lerp(Color.green(c1), Color.green(c2), fraction)
        val b = lerp(Color.blue(c1), Color.blue(c2), fraction)
        return Color.argb(a, r, g, b)
    }

    private fun lerp(a: Int, b: Int, f: Float): Int = (a + (b - a) * f).toInt()

    fun recycleBitmaps() {
        shaderCache.values.forEach { it.recycleBitmaps() }
        shaderCache.clear()
        isDirty = true
    }

    fun invalidatePathCache() {
        pathBuilder.invalidateCache()
    }

    private data class ShaderCacheEntry(
        val shader: Shader,
        val config: GradientConfig,
        val width: Int,
        val height: Int,
        val offscreenBitmap: Bitmap? = null
    ) {
        fun recycleBitmaps() {
            offscreenBitmap?.takeIf { !it.isRecycled }?.recycle()
        }
    }
}
