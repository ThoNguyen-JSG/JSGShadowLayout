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
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType
import com.jsg.shadowlayout.render.SglBlendMode

class GradientTabFragment : Fragment(R.layout.fragment_gradient) {

    private val shadowLayout: JSGShadowLayout
        get() = (requireActivity() as MainActivity).previewShadowLayout

    private var currentIndex = 0
    private var isUpdatingUI = false

    private lateinit var tvGradientCount: TextView
    private lateinit var gradientSelector: View
    private lateinit var tvCurrentGradient: TextView
    private lateinit var configGroup: View
    private lateinit var rgGradientType: RadioGroup
    private lateinit var startColorRow: LinearLayout
    private lateinit var endColorRow: LinearLayout
    private lateinit var seekAngle: SeekBar
    private lateinit var seekCenterX: SeekBar
    private lateinit var seekCenterY: SeekBar
    private lateinit var seekRadiusX: SeekBar
    private lateinit var seekRadiusY: SeekBar
    private lateinit var seekRotation: SeekBar
    private lateinit var seekOpacity: SeekBar
    private lateinit var labelAngle: TextView
    private lateinit var labelCenterX: TextView
    private lateinit var labelCenterY: TextView
    private lateinit var labelRadiusX: TextView
    private lateinit var labelRadiusY: TextView
    private lateinit var labelRotation: TextView
    private lateinit var labelOpacity: TextView
    private lateinit var spinnerBlendMode: Spinner
    private lateinit var seekStartAlpha: SeekBar
    private lateinit var seekEndAlpha: SeekBar
    private lateinit var labelStartAlpha: TextView
    private lateinit var labelEndAlpha: TextView
    private lateinit var solidColorRow: LinearLayout
    private lateinit var seekSolidAlpha: SeekBar
    private lateinit var labelSolidAlpha: TextView
    private lateinit var switchDrawable: SwitchMaterial

    private var selectedStartColor = 0xFFF44336.toInt()
    private var selectedEndColor = 0xFF2196F3.toInt()
    private var selectedSolidColor = Color.WHITE

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvGradientCount = view.findViewById(R.id.tvGradientCount)
        gradientSelector = view.findViewById(R.id.gradientSelector)
        tvCurrentGradient = view.findViewById(R.id.tvCurrentGradient)
        configGroup = view.findViewById(R.id.configGroup)
        rgGradientType = view.findViewById(R.id.rgGradientType)
        startColorRow = view.findViewById(R.id.startColorRow)
        endColorRow = view.findViewById(R.id.endColorRow)
        seekAngle = view.findViewById(R.id.seekAngle)
        seekCenterX = view.findViewById(R.id.seekCenterX)
        seekCenterY = view.findViewById(R.id.seekCenterY)
        seekRadiusX = view.findViewById(R.id.seekRadiusX)
        seekRadiusY = view.findViewById(R.id.seekRadiusY)
        seekRotation = view.findViewById(R.id.seekRotation)
        seekOpacity = view.findViewById(R.id.seekOpacity)
        labelAngle = view.findViewById(R.id.labelAngle)
        labelCenterX = view.findViewById(R.id.labelCenterX)
        labelCenterY = view.findViewById(R.id.labelCenterY)
        labelRadiusX = view.findViewById(R.id.labelRadiusX)
        labelRadiusY = view.findViewById(R.id.labelRadiusY)
        labelRotation = view.findViewById(R.id.labelRotation)
        labelOpacity = view.findViewById(R.id.labelOpacity)
        spinnerBlendMode = view.findViewById(R.id.spinnerBlendMode)

        seekStartAlpha = view.findViewById(R.id.seekStartAlpha)
        seekEndAlpha = view.findViewById(R.id.seekEndAlpha)
        labelStartAlpha = view.findViewById(R.id.labelStartAlpha)
        labelEndAlpha = view.findViewById(R.id.labelEndAlpha)
        solidColorRow = view.findViewById(R.id.solidColorRow)
        seekSolidAlpha = view.findViewById(R.id.seekSolidAlpha)
        labelSolidAlpha = view.findViewById(R.id.labelSolidAlpha)
        switchDrawable = view.findViewById(R.id.switchDrawable)

