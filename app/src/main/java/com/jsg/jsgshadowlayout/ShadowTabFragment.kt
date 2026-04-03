package com.jsg.jsgshadowlayout

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType
import com.jsg.shadowlayout.render.SglBlendMode

class ShadowTabFragment : Fragment(R.layout.fragment_shadow) {

    private val shadowLayout: JSGShadowLayout
        get() = (requireActivity() as MainActivity).previewShadowLayout

    private var currentIndex = 0
    private var isUpdatingUI = false

    private lateinit var tvShadowCount: TextView
    private lateinit var shadowSelector: View
    private lateinit var tvCurrentShadow: TextView
    private lateinit var configGroup: View
    private lateinit var rgShadowType: RadioGroup
    private lateinit var switchEnabled: SwitchMaterial
    private lateinit var seekOffsetX: SeekBar
    private lateinit var seekOffsetY: SeekBar
    private lateinit var seekBlur: SeekBar
    private lateinit var seekSpread: SeekBar
    private lateinit var labelOffsetX: TextView
    private lateinit var labelOffsetY: TextView
    private lateinit var labelBlur: TextView
    private lateinit var labelSpread: TextView
    private lateinit var colorRow: LinearLayout
    private lateinit var seekAlpha: SeekBar
    private lateinit var labelAlpha: TextView
    private lateinit var spinnerBlendMode: Spinner

    private var selectedColor = 0x80000000.toInt()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvShadowCount = view.findViewById(R.id.tvShadowCount)
        shadowSelector = view.findViewById(R.id.shadowSelector)
        tvCurrentShadow = view.findViewById(R.id.tvCurrentShadow)
        configGroup = view.findViewById(R.id.configGroup)
        rgShadowType = view.findViewById(R.id.rgShadowType)
        switchEnabled = view.findViewById(R.id.switchEnabled)
        seekOffsetX = view.findViewById(R.id.seekOffsetX)
        seekOffsetY = view.findViewById(R.id.seekOffsetY)
        seekBlur = view.findViewById(R.id.seekBlur)
        seekSpread = view.findViewById(R.id.seekSpread)
        labelOffsetX = view.findViewById(R.id.labelOffsetX)
        labelOffsetY = view.findViewById(R.id.labelOffsetY)
        labelBlur = view.findViewById(R.id.labelBlur)
        labelSpread = view.findViewById(R.id.labelSpread)
        colorRow = view.findViewById(R.id.colorRow)
        seekAlpha = view.findViewById(R.id.seekAlpha)
        labelAlpha = view.findViewById(R.id.labelAlpha)
        spinnerBlendMode = view.findViewById(R.id.spinnerBlendMode)

