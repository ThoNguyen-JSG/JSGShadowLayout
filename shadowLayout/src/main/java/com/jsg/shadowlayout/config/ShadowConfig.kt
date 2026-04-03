package com.jsg.shadowlayout.config

import android.graphics.Color
import com.jsg.shadowlayout.render.SglBlendMode

/**
 * Loại shadow được hỗ trợ bởi [JSGShadowLayout][com.jsg.shadowlayout.JSGShadowLayout].
 *
 * - [DROP]: Shadow bên ngoài view, mô phỏng ánh sáng chiếu lên bề mặt nổi (CSS `box-shadow`).
 * - [INNER]: Shadow bên trong view, tạo hiệu ứng lõm/chìm (CSS `box-shadow inset`).
 */
enum class ShadowType {
    /** Shadow bên ngoài — vẽ phía dưới view trong [onDraw]. */
    DROP,

    /** Shadow bên trong — vẽ phía trên children trong [dispatchDraw]. */
    INNER;

    companion object {
        /**
         * Chuyển đổi giá trị integer từ XML attr sang [ShadowType].
         *
         * @param value Giá trị enum trong XML: 0 = drop, 1 = inner.
         * @return [ShadowType] tương ứng, mặc định [DROP] nếu giá trị không hợp lệ.
         */
        fun fromAttrValue(value: Int): ShadowType = when (value) {
            0 -> DROP
            1 -> INNER
            else -> DROP
        }
    }
}

/**
 * Cấu hình cho một shadow layer trong [JSGShadowLayout][com.jsg.shadowlayout.JSGShadowLayout].
 *
 * Mỗi instance mô tả đầy đủ một shadow: vị trí, độ mờ, màu sắc, và cách blend
 * lên canvas. Hỗ trợ cả solid color và gradient cho shadow.
 *
 * ### Rendering flow
 * 1. Shadow được render offscreen vào [Bitmap][android.graphics.Bitmap] với [BlurMaskFilter][android.graphics.BlurMaskFilter].
 * 2. Bitmap được cache và chỉ re-render khi config hoặc view bounds thay đổi.
 * 3. Drop shadow vẽ dưới view content, inner shadow vẽ trên children.
 *
 * @property type Loại shadow: [ShadowType.DROP] hoặc [ShadowType.INNER].
 * @property offsetX Dịch chuyển shadow theo trục X (pixel). Giá trị dương = sang phải.
 * @property offsetY Dịch chuyển shadow theo trục Y (pixel). Giá trị dương = xuống dưới.
 * @property blurRadius Bán kính blur Gaussian (pixel). Giá trị lớn hơn = shadow mềm hơn.
 *   Được clamp trong khoảng [1f, [MAX_BLUR_RADIUS]]. Giá trị ≤ 0 = không blur.
 * @property spreadRadius Mở rộng (dương) hoặc thu nhỏ (âm) vùng shadow so với view bounds (pixel).
 *   Drop shadow: mở rộng shape ra ngoài. Inner shadow: thu hẹp cutout vào trong.
 * @property color Màu shadow dạng ARGB integer. Alpha channel quyết định độ đậm của shadow.
 * @property enabled Bật/tắt shadow mà không cần remove khỏi danh sách.
 * @property blendMode Chế độ blend khi vẽ shadow lên canvas. Mặc định [SglBlendMode.SRC_OVER].
 * @property gradient Cấu hình gradient tùy chọn cho shadow. Nếu != null, [color] bị bỏ qua
 *   và shadow sử dụng gradient shader thay thế.
 */
data class ShadowConfig(
    val type: ShadowType = ShadowType.DROP,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val blurRadius: Float = 0f,
    val spreadRadius: Float = 0f,
    val color: Int = Color.BLACK,
    val enabled: Boolean = true,
    val blendMode: SglBlendMode = SglBlendMode.SRC_OVER,
    val gradient: GradientConfig? = null
) {
    /** `true` nếu shadow sử dụng gradient thay vì solid color. */
    val hasGradient: Boolean get() = gradient != null

    /**
     * Trả về blur radius đã được clamp vào khoảng hợp lệ cho [BlurMaskFilter][android.graphics.BlurMaskFilter].
     *
     * Logic clamp:
     * - ≤ 0 → 0 (không blur)
     * - < 1 → 1 (BlurMaskFilter yêu cầu radius ≥ 1)
     * - Còn lại → clamp tại [maxBlur]
     *
     * @param maxBlur Giới hạn trên cho blur radius. Mặc định [MAX_BLUR_RADIUS] (128px).
     * @return Blur radius đã clamp, sẵn sàng dùng cho BlurMaskFilter.
     */
    fun clampedBlurRadius(maxBlur: Float = MAX_BLUR_RADIUS): Float {
        if (blurRadius <= 0f) return 0f
        if (blurRadius < 1f) return 1f
        return blurRadius.coerceAtMost(maxBlur)
    }

    /**
     * Kiểm tra xem shadow có thực sự hiển thị hay không.
     *
     * Shadow được coi là invisible khi:
     * - [enabled] = false, hoặc
     * - Không có gradient và alpha của [color] = 0 (hoàn toàn trong suốt), hoặc
     * - Không có blur, spread, hay offset (shadow trùng khít view, không thấy được).
     *
     * @return `true` nếu shadow không cần render, giúp skip drawing để tiết kiệm performance.
     */
    fun isInvisible(): Boolean =
        !enabled ||
            (!hasGradient && Color.alpha(color) == 0) ||
            (blurRadius <= 0f && spreadRadius == 0f && offsetX == 0f && offsetY == 0f)

    companion object {
        /** Giới hạn blur radius tối đa (pixel) để tránh bitmap quá lớn. */
        const val MAX_BLUR_RADIUS = 128f
    }
}
