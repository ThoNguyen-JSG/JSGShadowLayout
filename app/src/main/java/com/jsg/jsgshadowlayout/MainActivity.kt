package com.jsg.jsgshadowlayout

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jsg.jsgshadowlayout.adapter.DemoCatalogAdapter
import com.jsg.jsgshadowlayout.adapter.DemoItem

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val items = listOf(
            DemoItem(
                getString(R.string.catalog_shadow_basic_title),
                getString(R.string.catalog_shadow_basic_subtitle),
                ShadowBasicActivity::class.java
            ),
            DemoItem(
                getString(R.string.catalog_shadow_advanced_title),
                getString(R.string.catalog_shadow_advanced_subtitle),
                ShadowAdvancedActivity::class.java
            ),
            DemoItem(
                getString(R.string.catalog_gradient_title),
                getString(R.string.catalog_gradient_subtitle),
                GradientActivity::class.java
            ),
            DemoItem(
                getString(R.string.catalog_corner_title),
                getString(R.string.catalog_corner_subtitle),
                CornerRadiusActivity::class.java
            ),
            DemoItem(
                getString(R.string.catalog_background_title),
                getString(R.string.catalog_background_subtitle),
                BackgroundActivity::class.java
            ),
            DemoItem(
                getString(R.string.catalog_api_title),
                getString(R.string.catalog_api_subtitle),
                ProgrammaticApiActivity::class.java
            ),
            DemoItem(
                getString(R.string.catalog_showcase_title),
                getString(R.string.catalog_showcase_subtitle),
                CombinedShowcaseActivity::class.java
            )
        )

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = DemoCatalogAdapter(items) { item ->
            startActivity(Intent(this, item.activityClass))
        }
    }
}
