package com.jsg.shadowlayout.render

import android.graphics.Path
import android.graphics.RectF
import com.jsg.shadowlayout.config.CornerRadiusConfig
import kotlin.math.min

/**
 * Tạo và cache [Path] bo góc với hỗ trợ **superellipse smoothing** (iOS-style squircle).
 *
 * ### Superellipse là gì?
 * Bo tròn chuẩn sử dụng circular arc — đường cong chuyển đột ngột từ thẳng sang cong.
 * Superellipse (squircle) sử dụng cubic Bézier curves với control points được điều chỉnh
 * bởi tham số smoothing, tạo transition mượt hơn giữa cạnh thẳng và phần bo.
 * Apple sử dụng kỹ thuật này cho icon iOS/macOS.
 *
 * ### Caching
 * Path được cache nội bộ. Khi bounds và config không đổi, trả về path đã tính.
 * Gọi [invalidateCache] khi view thay đổi kích thước hoặc corner config.
 *
 * ### Thread safety
 * **Không thread-safe.** Chỉ sử dụng trên main/UI thread (Android View drawing pipeline).
 *
 * Instance có thể được chia sẻ giữa nhiều renderer (ShadowRenderer + GradientRenderer)
 * miễn là chúng chạy trên cùng thread.
 */
class SuperellipsePath {

    private var cachedPath: Path? = null
    private var cachedBounds: RectF? = null
    private var cachedConfig: CornerRadiusConfig? = null

    /**
     * Trả về path đã cache hoặc build mới nếu params thay đổi.
     *
     * Trong edit mode (Android Studio preview), smoothing bị tắt vì preview không render
     * BlurMaskFilter — giữ shape đơn giản để hiển thị đúng.
     *
     * @param bounds Vùng chữ nhật để tạo path.
     * @param config Cấu hình bo góc.
     * @param isEditMode `true` = Android Studio layout preview, tắt smoothing.
     * @return [Path] bo góc, có thể là cached instance (không nên mutate).
     */
    fun getOrBuildPath(bounds: RectF, config: CornerRadiusConfig, isEditMode: Boolean = false): Path {
        val effectiveConfig = if (isEditMode) config.copy(smoothing = 0f) else config
        if (cachedPath != null && boundsMatch(cachedBounds, bounds) && cachedConfig == effectiveConfig) {
            return cachedPath!!
        }
        val path = buildPath(bounds, effectiveConfig)
        cachedPath = path
        cachedBounds = RectF(bounds)
        cachedConfig = effectiveConfig
        return path
    }

    /**
     * So sánh chính xác 2 RectF (không dùng equals vì cần null-safe).
     *
     * @param a RectF cũ (có thể null).
     * @param b RectF mới.
     * @return `true` nếu 4 cạnh khớp nhau.
     */
    private fun boundsMatch(a: RectF?, b: RectF): Boolean =
        a != null && a.left == b.left && a.top == b.top && a.right == b.right && a.bottom == b.bottom

    /**
     * Xóa path cache, buộc build lại ở lần draw tiếp theo.
     * Gọi khi view thay đổi kích thước hoặc corner config thay đổi.
     */
    fun invalidateCache() {
        cachedPath = null
        cachedBounds = null
        cachedConfig = null
    }

    /**
     * Build path mới từ bounds và corner config (không cache).
     *
     * Logic phân nhánh:
     * 1. Không có smoothing + không có radius → [Path.addRect] (rectangle thường).
     * 2. Không có smoothing + có radius → [Path.addRoundRect] (bo tròn chuẩn).
     * 3. Có smoothing → [buildSuperellipsePath] (cubic Bézier squircle).
     *
     * @param bounds Vùng chữ nhật.
     * @param config Cấu hình bo góc.
     * @return [Path] mới (caller sở hữu, có thể mutate).
     */
    fun buildPath(bounds: RectF, config: CornerRadiusConfig): Path {
        val path = Path()
        if (bounds.width() <= 0f || bounds.height() <= 0f) return path

        if (!config.hasSmoothing()) {
            if (!config.hasRadius()) {
                path.addRect(bounds, Path.Direction.CW)
            } else {
                path.addRoundRect(bounds, config.toRadiiArray(), Path.Direction.CW)
            }
            return path
        }

        buildSuperellipsePath(path, bounds, config)
        return path
    }

    /**
     * Build path với bounds được mở rộng/thu hẹp bởi [spread], đồng thời điều chỉnh
     * corner radii tương ứng.
     *
     * Dùng cho:
     * - **Drop shadow spread > 0**: Mở rộng shape ra ngoài view bounds.
     * - **Inner shadow spread > 0**: Thu hẹp cutout vào trong (truyền -spread).
     *
     * @param bounds Bounds gốc của view.
     * @param config Corner config gốc.
     * @param spread Lượng mở rộng (dương) hoặc thu hẹp (âm) mỗi cạnh, pixel.
     *   Nếu = 0, delegate sang [buildPath] trực tiếp.
     * @return [Path] mới với bounds và radii đã điều chỉnh.
     *   Trả về empty path nếu inset làm rect invalid.
     */
    fun buildScaledPath(bounds: RectF, config: CornerRadiusConfig, spread: Float): Path {
        if (spread == 0f) return buildPath(bounds, config)

        val newBounds = RectF(
            bounds.left - spread,
            bounds.top - spread,
            bounds.right + spread,
            bounds.bottom + spread
        )

        if (newBounds.width() <= 0f || newBounds.height() <= 0f) return Path()

        val newConfig = CornerRadiusConfig(
            topLeft = (config.clampedTopLeft + spread).coerceAtLeast(0f),
            topRight = (config.clampedTopRight + spread).coerceAtLeast(0f),
            bottomRight = (config.clampedBottomRight + spread).coerceAtLeast(0f),
            bottomLeft = (config.clampedBottomLeft + spread).coerceAtLeast(0f),
            smoothing = config.smoothing
        )

        return buildPath(newBounds, newConfig)
    }

