package com.jsg.jsgshadowlayout

import android.graphics.Color
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.CornerRadiusConfig
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType

class MainActivity : AppCompatActivity() {

    lateinit var previewShadowLayout: JSGShadowLayout
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        previewShadowLayout = findViewById(R.id.previewShadowLayout)

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)

        viewPager.adapter = DemoPagerAdapter(this)
        viewPager.offscreenPageLimit = 5

        val tabTitles = listOf("Samples", "Shadow", "Background", "Corner", "Effects")
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()

        findViewById<ImageButton>(R.id.btnReset).setOnClickListener {
            resetPreview()
        }
    }

    fun resetPreview() {
        previewShadowLayout.configure {
            clearShadows()
            clearGradients()
            foreground = null
            setBgDrawable(null)
            setSolidBackground(Color.WHITE)
            setCornerRadius(CornerRadiusConfig.all(16f))
            addShadow(
                ShadowConfig(
                    type = ShadowType.DROP,
                    offsetY = 4f,
                    blurRadius = 12f,
                    color = 0x40000000.toInt()
                )
            )
        }
    }
}
