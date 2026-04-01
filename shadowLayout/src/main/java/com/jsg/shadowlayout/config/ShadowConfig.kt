package com.jsg.shadowlayout.config

import android.graphics.Color
import com.jsg.shadowlayout.render.SglBlendMode

enum class ShadowType {
    DROP, INNER;

    companion object {
        fun fromAttrValue(value: Int): ShadowType = when (value) {
            0 -> DROP
            1 -> INNER
            else -> DROP
        }
    }
}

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
    val hasGradient: Boolean get() = gradient != null
    fun clampedBlurRadius(maxBlur: Float = MAX_BLUR_RADIUS): Float {
        if (blurRadius <= 0f) return 0f
        if (blurRadius < 1f) return 1f
        return blurRadius.coerceAtMost(maxBlur)
    }

    fun isInvisible(): Boolean =
        !enabled ||
            (!hasGradient && Color.alpha(color) == 0) ||
            (blurRadius <= 0f && spreadRadius == 0f && offsetX == 0f && offsetY == 0f)

    companion object {
        const val MAX_BLUR_RADIUS = 128f
    }
}
