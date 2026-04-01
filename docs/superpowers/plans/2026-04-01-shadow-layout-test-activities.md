# JSGShadowLayout Test Activities Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build 8 Activities that demo and interactively test every feature of the JSGShadowLayout library — shadows, gradients, corners, backgrounds, programmatic API, and combined showcase.

**Architecture:** Feature-per-Activity approach. MainActivity is a RecyclerView catalog that launches 7 child Activities. Each child has a ScrollView with static XML presets (beautiful demos) and an interactive section (sliders/toggles for realtime parameter tweaking). All text in English.

**Tech Stack:** Kotlin, Android XML layouts, Material 3 components (Slider, MaterialButtonToggleGroup, Spinner), JSGShadowLayout library module.

---

## File Structure

```
app/src/main/
  java/com/jsg/jsgshadowlayout/
    MainActivity.kt                    — RecyclerView catalog
    adapter/DemoCatalogAdapter.kt      — Adapter for catalog items
    ShadowBasicActivity.kt             — Drop/inner shadow basics
    ShadowAdvancedActivity.kt          — Multi-layer, blend modes
    GradientActivity.kt                — 4 gradient types
    CornerRadiusActivity.kt            — Per-corner + superellipse
    BackgroundActivity.kt              — Solid/drawable/gradient BG
    ProgrammaticApiActivity.kt         — Code-only API demos
    CombinedShowcaseActivity.kt        — Real-world card combos
  res/
    layout/
      activity_main.xml                — RecyclerView catalog
      item_demo_catalog.xml            — Catalog item card
      activity_shadow_basic.xml        — Shadow basic presets + controls
      activity_shadow_advanced.xml     — Shadow advanced presets + controls
      activity_gradient.xml            — Gradient presets + controls
      activity_corner_radius.xml       — Corner presets + controls
      activity_background.xml          — Background presets + controls
      activity_programmatic_api.xml    — API demo cards
      activity_combined_showcase.xml   — Showcase cards
    drawable/
      sample_landscape.xml             — Placeholder gradient shape
      sample_avatar.xml                — Placeholder oval shape
    values/
      strings.xml                      — All UI strings
      colors.xml                       — Demo color palette
      themes.xml                       — Updated with child Activity theme
  AndroidManifest.xml                  — Register all 8 Activities
```

---

### Task 1: Add shadowLayout dependency to app module

**Files:**
- Modify: `app/build.gradle.kts`

- [ ] **Step 1: Add shadowLayout module dependency**

Add `implementation(project(":shadowLayout"))` to the dependencies block in `app/build.gradle.kts`. The full dependencies block should be:

```kotlin
dependencies {
    implementation(project(":shadowLayout"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
```

- [ ] **Step 2: Commit**

```bash
git add app/build.gradle.kts
git commit -m "feat: add shadowLayout module dependency to app"
```

---

### Task 2: Resources — strings.xml, colors.xml, themes.xml, drawables

**Files:**
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `app/src/main/res/values/colors.xml`
- Modify: `app/src/main/res/values/themes.xml`
- Create: `app/src/main/res/drawable/sample_landscape.xml`
- Create: `app/src/main/res/drawable/sample_avatar.xml`

- [ ] **Step 1: Replace strings.xml with all UI strings**

```xml
<resources>
    <string name="app_name">JSGShadowLayout Demo</string>

    <!-- MainActivity catalog -->
    <string name="catalog_shadow_basic_title">Shadow Basics</string>
    <string name="catalog_shadow_basic_subtitle">Drop &amp; inner shadow fundamentals</string>
    <string name="catalog_shadow_advanced_title">Shadow Advanced</string>
    <string name="catalog_shadow_advanced_subtitle">Multi-layer, blend modes, gradient shadow</string>
    <string name="catalog_gradient_title">Gradients</string>
    <string name="catalog_gradient_subtitle">Linear, radial, sweep &amp; diamond gradients</string>
    <string name="catalog_corner_title">Corner Radius</string>
    <string name="catalog_corner_subtitle">Per-corner radius &amp; superellipse smoothing</string>
    <string name="catalog_background_title">Backgrounds</string>
    <string name="catalog_background_subtitle">Solid color, drawable &amp; gradient backgrounds</string>
    <string name="catalog_api_title">Programmatic API</string>
    <string name="catalog_api_subtitle">Code-only API demo &amp; animations</string>
    <string name="catalog_showcase_title">Combined Showcase</string>
    <string name="catalog_showcase_subtitle">Real-world card designs</string>

    <!-- Section headers -->
    <string name="section_presets">Presets</string>
    <string name="section_interactive">Interactive</string>

    <!-- Shadow Basic -->
    <string name="preset_soft_drop">Soft Drop</string>
    <string name="preset_hard_drop">Hard Drop</string>
    <string name="preset_inner_glow">Inner Glow</string>
    <string name="preset_inner_inset">Inner Inset</string>
    <string name="label_shadow_type">Shadow Type</string>
    <string name="label_drop">Drop</string>
    <string name="label_inner">Inner</string>
    <string name="label_offset_x">Offset X: %1$d</string>
    <string name="label_offset_y">Offset Y: %1$d</string>
    <string name="label_blur_radius">Blur: %1$d</string>
    <string name="label_spread_radius">Spread: %1$d</string>
    <string name="label_alpha">Alpha: %1$d%%</string>
    <string name="label_enabled">Enabled</string>

    <!-- Shadow Advanced -->
    <string name="preset_dual_layer">Dual Layer</string>
    <string name="preset_drop_inner">Drop + Inner</string>
    <string name="preset_multiply_blend">Multiply Blend</string>
    <string name="preset_screen_blend">Screen Blend</string>
    <string name="label_shadow_1">Shadow 1</string>
    <string name="label_shadow_2">Shadow 2</string>
    <string name="label_blend_mode">Blend Mode</string>
    <string name="btn_add_shadow">Add Shadow</string>
    <string name="btn_remove_shadow">Remove Shadow</string>
    <string name="btn_clear_all">Clear All</string>
    <string name="label_shadow_count">Shadows: %1$d</string>

    <!-- Gradient -->
    <string name="preset_linear_sunset">Linear Sunset</string>
    <string name="preset_radial_spotlight">Radial Spotlight</string>
    <string name="preset_sweep_rainbow">Sweep Rainbow</string>
    <string name="preset_diamond_glow">Diamond Glow</string>
    <string name="label_linear">Linear</string>
    <string name="label_radial">Radial</string>
    <string name="label_sweep">Sweep</string>
    <string name="label_diamond">Diamond</string>
    <string name="label_angle">Angle: %1$d\u00B0</string>
    <string name="label_center_x">Center X: %1$.2f</string>
    <string name="label_center_y">Center Y: %1$.2f</string>
    <string name="label_radius_x">Radius X: %1$.2f</string>
    <string name="label_radius_y">Radius Y: %1$.2f</string>
    <string name="label_rotation">Rotation: %1$d\u00B0</string>
    <string name="label_opacity">Opacity: %1$.2f</string>
    <string name="label_start_color">Start Color</string>
    <string name="label_center_color">Center Color</string>
    <string name="label_end_color">End Color</string>

    <!-- Corner Radius -->
    <string name="preset_uniform_round">Uniform Round</string>
    <string name="preset_superellipse">Superellipse</string>
    <string name="preset_full_superellipse">Full Superellipse</string>
    <string name="preset_mixed_corners">Mixed Corners</string>
    <string name="preset_pill_shape">Pill Shape</string>
    <string name="label_uniform_mode">Uniform</string>
    <string name="label_top_left">Top Left: %1$d</string>
    <string name="label_top_right">Top Right: %1$d</string>
    <string name="label_bottom_right">Bottom Right: %1$d</string>
    <string name="label_bottom_left">Bottom Left: %1$d</string>
    <string name="label_smoothing">Smoothing: %1$.2f</string>
    <string name="label_comparison">Comparison</string>

    <!-- Background -->
    <string name="preset_solid_color">Solid Color</string>
    <string name="preset_gradient_bg">Gradient BG</string>
    <string name="preset_drawable_bg">Drawable BG</string>
    <string name="preset_gradient_over_drawable">Gradient over Drawable</string>
    <string name="label_solid">Solid</string>
    <string name="label_gradient">Gradient</string>
    <string name="label_drawable">Drawable</string>
    <string name="label_corner_radius">Corner: %1$d dp</string>

    <!-- Programmatic API -->
    <string name="label_configure_block">configure {} Block</string>
    <string name="label_dynamic_shadows">Dynamic Shadows</string>
    <string name="label_shadow_animation">Shadow Animation</string>
    <string name="label_ripple_effect">Ripple Effect</string>
    <string name="label_multi_gradient">Multi-Gradient</string>
    <string name="btn_apply_config">Apply Config</string>
    <string name="btn_add_gradient">Add Gradient</string>
    <string name="btn_remove_gradient">Remove Gradient</string>
    <string name="btn_animate">Animate</string>
    <string name="btn_toggle_ripple">Toggle Ripple</string>
    <string name="label_gradient_count">Gradients: %1$d</string>
    <string name="code_configure">shadowLayout.configure {\n  setSolidBackground(...)\n  addShadow(...)\n  setCornerRadius(...)\n}</string>
    <string name="code_add_shadow">shadowLayout.addShadow(ShadowConfig(...))</string>
    <string name="code_animate">ValueAnimator: offsetY + blurRadius</string>
    <string name="code_ripple">shadowLayout.setRippleForeground()</string>
    <string name="code_multi_gradient">shadowLayout.addGradient(GradientConfig(...))</string>

    <!-- Combined Showcase -->
    <string name="label_neumorphism">Neumorphism Card</string>
    <string name="label_glass_card">Glass Card</string>
    <string name="label_elevated_button">Elevated Button</string>
    <string name="label_profile_avatar">Profile Avatar</string>
    <string name="label_notification_card">Notification Card</string>
    <string name="desc_neumorphism">2 drop shadows + solid BG + superellipse</string>
    <string name="desc_glass_card">Inner shadow + gradient BG + large radius</string>
    <string name="desc_elevated_button">Drop shadow + radial gradient + ripple + pill</string>
    <string name="desc_profile_avatar">Drawable BG + inner shadow + circle</string>
    <string name="desc_notification_card">Drop shadow + sweep gradient + mixed corners</string>

    <string name="sample_content">Sample Content</string>
</resources>
```

