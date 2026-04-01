package com.jsg.shadowlayout.render

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import com.jsg.shadowlayout.render.SglBlendMode
import com.jsg.shadowlayout.render.SuperellipsePath
import com.jsg.shadowlayout.config.CornerRadiusConfig
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin


class ShadowRenderer(private val pathBuilder: SuperellipsePath = SuperellipsePath()) {

    companion object {
        private const val MAX_BITMAP_DIMENSION = 2048
    }

    private val dropShadowCache = mutableMapOf<Int, ShadowBitmapEntry>()
    private val innerShadowCache = mutableMapOf<Int, ShadowBitmapEntry>()

    private var isDirty = true

    // Reusable objects to avoid per-frame allocations
    private val reusableBounds = RectF()
    private val reusableDrawPaint = Paint()
    private val reusableMaskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }
    private val reusableEditPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun markDirty() {
        isDirty = true
    }

    fun drawDropShadows(
        canvas: Canvas,
        viewWidth: Int,
        viewHeight: Int,
        shadows: List<ShadowConfig>,
        cornerConfig: CornerRadiusConfig,
        isEditMode: Boolean
    ) {
        if (viewWidth <= 0 || viewHeight <= 0) return
        reusableBounds.set(0f, 0f, viewWidth.toFloat(), viewHeight.toFloat())

        shadows.forEachIndexed { index, config ->
            if (config.type != ShadowType.DROP || config.isInvisible()) return@forEachIndexed

            if (isEditMode) {
                drawDropShadowEditMode(canvas, reusableBounds, config, cornerConfig)
                return@forEachIndexed
            }

            val entry = getOrCreateDropShadowBitmap(index, config, reusableBounds, cornerConfig)
                ?: return@forEachIndexed

            reusableDrawPaint.reset()
            reusableDrawPaint.isFilterBitmap = entry.scale < 1f
            // ARGB_8888: color already baked into bitmap
            if (config.blendMode != SglBlendMode.SRC_OVER) {
                reusableDrawPaint.xfermode = config.blendMode.toXfermode()
            }

            if (entry.scale < 1f) {
                canvas.save()
                canvas.translate(entry.offsetX + config.offsetX, entry.offsetY + config.offsetY)
                canvas.scale(1f / entry.scale, 1f / entry.scale)
                canvas.drawBitmap(entry.bitmap, 0f, 0f, reusableDrawPaint)
                canvas.restore()
            } else {
                canvas.drawBitmap(
                    entry.bitmap,
                    entry.offsetX + config.offsetX,
                    entry.offsetY + config.offsetY,
                    reusableDrawPaint
                )
            }
        }

        pruneCache(dropShadowCache, shadows.count { it.type == ShadowType.DROP })
    }

    fun drawInnerShadows(
        canvas: Canvas,
        viewWidth: Int,
        viewHeight: Int,
        shadows: List<ShadowConfig>,
        cornerConfig: CornerRadiusConfig,
        isEditMode: Boolean
    ) {
        if (viewWidth <= 0 || viewHeight <= 0) return
        reusableBounds.set(0f, 0f, viewWidth.toFloat(), viewHeight.toFloat())

        shadows.forEachIndexed { index, config ->
            if (config.type != ShadowType.INNER || config.isInvisible()) return@forEachIndexed

            if (isEditMode) {
                drawInnerShadowEditMode(canvas, reusableBounds, config, cornerConfig)
                return@forEachIndexed
            }

            val entry = getOrCreateInnerShadowBitmap(index, config, reusableBounds, cornerConfig)
                ?: return@forEachIndexed

            val clipPath = pathBuilder.getOrBuildPath(reusableBounds, cornerConfig)

            // Use saveLayer with blend mode for compositing back to canvas
            val layerPaint = if (config.blendMode != SglBlendMode.SRC_OVER) {
                Paint().apply { xfermode = config.blendMode.toXfermode() }
            } else null
            val saveCount = canvas.saveLayer(reusableBounds, layerPaint)

            // First draw the rounded shape as the mask (DST)
            reusableEditPaint.reset()
            reusableEditPaint.isAntiAlias = true
            reusableEditPaint.color = 0xFF000000.toInt()
            canvas.drawPath(clipPath, reusableEditPaint)

            // Then draw the inner shadow bitmap with SRC_IN (keeps SRC where DST has alpha)
            reusableDrawPaint.reset()
            reusableDrawPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            canvas.drawBitmap(entry.bitmap, 0f, 0f, reusableDrawPaint)

            canvas.restoreToCount(saveCount)
        }

        pruneCache(innerShadowCache, shadows.count { it.type == ShadowType.INNER })
    }

    // ==================== Drop Shadow Bitmap ====================

    private fun getOrCreateDropShadowBitmap(
        index: Int,
        config: ShadowConfig,
        viewBounds: RectF,
        cornerConfig: CornerRadiusConfig
    ): ShadowBitmapEntry? {
        val existing = dropShadowCache[index]
        if (existing != null && !isDirty && existing.config == config &&
            boundsMatch(existing.viewBounds, viewBounds) && existing.cornerConfig == cornerConfig
        ) {
            return existing
        }

        val blur = config.clampedBlurRadius()
        val spread = config.spreadRadius
        val padding = blur + abs(spread) + maxOf(abs(config.offsetX), abs(config.offsetY))

        val rawWidth = ceil(viewBounds.width() + 2 * padding).toInt()
        val rawHeight = ceil(viewBounds.height() + 2 * padding).toInt()
        if (rawWidth <= 0 || rawHeight <= 0) return null

        val scale = if (rawWidth > MAX_BITMAP_DIMENSION || rawHeight > MAX_BITMAP_DIMENSION) {
            MAX_BITMAP_DIMENSION.toFloat() / maxOf(rawWidth, rawHeight)
        } else 1f
        val bmpWidth = (rawWidth * scale).toInt().coerceAtLeast(1)
        val bmpHeight = (rawHeight * scale).toInt().coerceAtLeast(1)

        val bitmap = existing?.bitmap?.let { bmp ->
            if (bmp.width == bmpWidth && bmp.height == bmpHeight && !bmp.isRecycled && bmp.config == Bitmap.Config.ARGB_8888) {
                bmp.eraseColor(Color.TRANSPARENT)
                bmp
            } else {
                bmp.recycle()
                null
            }
        } ?: Bitmap.createBitmap(bmpWidth, bmpHeight, Bitmap.Config.ARGB_8888)

        val bmpCanvas = Canvas(bitmap)
        if (scale < 1f) bmpCanvas.scale(scale, scale)
        val shapeBounds = RectF(padding, padding, padding + viewBounds.width(), padding + viewBounds.height())

        val shapePath = if (spread != 0f) {
            pathBuilder.buildScaledPath(shapeBounds, cornerConfig, spread)
        } else {
            pathBuilder.buildPath(shapeBounds, cornerConfig)
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (config.hasGradient) {
            paint.shader = createShaderForBounds(config.gradient!!, shapeBounds)
        } else {
            paint.color = config.color
        }
        if (blur > 0f) {
            paint.maskFilter = BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL)
        }
        bmpCanvas.drawPath(shapePath, paint)

        val entry = ShadowBitmapEntry(
            bitmap = bitmap,
            config = config,
            viewBounds = RectF(viewBounds),
            cornerConfig = cornerConfig,
            offsetX = -padding,
            offsetY = -padding,
            scale = scale
        )
        dropShadowCache[index] = entry
        return entry
    }

    // ==================== Inner Shadow Bitmap ====================

    private fun getOrCreateInnerShadowBitmap(
        index: Int,
        config: ShadowConfig,
        viewBounds: RectF,
        cornerConfig: CornerRadiusConfig
    ): ShadowBitmapEntry? {
        val existing = innerShadowCache[index]
        if (existing != null && !isDirty && existing.config == config &&
            boundsMatch(existing.viewBounds, viewBounds) && existing.cornerConfig == cornerConfig
        ) {
            return existing
        }

        val blur = config.clampedBlurRadius()
        val spread = config.spreadRadius

        val bmpWidth = viewBounds.width().toInt()
        val bmpHeight = viewBounds.height().toInt()
        if (bmpWidth <= 0 || bmpHeight <= 0) return null

        val bitmap = existing?.bitmap?.let { bmp ->
            if (bmp.width == bmpWidth && bmp.height == bmpHeight && !bmp.isRecycled && bmp.config == Bitmap.Config.ARGB_8888) {
                bmp.eraseColor(Color.TRANSPARENT)
                bmp
            } else {
                bmp.recycle()
                null
            }
        } ?: Bitmap.createBitmap(bmpWidth, bmpHeight, Bitmap.Config.ARGB_8888)

        val bmpCanvas = Canvas(bitmap)

        val cutoutPath = if (spread != 0f) {
            pathBuilder.buildScaledPath(viewBounds, cornerConfig, -spread)
        } else {
            pathBuilder.buildPath(viewBounds, cornerConfig)
        }

        val outerPadding = blur + abs(config.offsetX) + abs(config.offsetY)
        val outerRect = RectF(
            -outerPadding, -outerPadding,
            viewBounds.width() + outerPadding,
            viewBounds.height() + outerPadding
        )

        val innerShadowPath = Path()
        innerShadowPath.fillType = Path.FillType.EVEN_ODD
        innerShadowPath.addRect(outerRect, Path.Direction.CW)
        cutoutPath.offset(-config.offsetX, -config.offsetY)
        innerShadowPath.addPath(cutoutPath)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (config.hasGradient) {
            paint.shader = createShaderForBounds(config.gradient!!, viewBounds)
        } else {
            paint.color = config.color
        }
        if (blur > 0f) {
            paint.maskFilter = BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL)
        }
        bmpCanvas.drawPath(innerShadowPath, paint)

        val entry = ShadowBitmapEntry(
            bitmap = bitmap,
            config = config,
            viewBounds = RectF(viewBounds),
            cornerConfig = cornerConfig,
            offsetX = 0f,
            offsetY = 0f
        )
        innerShadowCache[index] = entry
        return entry
    }

    // ==================== Gradient Shader for Shadow ====================

    /**
     * Creates a Shader for the shadow gradient, mapped to the given bounds.
     * Supports LINEAR, RADIAL, SWEEP. DIAMOND falls back to RADIAL for shadows.
     */
    private fun createShaderForBounds(config: GradientConfig, bounds: RectF): Shader {
        val w = bounds.width()
        val h = bounds.height()
        val colors = config.safeColors.toIntArray()
        val positions = config.safePositions?.toFloatArray()

        return when (config.type) {
            GradientType.LINEAR -> {
                val (x0, y0, x1, y1) = if (config.useHandlePoints) {
                    floatArrayOf(
                        bounds.left + config.startX * w, bounds.top + config.startY * h,
                        bounds.left + config.endX * w, bounds.top + config.endY * h
                    )
                } else {
                    angleToPoints(config.angle, bounds)
                }
                LinearGradient(x0, y0, x1, y1, colors, positions, Shader.TileMode.CLAMP)
            }

            GradientType.RADIAL, GradientType.DIAMOND -> {
                val cx = bounds.left + config.centerX * w
                val cy = bounds.top + config.centerY * h
                val rx = config.radiusX * w
                val ry = config.radiusY * h
                val radius = max(rx, ry).coerceAtLeast(1f)
                val gradient = RadialGradient(cx, cy, radius, colors, positions, Shader.TileMode.CLAMP)
                if (rx != ry) {
                    val matrix = Matrix()
                    matrix.setScale(rx / radius, ry / radius, cx, cy)
                    gradient.setLocalMatrix(matrix)
                }
                gradient
            }

            GradientType.SWEEP -> {
                val cx = bounds.left + config.centerX * w
                val cy = bounds.top + config.centerY * h
                val gradient = SweepGradient(cx, cy, colors, positions)
                if (config.rotation != 0f) {
                    val matrix = Matrix()
                    matrix.setRotate(config.rotation, cx, cy)
                    gradient.setLocalMatrix(matrix)
                }
                gradient
            }
        }
    }

    private fun angleToPoints(angleDeg: Float, bounds: RectF): FloatArray {
        val w = bounds.width()
        val h = bounds.height()
        val rad = Math.toRadians(angleDeg.toDouble())
        val cos = cos(rad).toFloat()
        val sin = sin(rad).toFloat()
        val cx = bounds.left + w / 2f
        val cy = bounds.top + h / 2f
        val halfDiag = (abs(cos) * w + abs(sin) * h) / 2f
        return floatArrayOf(
            cx - cos * halfDiag, cy - sin * halfDiag,
            cx + cos * halfDiag, cy + sin * halfDiag
        )
    }

    // ==================== Edit Mode ====================

    private fun drawDropShadowEditMode(
        canvas: Canvas, viewBounds: RectF, config: ShadowConfig, cornerConfig: CornerRadiusConfig
    ) {
        reusableEditPaint.reset()
        reusableEditPaint.isAntiAlias = true
        reusableEditPaint.color = config.color
        val path = pathBuilder.buildPath(viewBounds, cornerConfig)
        canvas.save()
        canvas.translate(config.offsetX, config.offsetY)
        canvas.drawPath(path, reusableEditPaint)
        canvas.restore()
    }

    private fun drawInnerShadowEditMode(
        canvas: Canvas, viewBounds: RectF, config: ShadowConfig, cornerConfig: CornerRadiusConfig
    ) {
        reusableEditPaint.reset()
        reusableEditPaint.isAntiAlias = true
        reusableEditPaint.color = config.color
        reusableEditPaint.style = Paint.Style.STROKE
        reusableEditPaint.strokeWidth = config.clampedBlurRadius().coerceAtLeast(2f)
        val path = pathBuilder.buildPath(viewBounds, cornerConfig)
        canvas.drawPath(path, reusableEditPaint)
    }

    // ==================== Lifecycle ====================

    fun clearDirtyFlag() {
        isDirty = false
    }

    fun invalidatePathCache() {
        pathBuilder.invalidateCache()
    }

    fun recycleBitmaps() {
        dropShadowCache.values.forEach { it.bitmap.recycle() }
        dropShadowCache.clear()
        innerShadowCache.values.forEach { it.bitmap.recycle() }
        innerShadowCache.clear()
        isDirty = true
    }

    private fun pruneCache(cache: MutableMap<Int, ShadowBitmapEntry>, maxSize: Int) {
        val keysToRemove = cache.keys.filter { it >= maxSize }
        keysToRemove.forEach { key ->
            cache.remove(key)?.bitmap?.recycle()
        }
    }

    private fun boundsMatch(a: RectF?, b: RectF): Boolean =
        a != null && a.left == b.left && a.top == b.top && a.right == b.right && a.bottom == b.bottom

    private data class ShadowBitmapEntry(
        val bitmap: Bitmap,
        val config: ShadowConfig,
        val viewBounds: RectF,
        val cornerConfig: CornerRadiusConfig,
        val offsetX: Float,
        val offsetY: Float,
        val scale: Float = 1f
    )
}
