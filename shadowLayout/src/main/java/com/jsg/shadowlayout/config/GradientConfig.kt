package com.jsg.shadowlayout.config

import com.jsg.shadowlayout.render.SglBlendMode


enum class GradientType {
    LINEAR, RADIAL, SWEEP, DIAMOND;

    companion object {
        fun fromAttrValue(value: Int): GradientType = when (value) {
            0 -> LINEAR
            1 -> RADIAL
            2 -> SWEEP
            3 -> DIAMOND
            else -> LINEAR
        }
    }
}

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

    val safeColors: List<Int> get() = colors
    val safePositions: List<Float>? get() = positions

    val clampedOpacity: Float get() = opacity.coerceIn(0f, 1f)
}
