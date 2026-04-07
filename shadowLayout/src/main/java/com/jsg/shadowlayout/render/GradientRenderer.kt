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


/**
 * Render gradient background fills cho [JSGShadowLayout][com.jsg.shadowlayout.JSGShadowLayout].
 *
 * ### Loại gradient hỗ trợ
 * - **LINEAR**: Sử dụng native [LinearGradient] — hardware-accelerated.
 * - **RADIAL**: Sử dụng native [android.graphics.RadialGradient] + [Matrix] scale cho ellipse.
 * - **SWEEP**: Sử dụng native [SweepGradient] + rotation.
 * - **DIAMOND**: Per-pixel rendering vào bitmap (Chebyshev distance), dùng [BitmapShader].
 *
 * ### Caching
 * Shader được cache trong [shaderCache] theo index. Chỉ re-create khi [isDirty] = true
 * hoặc config/dimensions thay đổi. Diamond bitmap được track và recycle đúng cách.
 *
 * ### Clipping
 * Gradient được vẽ qua [Path] từ [SuperellipsePath] — tự động clip theo rounded/superellipse shape.
 *
 * ### Bitmap size cap
 * Diamond bitmap được giới hạn tối đa [MAX_BITMAP_DIMENSION]×[MAX_BITMAP_DIMENSION].
 * [BitmapShader] tự stretch bitmap lên kích thước path khi vẽ.
 *
 * @param pathBuilder [SuperellipsePath] dùng chung với [ShadowRenderer] để chia sẻ path cache.
 */
class GradientRenderer(private val pathBuilder: SuperellipsePath = SuperellipsePath()) {

    companion object {
        /** Kích thước bitmap tối đa (pixel) cho diamond gradient để tránh OOM. */
        private const val MAX_BITMAP_DIMENSION = 2048
    }

    /** Cache shader + metadata, key = gradient index trong danh sách. */
    private val shaderCache = mutableMapOf<Int, ShaderCacheEntry>()

    /** Flag đánh dấu cần re-create shader. */
    private var isDirty = true