- [ ] **Step 2: Replace colors.xml with demo palette**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="black">#FF000000</color>
    <color name="white">#FFFFFFFF</color>

    <!-- Demo color palette for interactive controls -->
    <color name="demo_bg">#FFF5F5F5</color>
    <color name="demo_card_bg">#FFFFFFFF</color>
    <color name="demo_section_title">#FF212121</color>

    <!-- Shadow color chips -->
    <color name="shadow_black">#80000000</color>
    <color name="shadow_dark_gray">#60333333</color>
    <color name="shadow_blue">#602196F3</color>
    <color name="shadow_red">#60F44336</color>
    <color name="shadow_purple">#609C27B0</color>

    <!-- Gradient color chips - Row 1 (warm) -->
    <color name="gradient_red">#FFF44336</color>
    <color name="gradient_orange">#FFFF6B35</color>
    <color name="gradient_yellow">#FFFFEB3B</color>
    <color name="gradient_peach">#FFF7C59F</color>
    <color name="gradient_pink">#FFE91E63</color>
    <color name="gradient_deep_orange">#FFFF5722</color>

    <!-- Gradient color chips - Row 2 (cool) -->
    <color name="gradient_blue">#FF2196F3</color>
    <color name="gradient_indigo">#FF3F51B5</color>
    <color name="gradient_purple">#FF9C27B0</color>
    <color name="gradient_teal">#FF009688</color>
    <color name="gradient_green">#FF4CAF50</color>
    <color name="gradient_cyan">#FF00BCD4</color>

    <!-- Gradient color chips - Row 3 (neutral) -->
    <color name="gradient_white">#FFFFFFFF</color>
    <color name="gradient_light_gray">#FFE0E0E0</color>
    <color name="gradient_dark_gray">#FF616161</color>
    <color name="gradient_dark">#FF2C3E50</color>
    <color name="gradient_charcoal">#FF1A1A2E</color>
    <color name="gradient_cream">#FFE8D5B7</color>

    <!-- Background color chips -->
    <color name="bg_blue">#FF2196F3</color>
    <color name="bg_green">#FF4CAF50</color>
    <color name="bg_orange">#FFFF9800</color>
    <color name="bg_red">#FFF44336</color>
    <color name="bg_purple">#FF9C27B0</color>
    <color name="bg_teal">#FF009688</color>
    <color name="bg_pink">#FFE91E63</color>
    <color name="bg_amber">#FFFFC107</color>

    <!-- Neumorphism -->
    <color name="neumorph_bg">#FFE0E5EC</color>
    <color name="neumorph_light">#FFFFFFFF</color>
    <color name="neumorph_dark">#FFA3B1C6</color>
</resources>
```

- [ ] **Step 3: Update themes.xml — add child Activity toolbar theme**

```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <style name="Base.Theme.JSGShadowLayout" parent="Theme.Material3.DayNight.NoActionBar">
    </style>

    <style name="Theme.JSGShadowLayout" parent="Base.Theme.JSGShadowLayout" />

    <style name="Theme.JSGShadowLayout.Child">
        <item name="windowActionBar">false</item>
        <item name="windowNoTitle">true</item>
    </style>
</resources>
```

- [ ] **Step 4: Create sample_landscape.xml drawable**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:type="linear"
        android:angle="135"
        android:startColor="#FF1A237E"
        android:centerColor="#FF4CAF50"
        android:endColor="#FFFFEB3B" />
</shape>
```

- [ ] **Step 5: Create sample_avatar.xml drawable**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="oval">
    <gradient
        android:type="radial"
        android:gradientRadius="50%p"
        android:centerX="0.4"
        android:centerY="0.4"
        android:startColor="#FF7986CB"
        android:endColor="#FF303F9F" />
</shape>
```

- [ ] **Step 6: Commit**

```bash
git add app/src/main/res/values/strings.xml app/src/main/res/values/colors.xml app/src/main/res/values/themes.xml app/src/main/res/drawable/sample_landscape.xml app/src/main/res/drawable/sample_avatar.xml
git commit -m "feat: add resources for shadow layout demo activities"
```

---

### Task 3: AndroidManifest — register all Activities

**Files:**
- Modify: `app/src/main/AndroidManifest.xml`

- [ ] **Step 1: Replace AndroidManifest.xml to register all 8 Activities**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.JSGShadowLayout">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <activity
            android:name=".ShadowBasicActivity"
            android:label="@string/catalog_shadow_basic_title"
            android:parentActivityName=".MainActivity"
            android:theme="@style/Theme.JSGShadowLayout.Child" />
        <activity
            android:name=".ShadowAdvancedActivity"
            android:label="@string/catalog_shadow_advanced_title"
            android:parentActivityName=".MainActivity"
            android:theme="@style/Theme.JSGShadowLayout.Child" />
        <activity
            android:name=".GradientActivity"
            android:label="@string/catalog_gradient_title"
            android:parentActivityName=".MainActivity"
            android:theme="@style/Theme.JSGShadowLayout.Child" />
        <activity
            android:name=".CornerRadiusActivity"
            android:label="@string/catalog_corner_title"
            android:parentActivityName=".MainActivity"
            android:theme="@style/Theme.JSGShadowLayout.Child" />
        <activity
            android:name=".BackgroundActivity"
            android:label="@string/catalog_background_title"
            android:parentActivityName=".MainActivity"
            android:theme="@style/Theme.JSGShadowLayout.Child" />
        <activity
            android:name=".ProgrammaticApiActivity"
            android:label="@string/catalog_api_title"
            android:parentActivityName=".MainActivity"
            android:theme="@style/Theme.JSGShadowLayout.Child" />
        <activity
            android:name=".CombinedShowcaseActivity"
            android:label="@string/catalog_showcase_title"
            android:parentActivityName=".MainActivity"
            android:theme="@style/Theme.JSGShadowLayout.Child" />
    </application>

</manifest>
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/AndroidManifest.xml
git commit -m "feat: register all demo Activities in manifest"
```

---

### Task 4: MainActivity — catalog RecyclerView + adapter

**Files:**
- Modify: `app/src/main/res/layout/activity_main.xml`
- Modify: `app/src/main/java/com/jsg/jsgshadowlayout/MainActivity.kt`
- Create: `app/src/main/res/layout/item_demo_catalog.xml`
- Create: `app/src/main/java/com/jsg/jsgshadowlayout/adapter/DemoCatalogAdapter.kt`

- [ ] **Step 1: Replace activity_main.xml with RecyclerView layout**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/demo_bg"
    tools:context=".MainActivity">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:title="@string/app_name"
        app:titleTextColor="@color/black" />

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recyclerView"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:clipToPadding="false"
        android:padding="16dp"
        tools:listitem="@layout/item_demo_catalog" />

</LinearLayout>
```

- [ ] **Step 2: Create item_demo_catalog.xml — catalog card item**

```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="12dp"
    app:cardCornerRadius="16dp"
    app:cardElevation="2dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="16dp"
        android:gravity="center_vertical">

        <!-- Small preview shadow box -->
        <com.jsg.shadowlayout.JSGShadowLayout
            android:id="@+id/previewShadow"
            android:layout_width="56dp"
            android:layout_height="56dp"
            app:sl_cornerRadius="12dp"
            app:sl_solidBackgroundColor="@color/demo_card_bg"
            app:sl_shadow1BlurRadius="8dp"
            app:sl_shadow1OffsetY="2dp"
            app:sl_shadow1Color="@color/shadow_black" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginStart="16dp"
            android:orientation="vertical">

            <TextView
                android:id="@+id/titleText"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="16sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title"
                tools:text="Shadow Basics" />

            <TextView
                android:id="@+id/subtitleText"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textSize="13sp"
                android:textColor="#99000000"
                tools:text="Drop &amp; inner shadow fundamentals" />

        </LinearLayout>

    </LinearLayout>

</com.google.android.material.card.MaterialCardView>
```

- [ ] **Step 3: Create DemoCatalogAdapter.kt**

```kotlin
package com.jsg.jsgshadowlayout.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jsg.jsgshadowlayout.R

data class DemoItem(
    val title: String,
    val subtitle: String,
    val activityClass: Class<out Activity>
)