        setupBlendModeSpinner()
        setupSolidColorRow()
        setupColorRows()
        setupListeners(view)
        refreshUI()
    }

    private fun setupBlendModeSpinner() {
        val modes = SglBlendMode.entries.map { it.name }
        spinnerBlendMode.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, modes)
    }

    private fun setupColorRows() {
        ColorPalette.createColorRow(requireContext(), startColorRow, ColorPalette.GRADIENT_COLORS, selectedStartColor) { color ->
            selectedStartColor = color
            applyCurrentGradient()
        }
        ColorPalette.createColorRow(requireContext(), endColorRow, ColorPalette.GRADIENT_COLORS, selectedEndColor) { color ->
            selectedEndColor = color
            applyCurrentGradient()
        }
    }

    private fun getSolidColorWithAlpha(): Int {
        return (selectedSolidColor and 0x00FFFFFF) or (seekSolidAlpha.progress shl 24)
    }

    private fun applySolidColor() {
        shadowLayout.setSolidBackground(getSolidColorWithAlpha())
    }

    private fun setupSolidColorRow() {
        ColorPalette.createColorRow(requireContext(), solidColorRow, ColorPalette.SOLID_COLORS, selectedSolidColor) { color ->
            selectedSolidColor = color
            applySolidColor()
        }
    }

    private fun setupListeners(view: View) {
        seekSolidAlpha.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser) return
                labelSolidAlpha.text = "Alpha: ${progress * 100 / 255}%"
                applySolidColor()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })

        view.findViewById<Button>(R.id.btnClearSolid).setOnClickListener {
            shadowLayout.setSolidBackground(Color.TRANSPARENT)
            selectedSolidColor = Color.TRANSPARENT
            seekSolidAlpha.progress = 0
            labelSolidAlpha.text = "Alpha: 0%"
            setupSolidColorRow()
        }

        switchDrawable.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                shadowLayout.setBgDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.sample_bg))
            } else {
                shadowLayout.setBgDrawable(null)
            }
        }

        view.findViewById<Button>(R.id.btnAddGradient).setOnClickListener {
            shadowLayout.addGradient(
                GradientConfig(
                    type = getSelectedType(),
                    colors = listOf(
                        colorWithAlpha(selectedStartColor, seekStartAlpha.progress),
                        colorWithAlpha(selectedEndColor, seekEndAlpha.progress)
                    )
                )
            )
            currentIndex = shadowLayout.getGradients().size - 1
            refreshUI()
        }

        view.findViewById<Button>(R.id.btnRemoveGradient).setOnClickListener {
            val gradients = shadowLayout.getGradients()
            if (gradients.isNotEmpty()) {
                shadowLayout.removeGradient(currentIndex)
                currentIndex = (currentIndex - 1).coerceAtLeast(0)
                refreshUI()
            }
        }

        view.findViewById<Button>(R.id.btnPrevGradient).setOnClickListener {
            if (currentIndex > 0) { currentIndex--; refreshUI() }
        }
        view.findViewById<Button>(R.id.btnNextGradient).setOnClickListener {
            if (currentIndex < shadowLayout.getGradients().size - 1) { currentIndex++; refreshUI() }
        }

        rgGradientType.setOnCheckedChangeListener { _, _ ->
            if (!isUpdatingUI) applyCurrentGradient()
        }

        val seekListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser || isUpdatingUI) return
                updateLabels()
                applyCurrentGradient()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        }
        seekAngle.setOnSeekBarChangeListener(seekListener)
        seekCenterX.setOnSeekBarChangeListener(seekListener)
        seekCenterY.setOnSeekBarChangeListener(seekListener)
        seekRadiusX.setOnSeekBarChangeListener(seekListener)
        seekRadiusY.setOnSeekBarChangeListener(seekListener)
        seekRotation.setOnSeekBarChangeListener(seekListener)
        seekOpacity.setOnSeekBarChangeListener(seekListener)
        seekStartAlpha.setOnSeekBarChangeListener(seekListener)
        seekEndAlpha.setOnSeekBarChangeListener(seekListener)

        spinnerBlendMode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                if (!isUpdatingUI) applyCurrentGradient()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun refreshUI() {
        isUpdatingUI = true
        val gradients = shadowLayout.getGradients()
        val count = gradients.size
        tvGradientCount.text = "Gradients: $count"
        gradientSelector.visibility = if (count > 1) View.VISIBLE else View.GONE
        configGroup.visibility = if (count > 0) View.VISIBLE else View.GONE

        if (count > 0) {
            currentIndex = currentIndex.coerceIn(0, count - 1)
            tvCurrentGradient.text = "Gradient ${currentIndex + 1}/$count"
            val g = gradients[currentIndex]

            rgGradientType.check(
                when (g.type) {
                    GradientType.LINEAR -> R.id.rbLinear
                    GradientType.RADIAL -> R.id.rbRadial
                    GradientType.SWEEP -> R.id.rbSweep
                    GradientType.DIAMOND -> R.id.rbDiamond
                }
            )

            val rawStart = g.colors.first()
            val rawEnd = g.colors.last()
            selectedStartColor = rawStart or 0xFF000000.toInt()
            selectedEndColor = rawEnd or 0xFF000000.toInt()
            seekStartAlpha.progress = Color.alpha(rawStart)
            seekEndAlpha.progress = Color.alpha(rawEnd)
            setupColorRows()

            seekAngle.progress = g.angle.toInt().coerceIn(0, 360)
            seekCenterX.progress = (g.centerX * 100).toInt().coerceIn(0, 100)
            seekCenterY.progress = (g.centerY * 100).toInt().coerceIn(0, 100)
            seekRadiusX.progress = (g.radiusX * 100).toInt().coerceIn(0, 100)
            seekRadiusY.progress = (g.radiusY * 100).toInt().coerceIn(0, 100)
            seekRotation.progress = g.rotation.toInt().coerceIn(0, 360)
            seekOpacity.progress = (g.opacity * 100).toInt().coerceIn(0, 100)
            spinnerBlendMode.setSelection(g.blendMode.ordinal)
        }
        updateLabels()
        isUpdatingUI = false
    }

    private fun updateLabels() {
        labelAngle.text = "Angle: ${seekAngle.progress}°"
        labelCenterX.text = "Center X: %.2f".format(seekCenterX.progress / 100f)
        labelCenterY.text = "Center Y: %.2f".format(seekCenterY.progress / 100f)
        labelRadiusX.text = "Radius X: %.2f".format(seekRadiusX.progress / 100f)
        labelRadiusY.text = "Radius Y: %.2f".format(seekRadiusY.progress / 100f)
        labelRotation.text = "Rotation: ${seekRotation.progress}°"
        labelOpacity.text = "Opacity: %.2f".format(seekOpacity.progress / 100f)
        labelStartAlpha.text = "Alpha: ${seekStartAlpha.progress * 100 / 255}%"
        labelEndAlpha.text = "Alpha: ${seekEndAlpha.progress * 100 / 255}%"
    }

    private fun getSelectedType(): GradientType = when (rgGradientType.checkedRadioButtonId) {
        R.id.rbRadial -> GradientType.RADIAL
        R.id.rbSweep -> GradientType.SWEEP
        R.id.rbDiamond -> GradientType.DIAMOND
        else -> GradientType.LINEAR
    }

    private fun colorWithAlpha(baseColor: Int, alpha: Int): Int {
        return (baseColor and 0x00FFFFFF) or (alpha shl 24)
    }

    private fun applyCurrentGradient() {
        if (shadowLayout.getGradients().isEmpty()) return
        val startWithAlpha = colorWithAlpha(selectedStartColor, seekStartAlpha.progress)
        val endWithAlpha = colorWithAlpha(selectedEndColor, seekEndAlpha.progress)
        val config = GradientConfig(
            type = getSelectedType(),
            colors = listOf(startWithAlpha, endWithAlpha),
            angle = seekAngle.progress.toFloat(),
            centerX = seekCenterX.progress / 100f,
            centerY = seekCenterY.progress / 100f,
            radiusX = seekRadiusX.progress / 100f,
            radiusY = seekRadiusY.progress / 100f,
            rotation = seekRotation.progress.toFloat(),
            opacity = seekOpacity.progress / 100f,
            blendMode = SglBlendMode.entries[spinnerBlendMode.selectedItemPosition]
        )
        shadowLayout.updateGradient(currentIndex, config)
    }
}
