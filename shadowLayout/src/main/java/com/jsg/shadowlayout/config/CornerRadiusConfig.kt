package com.jsg.shadowlayout.config

data class CornerRadiusConfig(
    val topLeft: Float = 0f,
    val topRight: Float = 0f,
    val bottomRight: Float = 0f,
    val bottomLeft: Float = 0f,
    val smoothing: Float = 0f
) {
    val clampedSmoothing: Float get() = smoothing.coerceIn(0f, 1f)
    val clampedTopLeft: Float get() = topLeft.coerceAtLeast(0f)
    val clampedTopRight: Float get() = topRight.coerceAtLeast(0f)
    val clampedBottomRight: Float get() = bottomRight.coerceAtLeast(0f)
    val clampedBottomLeft: Float get() = bottomLeft.coerceAtLeast(0f)

    fun hasSmoothing(): Boolean = clampedSmoothing > 0f

    fun hasRadius(): Boolean =
        clampedTopLeft > 0f || clampedTopRight > 0f ||
            clampedBottomRight > 0f || clampedBottomLeft > 0f

    /** Pre-computed radii array for [Path.addRoundRect]. Returns a defensive copy. */
    val radiiArray: FloatArray
        get() = floatArrayOf(
            clampedTopLeft, clampedTopLeft,
            clampedTopRight, clampedTopRight,
            clampedBottomRight, clampedBottomRight,
            clampedBottomLeft, clampedBottomLeft
        )

    fun toRadiiArray(): FloatArray = radiiArray

    companion object {
        fun all(radius: Float, smoothing: Float = 0f) =
            CornerRadiusConfig(radius, radius, radius, radius, smoothing)
    }
}
