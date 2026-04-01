package com.jsg.jsgshadowlayout

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.slider.Slider
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType
import com.jsg.shadowlayout.render.SglBlendMode

class ShadowAdvancedActivity : AppCompatActivity() {

    private lateinit var previewShadow: JSGShadowLayout
    private val shadowConfigs = mutableListOf(
        ShadowConfig(type = ShadowType.DROP, blurRadius = 30f, offsetY = 10f, color = 0x40000000),
        ShadowConfig(type = ShadowType.DROP, blurRadius = 8f, offsetX = 10f, offsetY = 5f, color = 0x50000000)
    )
    private var activeLayer = 0
    private val blendModes = SglBlendMode.entries.toTypedArray()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shadow_advanced)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        previewShadow = findViewById(R.id.previewShadow)
        previewShadow.setShadows(shadowConfigs)

        setupLayerToggle()
        setupTypeToggle()
        setupSliders()
        setupBlendModeSpinner()
        setupActionButtons()
        updateLabels()
        updateShadowCount()
    }

    private fun setupLayerToggle() {
        val toggle = findViewById<MaterialButtonToggleGroup>(R.id.layerToggle)
        toggle.check(R.id.btnLayer1)
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                activeLayer = if (checkedId == R.id.btnLayer1) 0 else 1
                loadLayerToControls()
            }
        }
    }

    private fun setupTypeToggle() {
        val toggle = findViewById<MaterialButtonToggleGroup>(R.id.shadowTypeToggle)
        toggle.check(R.id.btnDrop)
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked && activeLayer < shadowConfigs.size) {
                val type = if (checkedId == R.id.btnDrop) ShadowType.DROP else ShadowType.INNER
                shadowConfigs[activeLayer] = shadowConfigs[activeLayer].copy(type = type)
                applyShadows()
            }
        }
    }

    private fun setupSliders() {
        val listener = Slider.OnChangeListener { _, _, _ ->
            updateLabels()
            updateActiveLayerFromControls()
        }
        findViewById<Slider>(R.id.sliderOffsetX).addOnChangeListener(listener)
        findViewById<Slider>(R.id.sliderOffsetY).addOnChangeListener(listener)
        findViewById<Slider>(R.id.sliderBlur).addOnChangeListener(listener)
        findViewById<Slider>(R.id.sliderSpread).addOnChangeListener(listener)
    }

    private fun setupBlendModeSpinner() {
        val spinner = findViewById<Spinner>(R.id.spinnerBlendMode)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, blendModes.map { it.name })
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        spinner.setSelection(0)
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, pos: Int, id: Long) {
                if (activeLayer < shadowConfigs.size) {
                    shadowConfigs[activeLayer] = shadowConfigs[activeLayer].copy(blendMode = blendModes[pos])
                    applyShadows()
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun setupActionButtons() {
        findViewById<android.view.View>(R.id.btnAddShadow).setOnClickListener {
            val dp = resources.displayMetrics.density
            shadowConfigs.add(ShadowConfig(
                type = ShadowType.DROP,
                blurRadius = 12f * dp,
                offsetY = 4f * dp,
                color = (0xFF000000 or ((Math.random() * 0xFFFFFF).toLong())).toInt()
            ))
            applyShadows()
            updateShadowCount()
        }
        findViewById<android.view.View>(R.id.btnRemoveShadow).setOnClickListener {
            if (shadowConfigs.isNotEmpty()) {
                shadowConfigs.removeAt(shadowConfigs.lastIndex)
                if (activeLayer >= shadowConfigs.size) activeLayer = (shadowConfigs.size - 1).coerceAtLeast(0)
                applyShadows()
                updateShadowCount()
            }
        }
        findViewById<android.view.View>(R.id.btnClearAll).setOnClickListener {
            shadowConfigs.clear()
            activeLayer = 0
            applyShadows()
            updateShadowCount()
        }
    }

    private fun loadLayerToControls() {
        if (activeLayer >= shadowConfigs.size) return
        val config = shadowConfigs[activeLayer]
        val dp = resources.displayMetrics.density
        findViewById<Slider>(R.id.sliderOffsetX).value = (config.offsetX / dp).coerceIn(-50f, 50f)
        findViewById<Slider>(R.id.sliderOffsetY).value = (config.offsetY / dp).coerceIn(-50f, 50f)
        findViewById<Slider>(R.id.sliderBlur).value = (config.blurRadius / dp).coerceIn(0f, 128f)
        findViewById<Slider>(R.id.sliderSpread).value = (config.spreadRadius / dp).coerceIn(-20f, 50f)
        val typeToggle = findViewById<MaterialButtonToggleGroup>(R.id.shadowTypeToggle)
        typeToggle.check(if (config.type == ShadowType.DROP) R.id.btnDrop else R.id.btnInner)
        val blendIndex = blendModes.indexOf(config.blendMode)
        findViewById<Spinner>(R.id.spinnerBlendMode).setSelection(blendIndex.coerceAtLeast(0))
        updateLabels()
    }

    private fun updateActiveLayerFromControls() {
        if (activeLayer >= shadowConfigs.size) return
        val dp = resources.displayMetrics.density
        shadowConfigs[activeLayer] = shadowConfigs[activeLayer].copy(
            offsetX = findViewById<Slider>(R.id.sliderOffsetX).value * dp,
            offsetY = findViewById<Slider>(R.id.sliderOffsetY).value * dp,
            blurRadius = findViewById<Slider>(R.id.sliderBlur).value * dp,
            spreadRadius = findViewById<Slider>(R.id.sliderSpread).value * dp
        )
        applyShadows()
    }

    private fun applyShadows() {
        previewShadow.setShadows(shadowConfigs)
    }

    private fun updateLabels() {
        val offsetX = findViewById<Slider>(R.id.sliderOffsetX).value.toInt()
        val offsetY = findViewById<Slider>(R.id.sliderOffsetY).value.toInt()
        val blur = findViewById<Slider>(R.id.sliderBlur).value.toInt()
        val spread = findViewById<Slider>(R.id.sliderSpread).value.toInt()
        findViewById<TextView>(R.id.labelOffsetX).text = getString(R.string.label_offset_x, offsetX)
        findViewById<TextView>(R.id.labelOffsetY).text = getString(R.string.label_offset_y, offsetY)
        findViewById<TextView>(R.id.labelBlur).text = getString(R.string.label_blur_radius, blur)
        findViewById<TextView>(R.id.labelSpread).text = getString(R.string.label_spread_radius, spread)
    }

    private fun updateShadowCount() {
        findViewById<TextView>(R.id.labelShadowCount).text = getString(R.string.label_shadow_count, shadowConfigs.size)
    }
}
