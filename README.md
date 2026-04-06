# JSGShadowLayout

A powerful Android custom `FrameLayout` that provides **drop shadows**, **inner shadows**, **gradient backgrounds**, and **iOS-style superellipse (squircle) corners** — all configurable via XML or programmatic API.

Built for **Figma-to-Android** workflows: supports handle points, elliptical radial gradients, diamond gradients, blend modes, and corner smoothing that match Figma design tokens pixel-perfectly.

### Download Demo APK

[**Download APK (v1.0.0)**](https://github.com/ThoNguyen-JSG/JSGShadowLayout/releases/download/1.0.0/JSGShadowLayout-demo-v1.0.0.apk)

---

## Screenshots

| Samples | Samples | Shadow Controls |
|:---:|:---:|:---:|
| ![Samples 1](screenshot/demo_samples_1.png) | ![Samples 2](screenshot/demo_samples_2.png) | ![Shadow 1](screenshot/demo_shadow_1.png) |

| Shadow Controls | Corner Radius | Background |
|:---:|:---:|:---:|
| ![Shadow 2](screenshot/demo_shadow_2.png) | ![Corner](screenshot/demo_corner.png) | ![Background](screenshot/demo_background.png) |

---

## Table of Contents

- [Screenshots](#screenshots)
- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Quick Start](#quick-start)
- [XML Attributes Reference](#xml-attributes-reference)
- [Programmatic API](#programmatic-api)
  - [Shadow API](#shadow-api)
  - [Gradient API](#gradient-api)
  - [Corner Radius API](#corner-radius-api)
  - [Background API](#background-api)
  - [Ripple Effect](#ripple-effect)
  - [Batch Update](#batch-update)
- [Advanced Usage](#advanced-usage)
  - [Multiple Shadow Layers](#multiple-shadow-layers)
  - [Inner Shadow (Inset)](#inner-shadow-inset)
  - [Gradient Shadows](#gradient-shadows)
  - [Superellipse Corners (Squircle)](#superellipse-corners-squircle)
  - [Multi-Layer Gradient Stacking](#multi-layer-gradient-stacking)
  - [Diamond Gradient](#diamond-gradient)
  - [Blend Modes](#blend-modes)
  - [Figma Handle Points](#figma-handle-points)
- [Architecture](#architecture)
- [Performance](#performance)
- [Important Notes](#important-notes)
- [API Reference](#api-reference)

---

## Features

| Feature | XML | Programmatic | Description |
|---|:---:|:---:|---|
| Drop Shadow | 2 layers | Unlimited | Outer shadow with blur, spread, offset |
| Inner Shadow | 2 layers | Unlimited | Inset shadow drawn above children |
| Linear Gradient | 1 layer | Unlimited | Angle or handle-point based |
| Radial Gradient | 1 layer | Unlimited | Elliptical with rotation, hardware-accelerated |
| Sweep Gradient | 1 layer | Unlimited | Angular sweep with rotation |
| Diamond Gradient | 1 layer | Unlimited | Chebyshev distance (L-infinity norm) |
| Superellipse Corners | Yes | Yes | iOS-style smooth corners (squircle) |
| Blend Modes | Yes | Yes | SRC_OVER, MULTIPLY, SCREEN, OVERLAY |
| Solid Background | Yes | Yes | Clipped to corner shape |
| Background Drawable | Yes | Yes | Image/vector clipped to corner shape |
| Ripple Foreground | No | Yes | Corner-aware ripple effect |
| Batch Update | No | Yes | Group changes for single invalidation |

---

## Requirements

- **minSdk**: 26 (Android 8.0)
- **compileSdk**: 36
- **Language**: Kotlin
- **Dependencies**: `androidx.core:core-ktx`, `androidx.appcompat:appcompat`, `material`

---

## Installation

### JitPack

**Step 1.** Add the JitPack repository to your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

**Step 2.** Add the dependency to your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.ThoNguyen-JSG:JSGShadowLayout:v1.0.0")
}
```

[![](https://jitpack.io/v/ThoNguyen-JSG/JSGShadowLayout.svg)](https://jitpack.io/#ThoNguyen-JSG/JSGShadowLayout)

### As a local module

The library is included as the `:shadowLayout` module. In your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":shadowLayout"))
}
```

Make sure `settings.gradle.kts` includes:

```kotlin
include(":shadowLayout")
```

---

## Quick Start

### XML

```xml
<com.jsg.shadowlayout.JSGShadowLayout
    android:layout_width="200dp"
    android:layout_height="120dp"
    app:sl_cornerRadius="16dp"
    app:sl_shadow1Color="#40000000"
    app:sl_shadow1BlurRadius="12dp"
    app:sl_shadow1OffsetY="4dp"
    app:sl_solidBackgroundColor="#FFFFFF">

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
        android:text="Hello Shadow!" />

</com.jsg.shadowlayout.JSGShadowLayout>
```

### Kotlin

```kotlin
val shadowLayout = JSGShadowLayout(context).apply {
    setCornerRadius(16f.dp)
    setSolidBackground(Color.WHITE)
    addShadow(
        ShadowConfig(
            type = ShadowType.DROP,
            blurRadius = 12f.dp,
            offsetY = 4f.dp,
            color = 0x40000000
        )
    )
}
```

> **Important**: The parent ViewGroup must have `clipChildren="false"` and `clipToPadding="false"` for drop shadows to be visible outside the view bounds. The library logs a warning if this is not set.

```xml
<LinearLayout
    android:clipChildren="false"
    android:clipToPadding="false"
    ...>

    <com.jsg.shadowlayout.JSGShadowLayout ... />

</LinearLayout>
```

---

## XML Attributes Reference

### Corner Radius

| Attribute | Format | Default | Description |
|---|---|---|---|
| `sl_cornerRadius` | dimension | `0dp` | Uniform radius for all 4 corners |
| `sl_cornerRadiusTopLeft` | dimension | `sl_cornerRadius` | Override for top-left corner |
| `sl_cornerRadiusTopRight` | dimension | `sl_cornerRadius` | Override for top-right corner |
| `sl_cornerRadiusBottomRight` | dimension | `sl_cornerRadius` | Override for bottom-right corner |
| `sl_cornerRadiusBottomLeft` | dimension | `sl_cornerRadius` | Override for bottom-left corner |
| `sl_cornerSmoothing` | float | `0` | Superellipse smoothing [0-1]. 0=circular, 1=squircle |

### Shadow 1

| Attribute | Format | Default | Description |
|---|---|---|---|
| `sl_shadow1Type` | enum | `drop` | `drop` or `inner` |
| `sl_shadow1OffsetX` | dimension | `0dp` | Horizontal offset (positive = right) |
| `sl_shadow1OffsetY` | dimension | `0dp` | Vertical offset (positive = down) |
| `sl_shadow1BlurRadius` | dimension | `0dp` | Gaussian blur radius. Larger = softer |
| `sl_shadow1SpreadRadius` | dimension | `0dp` | Expand (positive) or shrink (negative) shadow |
| `sl_shadow1Color` | color | `#80000000` | Shadow color with alpha |
| `sl_shadow1Enabled` | boolean | `true` | Toggle shadow visibility |
| `sl_shadow1BlendMode` | enum | `src_over` | `src_over`, `multiply`, `screen`, `overlay` |

### Shadow 2

Same attributes as Shadow 1 with `sl_shadow2*` prefix.

### Gradient

| Attribute | Format | Default | Description |
|---|---|---|---|
| `sl_gradientType` | enum | `linear` | `linear`, `radial`, `sweep`, `diamond` |
| `sl_gradientStartColor` | color | *(required)* | First color stop |
| `sl_gradientEndColor` | color | *(required)* | Last color stop |
| `sl_gradientCenterColor` | color | *(none)* | Optional middle color stop (creates 3-stop gradient) |
| `sl_gradientAngle` | float | `0` | Angle in degrees for linear (0=left-to-right) |
| `sl_gradientStartX` | float | `0` | Start X handle point [0-1] (enables handle mode) |
| `sl_gradientStartY` | float | `0.5` | Start Y handle point [0-1] |
| `sl_gradientEndX` | float | `1` | End X handle point [0-1] |
| `sl_gradientEndY` | float | `0.5` | End Y handle point [0-1] |
| `sl_gradientCenterX` | float | `0.5` | Center X for radial/sweep/diamond [0-1] |
| `sl_gradientCenterY` | float | `0.5` | Center Y for radial/sweep/diamond [0-1] |
| `sl_gradientRadiusX` | float | `0.5` | Horizontal radius for radial/diamond [0-1] |
| `sl_gradientRadiusY` | float | `0.5` | Vertical radius for radial/diamond [0-1] |
| `sl_gradientRotation` | float | `0` | Rotation in degrees |
| `sl_gradientOpacity` | float | `1` | Overall opacity [0-1] |

### Background

| Attribute | Format | Default | Description |
|---|---|---|---|
| `sl_bgDrawable` | reference | *(none)* | Background drawable (`@drawable/...`), clipped to corner shape. Mutually exclusive with gradient and solid color |
| `sl_solidBackgroundColor` | color | *(none)* | Solid background, clipped to corner shape. Mutually exclusive with gradient and drawable |

---

## Programmatic API

### Shadow API

```kotlin
// Add a drop shadow — returns index for later updates
val index = shadowLayout.addShadow(
    ShadowConfig(
        type = ShadowType.DROP,       // DROP or INNER
        offsetX = 0f,                 // horizontal offset (px)
        offsetY = 8f,                 // vertical offset (px)
        blurRadius = 24f,             // blur radius (px), max 128
        spreadRadius = 0f,            // expand/shrink shadow (px)
        color = 0x33000000,           // ARGB color
        enabled = true,               // toggle without removing
        blendMode = SglBlendMode.SRC_OVER  // blend mode
    )
)

// Update an existing shadow
shadowLayout.updateShadow(index, newConfig)

// Toggle visibility
shadowLayout.setShadowEnabled(index, false)

// Remove
shadowLayout.removeShadow(index)

// Replace all shadows at once
shadowLayout.setShadows(listOf(shadow1, shadow2, shadow3))

// Query
val allShadows: List<ShadowConfig> = shadowLayout.getShadows()
val count: Int = shadowLayout.getShadowCount()

// Clear all
shadowLayout.clearShadows()
```

### Gradient API

```kotlin
// Set a single gradient (replaces all existing + clears solid bg)
shadowLayout.setGradient(
    GradientConfig(
        type = GradientType.LINEAR,        // LINEAR, RADIAL, SWEEP, DIAMOND
        colors = listOf(0xFFFF6B6B.toInt(), 0xFF4ECDC4.toInt()),
        positions = null,                   // null = evenly distributed
        opacity = 1f,                       // [0-1]
        angle = 135f,                       // degrees for LINEAR (when not using handle points)
        blendMode = SglBlendMode.SRC_OVER
    )
)

// Add gradient layer (supports stacking multiple gradients)
val index = shadowLayout.addGradient(gradientConfig)

// Update
shadowLayout.updateGradient(index, newConfig)

// Remove
shadowLayout.removeGradient(index)

// Replace all
shadowLayout.setGradients(listOf(gradient1, gradient2))

// Query
val allGradients: List<GradientConfig> = shadowLayout.getGradients()

// Clear all
shadowLayout.clearGradients()
```

### Corner Radius API

```kotlin
// Uniform radius
shadowLayout.setCornerRadius(16f)

// Per-corner radius
shadowLayout.setCornerRadius(
    topLeft = 20f,
    topRight = 20f,
    bottomRight = 8f,
    bottomLeft = 8f
)

// Full config with smoothing
shadowLayout.setCornerRadius(
    CornerRadiusConfig(
        topLeft = 24f,
        topRight = 24f,
        bottomRight = 24f,
        bottomLeft = 24f,
        smoothing = 0.6f  // iOS-style squircle
    )
)

// Change smoothing only (keep current radii)
shadowLayout.setCornerSmoothing(0.6f)

// Query
val config: CornerRadiusConfig = shadowLayout.getCornerRadius()
```

### Background API

Background types are **mutually exclusive** — setting one clears the others.

```kotlin
// Solid color (clears gradient + drawable)
shadowLayout.setSolidBackground(Color.WHITE)

// Gradient (clears solid + drawable) — see Gradient API above
shadowLayout.setGradient(gradientConfig)

// Drawable (clears solid + gradient)
shadowLayout.setBgDrawable(myDrawable)
shadowLayout.setBgDrawableRes(R.drawable.my_image)

// Query
val solidColor: Int? = shadowLayout.getSolidBackground()
val drawable: Drawable? = shadowLayout.getBgDrawable()
```

### Ripple Effect

```kotlin
// Add ripple that follows corner shape
shadowLayout.setRippleForeground()                    // default: 25% black
shadowLayout.setRippleForeground(0x20FF0000)          // custom: red tint
```

The ripple mask automatically matches the current corner radius configuration.

### Batch Update

When making multiple changes, use `configure {}` to batch them into a single redraw:

```kotlin
// Without batch: 4 separate invalidate() calls
shadowLayout.setCornerRadius(16f)              // invalidate
shadowLayout.setSolidBackground(Color.WHITE)   // invalidate
shadowLayout.addShadow(dropShadow)             // invalidate
shadowLayout.addShadow(innerShadow)            // invalidate

// With batch: 1 single invalidate() call
shadowLayout.configure {
    setCornerRadius(16f)
    setSolidBackground(Color.WHITE)
    addShadow(dropShadow)
    addShadow(innerShadow)
}
```

---

## Advanced Usage

### Multiple Shadow Layers

Combine drop and inner shadows for depth:

```kotlin
shadowLayout.configure {
    // Ambient shadow (soft, wide)
    addShadow(ShadowConfig(
        type = ShadowType.DROP,
        blurRadius = 32f,
        offsetY = 2f,
        color = 0x1A000000
    ))

    // Key shadow (sharper, offset)
    addShadow(ShadowConfig(
        type = ShadowType.DROP,
        blurRadius = 8f,
        offsetY = 6f,
        color = 0x26000000
    ))

    // Inner highlight (top edge glow)
    addShadow(ShadowConfig(
        type = ShadowType.INNER,
        blurRadius = 4f,
        offsetY = 2f,
        color = 0x40FFFFFF
    ))
}
```

### Inner Shadow (Inset)

Inner shadows create a pressed/recessed effect:

```kotlin
shadowLayout.addShadow(ShadowConfig(
    type = ShadowType.INNER,
    offsetX = 0f,
    offsetY = 4f,           // light from top
    blurRadius = 8f,
    spreadRadius = 0f,       // positive = thicker shadow edge
    color = 0x40000000
))
```

**How it works**: Uses EVEN_ODD path fill (outer rectangle minus offset cutout) with BlurMaskFilter, then clips to the view shape via `saveLayer` + SRC_IN compositing for anti-aliased rounded edges.

### Gradient Shadows

Shadows can use gradients instead of solid colors:

```kotlin
shadowLayout.addShadow(ShadowConfig(
    type = ShadowType.DROP,
    blurRadius = 20f,
    offsetY = 8f,
    gradient = GradientConfig(
        type = GradientType.LINEAR,
        colors = listOf(0x80FF6B6B.toInt(), 0x804ECDC4.toInt()),
        angle = 90f
    )
))
```

### Superellipse Corners (Squircle)

Standard rounded corners use circular arcs — the transition from straight edge to curve is abrupt. Superellipse smoothing creates the continuous curvature used by iOS/macOS for app icons.

```kotlin
// Standard circular corners
shadowLayout.setCornerRadius(CornerRadiusConfig.all(24f, smoothing = 0f))

// iOS-style squircle
shadowLayout.setCornerRadius(CornerRadiusConfig.all(24f, smoothing = 0.6f))

// Maximum squircle
shadowLayout.setCornerRadius(CornerRadiusConfig.all(24f, smoothing = 1f))
```

```xml
<!-- XML -->
<com.jsg.shadowlayout.JSGShadowLayout
    app:sl_cornerRadius="24dp"
    app:sl_cornerSmoothing="0.6"
    ... />
```

**How it works**: When smoothing > 0, corners are drawn with cubic Bezier curves where control points are adjusted by the smoothing parameter. The arc length extends into the straight edge, creating a gradual transition. Adjacent corners on the same edge are automatically clamped to avoid overlap.

### Multi-Layer Gradient Stacking

Stack multiple gradient layers with different blend modes:

```kotlin
shadowLayout.configure {
    // Base gradient
    addGradient(GradientConfig(
        type = GradientType.LINEAR,
        colors = listOf(0xFF1a1a2e.toInt(), 0xFF16213e.toInt()),
        angle = 180f
    ))

    // Radial highlight overlay
    addGradient(GradientConfig(
        type = GradientType.RADIAL,
        colors = listOf(0x40FFFFFF, 0x00FFFFFF),
        centerX = 0.3f,
        centerY = 0.2f,
        radiusX = 0.6f,
        radiusY = 0.4f,
        blendMode = SglBlendMode.SCREEN
    ))
}
```

### Diamond Gradient

Diamond gradient uses Chebyshev distance (L-infinity norm) instead of Euclidean distance, creating diamond-shaped iso-contours:

```kotlin
shadowLayout.setGradient(GradientConfig(
    type = GradientType.DIAMOND,
    colors = listOf(0xFFFFFFFF.toInt(), 0xFF000000.toInt()),
    centerX = 0.5f,
    centerY = 0.5f,
    radiusX = 0.5f,
    radiusY = 0.5f,
    rotation = 45f       // rotate the diamond shape
))
```

> **Note**: Diamond gradient uses per-pixel CPU rendering (capped at 2048x2048). For large views, prefer RADIAL which uses hardware-accelerated native shaders.

### Blend Modes

```kotlin
// Available blend modes
SglBlendMode.SRC_OVER    // Normal (default) — draws source over destination
SglBlendMode.MULTIPLY    // Darkening — multiplies colors
SglBlendMode.SCREEN      // Lightening — inverse multiply
SglBlendMode.OVERLAY     // Contrast — combines multiply + screen

// Apply to shadow
ShadowConfig(blendMode = SglBlendMode.MULTIPLY, ...)

// Apply to gradient
GradientConfig(blendMode = SglBlendMode.SCREEN, ...)
```

```xml
<!-- XML -->
<com.jsg.shadowlayout.JSGShadowLayout
    app:sl_shadow1BlendMode="multiply"
    ... />
```

### Figma Handle Points

When exporting from Figma, linear gradients use handle points (normalized 0-1 coordinates) instead of angles. JSGShadowLayout supports both:

```kotlin
// Angle mode (CSS-style)
GradientConfig(
    type = GradientType.LINEAR,
    colors = listOf(red, blue),
    angle = 45f,                    // 0=left-to-right, 90=top-to-bottom
    useHandlePoints = false         // default
)

// Handle points mode (Figma-style)
GradientConfig(
    type = GradientType.LINEAR,
    colors = listOf(red, blue),
    startX = 0f, startY = 0f,      // top-left
    endX = 1f, endY = 1f,          // bottom-right
    useHandlePoints = true          // required to activate
)
```

```xml
<!-- Setting sl_gradientStartX automatically enables handle points mode -->
<com.jsg.shadowlayout.JSGShadowLayout
    app:sl_gradientStartX="0"
    app:sl_gradientStartY="0"
    app:sl_gradientEndX="1"
    app:sl_gradientEndY="1"
    app:sl_gradientStartColor="#FFFF0000"
    app:sl_gradientEndColor="#FF0000FF"
    ... />
```

---

## Architecture

```
JSGShadowLayout (FrameLayout)
 |
 |-- SuperellipsePath          [shared instance]
 |    |-- buildPath()          → standard round rect or cubic Bezier squircle
 |    |-- buildScaledPath()    → expanded/shrunk path for spread
 |    |-- getOrBuildPath()     → cached path lookup
 |
 |-- ShadowRenderer
 |    |-- drawDropShadows()    → bitmap offscreen + BlurMaskFilter + cache
 |    |-- drawInnerShadows()   → EVEN_ODD path + saveLayer/SRC_IN clipping
 |    |-- dropShadowCache      → Map<Int, ShadowBitmapEntry>
 |    |-- innerShadowCache     → Map<Int, ShadowBitmapEntry>
 |
 |-- GradientRenderer
 |    |-- drawGradients()      → shader-based fill clipped to path
 |    |-- drawSolidBackground()→ solid color clipped to path
 |    |-- shaderCache          → Map<Int, ShaderCacheEntry>
 |
 |-- Config classes (data classes, immutable)
      |-- ShadowConfig         → type, offset, blur, spread, color, blend mode
      |-- GradientConfig       → type, colors, positions, geometry, blend mode
      |-- CornerRadiusConfig   → 4 corners + smoothing
      |-- SglBlendMode         → PorterDuff wrapper enum
```

### Drawing Order

```
onDraw() {
    1. Drop shadows          ← below everything
    2. Background drawable   ← clipped to corner path
    3. Solid background      ← clipped to corner path
    4. Gradient fills        ← clipped to corner path, stacked
}

[children drawn by FrameLayout]

dispatchDraw() {
    5. Inner shadows         ← above children, below foreground
}

[foreground/ripple drawn by View]
```

---

## Performance

### Caching Strategy

| Component | Cache Type | Invalidation |
|---|---|---|
| Drop shadow | ARGB_8888 Bitmap per layer | Config, bounds, or corner change |
| Inner shadow | ARGB_8888 Bitmap per layer | Config, bounds, or corner change |
| Linear gradient | Native Shader | Config or dimensions change |
| Radial gradient | Native Shader + Matrix | Config or dimensions change |
| Sweep gradient | Native Shader | Config or dimensions change |
| Diamond gradient | ARGB_8888 Bitmap + BitmapShader | Config or dimensions change |
| Corner path | Path object | Bounds or corner config change |

### Memory Guardrails

- **Bitmap cap**: All offscreen bitmaps capped at **2048x2048** pixels. Larger views are downscaled with bilinear filtering.
- **Bitmap reuse**: Existing bitmaps are erased and reused when dimensions match, avoiding repeated allocation.
- **Lifecycle**: All bitmaps are recycled in `onDetachedFromWindow()`. Re-created on next `onAttachedToWindow()`.
- **Cache pruning**: When shadows/gradients are removed, orphaned cache entries are recycled immediately.

### Tips

1. **Use `configure {}` for bulk changes** — avoids multiple re-renders.
2. **Prefer native gradient types** (LINEAR, RADIAL, SWEEP) over DIAMOND — they are hardware-accelerated.
3. **Keep blur radius reasonable** (< 64dp) — larger values create bigger offscreen bitmaps.
4. **Avoid animating shadow config directly** — instead, animate a value and update inside `configure {}`.
5. **Set `clipChildren=false` on parent** — otherwise drop shadows are invisible and bitmap memory is wasted.

---

## Important Notes

### Parent Clipping

Drop shadows render **outside** the view bounds. If the parent `ViewGroup` has `clipChildren=true` (default), shadows will be clipped and invisible. Always set:

```xml
<ParentLayout
    android:clipChildren="false"
    android:clipToPadding="false">
```

The library automatically logs a warning (`ShadowGradientLayout: Parent clips children...`) when this is detected.

### Background Mutual Exclusivity

Solid color, gradient, and drawable backgrounds are **mutually exclusive**. Setting one clears the others:

```kotlin
setSolidBackground(Color.RED)  // clears gradients + drawable
setGradient(config)            // clears solidBgColor + drawable
setBgDrawable(drawable)        // clears solidBgColor + gradients
```

### Edit Mode (Android Studio Preview)

Shadow blur is **not visible** in Android Studio layout preview because `BlurMaskFilter` is not supported by the preview renderer. Instead:
- Drop shadows show as solid offset shapes.
- Inner shadows show as strokes.
- Superellipse smoothing is disabled (falls back to standard round rect).
- Diamond gradient falls back to radial.

This is a preview limitation only — runtime rendering is fully functional.

### Thread Safety

All rendering happens on the main/UI thread (standard Android View drawing pipeline). The API is **not thread-safe** — call all methods from the main thread.

---

## API Reference

### JSGShadowLayout

| Method | Description |
|---|---|
| `addShadow(config): Int` | Add shadow layer, returns index |
| `updateShadow(index, config)` | Replace shadow at index |
| `removeShadow(index)` | Remove shadow at index |
| `clearShadows()` | Remove all shadows |
| `setShadows(list)` | Replace all shadows |
| `getShadows(): List<ShadowConfig>` | Get copy of shadow list |
| `getShadowCount(): Int` | Get number of shadows |
| `setShadowEnabled(index, enabled)` | Toggle shadow visibility |
| `addGradient(config): Int` | Add gradient layer, returns index |
| `setGradient(config)` | Set single gradient (clears others) |
| `updateGradient(index, config)` | Replace gradient at index |
| `removeGradient(index)` | Remove gradient at index |
| `clearGradients()` | Remove all gradients |
| `setGradients(list)` | Replace all gradients |
| `getGradients(): List<GradientConfig>` | Get copy of gradient list |
| `setCornerRadius(all)` | Set uniform corner radius |
| `setCornerRadius(tl, tr, br, bl)` | Set per-corner radius |
| `setCornerRadius(config)` | Set full corner config |
| `setCornerSmoothing(smoothing)` | Set superellipse smoothing [0-1] |
| `getCornerRadius(): CornerRadiusConfig` | Get current corner config |
| `setSolidBackground(color)` | Set solid bg (clears gradient/drawable) |
| `getSolidBackground(): Int?` | Get solid bg color |
| `setBgDrawable(drawable)` | Set drawable bg (clears solid/gradient) |
| `setBgDrawableRes(resId)` | Set drawable bg from resource |
| `getBgDrawable(): Drawable?` | Get current drawable |
| `setRippleForeground(color)` | Add corner-aware ripple |
| `configure(block)` | Batch updates with single invalidate |

### ShadowConfig

| Property | Type | Default | Description |
|---|---|---|---|
| `type` | `ShadowType` | `DROP` | `DROP` or `INNER` |
| `offsetX` | `Float` | `0f` | Horizontal offset (px) |
| `offsetY` | `Float` | `0f` | Vertical offset (px) |
| `blurRadius` | `Float` | `0f` | Blur radius (px), clamped [1, 128] |
| `spreadRadius` | `Float` | `0f` | Expand/shrink (px) |
| `color` | `Int` | `BLACK` | ARGB color |
| `enabled` | `Boolean` | `true` | Visibility toggle |
| `blendMode` | `SglBlendMode` | `SRC_OVER` | Compositing mode |
| `gradient` | `GradientConfig?` | `null` | Optional gradient (overrides color) |

### GradientConfig

| Property | Type | Default | Description |
|---|---|---|---|
| `type` | `GradientType` | `LINEAR` | `LINEAR`, `RADIAL`, `SWEEP`, `DIAMOND` |
| `colors` | `List<Int>` | *(required)* | ARGB colors (min 2) |
| `positions` | `List<Float>?` | `null` | Color stops [0-1], null = even |
| `opacity` | `Float` | `1f` | Overall opacity [0-1] |
| `blendMode` | `SglBlendMode` | `SRC_OVER` | Compositing mode |
| `angle` | `Float` | `0f` | Degrees for LINEAR |
| `startX/Y` | `Float` | `0/0.5` | Handle start point [0-1] |
| `endX/Y` | `Float` | `1/0.5` | Handle end point [0-1] |
| `useHandlePoints` | `Boolean` | `false` | Use handles vs angle |
| `centerX/Y` | `Float` | `0.5` | Center for RADIAL/SWEEP/DIAMOND |
| `radiusX/Y` | `Float` | `0.5` | Ellipse radii for RADIAL/DIAMOND |
| `rotation` | `Float` | `0f` | Rotation degrees |

### CornerRadiusConfig

| Property | Type | Default | Description |
|---|---|---|---|
| `topLeft` | `Float` | `0f` | Top-left radius (px) |
| `topRight` | `Float` | `0f` | Top-right radius (px) |
| `bottomRight` | `Float` | `0f` | Bottom-right radius (px) |
| `bottomLeft` | `Float` | `0f` | Bottom-left radius (px) |
| `smoothing` | `Float` | `0f` | Superellipse smoothing [0-1] |

| Method | Description |
|---|---|
| `all(radius, smoothing)` | Create uniform config |
| `hasSmoothing(): Boolean` | True if smoothing > 0 |
| `hasRadius(): Boolean` | True if any corner > 0 |
| `radiiArray: FloatArray` | 8-element array for Path.addRoundRect |

### SglBlendMode

| Value | PorterDuff Mode | Effect |
|---|---|---|
| `SRC_OVER` | `SRC_OVER` | Normal (default) |
| `MULTIPLY` | `MULTIPLY` | Darken |
| `SCREEN` | `SCREEN` | Lighten |
| `OVERLAY` | `OVERLAY` | Contrast |

---

## License

*To be defined.*
