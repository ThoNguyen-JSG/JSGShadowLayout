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

class BackgroundActivity : AppCompatActivity() {

    private lateinit var previewBg: JSGShadowLayout
    private var gradStartColor = 0xFF2196F3.toInt()
    private var gradEndColor = 0xFF9C27B0.toInt()

    private val solidColors = intArrayOf(
        0xFF2196F3.toInt(), 0xFF4CAF50.toInt(), 0xFFFF9800.toInt(), 0xFFF44336.toInt(),
        0xFF9C27B0.toInt(), 0xFF009688.toInt(), 0xFFE91E63.toInt(), 0xFFFFC107.toInt()
    )

    private val gradColors = intArrayOf(
        0xFFF44336.toInt(), 0xFFFF6B35.toInt(), 0xFFFFEB3B.toInt(),
        0xFF4CAF50.toInt(), 0xFF2196F3.toInt(), 0xFF9C27B0.toInt()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_background)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        previewBg = findViewById(R.id.previewBg)

        // Setup drawable presets (code-only)
        findViewById<JSGShadowLayout>(R.id.presetDrawable).setBgDrawableRes(R.drawable.sample_landscape)
        findViewById<JSGShadowLayout>(R.id.presetGradientOverDrawable).apply {
            setBgDrawableRes(R.drawable.sample_landscape)
            // Note: setBgDrawable clears gradients, so we add gradient overlay manually after
            // For this demo, we show the drawable; a true overlay would need custom rendering
        }

        setupBgTypeToggle()
        setupSolidColorRow()
        setupGradientColorRows()
        setupDrawableButtons()
        setupCornerSlider()
        updateCornerLabel()
    }

    private fun setupBgTypeToggle() {
        val toggle = findViewById<MaterialButtonToggleGroup>(R.id.bgTypeToggle)
        toggle.check(R.id.btnSolid)
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                val solidRow = findViewById<View>(R.id.solidColorRow)
                val gradControls = findViewById<View>(R.id.gradientControls)
                val drawableControls = findViewById<View>(R.id.drawableControls)
                solidRow.visibility = View.GONE
                gradControls.visibility = View.GONE
                drawableControls.visibility = View.GONE
                when (checkedId) {
                    R.id.btnSolid -> {
                        solidRow.visibility = View.VISIBLE
                        previewBg.setSolidBackground(0xFF2196F3.toInt())
                    }
                    R.id.btnGradient -> {
                        gradControls.visibility = View.VISIBLE
                        applyGradient()
                    }
                    R.id.btnDrawable -> {
                        drawableControls.visibility = View.VISIBLE
                        previewBg.setBgDrawableRes(R.drawable.sample_landscape)
                    }
                }
            }
        }
    }

    private fun setupSolidColorRow() {
        val row = findViewById<LinearLayout>(R.id.solidColorRow)
        val size = (36 * resources.displayMetrics.density).toInt()
        val margin = (6 * resources.displayMetrics.density).toInt()
        solidColors.forEach { color ->
            row.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = margin }
                setBackgroundColor(color)
                setOnClickListener {
                    previewBg.setSolidBackground(color)
                }
            })
        }
    }

    private fun setupGradientColorRows() {
        val startRow = findViewById<LinearLayout>(R.id.gradStartColorRow)
        val endRow = findViewById<LinearLayout>(R.id.gradEndColorRow)
        val size = (36 * resources.displayMetrics.density).toInt()
        val margin = (6 * resources.displayMetrics.density).toInt()
        gradColors.forEach { color ->
            startRow.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = margin }
                setBackgroundColor(color)
                setOnClickListener { gradStartColor = color; applyGradient() }
            })
            endRow.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = margin }
                setBackgroundColor(color)
                setOnClickListener { gradEndColor = color; applyGradient() }
            })
        }
    }

    private fun setupDrawableButtons() {
        findViewById<View>(R.id.btnLandscape).setOnClickListener {
            previewBg.setBgDrawableRes(R.drawable.sample_landscape)
        }
        findViewById<View>(R.id.btnAvatar).setOnClickListener {
            previewBg.setBgDrawableRes(R.drawable.sample_avatar)
        }
    }

    private fun setupCornerSlider() {
        findViewById<Slider>(R.id.sliderCorner).addOnChangeListener { _, value, _ ->
            val dp = resources.displayMetrics.density
            previewBg.setCornerRadius(value * dp)
            updateCornerLabel()
        }
    }

    private fun applyGradient() {
        previewBg.setGradient(GradientConfig(
            type = GradientType.LINEAR,
            colors = listOf(gradStartColor, gradEndColor)
        ))
    }

    private fun updateCornerLabel() {
        val value = findViewById<Slider>(R.id.sliderCorner).value.toInt()
        findViewById<TextView>(R.id.labelCorner).text = getString(R.string.label_corner_radius, value)
    }
}
