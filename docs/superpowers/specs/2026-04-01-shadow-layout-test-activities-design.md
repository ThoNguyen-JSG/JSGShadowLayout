# JSGShadowLayout Test Activities — Design Spec

## Overview

Build a demo/test app with 8 Activities that showcase all features of the JSGShadowLayout library. Each Activity combines static XML presets (beautiful demos) with interactive controls (realtime parameter tweaking). All UI text in English.

## Architecture

- **Navigation**: MainActivity with RecyclerView listing all demo Activities
- **Pattern**: Each Activity has Toolbar + ScrollView containing static presets (XML) + interactive section (Code)
- **Language**: Kotlin, XML layouts
- **Min SDK**: 26 (matches library)

## Activity List

| # | Activity | Purpose |
|---|---|---|
| 1 | `MainActivity` | Feature catalog — RecyclerView with CardView items, each showing icon/preview, title, subtitle |
| 2 | `ShadowBasicActivity` | Drop & Inner shadow fundamentals |
| 3 | `ShadowAdvancedActivity` | Multi-layer shadows, blend modes, gradient shadow |
| 4 | `GradientActivity` | 4 gradient types + multi-color controls |
| 5 | `CornerRadiusActivity` | Per-corner radius + superellipse smoothing |
| 6 | `BackgroundActivity` | Solid color, drawable, gradient backgrounds |
| 7 | `ProgrammaticApiActivity` | Code-only API demo |
| 8 | `CombinedShowcaseActivity` | Real-world card designs combining all features |

---

## 1. MainActivity — Feature Catalog

- RecyclerView with CardView items
- Each item: small JSGShadowLayout thumbnail preview + title + subtitle description
- Click → opens corresponding Activity via explicit Intent
- Edge-to-edge support, Material 3 Toolbar with app title "JSGShadowLayout Demo"

---

## 2. ShadowBasicActivity

### Static Presets (XML)

| Preset | Config |
|---|---|
| Soft Drop | Drop shadow, blur=12dp, offset(0,4), color=#40000000 |
| Hard Drop | Drop shadow, blur=2dp, offset(4,4), color=#80000000 |
| Inner Glow | Inner shadow, blur=16dp, offset(0,0), color=#60000000 |
| Inner Inset | Inner shadow, blur=4dp, offset(2,2), spread=2dp, color=#50000000 |

Each card: JSGShadowLayout wrapping a TextView, with config label below.

### Interactive Section (Code)

- 1 large preview JSGShadowLayout
- Controls:
  - **Shadow Type**: Toggle button group (Drop / Inner)
  - **Offset X**: Slider (-50 to 50)
  - **Offset Y**: Slider (-50 to 50)
  - **Blur Radius**: Slider (0 to 128)
  - **Spread Radius**: Slider (-20 to 50)
  - **Shadow Color**: 4-5 preset color buttons + alpha slider
  - **Enabled**: Toggle switch
- Each change calls `updateShadow(0, ShadowConfig(...))`

---

## 3. ShadowAdvancedActivity

### Static Presets (XML)

| Preset | Config |
|---|---|
| Dual Layer | Shadow1=drop soft bottom, Shadow2=drop hard right |
| Drop + Inner | Shadow1=drop blur=10, Shadow2=inner blur=8 |
| Multiply Blend | Drop shadow with blendMode=MULTIPLY |
| Screen Blend | Drop shadow with blendMode=SCREEN |

### Interactive Section (Code)

- 1 preview JSGShadowLayout
- Shadow Layer selector: Tab group (Shadow 1 / Shadow 2)
- Per-layer controls: type, offset X/Y, blur, spread, color, enabled, blend mode
- Blend Mode: Spinner (SRC_OVER, MULTIPLY, SCREEN, OVERLAY)
- Buttons: "Add Shadow", "Remove Shadow", "Clear All"
- Shadow count indicator label

---

## 4. GradientActivity

### Static Presets (XML)

| Preset | Config |
|---|---|
| Linear Sunset | Linear, angle=45, colors: #FF6B35 to #F7C59F |
| Radial Spotlight | Radial, center(0.5,0.5), colors: #FFFFFF to #2C3E50 |
| Sweep Rainbow | Sweep, 4 colors: red to yellow to green to blue |
| Diamond Glow | Diamond, colors: #E8D5B7 to #1A1A2E |

### Interactive Section (Code)

- 1 large preview JSGShadowLayout
- Controls:
  - **Gradient Type**: Toggle group (Linear / Radial / Sweep / Diamond)
  - **Colors**: 2-3 color rows (start, center, end) with 5-6 color chips each
  - **Linear**: Angle slider (0 to 360) — visible only when Linear selected
  - **Radial**: CenterX/Y (0 to 1), RadiusX/Y (0 to 1) sliders
  - **Sweep**: CenterX/Y sliders, Rotation slider (0 to 360)
  - **Diamond**: Same as Radial
  - **Opacity**: Slider (0 to 1)
  - **Blend Mode**: Spinner
- Uses `setGradient(GradientConfig(...))` realtime

---

## 5. CornerRadiusActivity

### Static Presets (XML)