class DemoCatalogAdapter(
    private val items: List<DemoItem>,
    private val onClick: (DemoItem) -> Unit
) : RecyclerView.Adapter<DemoCatalogAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titleText: TextView = view.findViewById(R.id.titleText)
        val subtitleText: TextView = view.findViewById(R.id.subtitleText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_demo_catalog, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.titleText.text = item.title
        holder.subtitleText.text = item.subtitle
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size
}
```

- [ ] **Step 4: Replace MainActivity.kt with catalog logic**

```kotlin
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
```

- [ ] **Step 5: Build the project to verify compilation**

Run: `./gradlew :app:compileDebugKotlin`
Expected: BUILD SUCCESSFUL (may fail because child Activity classes don't exist yet — that's OK, we'll create stub Activities in the next step)

- [ ] **Step 6: Commit**

```bash
git add app/src/main/res/layout/activity_main.xml app/src/main/res/layout/item_demo_catalog.xml app/src/main/java/com/jsg/jsgshadowlayout/adapter/DemoCatalogAdapter.kt app/src/main/java/com/jsg/jsgshadowlayout/MainActivity.kt
git commit -m "feat: add MainActivity catalog with RecyclerView and adapter"
```

---

### Task 5: ShadowBasicActivity — drop/inner shadow presets + interactive controls

**Files:**
- Create: `app/src/main/res/layout/activity_shadow_basic.xml`
- Create: `app/src/main/java/com/jsg/jsgshadowlayout/ShadowBasicActivity.kt`

- [ ] **Step 1: Create activity_shadow_basic.xml layout**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/demo_bg">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:title="@string/catalog_shadow_basic_title"
        app:titleTextColor="@color/black"
        app:navigationIcon="?attr/homeAsUpIndicator" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clipToPadding="false">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <!-- ===== PRESETS SECTION ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/section_presets"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Presets grid: 2 columns -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal">

                <!-- Soft Drop -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1Type="drop"
                        app:sl_shadow1BlurRadius="12dp"
                        app:sl_shadow1OffsetY="4dp"
                        app:sl_shadow1Color="#40000000">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_soft_drop"
                            android:textSize="13sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="blur=12, offset(0,4)"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>

                <!-- Hard Drop -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1Type="drop"
                        app:sl_shadow1BlurRadius="2dp"
                        app:sl_shadow1OffsetX="4dp"
                        app:sl_shadow1OffsetY="4dp"
                        app:sl_shadow1Color="#80000000">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_hard_drop"
                            android:textSize="13sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="blur=2, offset(4,4)"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- Row 2: Inner shadows -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal">

                <!-- Inner Glow -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1Type="inner"
                        app:sl_shadow1BlurRadius="16dp"
                        app:sl_shadow1Color="#60000000">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_inner_glow"
                            android:textSize="13sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="inner, blur=16"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>

                <!-- Inner Inset -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1Type="inner"
                        app:sl_shadow1BlurRadius="4dp"
                        app:sl_shadow1OffsetX="2dp"
                        app:sl_shadow1OffsetY="2dp"
                        app:sl_shadow1SpreadRadius="2dp"
                        app:sl_shadow1Color="#50000000">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_inner_inset"
                            android:textSize="13sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="inner, blur=4, offset(2,2), spread=2"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- ===== INTERACTIVE SECTION ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="32dp"
                android:text="@string/section_interactive"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Preview -->
            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:clipChildren="false"
                android:clipToPadding="false"
                android:padding="32dp">

                <com.jsg.shadowlayout.JSGShadowLayout
                    android:id="@+id/previewShadow"
                    android:layout_width="match_parent"
                    android:layout_height="120dp"
                    app:sl_cornerRadius="16dp"
                    app:sl_solidBackgroundColor="@color/demo_card_bg">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_gravity="center"
                        android:text="@string/sample_content"
                        android:textSize="16sp" />
                </com.jsg.shadowlayout.JSGShadowLayout>
            </FrameLayout>

            <!-- Shadow Type Toggle -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="@string/label_shadow_type"
                android:textSize="14sp"
                android:textStyle="bold" />

            <com.google.android.material.button.MaterialButtonToggleGroup
                android:id="@+id/shadowTypeToggle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                app:singleSelection="true"
                app:selectionRequired="true">

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnDrop"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/label_drop" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnInner"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/label_inner" />
            </com.google.android.material.button.MaterialButtonToggleGroup>

            <!-- Offset X -->
            <TextView
                android:id="@+id/labelOffsetX"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:textSize="14sp" />

            <com.google.android.material.slider.Slider
                android:id="@+id/sliderOffsetX"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:valueFrom="-50"
                android:valueTo="50"
                android:value="0"
                android:stepSize="1" />

            <!-- Offset Y -->
            <TextView
                android:id="@+id/labelOffsetY"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="14sp" />

            <com.google.android.material.slider.Slider
                android:id="@+id/sliderOffsetY"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:valueFrom="-50"
                android:valueTo="50"
                android:value="4"
                android:stepSize="1" />

            <!-- Blur Radius -->
            <TextView
                android:id="@+id/labelBlur"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="14sp" />

            <com.google.android.material.slider.Slider
                android:id="@+id/sliderBlur"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:valueFrom="0"
                android:valueTo="128"
                android:value="12"
                android:stepSize="1" />

            <!-- Spread Radius -->
            <TextView
                android:id="@+id/labelSpread"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="14sp" />

            <com.google.android.material.slider.Slider
                android:id="@+id/sliderSpread"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:valueFrom="-20"
                android:valueTo="50"
                android:value="0"
                android:stepSize="1" />

            <!-- Shadow Color -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="Color"
                android:textSize="14sp"
                android:textStyle="bold" />

            <LinearLayout
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:orientation="horizontal">

                <View
                    android:id="@+id/colorBlack"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_marginEnd="8dp"
                    android:background="@color/shadow_black" />
                <View
                    android:id="@+id/colorGray"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_marginEnd="8dp"
                    android:background="@color/shadow_dark_gray" />
                <View
                    android:id="@+id/colorBlue"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_marginEnd="8dp"
                    android:background="@color/shadow_blue" />
                <View
                    android:id="@+id/colorRed"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:layout_marginEnd="8dp"
                    android:background="@color/shadow_red" />
                <View
                    android:id="@+id/colorPurple"
                    android:layout_width="36dp"
                    android:layout_height="36dp"
                    android:background="@color/shadow_purple" />
            </LinearLayout>

            <!-- Alpha Slider -->
            <TextView
                android:id="@+id/labelAlpha"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:textSize="14sp" />

            <com.google.android.material.slider.Slider
                android:id="@+id/sliderAlpha"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:valueFrom="0"
                android:valueTo="100"
                android:value="50"
                android:stepSize="1" />

            <!-- Enabled Switch -->
            <com.google.android.material.switchmaterial.SwitchMaterial
                android:id="@+id/switchEnabled"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="@string/label_enabled"
                android:checked="true" />

        </LinearLayout>
    </ScrollView>
</LinearLayout>
```

- [ ] **Step 2: Create ShadowBasicActivity.kt**

```kotlin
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
```

- [ ] **Step 3: Build to verify**

