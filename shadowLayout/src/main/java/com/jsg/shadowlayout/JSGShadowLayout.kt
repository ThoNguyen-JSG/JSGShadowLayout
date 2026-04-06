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


/**
 * Custom [FrameLayout] hỗ trợ drop shadow, inner shadow, gradient background,
 * và superellipse (squircle) corner smoothing — tương thích Figma design tokens.
 *
 * ### Tính năng chính
 * - **Drop shadow**: Shadow bên ngoài với blur, spread, offset, và blend mode.
 * - **Inner shadow**: Shadow bên trong (inset) vẽ trên children.
 * - **Gradient background**: Linear, radial, sweep, diamond — hỗ trợ multi-layer stacking.
 * - **Superellipse corners**: iOS-style smooth corner với tham số smoothing [0, 1].
 * - **Ripple support**: [setRippleForeground] tích hợp ripple effect bo theo corner.
 * - **Batch update**: [configure] block gom nhiều thay đổi, chỉ invalidate 1 lần.
 *
 * ### Drawing order
 * ```
 * onDraw():
 *   1. Drop shadows (phía dưới content)
 *   2. Background drawable (clip theo corner)
 *   3. Solid background color (clip theo corner)
 *   4. Gradient fills (clip theo corner, stacked)
 *
 * dispatchDraw() (sau children):
 *   5. Inner shadows (phía trên children)
 * ```
 *
 * ### XML Usage
 * Hỗ trợ tối đa 2 shadow layers + 1 gradient qua XML attrs.
 * Programmatic API hỗ trợ unlimited layers.
 *
 * ```xml
 * <com.jsg.shadowlayout.JSGShadowLayout
 *     android:layout_width="200dp"
 *     android:layout_height="100dp"
 *     app:sl_cornerRadius="16dp"
 *     app:sl_cornerSmoothing="0.6"
 *     app:sl_shadow1Color="#40000000"
 *     app:sl_shadow1BlurRadius="12dp"
 *     app:sl_shadow1OffsetY="4dp"
 *     app:sl_gradientStartColor="#FF6B6B"
 *     app:sl_gradientEndColor="#4ECDC4"
 *     app:sl_gradientAngle="45">
 *
 *     <TextView ... />
 * </com.jsg.shadowlayout.JSGShadowLayout>
 * ```
 *
 * ### Lưu ý quan trọng
 * - **clipChildren**: Parent phải set `clipChildren=false` để drop shadow không bị cắt.
 *   View tự động log warning nếu phát hiện parent clip.
 * - **Memory**: Bitmap cache được giải phóng trong [onDetachedFromWindow].
 *   Nếu view bị remove/add thường xuyên, bitmap sẽ bị tạo lại.
 * - **Edit mode**: Shadow hiển thị đơn giản (không blur) trong Android Studio preview
 *   vì [BlurMaskFilter] không hoạt động trong preview renderer.
 */
class JSGShadowLayout : FrameLayout {

    /** Danh sách shadow configs. Hỗ trợ unlimited layers qua programmatic API. */
    private val shadows = mutableListOf<ShadowConfig>()

    /** Danh sách gradient configs. Multi-layer stacking với blend mode riêng. */
    private val gradients = mutableListOf<GradientConfig>()

    /** Cấu hình bo góc hiện tại (4 corners + smoothing). */
    private var cornerConfig = CornerRadiusConfig()

    /** Màu solid background. Mutually exclusive với [gradients] và [bgDrawable]. */
    private var solidBgColor: Int? = null

    /** Background drawable. Mutually exclusive với [solidBgColor] và [gradients]. */
    private var bgDrawable: android.graphics.drawable.Drawable? = null

    /** Path builder chia sẻ giữa shadow và gradient renderer — tránh duplicate path computation. */
    private val sharedPathBuilder = com.jsg.shadowlayout.render.SuperellipsePath()

    /** Renderer cho drop shadow và inner shadow, sử dụng bitmap offscreen + blur. */
    private val shadowRenderer = ShadowRenderer(sharedPathBuilder)

    /** Renderer cho gradient fills và solid background, sử dụng shader-based rendering. */
    private val gradientRenderer = GradientRenderer(sharedPathBuilder)

    /** Flag cho batch update — khi true, [requestRedraw] không invalidate. */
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

    /**
     * Khởi tạo view: bật custom drawing và parse XML attrs (nếu có).
     *
     * [setWillNotDraw(false)][android.view.View.setWillNotDraw] bắt buộc vì ViewGroup
     * mặc định skip [onDraw] — ta cần vẽ shadow và background trong onDraw.
     *
     * @param context Context hiện tại.
     * @param attrs AttributeSet từ XML (null nếu tạo programmatic).
     */
    private fun init(context: Context, attrs: AttributeSet?) {
        setWillNotDraw(false)
        if (attrs != null) parseAttributes(context, attrs)
    }

