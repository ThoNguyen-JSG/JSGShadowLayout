package com.jsg.jsgshadowlayout

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.LinearLayout

object ColorPalette {

    val SHADOW_COLORS = intArrayOf(
        Color.TRANSPARENT,
        0x80000000.toInt(), // Black 50%
        0x60333333.toInt(), // Dark gray
        0x60F44336.toInt(), // Red
        0x60E91E63.toInt(), // Pink
        0x609C27B0.toInt(), // Purple
        0x603F51B5.toInt(), // Indigo
        0x602196F3.toInt(), // Blue
        0x60009688.toInt(), // Teal
        0x604CAF50.toInt(), // Green
        0x60FF9800.toInt(), // Orange
    )

    val SOLID_COLORS = intArrayOf(
        Color.TRANSPARENT,
        Color.WHITE,
        0xFFF5F5F5.toInt(),
        0xFFE0E5EC.toInt(), // Neumorphic
        0xFFFFEBEE.toInt(), // Red 50
        0xFFE3F2FD.toInt(), // Blue 50
        0xFFE8F5E9.toInt(), // Green 50
        0xFFFFF3E0.toInt(), // Orange 50
        0xFFF3E5F5.toInt(), // Purple 50
        0xFF212121.toInt(), // Dark
        Color.BLACK,
    )

    val GRADIENT_COLORS = intArrayOf(
        0x00FFFFFF.toInt(), // Transparent white (avoids dark blending)
        0xFFF44336.toInt(), // Red
        0xFFE91E63.toInt(), // Pink
        0xFF9C27B0.toInt(), // Purple
        0xFF3F51B5.toInt(), // Indigo
        0xFF2196F3.toInt(), // Blue
        0xFF00BCD4.toInt(), // Cyan
        0xFF009688.toInt(), // Teal
        0xFF4CAF50.toInt(), // Green
        0xFFFFEB3B.toInt(), // Yellow
        0xFFFF9800.toInt(), // Orange
        0xFFFF5722.toInt(), // Deep Orange
        Color.WHITE,
        Color.BLACK,
    )

    val RIPPLE_COLORS = intArrayOf(
        Color.TRANSPARENT,
        0x40000000.toInt(), // Default
        0x40F44336.toInt(), // Red
        0x402196F3.toInt(), // Blue
        0x404CAF50.toInt(), // Green
        0x40FF9800.toInt(), // Orange
        0x409C27B0.toInt(), // Purple
    )

    fun createColorRow(
        context: Context,
        container: LinearLayout,
        colors: IntArray,
        selectedColor: Int,
        onColorSelected: (Int) -> Unit
    ) {
        container.removeAllViews()
        val size = (36 * context.resources.displayMetrics.density).toInt()
        val margin = (4 * context.resources.displayMetrics.density).toInt()
        val strokeWidth = (3 * context.resources.displayMetrics.density).toInt()

        for (color in colors) {
            val view = View(context)
            val params = LinearLayout.LayoutParams(size, size)
            params.setMargins(margin, margin, margin, margin)
            view.layoutParams = params

            if (color == Color.TRANSPARENT) {
                // Checkerboard pattern for transparent
                val layers = arrayOf(
                    GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(Color.WHITE)
                    },
                    GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(0x20000000.toInt())
                    }
                )
                val layerDrawable = android.graphics.drawable.LayerDrawable(layers)
                if (color == selectedColor) {
                    layers[1].setStroke(strokeWidth, 0xFF2196F3.toInt())
                } else {
                    layers[1].setStroke(1, 0x30000000.toInt())
                }
                // Draw a diagonal line to indicate "none/transparent"
                view.background = layerDrawable
            } else {
                val drawable = GradientDrawable()
                drawable.shape = GradientDrawable.OVAL
                drawable.setColor(color)
                if (color == selectedColor) {
                    drawable.setStroke(strokeWidth, 0xFF2196F3.toInt())
                } else {
                    drawable.setStroke(1, 0x30000000.toInt())
                }
                view.background = drawable
            }

            view.setOnClickListener {
                onColorSelected(color)
                createColorRow(context, container, colors, color, onColorSelected)
            }
            container.addView(view)
        }
    }
}
