package com.jsg.jsgshadowlayout

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.CornerRadiusConfig
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType

class CombinedShowcaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_combined_showcase)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        val dp = resources.displayMetrics.density

        setupNeumorphCard(dp)
        setupGlassCard(dp)
        setupElevatedButton(dp)
        setupProfileAvatar(dp)
        setupNotificationCard(dp)
    }

    private fun setupNeumorphCard(dp: Float) {
        findViewById<JSGShadowLayout>(R.id.neumorphCard).configure {
            setSolidBackground(0xFFE0E5EC.toInt())
            setCornerRadius(CornerRadiusConfig.all(20f * dp, smoothing = 0.6f))
            addShadow(ShadowConfig(
                type = ShadowType.DROP,
                offsetX = -6f * dp,
                offsetY = -6f * dp,
                blurRadius = 16f * dp,
                color = 0xFFFFFFFF.toInt()
            ))
            addShadow(ShadowConfig(
                type = ShadowType.DROP,
                offsetX = 6f * dp,
                offsetY = 6f * dp,
                blurRadius = 16f * dp,
                color = 0xFFA3B1C6.toInt()
            ))
        }
    }

    private fun setupGlassCard(dp: Float) {
        findViewById<JSGShadowLayout>(R.id.glassCard).configure {
            setCornerRadius(24f * dp)
            setGradient(GradientConfig(
                type = GradientType.LINEAR,
                colors = listOf(0x40FFFFFF, 0x20FFFFFF),
                angle = 135f
            ))
            addShadow(ShadowConfig(
                type = ShadowType.INNER,
                blurRadius = 12f * dp,
                color = 0x30FFFFFF
            ))
            setSolidBackground(0xFF3F51B5.toInt())
            setGradient(GradientConfig(
                type = GradientType.LINEAR,
                colors = listOf(0x60FFFFFF, 0x10FFFFFF),
                angle = 135f,
                opacity = 0.5f
            ))
        }
    }

    private fun setupElevatedButton(dp: Float) {
        findViewById<JSGShadowLayout>(R.id.elevatedButton).configure {
            setCornerRadius(999f * dp)
            setGradient(GradientConfig(
                type = GradientType.RADIAL,
                colors = listOf(0xFFE91E63.toInt(), 0xFFC2185B.toInt()),
                centerX = 0.3f,
                centerY = 0.3f
            ))
            addShadow(ShadowConfig(
                type = ShadowType.DROP,
                blurRadius = 16f * dp,
                offsetY = 6f * dp,
                spreadRadius = 2f * dp,
                color = 0x60E91E63.toInt()
            ))
            setRippleForeground(0x40FFFFFF)
        }
    }

    private fun setupProfileAvatar(dp: Float) {
        findViewById<JSGShadowLayout>(R.id.profileAvatar).configure {
            setCornerRadius(999f * dp)
            setBgDrawableRes(R.drawable.sample_avatar)
            addShadow(ShadowConfig(
                type = ShadowType.INNER,
                blurRadius = 16f * dp,
                color = 0x40000000
            ))
        }
    }

    private fun setupNotificationCard(dp: Float) {
        findViewById<JSGShadowLayout>(R.id.notificationCard).configure {
            setCornerRadius(CornerRadiusConfig(
                topLeft = 20f * dp,
                topRight = 4f * dp,
                bottomRight = 20f * dp,
                bottomLeft = 4f * dp
            ))
            setGradient(GradientConfig(
                type = GradientType.SWEEP,
                colors = listOf(0xFF7C4DFF.toInt(), 0xFF448AFF.toInt(), 0xFF7C4DFF.toInt()),
                centerX = 0.5f,
                centerY = 0.5f
            ))
            addShadow(ShadowConfig(
                type = ShadowType.DROP,
                blurRadius = 12f * dp,
                offsetY = 4f * dp,
                color = 0x407C4DFF
            ))
        }
    }
}
