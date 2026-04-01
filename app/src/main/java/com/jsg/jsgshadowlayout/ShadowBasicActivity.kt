package com.jsg.jsgshadowlayout

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.alpha
import androidx.core.graphics.blue
import androidx.core.graphics.green
import androidx.core.graphics.red
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType

class ShadowBasicActivity : AppCompatActivity() {

    private lateinit var previewShadow: JSGShadowLayout

    private var shadowType = ShadowType.DROP
    private var shadowColor = 0x80000000.toInt()
    private var alphaPercent = 50

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shadow_basic)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        previewShadow = findViewById(R.id.previewShadow)
        // Add initial shadow
        previewShadow.addShadow(ShadowConfig(
            type = ShadowType.DROP,
            blurRadius = 12f * resources.displayMetrics.density,
            offsetY = 4f * resources.displayMetrics.density,
            color = shadowColor
        ))

        setupTypeToggle()
        setupSliders()
        setupColorChips()
        setupEnabledSwitch()
        updateLabels()
    }

    private fun setupTypeToggle() {
        val toggle = findViewById<MaterialButtonToggleGroup>(R.id.shadowTypeToggle)
        toggle.check(R.id.btnDrop)
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                shadowType = if (checkedId == R.id.btnDrop) ShadowType.DROP else ShadowType.INNER
                updateShadow()
            }
        }
    }

    private fun setupSliders() {
        val sliderOffsetX = findViewById<Slider>(R.id.sliderOffsetX)
        val sliderOffsetY = findViewById<Slider>(R.id.sliderOffsetY)
        val sliderBlur = findViewById<Slider>(R.id.sliderBlur)
        val sliderSpread = findViewById<Slider>(R.id.sliderSpread)
        val sliderAlpha = findViewById<Slider>(R.id.sliderAlpha)

        val listener = Slider.OnChangeListener { _, _, _ ->
            updateLabels()
            updateShadow()
        }
        sliderOffsetX.addOnChangeListener(listener)
        sliderOffsetY.addOnChangeListener(listener)
        sliderBlur.addOnChangeListener(listener)
        sliderSpread.addOnChangeListener(listener)
        sliderAlpha.addOnChangeListener(listener)
        sliderAlpha.addOnChangeListener { _, value, _ ->
            alphaPercent = value.toInt()
            shadowColor = Color.argb(
                (alphaPercent * 255 / 100),
                shadowColor.red,
                shadowColor.green,
                shadowColor.blue
            )
        }
    }

    private fun setupColorChips() {
        val colors = mapOf(
            R.id.colorBlack to 0x000000,
            R.id.colorGray to 0x333333,
            R.id.colorBlue to 0x2196F3,
            R.id.colorRed to 0xF44336,
            R.id.colorPurple to 0x9C27B0
        )
        colors.forEach { (viewId, rgb) ->
            findViewById<View>(viewId).setOnClickListener {
                shadowColor = Color.argb(alphaPercent * 255 / 100, Color.red(rgb), Color.green(rgb), Color.blue(rgb))
                updateShadow()
            }
        }
    }

    private fun setupEnabledSwitch() {
        findViewById<SwitchMaterial>(R.id.switchEnabled).setOnCheckedChangeListener { _, _ ->
            updateShadow()
        }
    }

    private fun updateLabels() {
        val dp = resources.displayMetrics.density
        val offsetX = findViewById<Slider>(R.id.sliderOffsetX).value.toInt()
        val offsetY = findViewById<Slider>(R.id.sliderOffsetY).value.toInt()
        val blur = findViewById<Slider>(R.id.sliderBlur).value.toInt()
        val spread = findViewById<Slider>(R.id.sliderSpread).value.toInt()
        val alpha = findViewById<Slider>(R.id.sliderAlpha).value.toInt()

        findViewById<TextView>(R.id.labelOffsetX).text = getString(R.string.label_offset_x, offsetX)
        findViewById<TextView>(R.id.labelOffsetY).text = getString(R.string.label_offset_y, offsetY)
        findViewById<TextView>(R.id.labelBlur).text = getString(R.string.label_blur_radius, blur)
        findViewById<TextView>(R.id.labelSpread).text = getString(R.string.label_spread_radius, spread)
        findViewById<TextView>(R.id.labelAlpha).text = getString(R.string.label_alpha, alpha)
    }

    private fun updateShadow() {
        val dp = resources.displayMetrics.density
        val config = ShadowConfig(
            type = shadowType,
            offsetX = findViewById<Slider>(R.id.sliderOffsetX).value * dp,
            offsetY = findViewById<Slider>(R.id.sliderOffsetY).value * dp,
            blurRadius = findViewById<Slider>(R.id.sliderBlur).value * dp,
            spreadRadius = findViewById<Slider>(R.id.sliderSpread).value * dp,
            color = shadowColor,
            enabled = findViewById<SwitchMaterial>(R.id.switchEnabled).isChecked
        )
        if (previewShadow.getShadowCount() == 0) {
            previewShadow.addShadow(config)
        } else {
            previewShadow.updateShadow(0, config)
        }
    }
}