    /**
     * Thiết lập ripple effect foreground bo theo corner radius hiện tại.
     *
     * Tạo [RippleDrawable][android.graphics.drawable.RippleDrawable] với mask bo góc
     * khớp [cornerConfig], set làm foreground, và bật clickable/focusable.
     *
     * @param rippleColor Màu ripple ARGB. Mặc định 25% opaque black (0x40000000).
     */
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

    /**
     * Parse custom XML attributes từ [R.styleable.JSGShadowLayout].
     *
     * Thứ tự parse:
     * 1. **Corner radius**: `sl_cornerRadius` (uniform) + 4 per-corner overrides + smoothing.
     * 2. **Shadow 1**: Chỉ tạo nếu `sl_shadow1Color` hoặc `sl_shadow1BlurRadius` được set.
     * 3. **Shadow 2**: Tương tự shadow 1 nhưng dùng prefix `sl_shadow2*`.
     * 4. **Gradient**: Yêu cầu cả `sl_gradientStartColor` VÀ `sl_gradientEndColor`.
     *    `sl_gradientCenterColor` tùy chọn (tạo 3-stop gradient).
     * 5. **Background drawable**: `sl_bgDrawable` — mutually exclusive với gradient và solid color.
     * 6. **Solid background**: `sl_solidBackgroundColor` — mutually exclusive với gradient và drawable.
     *
     * @param context Context để obtain styled attributes.
     * @param attrs AttributeSet từ XML layout.
     */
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

            // Background drawable (mutually exclusive with gradient & solid color)
            if (a.hasValue(R.styleable.JSGShadowLayout_sl_bgDrawable)) {
                bgDrawable = a.getDrawable(R.styleable.JSGShadowLayout_sl_bgDrawable)
                gradients.clear()
                solidBgColor = null
            }

