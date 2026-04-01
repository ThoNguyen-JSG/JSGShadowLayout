package com.jsg.shadowlayout

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import com.jsg.shadowlayout.config.CornerRadiusConfig
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType
import com.jsg.shadowlayout.render.GradientRenderer
import com.jsg.shadowlayout.render.SglBlendMode
import com.jsg.shadowlayout.render.ShadowRenderer


class JSGShadowLayout : FrameLayout {

    private val shadows = mutableListOf<ShadowConfig>()
    private val gradients = mutableListOf<GradientConfig>()
    private var cornerConfig = CornerRadiusConfig()
    private var solidBgColor: Int? = null
    private var bgDrawable: android.graphics.drawable.Drawable? = null

    private val sharedPathBuilder = com.jsg.shadowlayout.render.SuperellipsePath()
    private val shadowRenderer = ShadowRenderer(sharedPathBuilder)
    private val gradientRenderer = GradientRenderer(sharedPathBuilder)

    private var isBatchUpdate = false

    constructor(context: Context) : super(context) {
        init(context, null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init(context, attrs)
    }

    private fun init(context: Context, attrs: AttributeSet?) {
        setWillNotDraw(false)
        if (attrs != null) parseAttributes(context, attrs)
    }


    fun setRippleForeground(rippleColor: Int = 0x40000000) {
        val r = cornerConfig
        val radii = r.radiiArray
        val mask = android.graphics.drawable.ShapeDrawable(
            android.graphics.drawable.shapes.RoundRectShape(radii, null, null)
        )
        foreground = android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(rippleColor),
            null,
            mask
        )
        isClickable = true
        isFocusable = true
    }

    // ==================== XML Attribute Parsing ====================