Run: `./gradlew :app:compileDebugKotlin`
Expected: May fail due to missing other Activity classes. That's expected — they'll be created in subsequent tasks.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/res/layout/activity_shadow_basic.xml app/src/main/java/com/jsg/jsgshadowlayout/ShadowBasicActivity.kt
git commit -m "feat: add ShadowBasicActivity with presets and interactive controls"
```

---

### Task 6: ShadowAdvancedActivity — multi-layer, blend modes

**Files:**
- Create: `app/src/main/res/layout/activity_shadow_advanced.xml`
- Create: `app/src/main/java/com/jsg/jsgshadowlayout/ShadowAdvancedActivity.kt`

- [ ] **Step 1: Create activity_shadow_advanced.xml layout**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/demo_bg">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:title="@string/catalog_shadow_advanced_title"
        app:titleTextColor="@color/black"
        app:navigationIcon="?attr/homeAsUpIndicator" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clipToPadding="false">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <!-- ===== PRESETS ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/section_presets"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Row 1 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal"
                android:clipChildren="false"
                android:clipToPadding="false">

                <!-- Dual Layer -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1Type="drop"
                        app:sl_shadow1BlurRadius="10dp"
                        app:sl_shadow1OffsetY="6dp"
                        app:sl_shadow1Color="#30000000"
                        app:sl_shadow2Type="drop"
                        app:sl_shadow2BlurRadius="3dp"
                        app:sl_shadow2OffsetX="4dp"
                        app:sl_shadow2OffsetY="2dp"
                        app:sl_shadow2Color="#50000000">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_dual_layer"
                            android:textSize="13sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="2 drop shadows"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>

                <!-- Drop + Inner -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1Type="drop"
                        app:sl_shadow1BlurRadius="10dp"
                        app:sl_shadow1OffsetY="4dp"
                        app:sl_shadow1Color="#40000000"
                        app:sl_shadow2Type="inner"
                        app:sl_shadow2BlurRadius="8dp"
                        app:sl_shadow2Color="#30000000">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_drop_inner"
                            android:textSize="13sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="drop + inner"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- Row 2: Blend modes -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal"
                android:clipChildren="false"
                android:clipToPadding="false">

                <!-- Multiply -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1Type="drop"
                        app:sl_shadow1BlurRadius="12dp"
                        app:sl_shadow1OffsetY="4dp"
                        app:sl_shadow1Color="#60000000"
                        app:sl_shadow1BlendMode="multiply">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_multiply_blend"
                            android:textSize="13sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="blendMode=multiply"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>

                <!-- Screen -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_solidBackgroundColor="#FFE0E0E0"
                        app:sl_shadow1Type="drop"
                        app:sl_shadow1BlurRadius="12dp"
                        app:sl_shadow1OffsetY="4dp"
                        app:sl_shadow1Color="#60000000"
                        app:sl_shadow1BlendMode="screen">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_screen_blend"
                            android:textSize="13sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="blendMode=screen"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- ===== INTERACTIVE ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="32dp"
                android:text="@string/section_interactive"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Preview -->
            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:clipChildren="false"
                android:clipToPadding="false"
                android:padding="32dp">

                <com.jsg.shadowlayout.JSGShadowLayout
                    android:id="@+id/previewShadow"
                    android:layout_width="match_parent"
                    android:layout_height="120dp"
                    app:sl_cornerRadius="16dp"
                    app:sl_solidBackgroundColor="@color/demo_card_bg">

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_gravity="center"
                        android:text="@string/sample_content"
                        android:textSize="16sp" />
                </com.jsg.shadowlayout.JSGShadowLayout>
            </FrameLayout>

            <!-- Shadow count -->
            <TextView
                android:id="@+id/labelShadowCount"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="14sp"
                android:textStyle="bold" />

            <!-- Layer Tab -->
            <com.google.android.material.button.MaterialButtonToggleGroup
                android:id="@+id/layerToggle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                app:singleSelection="true"
                app:selectionRequired="true">

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnLayer1"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/label_shadow_1" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnLayer2"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/label_shadow_2" />
            </com.google.android.material.button.MaterialButtonToggleGroup>

            <!-- Type Toggle -->
            <com.google.android.material.button.MaterialButtonToggleGroup
                android:id="@+id/shadowTypeToggle"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                app:singleSelection="true"
                app:selectionRequired="true">

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnDrop"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/label_drop" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnInner"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/label_inner" />
            </com.google.android.material.button.MaterialButtonToggleGroup>

            <!-- Sliders -->
            <TextView android:id="@+id/labelOffsetX" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="12dp" android:textSize="14sp" />
            <com.google.android.material.slider.Slider android:id="@+id/sliderOffsetX" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="-50" android:valueTo="50" android:value="0" android:stepSize="1" />

            <TextView android:id="@+id/labelOffsetY" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
            <com.google.android.material.slider.Slider android:id="@+id/sliderOffsetY" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="-50" android:valueTo="50" android:value="4" android:stepSize="1" />

            <TextView android:id="@+id/labelBlur" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
            <com.google.android.material.slider.Slider android:id="@+id/sliderBlur" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="128" android:value="12" android:stepSize="1" />

            <TextView android:id="@+id/labelSpread" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
            <com.google.android.material.slider.Slider android:id="@+id/sliderSpread" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="-20" android:valueTo="50" android:value="0" android:stepSize="1" />

            <!-- Blend Mode Spinner -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="@string/label_blend_mode"
                android:textSize="14sp"
                android:textStyle="bold" />

            <Spinner
                android:id="@+id/spinnerBlendMode"
                android:layout_width="match_parent"
                android:layout_height="48dp"
                android:layout_marginTop="4dp" />

            <!-- Action Buttons -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal">

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnAddShadow"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="4dp"
                    android:text="@string/btn_add_shadow" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnRemoveShadow"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="4dp"
                    android:layout_marginEnd="4dp"
                    android:text="@string/btn_remove_shadow" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnClearAll"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="4dp"
                    android:text="@string/btn_clear_all" />
            </LinearLayout>

        </LinearLayout>
    </ScrollView>
</LinearLayout>
```

- [ ] **Step 2: Create ShadowAdvancedActivity.kt**

```kotlin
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
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/res/layout/activity_shadow_advanced.xml app/src/main/java/com/jsg/jsgshadowlayout/ShadowAdvancedActivity.kt
git commit -m "feat: add ShadowAdvancedActivity with multi-layer and blend modes"
```

---

### Task 7: GradientActivity — 4 gradient types + interactive controls

**Files:**
- Create: `app/src/main/res/layout/activity_gradient.xml`
- Create: `app/src/main/java/com/jsg/jsgshadowlayout/GradientActivity.kt`

- [ ] **Step 1: Create activity_gradient.xml layout**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/demo_bg">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:title="@string/catalog_gradient_title"
        app:titleTextColor="@color/black"
        app:navigationIcon="?attr/homeAsUpIndicator" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clipToPadding="false">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <!-- ===== PRESETS ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/section_presets"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Row 1 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal">

                <!-- Linear Sunset -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_gradientType="linear"
                        app:sl_gradientAngle="45"
                        app:sl_gradientStartColor="@color/gradient_orange"
                        app:sl_gradientEndColor="@color/gradient_peach">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_linear_sunset"
                            android:textSize="13sp"
                            android:textColor="@color/white" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="linear, angle=45"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>

                <!-- Radial Spotlight -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_gradientType="radial"
                        app:sl_gradientStartColor="@color/gradient_white"
                        app:sl_gradientEndColor="@color/gradient_dark">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_radial_spotlight"
                            android:textSize="13sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="radial, center(0.5,0.5)"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- Row 2 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal">

                <!-- Sweep Rainbow -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:id="@+id/presetSweepRainbow"
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_sweep_rainbow"
                            android:textSize="13sp"
                            android:textColor="@color/white" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="sweep, 4 colors"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>

                <!-- Diamond Glow -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_gradientType="diamond"
                        app:sl_gradientStartColor="@color/gradient_cream"
                        app:sl_gradientEndColor="@color/gradient_charcoal">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_gravity="center"
                            android:text="@string/preset_diamond_glow"
                            android:textSize="13sp"
                            android:textColor="@color/white" />
                    </com.jsg.shadowlayout.JSGShadowLayout>

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="4dp"
                        android:text="diamond"
                        android:textSize="11sp"
                        android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- ===== INTERACTIVE ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="32dp"
                android:text="@string/section_interactive"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Preview -->
            <com.jsg.shadowlayout.JSGShadowLayout
                android:id="@+id/previewGradient"
                android:layout_width="match_parent"
                android:layout_height="160dp"
                android:layout_marginTop="12dp"
                app:sl_cornerRadius="16dp" />

            <!-- Gradient Type -->
            <com.google.android.material.button.MaterialButtonToggleGroup
                android:id="@+id/gradientTypeToggle"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                app:singleSelection="true"
                app:selectionRequired="true">

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnLinear"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/label_linear" />
                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnRadial"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/label_radial" />
                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnSweep"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/label_sweep" />
                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnDiamond"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/label_diamond" />
            </com.google.android.material.button.MaterialButtonToggleGroup>

            <!-- Start Color row -->
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="12dp" android:text="@string/label_start_color" android:textSize="14sp" android:textStyle="bold" />
            <LinearLayout android:id="@+id/startColorRow" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:orientation="horizontal" />

            <!-- End Color row -->
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:text="@string/label_end_color" android:textSize="14sp" android:textStyle="bold" />
            <LinearLayout android:id="@+id/endColorRow" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:orientation="horizontal" />

            <!-- Linear: Angle -->
            <LinearLayout
                android:id="@+id/linearControls"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:visibility="visible">
                <TextView android:id="@+id/labelAngle" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="12dp" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderAngle" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="360" android:value="45" android:stepSize="1" />
            </LinearLayout>

            <!-- Radial/Sweep/Diamond: Center + Radius -->
            <LinearLayout
                android:id="@+id/radialControls"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:visibility="gone">
                <TextView android:id="@+id/labelCenterX" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="12dp" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderCenterX" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="1" android:value="0.5" />
                <TextView android:id="@+id/labelCenterY" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderCenterY" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="1" android:value="0.5" />
                <TextView android:id="@+id/labelRadiusX" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderRadiusX" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="1" android:value="0.5" />
                <TextView android:id="@+id/labelRadiusY" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderRadiusY" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="1" android:value="0.5" />
                <TextView android:id="@+id/labelRotation" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderRotation" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="360" android:value="0" android:stepSize="1" />
            </LinearLayout>

            <!-- Opacity -->
            <TextView android:id="@+id/labelOpacity" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="12dp" android:textSize="14sp" />
            <com.google.android.material.slider.Slider android:id="@+id/sliderOpacity" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="1" android:value="1" />

        </LinearLayout>
    </ScrollView>
</LinearLayout>
```

- [ ] **Step 2: Create GradientActivity.kt**

```kotlin
package com.jsg.jsgshadowlayout

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.slider.Slider
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType

class GradientActivity : AppCompatActivity() {

    private lateinit var previewGradient: JSGShadowLayout
    private var gradientType = GradientType.LINEAR
    private var startColor = 0xFFFF6B35.toInt()
    private var endColor = 0xFFF7C59F.toInt()

