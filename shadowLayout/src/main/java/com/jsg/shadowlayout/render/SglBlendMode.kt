package com.jsg.shadowlayout.render

import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode

enum class SglBlendMode(val porterDuffMode: PorterDuff.Mode) {
    SRC_OVER(PorterDuff.Mode.SRC_OVER),
    MULTIPLY(PorterDuff.Mode.MULTIPLY),
    SCREEN(PorterDuff.Mode.SCREEN),
    OVERLAY(PorterDuff.Mode.OVERLAY);

    val xfermode: PorterDuffXfermode = PorterDuffXfermode(porterDuffMode)

    fun toXfermode(): PorterDuffXfermode = xfermode

    companion object {
        fun fromAttrValue(value: Int): SglBlendMode = when (value) {
            0 -> SRC_OVER
            1 -> MULTIPLY
            2 -> SCREEN
            3 -> OVERLAY
            else -> SRC_OVER
        }
    }
}