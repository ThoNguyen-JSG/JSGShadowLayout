package com.jsg.jsgshadowlayout

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.slider.Slider
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType

class GradientActivity : AppCompatActivity() {

    private lateinit var previewGradient: JSGShadowLayout
    private var gradientType = GradientType.LINEAR
    private var startColor = 0xFFFF6B35.toInt()
    private var endColor = 0xFFF7C59F.toInt()

    private val colorPalette = intArrayOf(
        0xFFF44336.toInt(), 0xFFFF6B35.toInt(), 0xFFFFEB3B.toInt(),
        0xFF4CAF50.toInt(), 0xFF2196F3.toInt(), 0xFF9C27B0.toInt(),
        0xFFFFFFFF.toInt(), 0xFFE0E0E0.toInt(), 0xFF2C3E50.toInt(),
        0xFF1A1A2E.toInt(), 0xFFE8D5B7.toInt(), 0xFF00BCD4.toInt()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gradient)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        previewGradient = findViewById(R.id.previewGradient)

        // Setup sweep rainbow preset (needs 4 colors, can't be done in XML)
        findViewById<JSGShadowLayout>(R.id.presetSweepRainbow).setGradient(
            GradientConfig(
                type = GradientType.SWEEP,
                colors = listOf(0xFFF44336.toInt(), 0xFFFFEB3B.toInt(), 0xFF4CAF50.toInt(), 0xFF2196F3.toInt(), 0xFFF44336.toInt())
            )
        )

        setupColorRows()
        setupTypeToggle()
        setupSliders()
        updateGradient()
        updateLabels()
    }

    private fun setupColorRows() {
        val startRow = findViewById<LinearLayout>(R.id.startColorRow)
        val endRow = findViewById<LinearLayout>(R.id.endColorRow)
        val size = (36 * resources.displayMetrics.density).toInt()
        val margin = (6 * resources.displayMetrics.density).toInt()

        colorPalette.forEach { color ->
            startRow.addView(createColorChip(color, size, margin) {
                startColor = color
                updateGradient()
            })
            endRow.addView(createColorChip(color, size, margin) {
                endColor = color
                updateGradient()
            })
        }
    }

    private fun createColorChip(color: Int, size: Int, margin: Int, onClick: () -> Unit): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = margin }
            setBackgroundColor(color)
            setOnClickListener { onClick() }
        }
    }

    private fun setupTypeToggle() {
        val toggle = findViewById<MaterialButtonToggleGroup>(R.id.gradientTypeToggle)
        toggle.check(R.id.btnLinear)
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                gradientType = when (checkedId) {
                    R.id.btnLinear -> GradientType.LINEAR
                    R.id.btnRadial -> GradientType.RADIAL
                    R.id.btnSweep -> GradientType.SWEEP
                    R.id.btnDiamond -> GradientType.DIAMOND
                    else -> GradientType.LINEAR
                }
                val linearControls = findViewById<View>(R.id.linearControls)
                val radialControls = findViewById<View>(R.id.radialControls)
                linearControls.visibility = if (gradientType == GradientType.LINEAR) View.VISIBLE else View.GONE
                radialControls.visibility = if (gradientType != GradientType.LINEAR) View.VISIBLE else View.GONE
                updateGradient()
            }
        }
    }

    private fun setupSliders() {
        val listener = Slider.OnChangeListener { _, _, _ ->
            updateLabels()
            updateGradient()
        }
        listOf(
            R.id.sliderAngle, R.id.sliderCenterX, R.id.sliderCenterY,
            R.id.sliderRadiusX, R.id.sliderRadiusY, R.id.sliderRotation,
            R.id.sliderOpacity
        ).forEach { id -> findViewById<Slider>(id).addOnChangeListener(listener) }
    }

    private fun updateGradient() {
        val config = when (gradientType) {
            GradientType.LINEAR -> GradientConfig(
                type = GradientType.LINEAR,
                colors = listOf(startColor, endColor),
                angle = findViewById<Slider>(R.id.sliderAngle).value,
                opacity = findViewById<Slider>(R.id.sliderOpacity).value
            )
            else -> GradientConfig(
                type = gradientType,
                colors = listOf(startColor, endColor),
                centerX = findViewById<Slider>(R.id.sliderCenterX).value,
                centerY = findViewById<Slider>(R.id.sliderCenterY).value,
                radiusX = findViewById<Slider>(R.id.sliderRadiusX).value,
                radiusY = findViewById<Slider>(R.id.sliderRadiusY).value,
                rotation = findViewById<Slider>(R.id.sliderRotation).value,
                opacity = findViewById<Slider>(R.id.sliderOpacity).value
            )
        }
        previewGradient.setGradient(config)
    }

    private fun updateLabels() {
        findViewById<TextView>(R.id.labelAngle).text = getString(R.string.label_angle, findViewById<Slider>(R.id.sliderAngle).value.toInt())
        findViewById<TextView>(R.id.labelCenterX).text = getString(R.string.label_center_x, findViewById<Slider>(R.id.sliderCenterX).value)
        findViewById<TextView>(R.id.labelCenterY).text = getString(R.string.label_center_y, findViewById<Slider>(R.id.sliderCenterY).value)
        findViewById<TextView>(R.id.labelRadiusX).text = getString(R.string.label_radius_x, findViewById<Slider>(R.id.sliderRadiusX).value)
        findViewById<TextView>(R.id.labelRadiusY).text = getString(R.string.label_radius_y, findViewById<Slider>(R.id.sliderRadiusY).value)
        findViewById<TextView>(R.id.labelRotation).text = getString(R.string.label_rotation, findViewById<Slider>(R.id.sliderRotation).value.toInt())
        findViewById<TextView>(R.id.labelOpacity).text = getString(R.string.label_opacity, findViewById<Slider>(R.id.sliderOpacity).value)
    }
}
