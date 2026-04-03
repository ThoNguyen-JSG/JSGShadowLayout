package com.jsg.shadowlayout.config

/**
 * Cấu hình bo góc cho [JSGShadowLayout][com.jsg.shadowlayout.JSGShadowLayout].
 *
 * Hỗ trợ bo góc riêng biệt cho từng corner và **superellipse smoothing** (iOS-style squircle)
 * thông qua tham số [smoothing]. Khi smoothing = 0, sử dụng bo tròn chuẩn (circular arc).
 * Khi smoothing > 0, đường cong chuyển dần sang superellipse — tạo hiệu ứng mềm mại hơn,
 * giống cách iOS bo góc icon app.
 *
 * ### Ví dụ sử dụng
 * ```kotlin
 * // Bo đều 4 góc 16dp
 * CornerRadiusConfig.all(16f)
 *
 * // Bo riêng từng góc với smoothing
 * CornerRadiusConfig(
 *     topLeft = 20f, topRight = 20f,
 *     bottomRight = 8f, bottomLeft = 8f,
 *     smoothing = 0.6f
 * )
 * ```
 *
 * @property topLeft Bán kính bo góc trên-trái (pixel). Giá trị âm được clamp về 0.
 * @property topRight Bán kính bo góc trên-phải (pixel). Giá trị âm được clamp về 0.
 * @property bottomRight Bán kính bo góc dưới-phải (pixel). Giá trị âm được clamp về 0.
 * @property bottomLeft Bán kính bo góc dưới-trái (pixel). Giá trị âm được clamp về 0.
 * @property smoothing Mức độ superellipse smoothing, trong khoảng [0, 1].
 *   0 = bo tròn chuẩn (circular), 1 = superellipse tối đa (squircle).
 *   Giá trị ngoài khoảng được clamp.
 */
data class CornerRadiusConfig(
    val topLeft: Float = 0f,
    val topRight: Float = 0f,
    val bottomRight: Float = 0f,
    val bottomLeft: Float = 0f,
    val smoothing: Float = 0f
) {
    /** Smoothing đã clamp vào khoảng [0, 1]. */
    val clampedSmoothing: Float get() = smoothing.coerceIn(0f, 1f)

    /** Bán kính top-left đã clamp ≥ 0. */
    val clampedTopLeft: Float get() = topLeft.coerceAtLeast(0f)

    /** Bán kính top-right đã clamp ≥ 0. */
    val clampedTopRight: Float get() = topRight.coerceAtLeast(0f)

    /** Bán kính bottom-right đã clamp ≥ 0. */
    val clampedBottomRight: Float get() = bottomRight.coerceAtLeast(0f)

    /** Bán kính bottom-left đã clamp ≥ 0. */
    val clampedBottomLeft: Float get() = bottomLeft.coerceAtLeast(0f)

    /**
     * Kiểm tra xem config có sử dụng superellipse smoothing hay không.
     *
     * @return `true` nếu [clampedSmoothing] > 0, nghĩa là cần dùng cubic Bézier path
     *   thay vì [Path.addRoundRect][android.graphics.Path.addRoundRect].
     */
    fun hasSmoothing(): Boolean = clampedSmoothing > 0f

    /**
     * Kiểm tra xem có bất kỳ góc nào được bo hay không.
     *
     * @return `true` nếu ít nhất 1 corner có radius > 0.
     *   Nếu `false`, path là hình chữ nhật thông thường.
     */
    fun hasRadius(): Boolean =
        clampedTopLeft > 0f || clampedTopRight > 0f ||
            clampedBottomRight > 0f || clampedBottomLeft > 0f

    /**
     * Tạo mảng radii 8 phần tử cho [Path.addRoundRect][android.graphics.Path.addRoundRect].
     *
     * Format: `[topLeftX, topLeftY, topRightX, topRightY, bottomRightX, bottomRightY, bottomLeftX, bottomLeftY]`.
     * Mỗi cặp (X, Y) cùng giá trị vì bo tròn đều (không phải ellipse).
     *
     * Trả về **defensive copy** — caller có thể mutate mà không ảnh hưởng config.
     *
     * @return FloatArray 8 phần tử mô tả radii cho 4 góc.
     */
    val radiiArray: FloatArray
        get() = floatArrayOf(
            clampedTopLeft, clampedTopLeft,
            clampedTopRight, clampedTopRight,
            clampedBottomRight, clampedBottomRight,
            clampedBottomLeft, clampedBottomLeft
        )

    /**
     * Alias cho [radiiArray], tạo mảng radii cho [Path.addRoundRect][android.graphics.Path.addRoundRect].
     *
     * @return FloatArray 8 phần tử (defensive copy).
     */
    fun toRadiiArray(): FloatArray = radiiArray

    companion object {
        /**
         * Tạo config với cùng radius cho cả 4 góc.
         *
         * @param radius Bán kính bo cho tất cả các góc (pixel).
         * @param smoothing Mức smoothing superellipse [0, 1]. Mặc định 0 (circular).
         * @return [CornerRadiusConfig] với 4 góc đều.
         */
        fun all(radius: Float, smoothing: Float = 0f) =
            CornerRadiusConfig(radius, radius, radius, radius, smoothing)
    }
}