    /**
     * Tạo superellipse path sử dụng cubic Bézier curves.
     *
     * ### Thuật toán
     * 1. Tính **arc length** cho mỗi corner = radius × (1 + smoothing × 0.6).
     *    Arc length > radius vì superellipse kéo dài phần cong vào cạnh thẳng.
     * 2. **Clamp** arc lengths trên mỗi cạnh để tránh overlap khi 2 corner cạnh nhau
     *    có tổng arc > chiều dài cạnh.
     * 3. Tính **control point distance** = arc / factor, trong đó factor interpolate
     *    giữa 0.5523 (circular arc) và giá trị lớn hơn (superellipse) theo smoothing.
     * 4. Vẽ path theo thứ tự: top-left → top edge → top-right corner → right edge →
     *    bottom-right corner → bottom edge → bottom-left corner → left edge → close.
     *
     * Mỗi corner là 1 cubicTo với 2 control points xác định bởi arc length và control distance.
     * Horizontal và vertical arc lengths được clamp riêng biệt cho từng cạnh.
     *
     * @param path Path đích để append vào (caller đã tạo sẵn).
     * @param bounds Vùng chữ nhật.
     * @param config Corner config với smoothing > 0.
     */
    private fun buildSuperellipsePath(path: Path, bounds: RectF, config: CornerRadiusConfig) {
        val w = bounds.width()
        val h = bounds.height()
        val smoothing = config.clampedSmoothing
        val maxRadius = min(w, h) / 2f

        val tl = config.clampedTopLeft.coerceAtMost(maxRadius)
        val tr = config.clampedTopRight.coerceAtMost(maxRadius)
        val br = config.clampedBottomRight.coerceAtMost(maxRadius)
        val bl = config.clampedBottomLeft.coerceAtMost(maxRadius)

        val left = bounds.left
        val top = bounds.top
        val right = bounds.right
        val bottom = bounds.bottom

        fun rawArcLength(r: Float): Float = r * (1f + smoothing * 0.6f)
        fun controlDist(r: Float, arc: Float): Float {
            val circularFactor = 0.5522847498f
            val superFactor = circularFactor + smoothing * (1f - circularFactor) * 0.6f
            return arc / (1f + smoothing * 0.6f) * superFactor
        }

        // Clamp arc lengths so adjacent corners on the same edge don't overlap
        var tlArc = rawArcLength(tl)
        var trArc = rawArcLength(tr)
        var brArc = rawArcLength(br)
        var blArc = rawArcLength(bl)

        // Top edge: tlArc + trArc <= w
        if (tlArc + trArc > w) {
            val scale = w / (tlArc + trArc)
            tlArc *= scale
            trArc *= scale
        }
        // Bottom edge: blArc + brArc <= w
        if (blArc + brArc > w) {
            val scale = w / (blArc + brArc)
            blArc *= scale
            brArc *= scale
        }
        // Right edge: trArc + brArc <= h (use separate vars for vertical)
        var trArcV = rawArcLength(tr)
        var brArcV = rawArcLength(br)
        if (trArcV + brArcV > h) {
            val scale = h / (trArcV + brArcV)
            trArcV *= scale
            brArcV *= scale
        }
        // Left edge: tlArc + blArc <= h
        var tlArcV = rawArcLength(tl)
        var blArcV = rawArcLength(bl)
        if (tlArcV + blArcV > h) {
            val scale = h / (tlArcV + blArcV)
            tlArcV *= scale
            blArcV *= scale
        }

        val tlCtrl = controlDist(tl, min(tlArc, tlArcV))
        val trCtrl = controlDist(tr, min(trArc, trArcV))
        val brCtrl = controlDist(br, min(brArc, brArcV))
        val blCtrl = controlDist(bl, min(blArc, blArcV))

        path.moveTo(left + tlArc, top)

        // Top edge → top-right corner
        path.lineTo(right - trArc, top)
        path.cubicTo(
            right - trArc + trCtrl, top,
            right, top + trArcV - trCtrl,
            right, top + trArcV
        )

        // Right edge → bottom-right corner
        path.lineTo(right, bottom - brArcV)
        path.cubicTo(
            right, bottom - brArcV + brCtrl,
            right - brArc + brCtrl, bottom,
            right - brArc, bottom
        )

        // Bottom edge → bottom-left corner
        path.lineTo(left + blArc, bottom)
        path.cubicTo(
            left + blArc - blCtrl, bottom,
            left, bottom - blArcV + blCtrl,
            left, bottom - blArcV
        )

        // Left edge → top-left corner
        path.lineTo(left, top + tlArcV)
        path.cubicTo(
            left, top + tlArcV - tlCtrl,
            left + tlArc - tlCtrl, top,
            left + tlArc, top
        )

        path.close()
    }
}