    private fun parseAttributes(context: Context, attrs: AttributeSet) {
        val a = context.obtainStyledAttributes(attrs, R.styleable.JSGShadowLayout)
        try {
            // Corner radius
            val allRadius = a.getDimension(R.styleable.JSGShadowLayout_sl_cornerRadius, 0f)
            cornerConfig = CornerRadiusConfig(
                topLeft = a.getDimension(R.styleable.JSGShadowLayout_sl_cornerRadiusTopLeft, allRadius),
                topRight = a.getDimension(R.styleable.JSGShadowLayout_sl_cornerRadiusTopRight, allRadius),
                bottomRight = a.getDimension(R.styleable.JSGShadowLayout_sl_cornerRadiusBottomRight, allRadius),
                bottomLeft = a.getDimension(R.styleable.JSGShadowLayout_sl_cornerRadiusBottomLeft, allRadius),
                smoothing = a.getFloat(R.styleable.JSGShadowLayout_sl_cornerSmoothing, 0f)
            )

            // Shadow 1
            if (a.hasValue(R.styleable.JSGShadowLayout_sl_shadow1Color) ||
                a.hasValue(R.styleable.JSGShadowLayout_sl_shadow1BlurRadius)
            ) {
                shadows.add(
                    ShadowConfig(
                        type = ShadowType.fromAttrValue(a.getInt(R.styleable.JSGShadowLayout_sl_shadow1Type, 0)),
                        offsetX = a.getDimension(R.styleable.JSGShadowLayout_sl_shadow1OffsetX, 0f),
                        offsetY = a.getDimension(R.styleable.JSGShadowLayout_sl_shadow1OffsetY, 0f),
                        blurRadius = a.getDimension(R.styleable.JSGShadowLayout_sl_shadow1BlurRadius, 0f),
                        spreadRadius = a.getDimension(R.styleable.JSGShadowLayout_sl_shadow1SpreadRadius, 0f),
                        color = a.getColor(R.styleable.JSGShadowLayout_sl_shadow1Color, 0x80000000.toInt()),
                        enabled = a.getBoolean(R.styleable.JSGShadowLayout_sl_shadow1Enabled, true),
                        blendMode = SglBlendMode.fromAttrValue(a.getInt(R.styleable.JSGShadowLayout_sl_shadow1BlendMode, 0))
                    )
                )
            }

            // Shadow 2
            if (a.hasValue(R.styleable.JSGShadowLayout_sl_shadow2Color) ||
                a.hasValue(R.styleable.JSGShadowLayout_sl_shadow2BlurRadius)
            ) {
                shadows.add(
                    ShadowConfig(
                        type = ShadowType.fromAttrValue(a.getInt(R.styleable.JSGShadowLayout_sl_shadow2Type, 0)),
                        offsetX = a.getDimension(R.styleable.JSGShadowLayout_sl_shadow2OffsetX, 0f),
                        offsetY = a.getDimension(R.styleable.JSGShadowLayout_sl_shadow2OffsetY, 0f),
                        blurRadius = a.getDimension(R.styleable.JSGShadowLayout_sl_shadow2BlurRadius, 0f),
                        spreadRadius = a.getDimension(R.styleable.JSGShadowLayout_sl_shadow2SpreadRadius, 0f),
                        color = a.getColor(R.styleable.JSGShadowLayout_sl_shadow2Color, 0x80000000.toInt()),
                        enabled = a.getBoolean(R.styleable.JSGShadowLayout_sl_shadow2Enabled, true),
                        blendMode = SglBlendMode.fromAttrValue(a.getInt(R.styleable.JSGShadowLayout_sl_shadow2BlendMode, 0))
                    )
                )
            }

            // Gradient
            if (a.hasValue(R.styleable.JSGShadowLayout_sl_gradientStartColor) &&
                a.hasValue(R.styleable.JSGShadowLayout_sl_gradientEndColor)
            ) {
                val startColor = a.getColor(R.styleable.JSGShadowLayout_sl_gradientStartColor, 0)
                val endColor = a.getColor(R.styleable.JSGShadowLayout_sl_gradientEndColor, 0)
                val centerColor = if (a.hasValue(R.styleable.JSGShadowLayout_sl_gradientCenterColor)) {
                    a.getColor(R.styleable.JSGShadowLayout_sl_gradientCenterColor, 0)
                } else null

                val colors = if (centerColor != null) {
                    listOf(startColor, centerColor, endColor)
                } else {
                    listOf(startColor, endColor)
                }

                val hasHandlePoints = a.hasValue(R.styleable.JSGShadowLayout_sl_gradientStartX)

                gradients.add(
                    GradientConfig(
                        type = GradientType.fromAttrValue(a.getInt(R.styleable.JSGShadowLayout_sl_gradientType, 0)),
                        colors = colors,
                        opacity = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientOpacity, 1f),
                        angle = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientAngle, 0f),
                        startX = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientStartX, 0f),
                        startY = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientStartY, 0.5f),
                        endX = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientEndX, 1f),
                        endY = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientEndY, 0.5f),
                        useHandlePoints = hasHandlePoints,
                        centerX = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientCenterX, 0.5f),
                        centerY = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientCenterY, 0.5f),
                        radiusX = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientRadiusX, 0.5f),
                        radiusY = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientRadiusY, 0.5f),
                        rotation = a.getFloat(R.styleable.JSGShadowLayout_sl_gradientRotation, 0f)
                    )
                )
            }

            // Solid background
            if (a.hasValue(R.styleable.JSGShadowLayout_sl_solidBackgroundColor)) {
                solidBgColor = a.getColor(R.styleable.JSGShadowLayout_sl_solidBackgroundColor, 0)
            }
        } finally {
            a.recycle()
        }
    }

    // ==================== Drawing ====================

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return

        // 1. Drop shadows
        shadowRenderer.drawDropShadows(canvas, width, height, shadows, cornerConfig, isInEditMode)

        // 2. Background: drawable, solid color, or gradient fills
        bgDrawable?.let { drawable ->
            val clipPath = gradientRenderer.getClipPath(width, height, cornerConfig)
            canvas.save()
            canvas.clipPath(clipPath)
            drawable.setBounds(0, 0, width, height)
            drawable.draw(canvas)
            canvas.restore()
        }
        solidBgColor?.let { color ->
            gradientRenderer.drawSolidBackground(canvas, width, height, color, cornerConfig)
        }
        if (gradients.isNotEmpty()) {
            gradientRenderer.drawGradients(canvas, width, height, gradients, cornerConfig, isInEditMode)
        }

        shadowRenderer.clearDirtyFlag()
        gradientRenderer.clearDirtyFlag()
    }

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        if (width <= 0 || height <= 0) return

        // 4. Inner shadows (after children)
        shadowRenderer.drawInnerShadows(canvas, width, height, shadows, cornerConfig, isInEditMode)
    }

    // ==================== Lifecycle ====================

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        markAllDirty()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        markAllDirty()

        // Warn if parent clips children
        val parent = parent
        if (parent is ViewGroup) {
            if (parent.clipChildren) {
                Log.w(TAG, "Parent clips children — drop shadows will be clipped. Set clipChildren=false on parent.")
            }
            if (parent.clipToPadding) {
                Log.w(TAG, "Parent clips to padding — drop shadows may be clipped. Set clipToPadding=false on parent.")
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        shadowRenderer.recycleBitmaps()
        gradientRenderer.recycleBitmaps()
    }

    // ==================== Batch Update ====================

    fun configure(block: JSGShadowLayout.() -> Unit) {
        isBatchUpdate = true
        try {
            block()
        } finally {
            isBatchUpdate = false
            markAllDirty()
            invalidate()
        }
    }

    private fun requestRedraw() {
        if (!isBatchUpdate) {
            markAllDirty()
            invalidate()
        }
    }

    private fun markAllDirty() {
        shadowRenderer.markDirty()
        gradientRenderer.markDirty()
        sharedPathBuilder.invalidateCache()
    }

    // ==================== Shadow API ====================

    fun addShadow(config: ShadowConfig): Int {
        shadows.add(config)
        requestRedraw()
        return shadows.size - 1
    }

    fun updateShadow(index: Int, config: ShadowConfig) {
        shadows[index] = config
        requestRedraw()
    }

    fun removeShadow(index: Int) {
        shadows.removeAt(index)
        requestRedraw()
    }

    fun clearShadows() {
        shadows.clear()
        requestRedraw()
    }

    fun setShadows(newShadows: List<ShadowConfig>) {
        shadows.clear()
        shadows.addAll(newShadows)
        requestRedraw()
    }

    fun getShadows(): List<ShadowConfig> = shadows.toList()

    fun getShadowCount(): Int = shadows.size

    fun setShadowEnabled(index: Int, enabled: Boolean) {
        shadows[index] = shadows[index].copy(enabled = enabled)
        requestRedraw()
    }

    // ==================== Gradient API ====================

    fun addGradient(config: GradientConfig): Int {
        gradients.add(config)
        solidBgColor = null
        bgDrawable = null
        requestRedraw()
        return gradients.size - 1
    }

    fun setGradient(config: GradientConfig) {
        gradients.clear()
        gradients.add(config)
        solidBgColor = null
        bgDrawable = null
        requestRedraw()
    }

    fun updateGradient(index: Int, config: GradientConfig) {
        gradients[index] = config
        requestRedraw()
    }

    fun removeGradient(index: Int) {
        gradients.removeAt(index)
        requestRedraw()
    }

    fun setGradients(newGradients: List<GradientConfig>) {
        gradients.clear()
        gradients.addAll(newGradients)
        solidBgColor = null
        requestRedraw()
    }

    fun getGradients(): List<GradientConfig> = gradients.toList()

    fun clearGradients() {
        gradients.clear()
        requestRedraw()
    }

    // ==================== Corner Radius API ====================

    fun setCornerRadius(all: Float) {
        cornerConfig = CornerRadiusConfig.all(all, cornerConfig.smoothing)
        requestRedraw()
    }

    fun setCornerRadius(topLeft: Float, topRight: Float, bottomRight: Float, bottomLeft: Float) {
        cornerConfig = CornerRadiusConfig(topLeft, topRight, bottomRight, bottomLeft, cornerConfig.smoothing)
        requestRedraw()
    }

    fun setCornerRadius(config: CornerRadiusConfig) {
        cornerConfig = config
        requestRedraw()
    }

    fun setCornerSmoothing(smoothing: Float) {
        cornerConfig = cornerConfig.copy(smoothing = smoothing)
        requestRedraw()
    }

    fun getCornerRadius(): CornerRadiusConfig = cornerConfig

    // ==================== Solid Background API ====================

    fun setSolidBackground(color: Int) {
        solidBgColor = color
        gradients.clear()
        bgDrawable = null
        requestRedraw()
    }

    fun getSolidBackground(): Int? = solidBgColor

    // ==================== Background Drawable API ====================

    fun setBgDrawable(drawable: android.graphics.drawable.Drawable?) {
        bgDrawable = drawable
        if (drawable != null) {
            solidBgColor = null
            gradients.clear()
        }
        requestRedraw()
    }

    fun setBgDrawableRes(resId: Int) {
        setBgDrawable(androidx.core.content.ContextCompat.getDrawable(context, resId))
    }

    fun getBgDrawable(): android.graphics.drawable.Drawable? = bgDrawable

    companion object {
        private const val TAG = "ShadowGradientLayout"
    }
}
