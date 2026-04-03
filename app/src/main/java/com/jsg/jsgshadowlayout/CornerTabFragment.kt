package com.jsg.jsgshadowlayout

import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.switchmaterial.SwitchMaterial
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.CornerRadiusConfig

class CornerTabFragment : Fragment(R.layout.fragment_corner) {

    private val shadowLayout: JSGShadowLayout
        get() = (requireActivity() as MainActivity).previewShadowLayout

    private var isUpdatingUI = false

    private lateinit var switchUniform: SwitchMaterial
    private lateinit var uniformGroup: View
    private lateinit var perCornerGroup: View
    private lateinit var seekUniform: SeekBar
    private lateinit var seekTopLeft: SeekBar
    private lateinit var seekTopRight: SeekBar
    private lateinit var seekBottomRight: SeekBar
    private lateinit var seekBottomLeft: SeekBar
    private lateinit var seekSmoothing: SeekBar
    private lateinit var labelUniform: TextView
    private lateinit var labelTopLeft: TextView
    private lateinit var labelTopRight: TextView
    private lateinit var labelBottomRight: TextView
    private lateinit var labelBottomLeft: TextView
    private lateinit var labelSmoothing: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        switchUniform = view.findViewById(R.id.switchUniform)
        uniformGroup = view.findViewById(R.id.uniformGroup)
        perCornerGroup = view.findViewById(R.id.perCornerGroup)
        seekUniform = view.findViewById(R.id.seekUniform)
        seekTopLeft = view.findViewById(R.id.seekTopLeft)
        seekTopRight = view.findViewById(R.id.seekTopRight)
        seekBottomRight = view.findViewById(R.id.seekBottomRight)
        seekBottomLeft = view.findViewById(R.id.seekBottomLeft)
        seekSmoothing = view.findViewById(R.id.seekSmoothing)
        labelUniform = view.findViewById(R.id.labelUniform)
        labelTopLeft = view.findViewById(R.id.labelTopLeft)
        labelTopRight = view.findViewById(R.id.labelTopRight)
        labelBottomRight = view.findViewById(R.id.labelBottomRight)
        labelBottomLeft = view.findViewById(R.id.labelBottomLeft)
        labelSmoothing = view.findViewById(R.id.labelSmoothing)

        setupListeners()
        refreshUI()
    }

    private fun setupListeners() {
        switchUniform.setOnCheckedChangeListener { _, isChecked ->
            uniformGroup.visibility = if (isChecked) View.VISIBLE else View.GONE
            perCornerGroup.visibility = if (isChecked) View.GONE else View.VISIBLE
            if (!isUpdatingUI) applyCornerRadius()
        }

        val seekListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser || isUpdatingUI) return
                updateLabels()
                applyCornerRadius()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        }

        seekUniform.setOnSeekBarChangeListener(seekListener)
        seekTopLeft.setOnSeekBarChangeListener(seekListener)
        seekTopRight.setOnSeekBarChangeListener(seekListener)
        seekBottomRight.setOnSeekBarChangeListener(seekListener)
        seekBottomLeft.setOnSeekBarChangeListener(seekListener)
        seekSmoothing.setOnSeekBarChangeListener(seekListener)
    }

    private fun refreshUI() {
        isUpdatingUI = true
        val config = shadowLayout.getCornerRadius()
        val isUniform = config.topLeft == config.topRight &&
                config.topRight == config.bottomRight &&
                config.bottomRight == config.bottomLeft

        switchUniform.isChecked = isUniform
        uniformGroup.visibility = if (isUniform) View.VISIBLE else View.GONE
        perCornerGroup.visibility = if (isUniform) View.GONE else View.VISIBLE

        seekUniform.progress = config.topLeft.toInt().coerceIn(0, 200)
        seekTopLeft.progress = config.topLeft.toInt().coerceIn(0, 200)
        seekTopRight.progress = config.topRight.toInt().coerceIn(0, 200)
        seekBottomRight.progress = config.bottomRight.toInt().coerceIn(0, 200)
        seekBottomLeft.progress = config.bottomLeft.toInt().coerceIn(0, 200)
        seekSmoothing.progress = (config.smoothing * 100).toInt().coerceIn(0, 100)

        updateLabels()
        isUpdatingUI = false
    }

    private fun updateLabels() {
        labelUniform.text = "All Corners: ${seekUniform.progress}"
        labelTopLeft.text = "Top Left: ${seekTopLeft.progress}"
        labelTopRight.text = "Top Right: ${seekTopRight.progress}"
        labelBottomRight.text = "Bottom Right: ${seekBottomRight.progress}"
        labelBottomLeft.text = "Bottom Left: ${seekBottomLeft.progress}"
        labelSmoothing.text = "Smoothing: %.2f".format(seekSmoothing.progress / 100f)
    }

    private fun applyCornerRadius() {
        val smoothing = seekSmoothing.progress / 100f
        if (switchUniform.isChecked) {
            val radius = seekUniform.progress.toFloat()
            shadowLayout.setCornerRadius(
                CornerRadiusConfig(radius, radius, radius, radius, smoothing)
            )
        } else {
            shadowLayout.setCornerRadius(
                CornerRadiusConfig(
                    topLeft = seekTopLeft.progress.toFloat(),
                    topRight = seekTopRight.progress.toFloat(),
                    bottomRight = seekBottomRight.progress.toFloat(),
                    bottomLeft = seekBottomLeft.progress.toFloat(),
                    smoothing = smoothing
                )
            )
        }
    }
}