    private val colorPalette = intArrayOf(
        0xFFF44336.toInt(), 0xFFFF6B35.toInt(), 0xFFFFEB3B.toInt(),
        0xFF4CAF50.toInt(), 0xFF2196F3.toInt(), 0xFF9C27B0.toInt(),
        0xFFFFFFFF.toInt(), 0xFFE0E0E0.toInt(), 0xFF2C3E50.toInt(),
        0xFF1A1A2E.toInt(), 0xFFE8D5B7.toInt(), 0xFF00BCD4.toInt()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gradient)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        previewGradient = findViewById(R.id.previewGradient)

        // Setup sweep rainbow preset (needs 4 colors, can't be done in XML)
        findViewById<JSGShadowLayout>(R.id.presetSweepRainbow).setGradient(
            GradientConfig(
                type = GradientType.SWEEP,
                colors = listOf(0xFFF44336.toInt(), 0xFFFFEB3B.toInt(), 0xFF4CAF50.toInt(), 0xFF2196F3.toInt(), 0xFFF44336.toInt())
            )
        )

        setupColorRows()
        setupTypeToggle()
        setupSliders()
        updateGradient()
        updateLabels()
    }

    private fun setupColorRows() {
        val startRow = findViewById<LinearLayout>(R.id.startColorRow)
        val endRow = findViewById<LinearLayout>(R.id.endColorRow)
        val size = (36 * resources.displayMetrics.density).toInt()
        val margin = (6 * resources.displayMetrics.density).toInt()

        colorPalette.forEach { color ->
            startRow.addView(createColorChip(color, size, margin) {
                startColor = color
                updateGradient()
            })
            endRow.addView(createColorChip(color, size, margin) {
                endColor = color
                updateGradient()
            })
        }
    }

    private fun createColorChip(color: Int, size: Int, margin: Int, onClick: () -> Unit): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = margin }
            setBackgroundColor(color)
            setOnClickListener { onClick() }
        }
    }

    private fun setupTypeToggle() {
        val toggle = findViewById<MaterialButtonToggleGroup>(R.id.gradientTypeToggle)
        toggle.check(R.id.btnLinear)
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                gradientType = when (checkedId) {
                    R.id.btnLinear -> GradientType.LINEAR
                    R.id.btnRadial -> GradientType.RADIAL
                    R.id.btnSweep -> GradientType.SWEEP
                    R.id.btnDiamond -> GradientType.DIAMOND
                    else -> GradientType.LINEAR
                }
                val linearControls = findViewById<View>(R.id.linearControls)
                val radialControls = findViewById<View>(R.id.radialControls)
                linearControls.visibility = if (gradientType == GradientType.LINEAR) View.VISIBLE else View.GONE
                radialControls.visibility = if (gradientType != GradientType.LINEAR) View.VISIBLE else View.GONE
                updateGradient()
            }
        }
    }

    private fun setupSliders() {
        val listener = Slider.OnChangeListener { _, _, _ ->
            updateLabels()
            updateGradient()
        }
        listOf(
            R.id.sliderAngle, R.id.sliderCenterX, R.id.sliderCenterY,
            R.id.sliderRadiusX, R.id.sliderRadiusY, R.id.sliderRotation,
            R.id.sliderOpacity
        ).forEach { id -> findViewById<Slider>(id).addOnChangeListener(listener) }
    }

    private fun updateGradient() {
        val config = when (gradientType) {
            GradientType.LINEAR -> GradientConfig(
                type = GradientType.LINEAR,
                colors = listOf(startColor, endColor),
                angle = findViewById<Slider>(R.id.sliderAngle).value,
                opacity = findViewById<Slider>(R.id.sliderOpacity).value
            )
            else -> GradientConfig(
                type = gradientType,
                colors = listOf(startColor, endColor),
                centerX = findViewById<Slider>(R.id.sliderCenterX).value,
                centerY = findViewById<Slider>(R.id.sliderCenterY).value,
                radiusX = findViewById<Slider>(R.id.sliderRadiusX).value,
                radiusY = findViewById<Slider>(R.id.sliderRadiusY).value,
                rotation = findViewById<Slider>(R.id.sliderRotation).value,
                opacity = findViewById<Slider>(R.id.sliderOpacity).value
            )
        }
        previewGradient.setGradient(config)
    }

    private fun updateLabels() {
        findViewById<TextView>(R.id.labelAngle).text = getString(R.string.label_angle, findViewById<Slider>(R.id.sliderAngle).value.toInt())
        findViewById<TextView>(R.id.labelCenterX).text = getString(R.string.label_center_x, findViewById<Slider>(R.id.sliderCenterX).value)
        findViewById<TextView>(R.id.labelCenterY).text = getString(R.string.label_center_y, findViewById<Slider>(R.id.sliderCenterY).value)
        findViewById<TextView>(R.id.labelRadiusX).text = getString(R.string.label_radius_x, findViewById<Slider>(R.id.sliderRadiusX).value)
        findViewById<TextView>(R.id.labelRadiusY).text = getString(R.string.label_radius_y, findViewById<Slider>(R.id.sliderRadiusY).value)
        findViewById<TextView>(R.id.labelRotation).text = getString(R.string.label_rotation, findViewById<Slider>(R.id.sliderRotation).value.toInt())
        findViewById<TextView>(R.id.labelOpacity).text = getString(R.string.label_opacity, findViewById<Slider>(R.id.sliderOpacity).value)
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/res/layout/activity_gradient.xml app/src/main/java/com/jsg/jsgshadowlayout/GradientActivity.kt
git commit -m "feat: add GradientActivity with 4 gradient types and interactive controls"
```

---

### Task 8: CornerRadiusActivity — per-corner + superellipse

**Files:**
- Create: `app/src/main/res/layout/activity_corner_radius.xml`
- Create: `app/src/main/java/com/jsg/jsgshadowlayout/CornerRadiusActivity.kt`

- [ ] **Step 1: Create activity_corner_radius.xml layout**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/demo_bg">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:title="@string/catalog_corner_title"
        app:titleTextColor="@color/black"
        app:navigationIcon="?attr/homeAsUpIndicator" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clipToPadding="false">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <!-- ===== PRESETS ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/section_presets"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Row 1: Smoothing comparison -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal"
                android:clipChildren="false"
                android:clipToPadding="false">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="4dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="70dp"
                        app:sl_cornerRadius="24dp"
                        app:sl_cornerSmoothing="0"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="2dp"
                        app:sl_shadow1Color="#30000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/preset_uniform_round" android:textSize="11sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="smooth=0" android:textSize="11sp" android:textColor="#99000000" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="4dp"
                    android:layout_marginEnd="4dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="70dp"
                        app:sl_cornerRadius="24dp"
                        app:sl_cornerSmoothing="0.6"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="2dp"
                        app:sl_shadow1Color="#30000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/preset_superellipse" android:textSize="11sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="smooth=0.6" android:textSize="11sp" android:textColor="#99000000" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="4dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="70dp"
                        app:sl_cornerRadius="24dp"
                        app:sl_cornerSmoothing="1"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="2dp"
                        app:sl_shadow1Color="#30000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/preset_full_superellipse" android:textSize="11sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="smooth=1.0" android:textSize="11sp" android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- Row 2: Mixed + Pill -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal"
                android:clipChildren="false"
                android:clipToPadding="false">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="70dp"
                        app:sl_cornerRadiusTopLeft="32dp"
                        app:sl_cornerRadiusTopRight="0dp"
                        app:sl_cornerRadiusBottomRight="32dp"
                        app:sl_cornerRadiusBottomLeft="0dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="2dp"
                        app:sl_shadow1Color="#30000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/preset_mixed_corners" android:textSize="11sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="TL=32, BR=32, rest=0" android:textSize="11sp" android:textColor="#99000000" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="48dp"
                        app:sl_cornerRadius="999dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="2dp"
                        app:sl_shadow1Color="#30000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/preset_pill_shape" android:textSize="11sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="radius=999" android:textSize="11sp" android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- ===== INTERACTIVE ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="32dp"
                android:text="@string/section_interactive"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Comparison: side by side -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal"
                android:clipChildren="false"
                android:clipToPadding="false"
                android:gravity="center">

                <FrameLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:clipChildren="false"
                    android:clipToPadding="false"
                    android:padding="20dp">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:id="@+id/previewNoSmoothing"
                        android:layout_width="match_parent"
                        android:layout_height="100dp"
                        app:sl_cornerRadius="24dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="2dp"
                        app:sl_shadow1Color="#40000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="smooth=0" android:textSize="12sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                </FrameLayout>

                <FrameLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:clipChildren="false"
                    android:clipToPadding="false"
                    android:padding="20dp">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:id="@+id/previewWithSmoothing"
                        android:layout_width="match_parent"
                        android:layout_height="100dp"
                        app:sl_cornerRadius="24dp"
                        app:sl_solidBackgroundColor="@color/demo_card_bg"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="2dp"
                        app:sl_shadow1Color="#40000000">
                        <TextView android:id="@+id/previewSmoothingLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="smooth=0.6" android:textSize="12sp" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                </FrameLayout>
            </LinearLayout>

            <!-- Uniform toggle -->
            <com.google.android.material.switchmaterial.SwitchMaterial
                android:id="@+id/switchUniform"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="@string/label_uniform_mode"
                android:checked="true" />

            <!-- Uniform slider -->
            <TextView android:id="@+id/labelUniformRadius" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:textSize="14sp" />
            <com.google.android.material.slider.Slider android:id="@+id/sliderUniformRadius" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="100" android:value="24" android:stepSize="1" />

            <!-- Per-corner sliders (hidden by default) -->
            <LinearLayout android:id="@+id/perCornerControls" android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical" android:visibility="gone">
                <TextView android:id="@+id/labelTopLeft" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderTopLeft" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="100" android:value="24" android:stepSize="1" />
                <TextView android:id="@+id/labelTopRight" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderTopRight" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="100" android:value="24" android:stepSize="1" />
                <TextView android:id="@+id/labelBottomRight" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderBottomRight" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="100" android:value="24" android:stepSize="1" />
                <TextView android:id="@+id/labelBottomLeft" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="14sp" />
                <com.google.android.material.slider.Slider android:id="@+id/sliderBottomLeft" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="100" android:value="24" android:stepSize="1" />
            </LinearLayout>

            <!-- Smoothing slider -->
            <TextView android:id="@+id/labelSmoothing" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:textSize="14sp" />
            <com.google.android.material.slider.Slider android:id="@+id/sliderSmoothing" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="1" android:value="0.6" />

        </LinearLayout>
    </ScrollView>
</LinearLayout>
```

- [ ] **Step 2: Create CornerRadiusActivity.kt**

```kotlin
package com.jsg.jsgshadowlayout

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.CornerRadiusConfig

class CornerRadiusActivity : AppCompatActivity() {

    private lateinit var previewNoSmoothing: JSGShadowLayout
    private lateinit var previewWithSmoothing: JSGShadowLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_corner_radius)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        previewNoSmoothing = findViewById(R.id.previewNoSmoothing)
        previewWithSmoothing = findViewById(R.id.previewWithSmoothing)

        setupUniformToggle()
        setupSliders()
        updateLabels()
        updateCorners()
    }

    private fun setupUniformToggle() {
        val switchUniform = findViewById<SwitchMaterial>(R.id.switchUniform)
        val uniformSlider = findViewById<View>(R.id.sliderUniformRadius)
        val uniformLabel = findViewById<View>(R.id.labelUniformRadius)
        val perCorner = findViewById<View>(R.id.perCornerControls)

        switchUniform.setOnCheckedChangeListener { _, isChecked ->
            uniformSlider.visibility = if (isChecked) View.VISIBLE else View.GONE
            uniformLabel.visibility = if (isChecked) View.VISIBLE else View.GONE
            perCorner.visibility = if (isChecked) View.GONE else View.VISIBLE
            updateCorners()
        }
    }

    private fun setupSliders() {
        val listener = Slider.OnChangeListener { _, _, _ ->
            updateLabels()
            updateCorners()
        }
        listOf(
            R.id.sliderUniformRadius,
            R.id.sliderTopLeft, R.id.sliderTopRight,
            R.id.sliderBottomRight, R.id.sliderBottomLeft,
            R.id.sliderSmoothing
        ).forEach { id -> findViewById<Slider>(id).addOnChangeListener(listener) }
    }

    private fun updateCorners() {
        val dp = resources.displayMetrics.density
        val smoothing = findViewById<Slider>(R.id.sliderSmoothing).value
        val isUniform = findViewById<SwitchMaterial>(R.id.switchUniform).isChecked

        val (tl, tr, br, bl) = if (isUniform) {
            val r = findViewById<Slider>(R.id.sliderUniformRadius).value * dp
            listOf(r, r, r, r)
        } else {
            listOf(
                findViewById<Slider>(R.id.sliderTopLeft).value * dp,
                findViewById<Slider>(R.id.sliderTopRight).value * dp,
                findViewById<Slider>(R.id.sliderBottomRight).value * dp,
                findViewById<Slider>(R.id.sliderBottomLeft).value * dp
            )
        }

        previewNoSmoothing.setCornerRadius(CornerRadiusConfig(tl, tr, br, bl, 0f))
        previewWithSmoothing.setCornerRadius(CornerRadiusConfig(tl, tr, br, bl, smoothing))

        findViewById<TextView>(R.id.previewSmoothingLabel).text = "smooth=%.2f".format(smoothing)
    }

    private fun updateLabels() {
        val uniform = findViewById<Slider>(R.id.sliderUniformRadius).value.toInt()
        val smoothing = findViewById<Slider>(R.id.sliderSmoothing).value

        findViewById<TextView>(R.id.labelUniformRadius).text = getString(R.string.label_corner_radius, uniform)
        findViewById<TextView>(R.id.labelSmoothing).text = getString(R.string.label_smoothing, smoothing)

        findViewById<TextView>(R.id.labelTopLeft).text = getString(R.string.label_top_left, findViewById<Slider>(R.id.sliderTopLeft).value.toInt())
        findViewById<TextView>(R.id.labelTopRight).text = getString(R.string.label_top_right, findViewById<Slider>(R.id.sliderTopRight).value.toInt())
        findViewById<TextView>(R.id.labelBottomRight).text = getString(R.string.label_bottom_right, findViewById<Slider>(R.id.sliderBottomRight).value.toInt())
        findViewById<TextView>(R.id.labelBottomLeft).text = getString(R.string.label_bottom_left, findViewById<Slider>(R.id.sliderBottomLeft).value.toInt())
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/res/layout/activity_corner_radius.xml app/src/main/java/com/jsg/jsgshadowlayout/CornerRadiusActivity.kt
git commit -m "feat: add CornerRadiusActivity with superellipse comparison"
```

---

### Task 9: BackgroundActivity — solid, drawable, gradient backgrounds

**Files:**
- Create: `app/src/main/res/layout/activity_background.xml`
- Create: `app/src/main/java/com/jsg/jsgshadowlayout/BackgroundActivity.kt`

- [ ] **Step 1: Create activity_background.xml layout**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/demo_bg">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:title="@string/catalog_background_title"
        app:titleTextColor="@color/black"
        app:navigationIcon="?attr/homeAsUpIndicator" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clipToPadding="false">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">

            <!-- ===== PRESETS ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="@string/section_presets"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Row 1 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal"
                android:clipChildren="false"
                android:clipToPadding="false">

                <!-- Solid Color -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_solidBackgroundColor="@color/bg_blue"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="3dp"
                        app:sl_shadow1Color="#40000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/preset_solid_color" android:textSize="13sp" android:textColor="@color/white" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="solidBG=#2196F3" android:textSize="11sp" android:textColor="#99000000" />
                </LinearLayout>

                <!-- Gradient BG -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_gradientType="linear"
                        app:sl_gradientStartColor="@color/gradient_blue"
                        app:sl_gradientEndColor="@color/gradient_purple"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="3dp"
                        app:sl_shadow1Color="#40000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/preset_gradient_bg" android:textSize="13sp" android:textColor="@color/white" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="linear blue→purple" android:textSize="11sp" android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- Row 2: Drawable presets (configured in code) -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal"
                android:clipChildren="false"
                android:clipToPadding="false">

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:id="@+id/presetDrawable"
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="3dp"
                        app:sl_shadow1Color="#40000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/preset_drawable_bg" android:textSize="13sp" android:textColor="@color/white" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="setBgDrawableRes (code)" android:textSize="11sp" android:textColor="#99000000" />
                </LinearLayout>

                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:orientation="vertical"
                    android:gravity="center_horizontal">

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:id="@+id/presetGradientOverDrawable"
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        app:sl_cornerRadius="16dp"
                        app:sl_shadow1BlurRadius="8dp"
                        app:sl_shadow1OffsetY="3dp"
                        app:sl_shadow1Color="#40000000">
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/preset_gradient_over_drawable" android:textSize="13sp" android:textColor="@color/white" />
                    </com.jsg.shadowlayout.JSGShadowLayout>
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="drawable + gradient overlay" android:textSize="11sp" android:textColor="#99000000" />
                </LinearLayout>
            </LinearLayout>

            <!-- ===== INTERACTIVE ===== -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="32dp"
                android:text="@string/section_interactive"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="@color/demo_section_title" />

            <!-- Preview -->
            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:clipChildren="false"
                android:clipToPadding="false"
                android:padding="24dp">

                <com.jsg.shadowlayout.JSGShadowLayout
                    android:id="@+id/previewBg"
                    android:layout_width="match_parent"
                    android:layout_height="120dp"
                    app:sl_cornerRadius="16dp"
                    app:sl_solidBackgroundColor="@color/bg_blue"
                    app:sl_shadow1BlurRadius="10dp"
                    app:sl_shadow1OffsetY="4dp"
                    app:sl_shadow1Color="#40000000">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/sample_content" android:textSize="16sp" android:textColor="@color/white" />
                </com.jsg.shadowlayout.JSGShadowLayout>
            </FrameLayout>

            <!-- Background Type -->
            <com.google.android.material.button.MaterialButtonToggleGroup
                android:id="@+id/bgTypeToggle"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                app:singleSelection="true"
                app:selectionRequired="true">

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnSolid"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/label_solid" />
                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnGradient"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/label_gradient" />
                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnDrawable"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/label_drawable" />
            </com.google.android.material.button.MaterialButtonToggleGroup>

            <!-- Solid color chips -->
            <LinearLayout
                android:id="@+id/solidColorRow"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal" />

            <!-- Gradient controls (hidden by default) -->
            <LinearLayout
                android:id="@+id/gradientControls"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:visibility="gone">

                <LinearLayout android:id="@+id/gradStartColorRow" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:orientation="horizontal" />
                <LinearLayout android:id="@+id/gradEndColorRow" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:orientation="horizontal" />
            </LinearLayout>

            <!-- Drawable buttons (hidden by default) -->
            <LinearLayout
                android:id="@+id/drawableControls"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:orientation="horizontal"
                android:visibility="gone">

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnLandscape"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="8dp"
                    android:text="Landscape" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnAvatar"
                    style="?attr/materialButtonOutlinedStyle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="Avatar" />
            </LinearLayout>

            <!-- Corner Radius -->
            <TextView android:id="@+id/labelCorner" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="16dp" android:textSize="14sp" />
            <com.google.android.material.slider.Slider android:id="@+id/sliderCorner" android:layout_width="match_parent" android:layout_height="wrap_content" android:valueFrom="0" android:valueTo="48" android:value="16" android:stepSize="1" />

        </LinearLayout>
    </ScrollView>
</LinearLayout>
```

- [ ] **Step 2: Create BackgroundActivity.kt**

```kotlin
package com.jsg.jsgshadowlayout

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.slider.Slider
import com.jsg.shadowlayout.JSGShadowLayout
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType

class BackgroundActivity : AppCompatActivity() {

    private lateinit var previewBg: JSGShadowLayout
    private var gradStartColor = 0xFF2196F3.toInt()
    private var gradEndColor = 0xFF9C27B0.toInt()

    private val solidColors = intArrayOf(
        0xFF2196F3.toInt(), 0xFF4CAF50.toInt(), 0xFFFF9800.toInt(), 0xFFF44336.toInt(),
        0xFF9C27B0.toInt(), 0xFF009688.toInt(), 0xFFE91E63.toInt(), 0xFFFFC107.toInt()
    )

    private val gradColors = intArrayOf(
        0xFFF44336.toInt(), 0xFFFF6B35.toInt(), 0xFFFFEB3B.toInt(),
        0xFF4CAF50.toInt(), 0xFF2196F3.toInt(), 0xFF9C27B0.toInt()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_background)

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setNavigationOnClickListener { finish() }

        previewBg = findViewById(R.id.previewBg)

        // Setup drawable presets (code-only)
        findViewById<JSGShadowLayout>(R.id.presetDrawable).setBgDrawableRes(R.drawable.sample_landscape)
        findViewById<JSGShadowLayout>(R.id.presetGradientOverDrawable).apply {
            setBgDrawableRes(R.drawable.sample_landscape)
            // Note: setBgDrawable clears gradients, so we add gradient overlay manually after
            // For this demo, we show the drawable; a true overlay would need custom rendering
        }

        setupBgTypeToggle()
        setupSolidColorRow()
        setupGradientColorRows()
        setupDrawableButtons()
        setupCornerSlider()
        updateCornerLabel()
    }

    private fun setupBgTypeToggle() {
        val toggle = findViewById<MaterialButtonToggleGroup>(R.id.bgTypeToggle)
        toggle.check(R.id.btnSolid)
        toggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                val solidRow = findViewById<View>(R.id.solidColorRow)
                val gradControls = findViewById<View>(R.id.gradientControls)
                val drawableControls = findViewById<View>(R.id.drawableControls)
                solidRow.visibility = View.GONE
                gradControls.visibility = View.GONE
                drawableControls.visibility = View.GONE
                when (checkedId) {
                    R.id.btnSolid -> {
                        solidRow.visibility = View.VISIBLE
                        previewBg.setSolidBackground(0xFF2196F3.toInt())
                    }
                    R.id.btnGradient -> {
                        gradControls.visibility = View.VISIBLE
                        applyGradient()
                    }
                    R.id.btnDrawable -> {
                        drawableControls.visibility = View.VISIBLE
                        previewBg.setBgDrawableRes(R.drawable.sample_landscape)
                    }
                }
            }
        }
    }

    private fun setupSolidColorRow() {
        val row = findViewById<LinearLayout>(R.id.solidColorRow)
        val size = (36 * resources.displayMetrics.density).toInt()
        val margin = (6 * resources.displayMetrics.density).toInt()
        solidColors.forEach { color ->
            row.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = margin }
                setBackgroundColor(color)
                setOnClickListener {
                    previewBg.setSolidBackground(color)
                }
            })
        }
    }

    private fun setupGradientColorRows() {
        val startRow = findViewById<LinearLayout>(R.id.gradStartColorRow)
        val endRow = findViewById<LinearLayout>(R.id.gradEndColorRow)
        val size = (36 * resources.displayMetrics.density).toInt()
        val margin = (6 * resources.displayMetrics.density).toInt()
        gradColors.forEach { color ->
            startRow.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = margin }
                setBackgroundColor(color)
                setOnClickListener { gradStartColor = color; applyGradient() }
            })
            endRow.addView(View(this).apply {
                layoutParams = LinearLayout.LayoutParams(size, size).apply { marginEnd = margin }
                setBackgroundColor(color)
                setOnClickListener { gradEndColor = color; applyGradient() }
            })
        }
    }

    private fun setupDrawableButtons() {
        findViewById<View>(R.id.btnLandscape).setOnClickListener {
            previewBg.setBgDrawableRes(R.drawable.sample_landscape)
        }
        findViewById<View>(R.id.btnAvatar).setOnClickListener {
            previewBg.setBgDrawableRes(R.drawable.sample_avatar)
        }
    }

    private fun setupCornerSlider() {
        findViewById<Slider>(R.id.sliderCorner).addOnChangeListener { _, value, _ ->
            val dp = resources.displayMetrics.density
            previewBg.setCornerRadius(value * dp)
            updateCornerLabel()
        }
    }

    private fun applyGradient() {
        previewBg.setGradient(GradientConfig(
            type = GradientType.LINEAR,
            colors = listOf(gradStartColor, gradEndColor)
        ))
    }

    private fun updateCornerLabel() {
        val value = findViewById<Slider>(R.id.sliderCorner).value.toInt()
        findViewById<TextView>(R.id.labelCorner).text = getString(R.string.label_corner_radius, value)
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/res/layout/activity_background.xml app/src/main/java/com/jsg/jsgshadowlayout/BackgroundActivity.kt
git commit -m "feat: add BackgroundActivity with solid, drawable, and gradient demos"
```

---

### Task 10: ProgrammaticApiActivity — code-only API demos

**Files:**
- Create: `app/src/main/res/layout/activity_programmatic_api.xml`
- Create: `app/src/main/java/com/jsg/jsgshadowlayout/ProgrammaticApiActivity.kt`

- [ ] **Step 1: Create activity_programmatic_api.xml layout**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/demo_bg">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:title="@string/catalog_api_title"
        app:titleTextColor="@color/black"
        app:navigationIcon="?attr/homeAsUpIndicator" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clipToPadding="false"
        android:clipChildren="false">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp"
            android:clipChildren="false"
            android:clipToPadding="false">

            <!-- === configure{} Block === -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="16dp"
                app:cardCornerRadius="12dp"
                app:cardElevation="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_configure_block" android:textSize="16sp" android:textStyle="bold" />
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="@string/code_configure" android:textSize="11sp" android:fontFamily="monospace" android:textColor="#99000000" />

                    <FrameLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:clipChildren="false"
                        android:clipToPadding="false"
                        android:padding="20dp">
                        <com.jsg.shadowlayout.JSGShadowLayout
                            android:id="@+id/configurePreview"
                            android:layout_width="match_parent"
                            android:layout_height="80dp" />
                    </FrameLayout>

                    <com.google.android.material.button.MaterialButton
                        android:id="@+id/btnApplyConfig"
                        style="?attr/materialButtonOutlinedStyle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/btn_apply_config" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- === Dynamic Shadows === -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="16dp"
                app:cardCornerRadius="12dp"
                app:cardElevation="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_dynamic_shadows" android:textSize="16sp" android:textStyle="bold" />
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="@string/code_add_shadow" android:textSize="11sp" android:fontFamily="monospace" android:textColor="#99000000" />

                    <FrameLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:clipChildren="false"
                        android:clipToPadding="false"
                        android:padding="20dp">
                        <com.jsg.shadowlayout.JSGShadowLayout
                            android:id="@+id/dynamicShadowPreview"
                            android:layout_width="match_parent"
                            android:layout_height="80dp"
                            app:sl_cornerRadius="16dp"
                            app:sl_solidBackgroundColor="@color/demo_card_bg" />
                    </FrameLayout>

                    <TextView android:id="@+id/dynamicShadowCount" android:layout_width="wrap_content" android:layout_height="wrap_content" android:textSize="13sp" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:orientation="horizontal">
                        <com.google.android.material.button.MaterialButton android:id="@+id/btnAddShadow" style="?attr/materialButtonOutlinedStyle" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:layout_marginEnd="4dp" android:text="@string/btn_add_shadow" />
                        <com.google.android.material.button.MaterialButton android:id="@+id/btnRemoveShadow" style="?attr/materialButtonOutlinedStyle" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:layout_marginStart="4dp" android:layout_marginEnd="4dp" android:text="@string/btn_remove_shadow" />
                        <com.google.android.material.button.MaterialButton android:id="@+id/btnClearShadows" style="?attr/materialButtonOutlinedStyle" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:layout_marginStart="4dp" android:text="@string/btn_clear_all" />
                    </LinearLayout>
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- === Shadow Animation === -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="16dp"
                app:cardCornerRadius="12dp"
                app:cardElevation="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_shadow_animation" android:textSize="16sp" android:textStyle="bold" />
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="@string/code_animate" android:textSize="11sp" android:fontFamily="monospace" android:textColor="#99000000" />

                    <FrameLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:clipChildren="false"
                        android:clipToPadding="false"
                        android:padding="20dp">
                        <com.jsg.shadowlayout.JSGShadowLayout
                            android:id="@+id/animatePreview"
                            android:layout_width="match_parent"
                            android:layout_height="80dp"
                            app:sl_cornerRadius="16dp"
                            app:sl_solidBackgroundColor="@color/demo_card_bg" />
                    </FrameLayout>

                    <com.google.android.material.button.MaterialButton
                        android:id="@+id/btnAnimate"
                        style="?attr/materialButtonOutlinedStyle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/btn_animate" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- === Ripple Effect === -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="16dp"
                app:cardCornerRadius="12dp"
                app:cardElevation="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_ripple_effect" android:textSize="16sp" android:textStyle="bold" />
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="@string/code_ripple" android:textSize="11sp" android:fontFamily="monospace" android:textColor="#99000000" />

                    <FrameLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="12dp"
                        android:clipChildren="false"
                        android:clipToPadding="false"
                        android:padding="20dp">
                        <com.jsg.shadowlayout.JSGShadowLayout
                            android:id="@+id/ripplePreview"
                            android:layout_width="match_parent"
                            android:layout_height="80dp"
                            app:sl_cornerRadius="16dp"
                            app:sl_solidBackgroundColor="@color/demo_card_bg"
                            app:sl_shadow1BlurRadius="8dp"
                            app:sl_shadow1OffsetY="3dp"
                            app:sl_shadow1Color="#40000000">
                            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="Tap me!" android:textSize="14sp" />
                        </com.jsg.shadowlayout.JSGShadowLayout>
                    </FrameLayout>

                    <com.google.android.material.button.MaterialButton
                        android:id="@+id/btnToggleRipple"
                        style="?attr/materialButtonOutlinedStyle"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="@string/btn_toggle_ripple" />
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

            <!-- === Multi-Gradient === -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="16dp"
                app:cardCornerRadius="12dp"
                app:cardElevation="1dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="16dp">

                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_multi_gradient" android:textSize="16sp" android:textStyle="bold" />
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="@string/code_multi_gradient" android:textSize="11sp" android:fontFamily="monospace" android:textColor="#99000000" />

                    <com.jsg.shadowlayout.JSGShadowLayout
                        android:id="@+id/multiGradientPreview"
                        android:layout_width="match_parent"
                        android:layout_height="120dp"
                        android:layout_marginTop="12dp"
                        app:sl_cornerRadius="16dp" />

                    <TextView android:id="@+id/gradientCount" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:textSize="13sp" />

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="8dp"
                        android:orientation="horizontal">
                        <com.google.android.material.button.MaterialButton android:id="@+id/btnAddGradient" style="?attr/materialButtonOutlinedStyle" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:layout_marginEnd="4dp" android:text="@string/btn_add_gradient" />
                        <com.google.android.material.button.MaterialButton android:id="@+id/btnRemoveGradient" style="?attr/materialButtonOutlinedStyle" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:layout_marginStart="4dp" android:text="@string/btn_remove_gradient" />
                    </LinearLayout>
                </LinearLayout>
            </com.google.android.material.card.MaterialCardView>

        </LinearLayout>
    </ScrollView>
</LinearLayout>
```

- [ ] **Step 2: Create ProgrammaticApiActivity.kt**

```kotlin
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
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/res/layout/activity_programmatic_api.xml app/src/main/java/com/jsg/jsgshadowlayout/ProgrammaticApiActivity.kt
git commit -m "feat: add ProgrammaticApiActivity with configure, animation, ripple demos"
```

---

### Task 11: CombinedShowcaseActivity — real-world card designs

**Files:**
- Create: `app/src/main/res/layout/activity_combined_showcase.xml`
- Create: `app/src/main/java/com/jsg/jsgshadowlayout/CombinedShowcaseActivity.kt`

- [ ] **Step 1: Create activity_combined_showcase.xml layout**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/demo_bg">

    <com.google.android.material.appbar.MaterialToolbar
        android:id="@+id/toolbar"
        android:layout_width="match_parent"
        android:layout_height="?attr/actionBarSize"
        app:title="@string/catalog_showcase_title"
        app:titleTextColor="@color/black"
        app:navigationIcon="?attr/homeAsUpIndicator" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clipToPadding="false"
        android:clipChildren="false">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp"
            android:clipChildren="false"
            android:clipToPadding="false">

            <!-- Neumorphism Card -->
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_neumorphism" android:textSize="16sp" android:textStyle="bold" android:textColor="@color/demo_section_title" />
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/desc_neumorphism" android:textSize="12sp" android:textColor="#99000000" />
            <FrameLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:layout_marginBottom="24dp" android:clipChildren="false" android:clipToPadding="false" android:padding="16dp">
                <com.jsg.shadowlayout.JSGShadowLayout
                    android:id="@+id/neumorphCard"
                    android:layout_width="match_parent"
                    android:layout_height="100dp">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/label_neumorphism" android:textSize="16sp" />
                </com.jsg.shadowlayout.JSGShadowLayout>
            </FrameLayout>

            <!-- Glass Card -->
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_glass_card" android:textSize="16sp" android:textStyle="bold" android:textColor="@color/demo_section_title" />
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/desc_glass_card" android:textSize="12sp" android:textColor="#99000000" />
            <FrameLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:layout_marginBottom="24dp" android:clipChildren="false" android:clipToPadding="false" android:padding="16dp">
                <com.jsg.shadowlayout.JSGShadowLayout
                    android:id="@+id/glassCard"
                    android:layout_width="match_parent"
                    android:layout_height="100dp">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/label_glass_card" android:textSize="16sp" android:textColor="@color/white" />
                </com.jsg.shadowlayout.JSGShadowLayout>
            </FrameLayout>

            <!-- Elevated Button -->
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_elevated_button" android:textSize="16sp" android:textStyle="bold" android:textColor="@color/demo_section_title" />
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/desc_elevated_button" android:textSize="12sp" android:textColor="#99000000" />
            <FrameLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:layout_marginBottom="24dp" android:clipChildren="false" android:clipToPadding="false" android:padding="16dp" android:gravity="center">
                <com.jsg.shadowlayout.JSGShadowLayout
                    android:id="@+id/elevatedButton"
                    android:layout_width="200dp"
                    android:layout_height="56dp"
                    android:layout_gravity="center">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/label_elevated_button" android:textSize="14sp" android:textColor="@color/white" android:textStyle="bold" />
                </com.jsg.shadowlayout.JSGShadowLayout>
            </FrameLayout>

            <!-- Profile Avatar -->
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_profile_avatar" android:textSize="16sp" android:textStyle="bold" android:textColor="@color/demo_section_title" />
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/desc_profile_avatar" android:textSize="12sp" android:textColor="#99000000" />
            <FrameLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:layout_marginBottom="24dp" android:clipChildren="false" android:clipToPadding="false" android:padding="16dp" android:gravity="center">
                <com.jsg.shadowlayout.JSGShadowLayout
                    android:id="@+id/profileAvatar"
                    android:layout_width="120dp"
                    android:layout_height="120dp"
                    android:layout_gravity="center" />
            </FrameLayout>

            <!-- Notification Card -->
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/label_notification_card" android:textSize="16sp" android:textStyle="bold" android:textColor="@color/demo_section_title" />
            <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="@string/desc_notification_card" android:textSize="12sp" android:textColor="#99000000" />
            <FrameLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:layout_marginBottom="24dp" android:clipChildren="false" android:clipToPadding="false" android:padding="16dp">
                <com.jsg.shadowlayout.JSGShadowLayout
                    android:id="@+id/notificationCard"
                    android:layout_width="match_parent"
                    android:layout_height="80dp">
                    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_gravity="center" android:text="@string/label_notification_card" android:textSize="14sp" android:textColor="@color/white" />
                </com.jsg.shadowlayout.JSGShadowLayout>
            </FrameLayout>

        </LinearLayout>
    </ScrollView>
</LinearLayout>
```

- [ ] **Step 2: Create CombinedShowcaseActivity.kt**

```kotlin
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
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/res/layout/activity_combined_showcase.xml app/src/main/java/com/jsg/jsgshadowlayout/CombinedShowcaseActivity.kt
git commit -m "feat: add CombinedShowcaseActivity with neumorphism, glass, and other card styles"
```

---

### Task 12: Build verification and fix manifest string reference

**Files:**
- Possibly modify: `app/src/main/AndroidManifest.xml` (fix `catalog_corner_radius_title` → `catalog_corner_title`)

- [ ] **Step 1: Build the full project**

Run: `./gradlew :app:assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Fix any compilation errors**

If there are errors, fix them. Common issues:
- Missing imports
- String format mismatches
- Missing view IDs

- [ ] **Step 3: Commit any fixes**

```bash
git add -u
git commit -m "fix: resolve build errors in demo activities"
```
