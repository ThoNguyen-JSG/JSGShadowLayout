package com.jsg.shadowlayout.config

import com.jsg.shadowlayout.render.SglBlendMode

/**
 * Loại gradient được hỗ trợ cho background fill và shadow.
 *
 * - [LINEAR]: Gradient tuyến tính từ điểm bắt đầu đến điểm kết thúc.
 * - [RADIAL]: Gradient tỏa tròn/ellipse từ tâm ra ngoài.
 * - [SWEEP]: Gradient quét theo góc quanh tâm (kiểu đồng hồ).
 * - [DIAMOND]: Gradient hình thoi, sử dụng Chebyshev distance (max(|dx/rx|, |dy/ry|)).
 */
enum class GradientType {
    /** Gradient tuyến tính — sử dụng [LinearGradient][android.graphics.LinearGradient]. */
    LINEAR,

    /** Gradient radial (tỏa tròn) — sử dụng native [RadialGradient][android.graphics.RadialGradient] + Matrix. */
    RADIAL,

    /** Gradient sweep (quét góc) — sử dụng [SweepGradient][android.graphics.SweepGradient]. */
    SWEEP,

    /** Gradient diamond (hình thoi) — render per-pixel vào bitmap offscreen. */
    DIAMOND;

    companion object {
        /**
         * Chuyển đổi giá trị integer từ XML attr sang [GradientType].
         *
         * @param value Giá trị enum trong XML: 0=linear, 1=radial, 2=sweep, 3=diamond.
         * @return [GradientType] tương ứng, mặc định [LINEAR] nếu giá trị không hợp lệ.
         */
        fun fromAttrValue(value: Int): GradientType = when (value) {
            0 -> LINEAR
            1 -> RADIAL
            2 -> SWEEP
            3 -> DIAMOND
            else -> LINEAR
        }
    }
}

/**
 * Cấu hình đầy đủ cho một gradient layer.
 *
 * Được sử dụng cho cả background gradient fill (trong [GradientRenderer][com.jsg.shadowlayout.render.GradientRenderer])
 * và shadow gradient (trong [ShadowRenderer][com.jsg.shadowlayout.render.ShadowRenderer]).
 *
 * ### Hai chế độ xác định hướng gradient (LINEAR)
 * - **Angle mode** (mặc định): Dùng [angle] để xác định hướng. Đơn giản, phù hợp CSS.
 * - **Handle points mode**: Dùng [startX]/[startY]/[endX]/[endY] (tọa độ normalized 0-1).
 *   Kích hoạt khi [useHandlePoints] = true. Phù hợp Figma export.
 *
 * ### Radial/Diamond/Sweep
 * Sử dụng [centerX]/[centerY] làm tâm, [radiusX]/[radiusY] cho bán kính ellipse,
 * và [rotation] để xoay.
 *
 * ### Ví dụ
 * ```kotlin
 * // Linear gradient 45 độ
 * GradientConfig(
 *     type = GradientType.LINEAR,
 *     colors = listOf(0xFFFF0000.toInt(), 0xFF0000FF.toInt()),
 *     angle = 45f
 * )
 *
 * // Radial gradient ellipse
 * GradientConfig(
 *     type = GradientType.RADIAL,
 *     colors = listOf(0xFFFFFFFF.toInt(), 0x00000000),
 *     centerX = 0.5f, centerY = 0.5f,
 *     radiusX = 0.8f, radiusY = 0.4f
 * )
 * ```
 *
 * @property type Loại gradient. Xem [GradientType].
 * @property colors Danh sách màu ARGB. Yêu cầu tối thiểu 2 màu.
 * @property positions Vị trí color stop tương ứng, normalized [0, 1]. Nếu null, phân bố đều.
 *   Kích thước phải bằng [colors].
 * @property opacity Độ trong suốt tổng thể [0, 1]. Áp dụng lên toàn bộ gradient.
 * @property blendMode Chế độ blend khi vẽ gradient layer. Mặc định [SglBlendMode.SRC_OVER].
 * @property angle Góc gradient (độ) cho LINEAR khi [useHandlePoints] = false. 0 = trái→phải.
 * @property startX Tọa độ X bắt đầu (normalized 0-1) cho LINEAR handle points mode.
 * @property startY Tọa độ Y bắt đầu (normalized 0-1) cho LINEAR handle points mode.
 * @property endX Tọa độ X kết thúc (normalized 0-1) cho LINEAR handle points mode.
 * @property endY Tọa độ Y kết thúc (normalized 0-1) cho LINEAR handle points mode.
 * @property useHandlePoints `true` = dùng start/end points, `false` = dùng [angle].
 * @property centerX Tọa độ X tâm (normalized 0-1) cho RADIAL/SWEEP/DIAMOND.
 * @property centerY Tọa độ Y tâm (normalized 0-1) cho RADIAL/SWEEP/DIAMOND.
 * @property radiusX Bán kính X (normalized) cho RADIAL/DIAMOND. 0.5 = nửa chiều rộng view.
 * @property radiusY Bán kính Y (normalized) cho RADIAL/DIAMOND. 0.5 = nửa chiều cao view.
 * @property rotation Góc xoay (độ) cho gradient. Áp dụng sau scale cho RADIAL, trực tiếp cho SWEEP.
 *
 * @throws IllegalArgumentException Nếu [colors].size < 2 hoặc [positions].size != [colors].size.
 */
data class GradientConfig(
    val type: GradientType = GradientType.LINEAR,
    val colors: List<Int>,
    val positions: List<Float>? = null,
    val opacity: Float = 1f,
    val blendMode: SglBlendMode = SglBlendMode.SRC_OVER,
    val angle: Float = 0f,
    val startX: Float = 0f,
    val startY: Float = 0.5f,
    val endX: Float = 1f,
    val endY: Float = 0.5f,
    val useHandlePoints: Boolean = false,
    val centerX: Float = 0.5f,
    val centerY: Float = 0.5f,
    val radiusX: Float = 0.5f,
    val radiusY: Float = 0.5f,
    val rotation: Float = 0f
) {
    init {
        require(colors.size >= 2) { "GradientConfig requires at least 2 colors, got ${colors.size}" }
        positions?.let {
            require(it.size == colors.size) {
                "positions.size (${it.size}) must equal colors.size (${colors.size})"
            }
        }
    }

    /** Delegate đến [colors] — giữ tương thích API cho renderer. */
    val safeColors: List<Int> get() = colors

    /** Delegate đến [positions] — giữ tương thích API cho renderer. */
    val safePositions: List<Float>? get() = positions

    /** Opacity đã clamp vào khoảng [0, 1], sẵn sàng dùng cho [Paint.setAlpha][android.graphics.Paint.setAlpha]. */
    val clampedOpacity: Float get() = opacity.coerceIn(0f, 1f)
}
