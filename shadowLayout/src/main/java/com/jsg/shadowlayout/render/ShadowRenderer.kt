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


/**
 * Render drop shadow và inner shadow cho [JSGShadowLayout][com.jsg.shadowlayout.JSGShadowLayout].
 *
 * ### Kiến trúc rendering
 * Shadow được render theo 2 bước:
 * 1. **Offscreen**: Vẽ shape + blur vào [Bitmap] riêng (ARGB_8888).
 * 2. **Composite**: Vẽ bitmap lên canvas chính với offset và blend mode.
 *
 * Bitmap được cache trong [dropShadowCache] / [innerShadowCache] theo index.
 * Chỉ re-render khi [isDirty] = true hoặc config/bounds thay đổi.
 *
 * ### Drop Shadow vs Inner Shadow
 * - **Drop shadow**: Shape + blur + offset vẽ bên ngoài view bounds.
 *   Bitmap lớn hơn view (padding = blur + spread + offset).
 * - **Inner shadow**: EVEN_ODD path (outer rect - cutout) + blur, clip vào view bounds.
 *   Sử dụng saveLayer + SRC_IN để clip anti-aliased theo rounded shape.
 *
 * ### Edit Mode
 * Trong Android Studio preview, shadow vẽ đơn giản (không blur) vì
 * [BlurMaskFilter] không hoạt động trong preview renderer.
 *
 * ### Bitmap size cap
 * Bitmap được giới hạn tối đa [MAX_BITMAP_DIMENSION]×[MAX_BITMAP_DIMENSION] pixel.
 * Khi vượt giới hạn, bitmap được downscale và draw lại với scale factor ngược.
 *
 * @param pathBuilder [SuperellipsePath] dùng chung với [GradientRenderer] để chia sẻ path cache.
 */
class ShadowRenderer(private val pathBuilder: SuperellipsePath = SuperellipsePath()) {

    companion object {
        /** Kích thước bitmap tối đa (pixel) cho mỗi chiều để tránh OOM. */
        private const val MAX_BITMAP_DIMENSION = 2048

        /**
         * Hệ số nới padding cho đuôi Gaussian của [BlurMaskFilter].
         *
         * [BlurMaskFilter] (NORMAL) có sigma ≈ 0.577 × blurRadius, đuôi Gaussian chỉ tắt hẳn
         * sau ~3·sigma ≈ 1.73 × blurRadius. Nếu padding = 1·blurRadius thì tại mép bitmap đuôi blur
         * vẫn còn ~4–8% cường độ và bị cắt phẳng → tạo cạnh chữ nhật cứng (vệt ngang) quanh drop shadow.
         * Nới lên 1.5× để residual tại biên bitmap còn <0.5% (vô hình), bóng tản mượt hết cỡ.
         */
        private const val BLUR_TAIL_FACTOR = 1.5f
    }

    /** Cache bitmap cho drop shadows, key = shadow index trong danh sách. */
    private val dropShadowCache = mutableMapOf<Int, ShadowBitmapEntry>()

    /** Cache bitmap cho inner shadows, key = shadow index trong danh sách. */
    private val innerShadowCache = mutableMapOf<Int, ShadowBitmapEntry>()

    /** Flag đánh dấu cần re-render. Set true khi view thay đổi kích thước hoặc config. */
    private var isDirty = true

