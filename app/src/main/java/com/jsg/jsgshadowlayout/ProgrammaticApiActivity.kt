package com.jsg.jsgshadowlayout

import android.animation.ValueAnimator
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType
import kotlin.random.Random

class ProgrammaticApiActivity : AppCompatActivity() {

    private var rippleEnabled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_programmatic_api)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        val dp = resources.displayMetrics.density

        setupConfigureDemo(dp)
        setupDynamicShadowsDemo(dp)
        setupAnimationDemo(dp)
        setupRippleDemo()
        setupMultiGradientDemo()
    }

    private fun setupConfigureDemo(dp: Float) {
        val preview = findViewById<JSGShadowLayout>(R.id.configurePreview)
        findViewById<android.view.View>(R.id.btnApplyConfig).setOnClickListener {
            preview.configure {
                setSolidBackground(0xFF2196F3.toInt())
                setCornerRadius(16f * dp)
                addShadow(ShadowConfig(
                    type = ShadowType.DROP,
                    blurRadius = 12f * dp,
                    offsetY = 4f * dp,
                    color = 0x60000000
                ))
            }
        }
    }

    private fun setupDynamicShadowsDemo(dp: Float) {
        val preview = findViewById<JSGShadowLayout>(R.id.dynamicShadowPreview)
        val countLabel = findViewById<TextView>(R.id.dynamicShadowCount)
        fun updateCount() { countLabel.text = getString(R.string.label_shadow_count, preview.getShadowCount()) }
        updateCount()

        findViewById<android.view.View>(R.id.btnAddShadow).setOnClickListener {
            preview.addShadow(ShadowConfig(
                type = if (Random.nextBoolean()) ShadowType.DROP else ShadowType.INNER,
                offsetX = Random.nextFloat() * 20f * dp - 10f * dp,
                offsetY = Random.nextFloat() * 20f * dp,
                blurRadius = (Random.nextFloat() * 24f + 4f) * dp,
                color = (0x60000000 or (Random.nextInt(0xFFFFFF)))
            ))
            updateCount()
        }
        findViewById<android.view.View>(R.id.btnRemoveShadow).setOnClickListener {
            if (preview.getShadowCount() > 0) {
                preview.removeShadow(preview.getShadowCount() - 1)
                updateCount()
            }
        }
        findViewById<android.view.View>(R.id.btnClearShadows).setOnClickListener {
            preview.clearShadows()
            updateCount()
        }
    }

    private fun setupAnimationDemo(dp: Float) {
        val preview = findViewById<JSGShadowLayout>(R.id.animatePreview)
        preview.configure {
            setSolidBackground(0xFFFFFFFF.toInt())
            setCornerRadius(16f * dp)
            addShadow(ShadowConfig(
                type = ShadowType.DROP,
                blurRadius = 4f * dp,
                offsetY = 2f * dp,
                color = 0x40000000
            ))
        }

        findViewById<android.view.View>(R.id.btnAnimate).setOnClickListener {
            ValueAnimator.ofFloat(0f, 1f, 0f).apply {
                duration = 1500
                addUpdateListener { anim ->
                    val fraction = anim.animatedValue as Float
                    preview.updateShadow(0, ShadowConfig(
                        type = ShadowType.DROP,
                        blurRadius = (4f + fraction * 28f) * dp,
                        offsetY = (2f + fraction * 16f) * dp,
                        color = 0x40000000
                    ))
                }
                start()
            }
        }
    }

    private fun setupRippleDemo() {
        val preview = findViewById<JSGShadowLayout>(R.id.ripplePreview)
        findViewById<android.view.View>(R.id.btnToggleRipple).setOnClickListener {
            rippleEnabled = !rippleEnabled
            if (rippleEnabled) {
                preview.setRippleForeground()
            } else {
                preview.foreground = null
                preview.isClickable = false
            }
        }
    }

    private fun setupMultiGradientDemo() {
        val preview = findViewById<JSGShadowLayout>(R.id.multiGradientPreview)
        val countLabel = findViewById<TextView>(R.id.gradientCount)
        val gradientTypes = GradientType.entries
        val colorOptions = listOf(
            0xFFF44336.toInt() to 0xFFFF9800.toInt(),
            0xFF4CAF50.toInt() to 0xFF00BCD4.toInt(),
            0xFF2196F3.toInt() to 0xFF9C27B0.toInt(),
            0xFFFFEB3B.toInt() to 0xFFFF5722.toInt()
        )
        fun updateCount() { countLabel.text = getString(R.string.label_gradient_count, preview.getGradients().size) }
        updateCount()

        findViewById<android.view.View>(R.id.btnAddGradient).setOnClickListener {
            val (start, end) = colorOptions[preview.getGradients().size % colorOptions.size]
            preview.addGradient(GradientConfig(
                type = gradientTypes[preview.getGradients().size % gradientTypes.size],
                colors = listOf(start, end),
                opacity = 0.7f
            ))
            updateCount()
        }
        findViewById<android.view.View>(R.id.btnRemoveGradient).setOnClickListener {
            val gradients = preview.getGradients()
            if (gradients.isNotEmpty()) {
                preview.removeGradient(gradients.size - 1)
                updateCount()
            }
        }
    }
}