| Preset | Config |
|---|---|
| Uniform Round | cornerRadius=24dp, smoothing=0 |
| Superellipse | cornerRadius=24dp, smoothing=0.6 |
| Full Superellipse | cornerRadius=24dp, smoothing=1.0 |
| Mixed Corners | topLeft=32, topRight=0, bottomRight=32, bottomLeft=0 |
| Pill Shape | cornerRadius=999dp |

Presets laid out in rows for easy comparison, especially smoothing 0 vs 0.6 vs 1.0.

### Interactive Section (Code)

- 1 preview JSGShadowLayout with drop shadow (to see corners clearly)
- Controls:
  - **Uniform mode**: Toggle — ON: 1 slider for all corners, OFF: 4 individual sliders
  - **Corner sliders**: TopLeft / TopRight / BottomRight / BottomLeft (0 to 100dp)
  - **Smoothing**: Slider (0 to 1) with value label
  - **Comparison toggle**: Shows 2 previews side-by-side (smoothing=0 vs current) for visual comparison

---

## 6. BackgroundActivity

### Static Presets (XML)

| Preset | Config |
|---|---|
| Solid Color | solidBackgroundColor=#2196F3, cornerRadius=16dp (XML) |
| Gradient BG | Linear gradient blue to purple, cornerRadius=16dp (XML) |
| Drawable BG | setBgDrawableRes(sample_image), cornerRadius=16dp (Code — no XML attr for drawable BG) |
| Gradient over Drawable | Drawable + gradient overlay with opacity=0.5 (Code — combines setBgDrawableRes + setGradient) |

Each card has drop shadow for visible rounded edges. Note: Drawable-related presets are configured in code since the library has no XML attribute for drawable backgrounds.

### Interactive Section (Code)

- 1 preview JSGShadowLayout
- Controls:
  - **Background Type**: Toggle group (Solid / Gradient / Drawable)
  - **Solid**: 6-8 color chips
  - **Gradient**: Simplified gradient controls (type + 2 colors)
  - **Drawable**: 2-3 sample drawable buttons (bundled sample images in res/drawable)
  - **Corner Radius**: Slider (0 to 48dp)

---

## 7. ProgrammaticApiActivity

No XML presets — entirely code-driven to showcase the programmatic API.

### Demo Sections (each in its own card within ScrollView)

| Demo | Description |
|---|---|
| **configure{} block** | Button "Apply Config" → `shadowLayout.configure { setSolidBackground(...); addShadow(...); setCornerRadius(...) }` batch update demo |
| **Dynamic Shadows** | Buttons: "Add Shadow", "Remove Last", "Clear All" — shows shadow count, each added shadow has random config |
| **Shadow Animation** | Button "Animate" → ValueAnimator changes offsetY + blurRadius from 0 to max to 0, creating lift/drop effect |
| **Ripple Effect** | Button "Toggle Ripple" → `setRippleForeground()`, tap preview to see ripple |
| **Multi-gradient** | Buttons "Add Gradient", "Remove Gradient" — stack multiple gradient layers |

Each demo card has a code snippet label describing the API call being demonstrated.

---

## 8. CombinedShowcaseActivity

Real-world UI cards combining multiple features, all created programmatically via `configure{}`:

| Card | Features |
|---|---|
| **Neumorphism Card** | 2 drop shadows (light top-left + dark bottom-right), solid BG, superellipse corners |
| **Glass Card** | Inner shadow + gradient BG (semi-transparent), large corner radius |
| **Elevated Button** | Drop shadow + radial gradient BG + ripple + pill shape corners |
| **Profile Avatar** | Drawable BG (image) + inner shadow + circular corners |
| **Notification Card** | Drop shadow + sweep gradient border effect + mixed corners |

Each card has a label describing the feature combination used.

---

## Resources Needed

### Drawable Assets
- 2-3 small sample images for BackgroundActivity and CombinedShowcaseActivity (e.g., placeholder landscape, avatar photo)
- Can use solid color drawables or simple shape drawables as alternatives

### Strings
- All UI strings defined in `strings.xml`
- Activity titles, preset labels, control labels, button texts

### Colors
- Preset color palette defined in `colors.xml` for color chips in interactive sections

### Themes
- Extend existing app theme
- Toolbar style with back navigation for child Activities

---

## File Structure

```
app/src/main/
  java/com/jsg/jsgshadowlayout/
    MainActivity.kt
    ShadowBasicActivity.kt
    ShadowAdvancedActivity.kt
    GradientActivity.kt
    CornerRadiusActivity.kt
    BackgroundActivity.kt
    ProgrammaticApiActivity.kt
    CombinedShowcaseActivity.kt
    adapter/
      DemoCatalogAdapter.kt
  res/
    layout/
      activity_main.xml
      activity_shadow_basic.xml
      activity_shadow_advanced.xml
      activity_gradient.xml
      activity_corner_radius.xml
      activity_background.xml
      activity_programmatic_api.xml
      activity_combined_showcase.xml
      item_demo_catalog.xml
    values/
      strings.xml (updated)
      colors.xml (updated)
    drawable/
      sample_landscape.xml (placeholder shape drawable)
      sample_avatar.xml (placeholder shape drawable)
  AndroidManifest.xml (updated — register all Activities)
```