    // Reusable objects to avoid per-frame allocations
    private val reusableBounds = RectF()
    private val reusableDrawPaint = Paint()
    private val reusableMaskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }
    private val reusableEditPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    /**
     * Đánh dấu renderer cần re-render bitmap ở frame tiếp theo.
     * Gọi khi shadow config, corner config, hoặc view size thay đổi.
     */
    fun markDirty() {
        isDirty = true
    }

    /**
     * Vẽ tất cả drop shadows (type = [ShadowType.DROP]) lên canvas.
     *
     * Được gọi trong [JSGShadowLayout.onDraw][com.jsg.shadowlayout.JSGShadowLayout.onDraw],
     * trước khi vẽ background và children — đảm bảo shadow nằm phía dưới content.
     *
     * ### Flow cho mỗi shadow
     * 1. Skip nếu type != DROP hoặc [ShadowConfig.isInvisible].
     * 2. Edit mode → vẽ simplified (solid shape + translate, không blur).
     * 3. Runtime → lấy/tạo bitmap cache → vẽ với offset + blend mode.
     * 4. Bitmap scaled > view → draw với inverse scale trên canvas.
     *
     * Sau khi vẽ xong, prune cache entries có index >= số lượng drop shadows hiện tại.
     *
     * @param canvas Canvas chính của view.
     * @param viewWidth Chiều rộng view hiện tại (pixel).
     * @param viewHeight Chiều cao view hiện tại (pixel).
     * @param shadows Danh sách tất cả shadow configs (bao gồm cả inner — sẽ bị filter).
     * @param cornerConfig Cấu hình bo góc hiện tại.
     * @param isEditMode `true` nếu đang trong Android Studio layout preview.
     */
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

    /**
     * Vẽ tất cả inner shadows (type = [ShadowType.INNER]) lên canvas.
     *
     * Được gọi trong [JSGShadowLayout.dispatchDraw][com.jsg.shadowlayout.JSGShadowLayout.dispatchDraw],
     * sau khi children đã vẽ xong — đảm bảo inner shadow nằm trên content.
     *
     * ### Flow cho mỗi inner shadow
     * 1. Skip nếu type != INNER hoặc invisible.
     * 2. Edit mode → vẽ stroke đơn giản theo shape path.
     * 3. Runtime:
     *    a. Lấy/tạo inner shadow bitmap (EVEN_ODD: outer rect - offset cutout + blur).
     *    b. saveLayer với blend mode paint (nếu != SRC_OVER).
     *    c. Vẽ rounded shape mask (opaque black).
     *    d. Vẽ inner shadow bitmap với SRC_IN xfermode → chỉ giữ pixel trong mask.
     *    e. restoreToCount → composite layer lên canvas chính.
     *
     * @param canvas Canvas chính của view.
     * @param viewWidth Chiều rộng view hiện tại (pixel).
     * @param viewHeight Chiều cao view hiện tại (pixel).
     * @param shadows Danh sách tất cả shadow configs.
     * @param cornerConfig Cấu hình bo góc hiện tại.
     * @param isEditMode `true` nếu đang trong Android Studio layout preview.
     */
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

    /**
     * Lấy bitmap drop shadow từ cache hoặc tạo mới nếu cần re-render.
     *
     * ### Bitmap layout
     * ```
     * ┌──────────────────────────┐
     * │        padding           │
     * │   ┌────────────────┐     │
     * │   │   shape path   │     │  ← shapeBounds = viewBounds + spread
     * │   │   (+ blur)     │     │
     * │   └────────────────┘     │
     * │        padding           │
     * └──────────────────────────┘
     * ```
     * padding = blur + |spread| + max(|offsetX|, |offsetY|)
     *
     * Bitmap vẽ tại position (offsetX - padding + config.offsetX, ...) trên canvas.
     *
     * @param index Vị trí shadow trong danh sách (dùng làm cache key).
     * @param config Cấu hình shadow.
     * @param viewBounds Bounds của view (0, 0, width, height).
     * @param cornerConfig Cấu hình bo góc.
     * @return [ShadowBitmapEntry] chứa bitmap + metadata, hoặc null nếu kích thước invalid.
     */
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
        // padding phải đủ chứa đuôi Gaussian (xem BLUR_TAIL_FACTOR), nếu không đuôi blur bị mép bitmap cắt cứng.
        val padding = blur * BLUR_TAIL_FACTOR + abs(spread) + maxOf(abs(config.offsetX), abs(config.offsetY))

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

    /**
     * Lấy bitmap inner shadow từ cache hoặc tạo mới nếu cần re-render.
     *
     * ### Kỹ thuật EVEN_ODD
     * Inner shadow sử dụng EVEN_ODD fill rule với 2 sub-paths:
     * 1. Outer rectangle lớn (bao phủ blur overflow).
     * 2. Cutout path (view shape thu hẹp bởi spread, offset ngược).
     *
     * Kết quả: chỉ vùng giữa outer rect và cutout được vẽ → tạo hiệu ứng shadow
     * viền trong. Sau đó blur + clip vào view shape bằng SRC_IN.
     *
     * ```
     * ┌──────────────────────────┐  ← outer rect (view + blur padding)
     * │  ████████████████████    │
     * │  ██┌──────────────┐██   │
     * │  ██│              │██   │  ← cutout (view shape - spread, offset ngược)
     * │  ██│   (trống)    │██   │
     * │  ██└──────────────┘██   │
     * │  ████████████████████   │
     * └──────────────────────────┘
     * ```
     *
     * @param index Vị trí shadow trong danh sách (cache key).
     * @param config Cấu hình shadow.
     * @param viewBounds Bounds của view.
     * @param cornerConfig Cấu hình bo góc.
     * @return [ShadowBitmapEntry] hoặc null nếu kích thước invalid.
     */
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
     * Tạo [Shader] cho shadow gradient, mapped vào [bounds] đã cho.
     *
     * Hỗ trợ [GradientType.LINEAR], [GradientType.RADIAL], [GradientType.SWEEP].
     * [GradientType.DIAMOND] fallback sang RADIAL vì diamond cần per-pixel rendering
     * không phù hợp cho shadow (hiệu năng thấp, visual difference nhỏ).
     *
     * @param config Cấu hình gradient từ [ShadowConfig.gradient].
     * @param bounds Bounds của shape trên bitmap canvas (đã tính padding).
     * @return [Shader] sẵn sàng set vào [Paint.setShader][android.graphics.Paint.setShader].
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

    /**
     * Chuyển đổi góc (degrees) sang 2 điểm start/end cho [LinearGradient].
     *
     * Sử dụng projection lên bounding box: gradient line đi qua tâm bounds,
     * kéo dài đến khi chạm cạnh ở cả 2 phía.
     *
     * @param angleDeg Góc tính bằng độ. 0 = trái→phải, 90 = trên→dưới.
     * @param bounds Vùng chữ nhật chứa gradient.
     * @return FloatArray [startX, startY, endX, endY].
     */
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

    /**
     * Vẽ drop shadow đơn giản cho Android Studio layout preview.
     *
     * Không sử dụng blur (BlurMaskFilter không hoạt động trong preview).
     * Thay vào đó vẽ solid shape dịch chuyển theo offset.
     *
     * @param canvas Canvas preview.
     * @param viewBounds Bounds của view.
     * @param config Cấu hình shadow.
     * @param cornerConfig Cấu hình bo góc.
     */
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

    /**
     * Vẽ inner shadow đơn giản cho Android Studio layout preview.
     *
     * Sử dụng stroke thay vì EVEN_ODD + blur. Stroke width = blur radius (≥ 2px).
     *
     * @param canvas Canvas preview.
     * @param viewBounds Bounds của view.
     * @param config Cấu hình shadow.
     * @param cornerConfig Cấu hình bo góc.
     */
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

    /**
     * Xóa dirty flag sau khi drawing hoàn tất.
     * Gọi ở cuối [JSGShadowLayout.onDraw][com.jsg.shadowlayout.JSGShadowLayout.onDraw].
     */
    fun clearDirtyFlag() {
        isDirty = false
    }

    /**
     * Xóa path cache trong [pathBuilder].
     * Gọi khi view size hoặc corner config thay đổi.
     */
    fun invalidatePathCache() {
        pathBuilder.invalidateCache()
    }

    /**
     * Recycle tất cả bitmap trong cache và đánh dấu dirty.
     *
     * Gọi trong [JSGShadowLayout.onDetachedFromWindow][com.jsg.shadowlayout.JSGShadowLayout.onDetachedFromWindow]
     * để giải phóng memory khi view bị remove khỏi hierarchy.
     */
    fun recycleBitmaps() {
        dropShadowCache.values.forEach { it.bitmap.recycle() }
        dropShadowCache.clear()
        innerShadowCache.values.forEach { it.bitmap.recycle() }
        innerShadowCache.clear()
        isDirty = true
    }

    /**
     * Xóa cache entries có index >= [maxSize] (không còn shadow tương ứng).
     *
     * Khi user remove shadow, index phía sau trở nên orphaned.
     * Function này recycle bitmap và xóa entry để tránh memory leak.
     *
     * @param cache Cache map cần prune.
     * @param maxSize Số lượng shadow hiện tại (entries có index >= maxSize sẽ bị xóa).
     */
    private fun pruneCache(cache: MutableMap<Int, ShadowBitmapEntry>, maxSize: Int) {
        val keysToRemove = cache.keys.filter { it >= maxSize }
        keysToRemove.forEach { key ->
            cache.remove(key)?.bitmap?.recycle()
        }
    }

    /**
     * So sánh chính xác 2 [RectF] (null-safe).
     *
     * @param a RectF cũ (có thể null).
     * @param b RectF mới.
     * @return `true` nếu 4 cạnh khớp nhau.
     */
    private fun boundsMatch(a: RectF?, b: RectF): Boolean =
        a != null && a.left == b.left && a.top == b.top && a.right == b.right && a.bottom == b.bottom

    /**
     * Cache entry chứa bitmap đã render + metadata để kiểm tra cache validity.
     *
     * @property bitmap Bitmap ARGB_8888 chứa shadow đã render.
     * @property config [ShadowConfig] đã dùng để render (để so sánh khi check cache).
     * @property viewBounds View bounds tại thời điểm render.
     * @property cornerConfig Corner config tại thời điểm render.
     * @property offsetX Tọa độ X để vẽ bitmap lên canvas (thường = -padding cho drop shadow).
     * @property offsetY Tọa độ Y để vẽ bitmap lên canvas.
     * @property scale Hệ số scale khi bitmap bị cap kích thước. 1.0 = không scale.
     *   Khi < 1, bitmap cần được draw với scale ngược (1/scale) trên canvas.
     */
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
