package com.jsg.jsgshadowlayout

import android.animation.ValueAnimator
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.CornerRadiusConfig
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType

class EffectsTabFragment : Fragment(R.layout.fragment_effects) {

    private val shadowLayout: JSGShadowLayout
        get() = (requireActivity() as MainActivity).previewShadowLayout

    private lateinit var switchRipple: SwitchMaterial
    private lateinit var rippleColorRow: LinearLayout
    private lateinit var seekRippleAlpha: android.widget.SeekBar
    private lateinit var labelRippleAlpha: android.widget.TextView

    private var selectedRippleColor = 0x40000000.toInt()
    private var animator: ValueAnimator? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        switchRipple = view.findViewById(R.id.switchRipple)
        rippleColorRow = view.findViewById(R.id.rippleColorRow)
        seekRippleAlpha = view.findViewById(R.id.seekRippleAlpha)
        labelRippleAlpha = view.findViewById(R.id.labelRippleAlpha)

        setupRippleColorRow()

        switchRipple.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                shadowLayout.setRippleForeground(getRippleColorWithAlpha())
            } else {
                shadowLayout.foreground = null
            }
        }

        seekRippleAlpha.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                labelRippleAlpha.text = "Alpha: ${progress * 100 / 255}%"
                if (switchRipple.isChecked) {
                    shadowLayout.setRippleForeground(getRippleColorWithAlpha())
                }
            }
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar) {}
        })

        view.findViewById<Button>(R.id.btnAnimate).setOnClickListener {
            animateShadows()
        }

        view.findViewById<Button>(R.id.btnPresetNeumorphism).setOnClickListener {
            applyNeumorphism()
        }

        view.findViewById<Button>(R.id.btnPresetGlass).setOnClickListener {
            applyGlass()
        }

        view.findViewById<Button>(R.id.btnPresetElevated).setOnClickListener {
            applyElevated()
        }

        view.findViewById<Button>(R.id.btnReset).setOnClickListener {
            resetAll()
        }
    }

    private fun getRippleColorWithAlpha(): Int {
        return (selectedRippleColor and 0x00FFFFFF) or (seekRippleAlpha.progress shl 24)
    }

    private fun setupRippleColorRow() {
        ColorPalette.createColorRow(requireContext(), rippleColorRow, ColorPalette.RIPPLE_COLORS, selectedRippleColor) { color ->
            selectedRippleColor = color
            if (switchRipple.isChecked) {
                shadowLayout.setRippleForeground(getRippleColorWithAlpha())
            }
        }
    }

    private fun animateShadows() {
        animator?.cancel()
        if (shadowLayout.getShadowCount() == 0) return

        val originalShadows = shadowLayout.getShadows().toList()

        animator = ValueAnimator.ofFloat(0f, 1f, 0f).apply {
            duration = 1500
            interpolator = AccelerateDecelerateInterpolator()
            repeatCount = 2
            addUpdateListener { animation ->
                val fraction = animation.animatedValue as Float
                originalShadows.forEachIndexed { index, original ->
                    if (index < shadowLayout.getShadowCount()) {
                        shadowLayout.updateShadow(
                            index,
                            original.copy(
                                offsetY = original.offsetY + fraction * 20f - 10f,
                                blurRadius = (original.blurRadius + fraction * 30f).coerceIn(0f, 128f)
                            )
                        )
                    }
                }
            }
        }
        animator?.start()
    }

    private fun applyNeumorphism() {
        shadowLayout.configure {
            clearShadows()
            clearGradients()
            foreground = null
            setSolidBackground(0xFFE0E5EC.toInt())
            setCornerRadius(CornerRadiusConfig.all(24f, smoothing = 0.6f))
            addShadow(
                ShadowConfig(
                    type = ShadowType.DROP,
                    offsetX = -8f, offsetY = -8f,
                    blurRadius = 16f, spreadRadius = 0f,
                    color = 0xFFFFFFFF.toInt()
                )
            )
            addShadow(
                ShadowConfig(
                    type = ShadowType.DROP,
                    offsetX = 8f, offsetY = 8f,
                    blurRadius = 16f, spreadRadius = 0f,
                    color = 0xFFA3B1C6.toInt()
                )
            )
        }
    }

    private fun applyGlass() {
        shadowLayout.configure {
            clearShadows()
            clearGradients()
            foreground = null
            setSolidBackground(Color.TRANSPARENT)
            setCornerRadius(CornerRadiusConfig.all(20f))
            addShadow(
                ShadowConfig(
                    type = ShadowType.INNER,
                    offsetX = 0f, offsetY = 2f,
                    blurRadius = 8f, spreadRadius = 0f,
                    color = 0x40FFFFFF.toInt()
                )
            )
            addGradient(
                GradientConfig(
                    type = GradientType.LINEAR,
                    colors = listOf(0x40FFFFFF.toInt(), 0x20FFFFFF.toInt()),
                    angle = 135f,
                    opacity = 0.8f
                )
            )
        }
    }

    private fun applyElevated() {
        shadowLayout.configure {
            clearShadows()
            clearGradients()
            foreground = null
            setSolidBackground(0xFF2196F3.toInt())
            setCornerRadius(CornerRadiusConfig.all(100f))
            addShadow(
                ShadowConfig(
                    type = ShadowType.DROP,
                    offsetX = 0f, offsetY = 6f,
                    blurRadius = 20f, spreadRadius = 2f,
                    color = 0x602196F3.toInt()
                )
            )
            addGradient(
                GradientConfig(
                    type = GradientType.RADIAL,
                    colors = listOf(0xFF42A5F5.toInt(), 0xFF1976D2.toInt()),
                    centerX = 0.3f, centerY = 0.3f,
                    radiusX = 0.8f, radiusY = 0.8f
                )
            )
            setRippleForeground(0x40FFFFFF.toInt())
        }
    }

    private fun resetAll() {
        animator?.cancel()
        shadowLayout.configure {
            clearShadows()
            clearGradients()
            foreground = null
            setBgDrawable(null)
            setSolidBackground(Color.WHITE)
            setCornerRadius(CornerRadiusConfig.all(16f))
            addShadow(
                ShadowConfig(
                    type = ShadowType.DROP,
                    offsetY = 4f,
                    blurRadius = 12f,
                    color = 0x40000000.toInt()
                )
            )
        }
        switchRipple.isChecked = false
    }

    override fun onDestroyView() {
        animator?.cancel()
        super.onDestroyView()
    }
}
