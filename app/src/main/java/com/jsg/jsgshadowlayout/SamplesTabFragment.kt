package com.jsg.jsgshadowlayout

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jsg.shadowlayout.JSGShadowLayout

class SamplesTabFragment : Fragment(R.layout.fragment_samples) {

    private val shadowLayout: JSGShadowLayout
        get() = (requireActivity() as MainActivity).previewShadowLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerSamples)
        recycler.layoutManager = GridLayoutManager(requireContext(), 2)
        recycler.adapter = SampleAdapter(SamplePresets.ALL) { preset ->
            applyPreset(preset)
        }
    }

    private fun applyPreset(preset: SamplePreset) {
        shadowLayout.configure {
            clearShadows()
            clearGradients()
            foreground = null
            setBgDrawable(null)

            preset.solidBg?.let { setSolidBackground(it) }
                ?: setSolidBackground(android.graphics.Color.TRANSPARENT)

            setCornerRadius(preset.cornerRadius)

            for (shadow in preset.shadows) addShadow(shadow)
            for (gradient in preset.gradients) addGradient(gradient)

            preset.drawableRes?.let { setBgDrawableRes(it) }
            preset.rippleColor?.let { setRippleForeground(it) }
        }
    }

    private class SampleAdapter(
        private val presets: List<SamplePreset>,
        private val onClick: (SamplePreset) -> Unit
    ) : RecyclerView.Adapter<SampleAdapter.VH>() {

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val preview: JSGShadowLayout = view.findViewById(R.id.samplePreview)
            val name: TextView = view.findViewById(R.id.tvSampleName)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_sample, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = presets.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val preset = presets[position]
            holder.name.text = preset.name

            holder.preview.configure {
                clearShadows()
                clearGradients()
                foreground = null
                setBgDrawable(null)

                preset.solidBg?.let { setSolidBackground(it) }
                    ?: setSolidBackground(android.graphics.Color.TRANSPARENT)

                setCornerRadius(preset.cornerRadius)

                for (shadow in preset.shadows) addShadow(shadow)
                for (gradient in preset.gradients) addGradient(gradient)

                preset.drawableRes?.let { setBgDrawableRes(it) }
                preset.rippleColor?.let { setRippleForeground(it) }
            }

            holder.itemView.setOnClickListener { onClick(preset) }
        }
    }
}
