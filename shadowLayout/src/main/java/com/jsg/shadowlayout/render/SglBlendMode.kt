package com.jsg.shadowlayout.render

import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode

/**
 * Chế độ blend được hỗ trợ cho shadow và gradient trong JSGShadowLayout.
 *
 * Wrapper type-safe quanh [PorterDuff.Mode] với pre-allocated [PorterDuffXfermode]
 * để tránh tạo object mới mỗi frame khi drawing.
 *
 * ### Các chế độ hỗ trợ
 * - [SRC_OVER]: Vẽ source lên destination (mặc định, tương đương normal blending).
 * - [MULTIPLY]: Nhân màu source × destination — kết quả tối hơn.
 * - [SCREEN]: Đảo nhân — kết quả sáng hơn.
 * - [OVERLAY]: Kết hợp Multiply + Screen tùy thuộc luminance của destination.
 *
 * @property porterDuffMode [PorterDuff.Mode] tương ứng từ Android framework.
 */
enum class SglBlendMode(val porterDuffMode: PorterDuff.Mode) {
    /** Normal blending — source vẽ đè lên destination theo alpha. */
    SRC_OVER(PorterDuff.Mode.SRC_OVER),

    /** Multiply — nhân màu, tạo hiệu ứng tối hơn. */
    MULTIPLY(PorterDuff.Mode.MULTIPLY),

    /** Screen — đảo nhân, tạo hiệu ứng sáng hơn. */
    SCREEN(PorterDuff.Mode.SCREEN),

    /** Overlay — kết hợp Multiply/Screen dựa trên luminance. */
    OVERLAY(PorterDuff.Mode.OVERLAY);

    /** Pre-allocated [PorterDuffXfermode] — tránh allocation mỗi frame. */
    val xfermode: PorterDuffXfermode = PorterDuffXfermode(porterDuffMode)

    /**
     * Trả về [PorterDuffXfermode] cho chế độ blend này.
     *
     * @return Pre-allocated xfermode instance. Có thể set trực tiếp vào [Paint.setXfermode][android.graphics.Paint.setXfermode].
     */
    fun toXfermode(): PorterDuffXfermode = xfermode

    companion object {
        /**
         * Chuyển đổi giá trị integer từ XML attr sang [SglBlendMode].
         *
         * @param value Giá trị enum trong XML: 0=src_over, 1=multiply, 2=screen, 3=overlay.
         * @return [SglBlendMode] tương ứng, mặc định [SRC_OVER] nếu giá trị không hợp lệ.
         */
        fun fromAttrValue(value: Int): SglBlendMode = when (value) {
            0 -> SRC_OVER
            1 -> MULTIPLY
            2 -> SCREEN
            3 -> OVERLAY
            else -> SRC_OVER
        }
    }
}