            // Solid background (mutually exclusive with gradient & drawable)
            if (a.hasValue(R.styleable.JSGShadowLayout_sl_solidBackgroundColor)) {
                solidBgColor = a.getColor(R.styleable.JSGShadowLayout_sl_solidBackgroundColor, 0)
                bgDrawable = null
                gradients.clear()
            }
        } finally {
            a.recycle()
        }
    }

    // ==================== Drawing ====================

    /**
     * Vẽ drop shadows, background, và gradient fills.
     *
     * Thứ tự vẽ quan trọng:
     * 1. Drop shadows (nằm dưới mọi thứ).
     * 2. Background drawable (clip theo corner shape).
     * 3. Solid background color.
     * 4. Gradient fills (stacked theo thứ tự add).
     *
     * Cuối cùng clear dirty flags cho cả 2 renderer.
     */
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

    /**
     * Vẽ inner shadows sau khi children đã được dispatch draw.
     *
     * Inner shadow nằm trên children nhưng dưới foreground (ripple).
     * Đảm bảo hiệu ứng lõm/chìm hiển thị đúng trên nội dung.
     */
    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        if (width <= 0 || height <= 0) return

        // Inner shadows (after children)
        shadowRenderer.drawInnerShadows(canvas, width, height, shadows, cornerConfig, isInEditMode)
    }

    // ==================== Lifecycle ====================

    /**
     * Invalidate tất cả cache khi view thay đổi kích thước.
     * Shadow bitmap và gradient shader đều phụ thuộc vào dimensions.
     */
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        markAllDirty()
    }

    /**
     * Khi attach vào window: invalidate cache và kiểm tra parent clipping.
     *
     * Log warning nếu parent có `clipChildren=true` hoặc `clipToPadding=true`,
     * vì drop shadow sẽ bị cắt. Developer cần set `clipChildren=false` trên parent.
     */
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

    /**
     * Khi detach khỏi window: giải phóng tất cả bitmap cache.
     * Tránh memory leak khi view bị remove khỏi hierarchy.
     */
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        shadowRenderer.recycleBitmaps()
        gradientRenderer.recycleBitmaps()
    }

    // ==================== Batch Update ====================

    /**
     * Gom nhiều thay đổi config vào 1 lần invalidate duy nhất.
     *
     * Trong block [configure], tất cả các hàm set* / add* / remove* sẽ KHÔNG trigger
     * invalidate riêng lẻ. Chỉ sau khi block hoàn tất, view mới invalidate 1 lần.
     *
     * ### Ví dụ
     * ```kotlin
     * shadowLayout.configure {
     *     setCornerRadius(16f)
     *     addShadow(ShadowConfig(blurRadius = 12f, offsetY = 4f))
     *     setGradient(GradientConfig(colors = listOf(red, blue)))
     * }
     * // → chỉ 1 lần invalidate thay vì 3 lần
     * ```
     *
     * @param block Lambda nhận [JSGShadowLayout] làm receiver — gọi API bình thường bên trong.
     */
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

    /**
     * Yêu cầu redraw nếu không đang trong batch update.
     * Mọi hàm public thay đổi config đều gọi hàm này ở cuối.
     */
    private fun requestRedraw() {
        if (!isBatchUpdate) {
            markAllDirty()
            invalidate()
        }
    }

    /**
     * Đánh dấu tất cả renderer dirty và xóa path cache.
     * Gọi khi bất kỳ config nào thay đổi (shadow, gradient, corner, background).
     */
    private fun markAllDirty() {
        shadowRenderer.markDirty()
        gradientRenderer.markDirty()
        sharedPathBuilder.invalidateCache()
    }

    // ==================== Shadow API ====================

    /**
     * Thêm shadow layer mới vào cuối danh sách.
     *
     * @param config Cấu hình shadow cần thêm.
     * @return Index của shadow vừa thêm (dùng cho [updateShadow] / [removeShadow]).
     */
    fun addShadow(config: ShadowConfig): Int {
        shadows.add(config)
        requestRedraw()
        return shadows.size - 1
    }

    /**
     * Cập nhật shadow tại vị trí [index] bằng config mới.
     *
     * @param index Vị trí shadow (từ [addShadow] hoặc [getShadows]).
     * @param config Config mới thay thế hoàn toàn config cũ.
     * @throws IndexOutOfBoundsException Nếu [index] ngoài range.
     */
    fun updateShadow(index: Int, config: ShadowConfig) {
        shadows[index] = config
        requestRedraw()
    }

    /**
     * Xóa shadow tại vị trí [index].
     *
     * **Lưu ý**: Index của các shadow phía sau sẽ bị shift xuống 1.
     *
     * @param index Vị trí shadow cần xóa.
     * @throws IndexOutOfBoundsException Nếu [index] ngoài range.
     */
    fun removeShadow(index: Int) {
        shadows.removeAt(index)
        requestRedraw()
    }

    /**
     * Xóa tất cả shadow layers.
     */
    fun clearShadows() {
        shadows.clear()
        requestRedraw()
    }

    /**
     * Thay thế toàn bộ danh sách shadow bằng danh sách mới.
     *
     * @param newShadows Danh sách shadow configs mới.
     */
    fun setShadows(newShadows: List<ShadowConfig>) {
        shadows.clear()
        shadows.addAll(newShadows)
        requestRedraw()
    }

    /**
     * Trả về bản sao danh sách shadow hiện tại.
     *
     * @return Immutable copy — mutate list này không ảnh hưởng view.
     */
    fun getShadows(): List<ShadowConfig> = shadows.toList()

    /**
     * Trả về số lượng shadow layers hiện tại.
     *
     * @return Số shadow (bao gồm cả disabled).
     */
    fun getShadowCount(): Int = shadows.size

    /**
     * Bật/tắt shadow tại [index] mà không thay đổi config khác.
     *
     * @param index Vị trí shadow.
     * @param enabled `true` = hiển thị, `false` = ẩn (vẫn giữ trong danh sách).
     */
    fun setShadowEnabled(index: Int, enabled: Boolean) {
        shadows[index] = shadows[index].copy(enabled = enabled)
        requestRedraw()
    }

    // ==================== Gradient API ====================

    /**
     * Thêm gradient layer mới. Xóa solid background và drawable (mutually exclusive).
     *
     * @param config Cấu hình gradient.
     * @return Index của gradient vừa thêm.
     */
    fun addGradient(config: GradientConfig): Int {
        gradients.add(config)
        solidBgColor = null
        bgDrawable = null
        requestRedraw()
        return gradients.size - 1
    }

    /**
     * Set gradient duy nhất, xóa tất cả gradient cũ + solid background + drawable.
     *
     * Shortcut cho trường hợp phổ biến: chỉ cần 1 gradient layer.
     *
     * @param config Cấu hình gradient.
     */
    fun setGradient(config: GradientConfig) {
        gradients.clear()
        gradients.add(config)
        solidBgColor = null
        bgDrawable = null
        requestRedraw()
    }

    /**
     * Cập nhật gradient tại vị trí [index].
     *
     * @param index Vị trí gradient.
     * @param config Config mới.
     * @throws IndexOutOfBoundsException Nếu [index] ngoài range.
     */
    fun updateGradient(index: Int, config: GradientConfig) {
        gradients[index] = config
        requestRedraw()
    }

    /**
     * Xóa gradient tại vị trí [index].
     *
     * @param index Vị trí gradient cần xóa.
     * @throws IndexOutOfBoundsException Nếu [index] ngoài range.
     */
    fun removeGradient(index: Int) {
        gradients.removeAt(index)
        requestRedraw()
    }

    /**
     * Thay thế toàn bộ danh sách gradient. Xóa solid background (mutually exclusive).
     *
     * @param newGradients Danh sách gradient configs mới.
     */
    fun setGradients(newGradients: List<GradientConfig>) {
        gradients.clear()
        gradients.addAll(newGradients)
        solidBgColor = null
        requestRedraw()
    }

    /**
     * Trả về bản sao danh sách gradient hiện tại.
     *
     * @return Immutable copy.
     */
    fun getGradients(): List<GradientConfig> = gradients.toList()

    /**
     * Xóa tất cả gradient layers.
     */
    fun clearGradients() {
        gradients.clear()
        requestRedraw()
    }

    // ==================== Corner Radius API ====================

    /**
     * Set cùng radius cho cả 4 góc, giữ nguyên smoothing hiện tại.
     *
     * @param all Bán kính bo cho tất cả góc (pixel).
     */
    fun setCornerRadius(all: Float) {
        cornerConfig = CornerRadiusConfig.all(all, cornerConfig.smoothing)
        requestRedraw()
    }

    /**
     * Set radius riêng cho từng góc, giữ nguyên smoothing hiện tại.
     *
     * @param topLeft Bán kính góc trên-trái (pixel).
     * @param topRight Bán kính góc trên-phải (pixel).
     * @param bottomRight Bán kính góc dưới-phải (pixel).
     * @param bottomLeft Bán kính góc dưới-trái (pixel).
     */
    fun setCornerRadius(topLeft: Float, topRight: Float, bottomRight: Float, bottomLeft: Float) {
        cornerConfig = CornerRadiusConfig(topLeft, topRight, bottomRight, bottomLeft, cornerConfig.smoothing)
        requestRedraw()
    }

    /**
     * Set corner config hoàn chỉnh (bao gồm cả smoothing).
     *
     * @param config [CornerRadiusConfig] mới.
     */
    fun setCornerRadius(config: CornerRadiusConfig) {
        cornerConfig = config
        requestRedraw()
    }

    /**
     * Set mức superellipse smoothing, giữ nguyên radii hiện tại.
     *
     * @param smoothing Giá trị [0, 1]. 0 = circular, 1 = squircle tối đa.
     */
    fun setCornerSmoothing(smoothing: Float) {
        cornerConfig = cornerConfig.copy(smoothing = smoothing)
        requestRedraw()
    }

    /**
     * Trả về cấu hình bo góc hiện tại.
     *
     * @return [CornerRadiusConfig] hiện tại (immutable data class).
     */
    fun getCornerRadius(): CornerRadiusConfig = cornerConfig

    // ==================== Solid Background API ====================

    /**
     * Set solid background color. Xóa gradient và drawable (mutually exclusive).
     *
     * @param color Màu ARGB.
     */
    fun setSolidBackground(color: Int) {
        solidBgColor = color
        gradients.clear()
        bgDrawable = null
        requestRedraw()
    }

    /**
     * Trả về solid background color hiện tại.
     *
     * @return Màu ARGB hoặc null nếu đang dùng gradient/drawable.
     */
    fun getSolidBackground(): Int? = solidBgColor

    // ==================== Background Drawable API ====================

    /**
     * Set background drawable. Xóa solid color và gradient (mutually exclusive).
     *
     * Drawable sẽ được clip theo corner config (superellipse path).
     *
     * @param drawable Drawable cần set, hoặc null để xóa.
     */
    fun setBgDrawable(drawable: android.graphics.drawable.Drawable?) {
        bgDrawable = drawable
        if (drawable != null) {
            solidBgColor = null
            gradients.clear()
        }
        requestRedraw()
    }

    /**
     * Set background drawable từ resource ID.
     *
     * @param resId Drawable resource ID (R.drawable.*).
     */
    fun setBgDrawableRes(resId: Int) {
        setBgDrawable(androidx.core.content.ContextCompat.getDrawable(context, resId))
    }

    /**
     * Trả về background drawable hiện tại.
     *
     * @return Drawable hoặc null nếu đang dùng solid color/gradient.
     */
    fun getBgDrawable(): android.graphics.drawable.Drawable? = bgDrawable

    companion object {
        /** Log tag cho warning messages. */
        private const val TAG = "ShadowGradientLayout"
    }
}