        setupBlendModeSpinner()
        setupColorRow()
        setupListeners(view)
        refreshUI()
    }

    private fun setupBlendModeSpinner() {
        val modes = SglBlendMode.entries.map { it.name }
        spinnerBlendMode.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, modes)
    }

    private fun setupColorRow() {
        ColorPalette.createColorRow(requireContext(), colorRow, ColorPalette.SHADOW_COLORS, selectedColor) { color ->
            selectedColor = color
            applyCurrentShadow()
        }
    }

    private fun setupListeners(view: View) {
        view.findViewById<Button>(R.id.btnAddShadow).setOnClickListener {
            shadowLayout.addShadow(ShadowConfig(color = selectedColor, blurRadius = 12f, offsetY = 4f))
            currentIndex = shadowLayout.getShadowCount() - 1
            refreshUI()
        }

        view.findViewById<Button>(R.id.btnRemoveShadow).setOnClickListener {
            if (shadowLayout.getShadowCount() > 0) {
                shadowLayout.removeShadow(currentIndex)
                currentIndex = (currentIndex - 1).coerceAtLeast(0)
                refreshUI()
            }
        }

        view.findViewById<Button>(R.id.btnPrevShadow).setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                refreshUI()
            }
        }

        view.findViewById<Button>(R.id.btnNextShadow).setOnClickListener {
            if (currentIndex < shadowLayout.getShadowCount() - 1) {
                currentIndex++
                refreshUI()
            }
        }

        rgShadowType.setOnCheckedChangeListener { _, _ ->
            if (!isUpdatingUI) applyCurrentShadow()
        }

        switchEnabled.setOnCheckedChangeListener { _, _ ->
            if (!isUpdatingUI) applyCurrentShadow()
        }

        val seekListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser || isUpdatingUI) return
                updateLabels()
                applyCurrentShadow()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        }
        seekOffsetX.setOnSeekBarChangeListener(seekListener)
        seekOffsetY.setOnSeekBarChangeListener(seekListener)
        seekBlur.setOnSeekBarChangeListener(seekListener)
        seekSpread.setOnSeekBarChangeListener(seekListener)
        seekAlpha.setOnSeekBarChangeListener(seekListener)

        spinnerBlendMode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                if (!isUpdatingUI) applyCurrentShadow()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun refreshUI() {
        isUpdatingUI = true
        val count = shadowLayout.getShadowCount()
        tvShadowCount.text = "Shadows: $count"
        shadowSelector.visibility = if (count > 1) View.VISIBLE else View.GONE
        configGroup.visibility = if (count > 0) View.VISIBLE else View.GONE

        if (count > 0) {
            currentIndex = currentIndex.coerceIn(0, count - 1)
            tvCurrentShadow.text = "Shadow ${currentIndex + 1}/$count"
            val shadow = shadowLayout.getShadows()[currentIndex]

            rgShadowType.check(if (shadow.type == ShadowType.DROP) R.id.rbDrop else R.id.rbInner)
            switchEnabled.isChecked = shadow.enabled
            seekOffsetX.progress = (shadow.offsetX + 100).toInt().coerceIn(0, 200)
            seekOffsetY.progress = (shadow.offsetY + 100).toInt().coerceIn(0, 200)
            seekBlur.progress = shadow.blurRadius.toInt().coerceIn(0, 128)
            seekSpread.progress = (shadow.spreadRadius + 50).toInt().coerceIn(0, 100)
            selectedColor = shadow.color or 0xFF000000.toInt() // base color without alpha
            seekAlpha.progress = Color.alpha(shadow.color)
            ColorPalette.createColorRow(requireContext(), colorRow, ColorPalette.SHADOW_COLORS, selectedColor) { color ->
                selectedColor = color
                applyCurrentShadow()
            }
            spinnerBlendMode.setSelection(shadow.blendMode.ordinal)
        }
        updateLabels()
        isUpdatingUI = false
    }

    private fun updateLabels() {
        val ox = seekOffsetX.progress - 100
        val oy = seekOffsetY.progress - 100
        val blur = seekBlur.progress
        val spread = seekSpread.progress - 50
        val alphaPercent = (seekAlpha.progress * 100) / 255
        labelOffsetX.text = "Offset X: $ox"
        labelOffsetY.text = "Offset Y: $oy"
        labelBlur.text = "Blur: $blur"
        labelSpread.text = "Spread: $spread"
        labelAlpha.text = "Alpha: $alphaPercent%"
    }

    private fun getColorWithAlpha(): Int {
        val alpha = seekAlpha.progress
        return (selectedColor and 0x00FFFFFF) or (alpha shl 24)
    }

    private fun applyCurrentShadow() {
        if (shadowLayout.getShadowCount() == 0) return
        val config = ShadowConfig(
            type = if (rgShadowType.checkedRadioButtonId == R.id.rbDrop) ShadowType.DROP else ShadowType.INNER,
            offsetX = (seekOffsetX.progress - 100).toFloat(),
            offsetY = (seekOffsetY.progress - 100).toFloat(),
            blurRadius = seekBlur.progress.toFloat(),
            spreadRadius = (seekSpread.progress - 50).toFloat(),
            color = getColorWithAlpha(),
            enabled = switchEnabled.isChecked,
            blendMode = SglBlendMode.entries[spinnerBlendMode.selectedItemPosition]
        )
        shadowLayout.updateShadow(currentIndex, config)
    }
}
