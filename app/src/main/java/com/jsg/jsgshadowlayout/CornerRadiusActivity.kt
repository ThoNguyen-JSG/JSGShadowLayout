package com.jsg.jsgshadowlayout

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.CornerRadiusConfig

class CornerRadiusActivity : AppCompatActivity() {

    private lateinit var previewNoSmoothing: JSGShadowLayout
    private lateinit var previewWithSmoothing: JSGShadowLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_corner_radius)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        previewNoSmoothing = findViewById(R.id.previewNoSmoothing)
        previewWithSmoothing = findViewById(R.id.previewWithSmoothing)

        setupUniformToggle()
        setupSliders()
        updateLabels()
        updateCorners()
    }

    private fun setupUniformToggle() {
        val switchUniform = findViewById<SwitchMaterial>(R.id.switchUniform)
        val uniformSlider = findViewById<View>(R.id.sliderUniformRadius)
        val uniformLabel = findViewById<View>(R.id.labelUniformRadius)
        val perCorner = findViewById<View>(R.id.perCornerControls)

        switchUniform.setOnCheckedChangeListener { _, isChecked ->
            uniformSlider.visibility = if (isChecked) View.VISIBLE else View.GONE
            uniformLabel.visibility = if (isChecked) View.VISIBLE else View.GONE
            perCorner.visibility = if (isChecked) View.GONE else View.VISIBLE
            updateCorners()
        }
    }

    private fun setupSliders() {
        val listener = Slider.OnChangeListener { _, _, _ ->
            updateLabels()
            updateCorners()
        }
        listOf(
            R.id.sliderUniformRadius,
            R.id.sliderTopLeft, R.id.sliderTopRight,
            R.id.sliderBottomRight, R.id.sliderBottomLeft,
            R.id.sliderSmoothing
        ).forEach { id -> findViewById<Slider>(id).addOnChangeListener(listener) }
    }

    private fun updateCorners() {
        val dp = resources.displayMetrics.density
        val smoothing = findViewById<Slider>(R.id.sliderSmoothing).value
        val isUniform = findViewById<SwitchMaterial>(R.id.switchUniform).isChecked

        val (tl, tr, br, bl) = if (isUniform) {
            val r = findViewById<Slider>(R.id.sliderUniformRadius).value * dp
            listOf(r, r, r, r)
        } else {
            listOf(
                findViewById<Slider>(R.id.sliderTopLeft).value * dp,
                findViewById<Slider>(R.id.sliderTopRight).value * dp,
                findViewById<Slider>(R.id.sliderBottomRight).value * dp,
                findViewById<Slider>(R.id.sliderBottomLeft).value * dp
            )
        }

        previewNoSmoothing.setCornerRadius(CornerRadiusConfig(tl, tr, br, bl, 0f))
        previewWithSmoothing.setCornerRadius(CornerRadiusConfig(tl, tr, br, bl, smoothing))

        findViewById<TextView>(R.id.previewSmoothingLabel).text = "smooth=%.2f".format(smoothing)
    }

    private fun updateLabels() {
        val uniform = findViewById<Slider>(R.id.sliderUniformRadius).value.toInt()
        val smoothing = findViewById<Slider>(R.id.sliderSmoothing).value

        findViewById<TextView>(R.id.labelUniformRadius).text = getString(R.string.label_corner_radius, uniform)
        findViewById<TextView>(R.id.labelSmoothing).text = getString(R.string.label_smoothing, smoothing)

        findViewById<TextView>(R.id.labelTopLeft).text = getString(R.string.label_top_left, findViewById<Slider>(R.id.sliderTopLeft).value.toInt())
        findViewById<TextView>(R.id.labelTopRight).text = getString(R.string.label_top_right, findViewById<Slider>(R.id.sliderTopRight).value.toInt())
        findViewById<TextView>(R.id.labelBottomRight).text = getString(R.string.label_bottom_right, findViewById<Slider>(R.id.sliderBottomRight).value.toInt())
        findViewById<TextView>(R.id.labelBottomLeft).text = getString(R.string.label_bottom_left, findViewById<Slider>(R.id.sliderBottomLeft).value.toInt())
    }
}