    // Reusable objects to avoid per-frame allocations
    private val reusableBounds = RectF()
    private val reusablePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG or Paint.FILTER_BITMAP_FLAG)

    /**
     * Đánh dấu renderer cần re-create shader ở frame tiếp theo.
     * Gọi khi gradient config hoặc view size thay đổi.
     */
    fun markDirty() {
        isDirty = true
    }

    /**
     * Xóa dirty flag sau khi drawing hoàn tất.
     * Gọi ở cuối [JSGShadowLayout.onDraw][com.jsg.shadowlayout.JSGShadowLayout.onDraw].
     */
    fun clearDirtyFlag() {
        isDirty = false
    }

    /**
     * Tạo hoặc lấy clip path cho view bounds hiện tại.
     *
     * Dùng để clip background drawable trong [JSGShadowLayout.onDraw].
     *
     * @param viewWidth Chiều rộng view (pixel).
     * @param viewHeight Chiều cao view (pixel).
     * @param cornerConfig Cấu hình bo góc.
     * @return [Path] bo góc (có thể là cached instance).
     */
    fun getClipPath(viewWidth: Int, viewHeight: Int, cornerConfig: CornerRadiusConfig): Path {
        reusableBounds.set(0f, 0f, viewWidth.toFloat(), viewHeight.toFloat())
        return pathBuilder.getOrBuildPath(reusableBounds, cornerConfig)
    }

    /**
     * Vẽ tất cả gradient layers lên canvas, clip theo corner config.
     *
     * Mỗi gradient layer được vẽ tuần tự với shader + opacity + blend mode riêng.
     * Hỗ trợ stacking nhiều gradient layers (ví dụ: linear + radial overlay).
     *
     * @param canvas Canvas chính của view.
     * @param viewWidth Chiều rộng view (pixel).
     * @param viewHeight Chiều cao view (pixel).
     * @param gradients Danh sách gradient configs cần render.
     * @param cornerConfig Cấu hình bo góc cho clip path.
     * @param isEditMode `true` = Android Studio preview (diamond fallback sang radial).
     */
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
            // Enable dithering to avoid visible banding on gradients, especially on
            // translucent windows where the framebuffer may fall back to 16-bit.
            reusablePaint.isDither = true
            reusablePaint.isFilterBitmap = true
            reusablePaint.shader = shader
            reusablePaint.alpha = (config.clampedOpacity * 255).toInt()
            // Only set xfermode for non-default blend modes; SRC_OVER is Canvas default
            if (config.blendMode != SglBlendMode.SRC_OVER) {
                reusablePaint.xfermode = config.blendMode.toXfermode()
            }

            canvas.drawPath(clipPath, reusablePaint)
        }
    }

    /**
     * Vẽ solid color background clip theo corner config.
     *
     * Thay thế cho [android.view.View.setBackgroundColor] khi cần bo góc superellipse.
     *
     * @param canvas Canvas chính.
     * @param viewWidth Chiều rộng view (pixel).
     * @param viewHeight Chiều cao view (pixel).
     * @param color Màu ARGB.
     * @param cornerConfig Cấu hình bo góc.
     */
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
        reusablePaint.isDither = true
        reusablePaint.color = color
        canvas.drawPath(clipPath, reusablePaint)
    }

    /**
     * Lấy shader từ cache hoặc tạo mới theo [GradientConfig.type].
     *
     * Cache validity dựa trên: dirty flag, config equality, và dimensions.
     * Khi tạo mới, bitmap cũ (nếu có) được recycle trước.
     *
     * @param index Vị trí gradient trong danh sách (cache key).
     * @param config Cấu hình gradient.
     * @param width Chiều rộng view (pixel).
     * @param height Chiều cao view (pixel).
     * @param isEditMode `true` = preview mode, diamond fallback sang radial.
     * @return [Shader] hoặc null nếu không tạo được.
     */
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

    /**
     * Tạo [LinearGradient] shader.
     *
     * Hỗ trợ 2 chế độ xác định hướng:
     * - **Handle points**: Dùng startX/Y → endX/Y (normalized 0-1), phù hợp Figma export.
     * - **Angle**: Chuyển đổi góc (degrees) sang start/end points qua [angleToPoints].
     *
     * Rotation chỉ áp dụng khi dùng angle mode (handle points đã encode rotation sẵn).
     *
     * @param config Cấu hình gradient.
     * @param w Chiều rộng view (pixel).
     * @param h Chiều cao view (pixel).
     * @return [LinearGradient] shader sẵn sàng set vào Paint.
     */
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
     * Tạo radial gradient sử dụng native [android.graphics.RadialGradient] với [Matrix]
     * scaling cho hình ellipse và hỗ trợ rotation.
     *
     * ### Logic
     * 1. Tính radius = max(rx, ry) — RadialGradient yêu cầu 1 radius duy nhất (circle).
     * 2. Nếu rx ≠ ry → áp dụng scale matrix để biến circle thành ellipse.
     * 3. Nếu có rotation → postRotate trên matrix (sau scale).
     *
     * Phương pháp này tận dụng hardware-accelerated rendering của native shader,
     * thay vì per-pixel CPU loop.
     *
     * @param config Cấu hình gradient (centerX/Y, radiusX/Y, rotation).
     * @param w Chiều rộng view (pixel).
     * @param h Chiều cao view (pixel).
     * @return [Shader] (RadialGradient) sẵn sàng set vào Paint.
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

    /**
     * Tạo [SweepGradient] shader với rotation tùy chọn.
     *
     * Sweep gradient quét màu theo góc quanh tâm (centerX, centerY),
     * bắt đầu từ 3 giờ và quay theo chiều kim đồng hồ.
     * Rotation xoay toàn bộ gradient.
     *
     * @param config Cấu hình gradient (centerX/Y, rotation).
     * @param w Chiều rộng view (pixel).
     * @param h Chiều cao view (pixel).
     * @return [SweepGradient] shader.
     */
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

    /**
     * Tạo diamond gradient bằng per-pixel rendering vào bitmap.
     *
     * ### Thuật toán
     * Diamond gradient sử dụng **Chebyshev distance** (L∞ norm):
     * ```
     * dist = max(|dx/rx|, |dy/ry|)
     * ```
     * thay vì Euclidean distance (√(dx²+dy²)) của radial gradient.
     * Kết quả: iso-contour hình thoi thay vì hình tròn.
     *
     * Hỗ trợ rotation bằng cách xoay tọa độ trước khi tính distance.
     *
     * Bitmap kích thước được cap tại [MAX_BITMAP_DIMENSION]. [BitmapShader] tự
     * scale bitmap lên kích thước view khi vẽ qua drawPath.
     *
     * @param config Cấu hình gradient (centerX/Y, radiusX/Y, rotation, colors).
     * @param width Chiều rộng view (pixel) — bitmap có thể nhỏ hơn nếu bị cap.
     * @param height Chiều cao view (pixel).
     * @return [Bitmap] ARGB_8888 chứa diamond gradient. Caller phải track và recycle.
     */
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

    /**
     * Chuyển đổi góc (degrees) sang 2 điểm start/end cho [LinearGradient].
     *
     * Gradient line đi qua tâm bounds, kéo dài đến cạnh ở cả 2 phía.
     * Sử dụng projection: halfDiag = (|cos|×w + |sin|×h) / 2.
     *
     * @param angleDeg Góc tính bằng độ. 0 = trái→phải.
     * @param w Chiều rộng (pixel).
     * @param h Chiều cao (pixel).
     * @return FloatArray [startX, startY, endX, endY].
     */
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

    /**
     * Nội suy màu tại vị trí [pos] trên gradient color ramp.
     *
     * Tìm 2 color stops bao quanh [pos], rồi lerp tuyến tính giữa chúng.
     * Clamp tại stop đầu/cuối nếu [pos] nằm ngoài range.
     *
     * @param pos Vị trí trên gradient [0, 1].
     * @param colors Mảng màu ARGB tại mỗi stop.
     * @param positions Mảng vị trí stop [0, 1], cùng kích thước với [colors].
     * @return Màu ARGB đã nội suy.
     */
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

    /**
     * Nội suy tuyến tính giữa 2 màu ARGB theo [fraction].
     *
     * Nội suy từng channel (A, R, G, B) riêng biệt trong color space sRGB.
     *
     * @param c1 Màu bắt đầu (ARGB).
     * @param c2 Màu kết thúc (ARGB).
     * @param fraction Tỉ lệ nội suy [0, 1]. 0 = c1, 1 = c2.
     * @return Màu ARGB đã nội suy.
     */
    private fun lerpColor(c1: Int, c2: Int, fraction: Float): Int {
        val a = lerp(Color.alpha(c1), Color.alpha(c2), fraction)
        val r = lerp(Color.red(c1), Color.red(c2), fraction)
        val g = lerp(Color.green(c1), Color.green(c2), fraction)
        val b = lerp(Color.blue(c1), Color.blue(c2), fraction)
        return Color.argb(a, r, g, b)
    }

    /**
     * Nội suy tuyến tính giữa 2 giá trị integer.
     *
     * @param a Giá trị bắt đầu.
     * @param b Giá trị kết thúc.
     * @param f Tỉ lệ [0, 1].
     * @return Giá trị đã nội suy, truncated về Int.
     */
    private fun lerp(a: Int, b: Int, f: Float): Int = (a + (b - a) * f).toInt()

    /**
     * Recycle tất cả bitmap trong shader cache và đánh dấu dirty.
     *
     * Gọi trong [JSGShadowLayout.onDetachedFromWindow][com.jsg.shadowlayout.JSGShadowLayout.onDetachedFromWindow].
     */
    fun recycleBitmaps() {
        shaderCache.values.forEach { it.recycleBitmaps() }
        shaderCache.clear()
        isDirty = true
    }

    /**
     * Xóa path cache trong [pathBuilder].
     * Gọi khi view size hoặc corner config thay đổi.
     */
    fun invalidatePathCache() {
        pathBuilder.invalidateCache()
    }

    /**
     * Cache entry chứa shader đã tạo + metadata để kiểm tra validity.
     *
     * @property shader Shader đã tạo (LinearGradient, RadialGradient, SweepGradient, hoặc BitmapShader).
     * @property config [GradientConfig] đã dùng để tạo shader (để so sánh khi check cache).
     * @property width Chiều rộng view tại thời điểm tạo shader.
     * @property height Chiều cao view tại thời điểm tạo shader.
     * @property offscreenBitmap Bitmap được tạo cho diamond gradient (hoặc null cho gradient khác).
     *   Cần được recycle khi entry bị thay thế.
     */
    private data class ShaderCacheEntry(
        val shader: Shader,
        val config: GradientConfig,
        val width: Int,
        val height: Int,
        val offscreenBitmap: Bitmap? = null
    ) {
        /**
         * Recycle bitmap nếu có và chưa bị recycle.
         * Gọi trước khi thay thế entry trong cache.
         */
        fun recycleBitmaps() {
            offscreenBitmap?.takeIf { !it.isRecycled }?.recycle()
        }
    }
}
