package com.jsg.jsgshadowlayout

import android.graphics.Color
import com.jsg.shadowlayout.config.CornerRadiusConfig
import com.jsg.shadowlayout.config.GradientConfig
import com.jsg.shadowlayout.config.GradientType
import com.jsg.shadowlayout.config.ShadowConfig
import com.jsg.shadowlayout.config.ShadowType
import com.jsg.shadowlayout.render.SglBlendMode

data class SamplePreset(
    val name: String,
    val solidBg: Int? = null,
    val shadows: List<ShadowConfig> = emptyList(),
    val gradients: List<GradientConfig> = emptyList(),
    val cornerRadius: CornerRadiusConfig = CornerRadiusConfig(),
    val rippleColor: Int? = null,
    val drawableRes: Int? = null,
)

object SamplePresets {

    val ALL: List<SamplePreset> = listOf(
        // 1. Soft Drop
        SamplePreset(
            name = "Soft Drop",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 16f, color = 0x30000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 2. Hard Drop
        SamplePreset(
            name = "Hard Drop",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 2f, spreadRadius = 1f, color = 0x60000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(8f)
        ),
        // 3. Inner Glow
        SamplePreset(
            name = "Inner Glow",
            solidBg = 0xFF1A1A2E.toInt(),
            shadows = listOf(ShadowConfig(type = ShadowType.INNER, blurRadius = 20f, color = 0x802196F3.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 4. Neumorphism
        SamplePreset(
            name = "Neumorphism",
            solidBg = 0xFFE0E5EC.toInt(),
            shadows = listOf(
                ShadowConfig(offsetX = -6f, offsetY = -6f, blurRadius = 14f, color = 0xFFFFFFFF.toInt()),
                ShadowConfig(offsetX = 6f, offsetY = 6f, blurRadius = 14f, color = 0xFFA3B1C6.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(20f, smoothing = 0.6f)
        ),
        // 5. Pressed Neumorphism
        SamplePreset(
            name = "Pressed Neumorph",
            solidBg = 0xFFE0E5EC.toInt(),
            shadows = listOf(
                ShadowConfig(type = ShadowType.INNER, offsetX = 4f, offsetY = 4f, blurRadius = 8f, color = 0xFFA3B1C6.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetX = -4f, offsetY = -4f, blurRadius = 8f, color = 0xFFFFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(20f, smoothing = 0.6f)
        ),
        // 6. Glass Card
        SamplePreset(
            name = "Glass Card",
            solidBg = Color.TRANSPARENT,
            shadows = listOf(ShadowConfig(type = ShadowType.INNER, offsetY = 2f, blurRadius = 8f, color = 0x40FFFFFF.toInt())),
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0x40FFFFFF.toInt(), 0x15FFFFFF.toInt()), angle = 135f)),
            cornerRadius = CornerRadiusConfig.all(20f)
        ),
        // 7. Elevated Button
        SamplePreset(
            name = "Elevated Button",
            solidBg = 0xFF2196F3.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 20f, spreadRadius = 2f, color = 0x602196F3.toInt())),
            gradients = listOf(GradientConfig(type = GradientType.RADIAL, colors = listOf(0xFF42A5F5.toInt(), 0xFF1976D2.toInt()), centerX = 0.3f, centerY = 0.3f)),
            cornerRadius = CornerRadiusConfig.all(100f),
            rippleColor = 0x40FFFFFF.toInt()
        ),
        // 8. Sunset Card
        SamplePreset(
            name = "Sunset Card",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFFF6B35.toInt(), 0xFFF44336.toInt(), 0xFF9C27B0.toInt()), angle = 135f)),
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 24f, color = 0x50F44336.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 9. Ocean Radial
        SamplePreset(
            name = "Ocean Radial",
            gradients = listOf(GradientConfig(type = GradientType.RADIAL, colors = listOf(0xFF00BCD4.toInt(), 0xFF006064.toInt()), centerX = 0.3f, centerY = 0.3f, radiusX = 0.8f, radiusY = 0.8f)),
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 18f, color = 0x5000BCD4.toInt())),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 10. Rainbow Sweep
        SamplePreset(
            name = "Rainbow Sweep",
            gradients = listOf(GradientConfig(type = GradientType.SWEEP, colors = listOf(0xFFF44336.toInt(), 0xFFFFEB3B.toInt(), 0xFF4CAF50.toInt(), 0xFF2196F3.toInt(), 0xFF9C27B0.toInt(), 0xFFF44336.toInt()))),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 11. Diamond Glow
        SamplePreset(
            name = "Diamond Glow",
            solidBg = 0xFF1A1A2E.toInt(),
            gradients = listOf(GradientConfig(type = GradientType.DIAMOND, colors = listOf(0xFF9C27B0.toInt(), 0x00000000.toInt()), radiusX = 0.6f, radiusY = 0.6f, opacity = 0.8f)),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 12. Multi-layer Shadow
        SamplePreset(
            name = "Multi Shadow",
            solidBg = Color.WHITE,
            shadows = listOf(
                ShadowConfig(offsetY = 1f, blurRadius = 3f, color = 0x20000000.toInt()),
                ShadowConfig(offsetY = 4f, blurRadius = 8f, color = 0x15000000.toInt()),
                ShadowConfig(offsetY = 12f, blurRadius = 24f, color = 0x10000000.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 13. Color Shadow
        SamplePreset(
            name = "Color Shadow",
            solidBg = 0xFFE91E63.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 10f, blurRadius = 30f, spreadRadius = -4f, color = 0x80E91E63.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 14. Mixed Corners
        SamplePreset(
            name = "Mixed Corners",
            solidBg = 0xFF4CAF50.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 12f, color = 0x404CAF50.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 32f, topRight = 8f, bottomRight = 32f, bottomLeft = 8f)
        ),
        // 15. Superellipse
        SamplePreset(
            name = "Superellipse",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 16f, color = 0x30000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(24f, smoothing = 1f)
        ),
        // 16. Pill Shape
        SamplePreset(
            name = "Pill Shape",
            solidBg = 0xFFFF9800.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 12f, color = 0x50FF9800.toInt())),
            cornerRadius = CornerRadiusConfig.all(100f)
        ),
        // 17. Drop + Inner
        SamplePreset(
            name = "Drop + Inner",
            solidBg = Color.WHITE,
            shadows = listOf(
                ShadowConfig(type = ShadowType.DROP, offsetY = 6f, blurRadius = 16f, color = 0x40000000.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = -2f, blurRadius = 6f, color = 0x20000000.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 18. Multiply Blend
        SamplePreset(
            name = "Multiply Blend",
            solidBg = 0xFFFFEB3B.toInt(),
            shadows = listOf(ShadowConfig(offsetX = 8f, offsetY = 8f, blurRadius = 0f, spreadRadius = 0f, color = 0xFF2196F3.toInt(), blendMode = SglBlendMode.MULTIPLY)),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 19. Neon Glow
        SamplePreset(
            name = "Neon Glow",
            solidBg = 0xFF0D0D0D.toInt(),
            shadows = listOf(
                ShadowConfig(blurRadius = 20f, spreadRadius = 2f, color = 0xFF00E676.toInt()),
                ShadowConfig(type = ShadowType.INNER, blurRadius = 8f, color = 0x6000E676.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 20. Gradient + Sweep
        SamplePreset(
            name = "Gradient + Sweep",
            gradients = listOf(
                GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFF3F51B5.toInt(), 0xFF009688.toInt()), angle = 45f),
                GradientConfig(type = GradientType.SWEEP, colors = listOf(0x20FFFFFF.toInt(), 0x00FFFFFF.toInt()), opacity = 0.3f),
            ),
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 24f, color = 0x503F51B5.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 21. Floating Card
        SamplePreset(
            name = "Floating Card",
            solidBg = Color.WHITE,
            shadows = listOf(
                ShadowConfig(offsetY = 2f, blurRadius = 4f, color = 0x18000000.toInt()),
                ShadowConfig(offsetY = 12f, blurRadius = 40f, color = 0x18000000.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(20f)
        ),
        // 22. Inset Well
        SamplePreset(
            name = "Inset Well",
            solidBg = 0xFFE8E8E8.toInt(),
            shadows = listOf(
                ShadowConfig(type = ShadowType.INNER, offsetX = 2f, offsetY = 2f, blurRadius = 6f, color = 0x40000000.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetX = -2f, offsetY = -2f, blurRadius = 6f, color = 0x60FFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 23. Aurora
        SamplePreset(
            name = "Aurora",
            gradients = listOf(
                GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFF00C9FF.toInt(), 0xFF92FE9D.toInt()), angle = 60f),
            ),
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 28f, color = 0x5000C9FF.toInt())),
            cornerRadius = CornerRadiusConfig.all(24f, smoothing = 0.7f)
        ),
        // 24. Dark Elevated
        SamplePreset(
            name = "Dark Elevated",
            solidBg = 0xFF1E1E1E.toInt(),
            shadows = listOf(
                ShadowConfig(offsetY = 4f, blurRadius = 16f, color = 0x80000000.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = 1f, blurRadius = 0f, spreadRadius = 0f, color = 0x20FFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 25. Candy
        SamplePreset(
            name = "Candy",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFFF6FD8.toInt(), 0xFF3813C2.toInt()), angle = 135f)),
            shadows = listOf(ShadowConfig(offsetY = 10f, blurRadius = 30f, color = 0x50FF6FD8.toInt())),
            cornerRadius = CornerRadiusConfig.all(100f)
        ),
        // 26. Notch Top
        SamplePreset(
            name = "Notch Top",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 16f, color = 0x25000000.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 0f, topRight = 0f, bottomRight = 24f, bottomLeft = 24f)
        ),
        // 27. Notch Bottom
        SamplePreset(
            name = "Notch Bottom",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = -4f, blurRadius = 16f, color = 0x25000000.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 24f, topRight = 24f, bottomRight = 0f, bottomLeft = 0f)
        ),
        // 28. Ember
        SamplePreset(
            name = "Ember",
            solidBg = 0xFF2C0A0A.toInt(),
            shadows = listOf(
                ShadowConfig(blurRadius = 24f, spreadRadius = 4f, color = 0x80FF5722.toInt()),
                ShadowConfig(type = ShadowType.INNER, blurRadius = 12f, color = 0x40FF9800.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 29. Ice
        SamplePreset(
            name = "Ice",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFE0F7FA.toInt(), 0xFF80DEEA.toInt(), 0xFF4DD0E1.toInt()), angle = 180f)),
            shadows = listOf(
                ShadowConfig(offsetY = 6f, blurRadius = 18f, color = 0x4080DEEA.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = -2f, blurRadius = 4f, color = 0x40FFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 30. Gold Badge
        SamplePreset(
            name = "Gold Badge",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFFFD54F.toInt(), 0xFFFF8F00.toInt()), angle = 135f)),
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 12f, color = 0x60FF8F00.toInt())),
            cornerRadius = CornerRadiusConfig.all(100f)
        ),
        // 31. Screen Blend
        SamplePreset(
            name = "Screen Blend",
            solidBg = 0xFF333333.toInt(),
            shadows = listOf(
                ShadowConfig(offsetX = -6f, offsetY = -6f, blurRadius = 12f, color = 0xFFF44336.toInt(), blendMode = SglBlendMode.SCREEN),
                ShadowConfig(offsetX = 6f, offsetY = 6f, blurRadius = 12f, color = 0xFF2196F3.toInt(), blendMode = SglBlendMode.SCREEN),
            ),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 32. Overlay Blend
        SamplePreset(
            name = "Overlay Blend",
            solidBg = 0xFF9E9E9E.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 16f, color = 0xFFFF9800.toInt(), blendMode = SglBlendMode.OVERLAY)),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 33. Diagonal Corners
        SamplePreset(
            name = "Diagonal Corners",
            solidBg = 0xFF673AB7.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 20f, color = 0x60673AB7.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 40f, topRight = 4f, bottomRight = 40f, bottomLeft = 4f)
        ),
        // 34. Radial Spotlight
        SamplePreset(
            name = "Radial Spotlight",
            solidBg = 0xFF212121.toInt(),
            gradients = listOf(GradientConfig(type = GradientType.RADIAL, colors = listOf(0x60FFFFFF.toInt(), 0x00FFFFFF.toInt()), centerX = 0.3f, centerY = 0.2f, radiusX = 0.5f, radiusY = 0.5f)),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 35. Forest
        SamplePreset(
            name = "Forest",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFF1B5E20.toInt(), 0xFF4CAF50.toInt(), 0xFF81C784.toInt()), angle = 120f)),
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 24f, color = 0x501B5E20.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f, smoothing = 0.5f)
        ),
        // 36. Smooth Square
        SamplePreset(
            name = "Smooth Square",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 20f, color = 0x30000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f, smoothing = 1f)
        ),
        // 37. Deep Shadow
        SamplePreset(
            name = "Deep Shadow",
            solidBg = Color.WHITE,
            shadows = listOf(
                ShadowConfig(offsetY = 1f, blurRadius = 1f, color = 0x15000000.toInt()),
                ShadowConfig(offsetY = 2f, blurRadius = 4f, color = 0x12000000.toInt()),
                ShadowConfig(offsetY = 8f, blurRadius = 12f, color = 0x10000000.toInt()),
                ShadowConfig(offsetY = 20f, blurRadius = 40f, color = 0x0D000000.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 38. Lavender Dream
        SamplePreset(
            name = "Lavender Dream",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFE1BEE7.toInt(), 0xFFCE93D8.toInt(), 0xFFBA68C8.toInt()), angle = 90f)),
            shadows = listOf(
                ShadowConfig(offsetY = 6f, blurRadius = 20f, color = 0x40CE93D8.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = -1f, blurRadius = 3f, color = 0x30FFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(20f)
        ),
        // 39. Stamp
        SamplePreset(
            name = "Stamp",
            solidBg = 0xFFFFF9C4.toInt(),
            shadows = listOf(
                ShadowConfig(offsetX = 2f, offsetY = 2f, blurRadius = 0f, spreadRadius = 2f, color = 0xFF5D4037.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(4f)
        ),
        // 40. Diamond Sweep
        SamplePreset(
            name = "Diamond Sweep",
            gradients = listOf(
                GradientConfig(type = GradientType.DIAMOND, colors = listOf(0xFFE040FB.toInt(), 0x00E040FB.toInt()), radiusX = 0.7f, radiusY = 0.7f, rotation = 45f),
                GradientConfig(type = GradientType.SWEEP, colors = listOf(0x20FFFFFF.toInt(), 0x00000000.toInt()), opacity = 0.5f),
            ),
            solidBg = 0xFF1A1A2E.toInt(),
            cornerRadius = CornerRadiusConfig.all(20f, smoothing = 0.8f)
        ),
        // 41
        SamplePreset(
            name = "Mango",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFFFE259.toInt(), 0xFFFFA751.toInt()), angle = 135f)),
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 24f, color = 0x50FFA751.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 42
        SamplePreset(
            name = "Midnight",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFF0F2027.toInt(), 0xFF203A43.toInt(), 0xFF2C5364.toInt()), angle = 135f)),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 43
        SamplePreset(
            name = "Peach",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFFFD1FF.toInt(), 0xFFFAD0C4.toInt()), angle = 90f)),
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 16f, color = 0x30FFD1FF.toInt())),
            cornerRadius = CornerRadiusConfig.all(24f, smoothing = 0.6f)
        ),
        // 44
        SamplePreset(
            name = "Cyber",
            solidBg = 0xFF0D0D0D.toInt(),
            shadows = listOf(
                ShadowConfig(offsetX = -4f, blurRadius = 16f, color = 0xFFFF0080.toInt()),
                ShadowConfig(offsetX = 4f, blurRadius = 16f, color = 0xFF00FFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(4f)
        ),
        // 45
        SamplePreset(
            name = "Soap Bubble",
            solidBg = Color.TRANSPARENT,
            gradients = listOf(
                GradientConfig(type = GradientType.SWEEP, colors = listOf(0x30FF0000.toInt(), 0x3000FF00.toInt(), 0x300000FF.toInt(), 0x30FF0000.toInt())),
            ),
            shadows = listOf(ShadowConfig(type = ShadowType.INNER, blurRadius = 12f, color = 0x20FFFFFF.toInt())),
            cornerRadius = CornerRadiusConfig.all(100f)
        ),
        // 46
        SamplePreset(
            name = "Retro Terminal",
            solidBg = 0xFF0A0A0A.toInt(),
            shadows = listOf(ShadowConfig(type = ShadowType.INNER, blurRadius = 16f, spreadRadius = -2f, color = 0x6000FF00.toInt())),
            cornerRadius = CornerRadiusConfig.all(2f)
        ),
        // 47
        SamplePreset(
            name = "Ticket",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = 2f, blurRadius = 8f, color = 0x20000000.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 12f, topRight = 12f, bottomRight = 0f, bottomLeft = 0f)
        ),
        // 48
        SamplePreset(
            name = "Bottom Sheet",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = -4f, blurRadius = 20f, color = 0x25000000.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 28f, topRight = 28f, bottomRight = 0f, bottomLeft = 0f)
        ),
        // 49
        SamplePreset(
            name = "Chip",
            solidBg = 0xFFE3F2FD.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 1f, blurRadius = 3f, color = 0x20000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(100f)
        ),
        // 50
        SamplePreset(
            name = "Bruise",
            solidBg = 0xFF1A1A2E.toInt(),
            shadows = listOf(
                ShadowConfig(blurRadius = 30f, spreadRadius = 4f, color = 0x809C27B0.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = 4f, blurRadius = 16f, color = 0x60E91E63.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(20f)
        ),
        // 51
        SamplePreset(
            name = "Copper",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFB06E3F.toInt(), 0xFFE8A87C.toInt(), 0xFFB06E3F.toInt()), angle = 135f)),
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 16f, color = 0x50B06E3F.toInt())),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 52
        SamplePreset(
            name = "Silver",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFBDBDBD.toInt(), 0xFFE0E0E0.toInt(), 0xFF9E9E9E.toInt()), angle = 135f)),
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 12f, color = 0x30000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 53
        SamplePreset(
            name = "Rose Gold",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFF4C2C2.toInt(), 0xFFE6A4A4.toInt(), 0xFFD4AF37.toInt()), angle = 135f)),
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 20f, color = 0x40D4AF37.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 54
        SamplePreset(
            name = "Holo",
            gradients = listOf(
                GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFFF6B6B.toInt(), 0xFFFFE66D.toInt(), 0xFF4ECDC4.toInt(), 0xFF45B7D1.toInt()), angle = 45f),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 55
        SamplePreset(
            name = "Pastel Card",
            solidBg = 0xFFFFF8E1.toInt(),
            shadows = listOf(
                ShadowConfig(offsetY = 2f, blurRadius = 6f, color = 0x15000000.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = -1f, blurRadius = 2f, color = 0x10FFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(16f, smoothing = 0.4f)
        ),
        // 56
        SamplePreset(
            name = "Toxic",
            solidBg = 0xFF1B1B1B.toInt(),
            shadows = listOf(ShadowConfig(blurRadius = 20f, spreadRadius = 2f, color = 0xFF76FF03.toInt())),
            gradients = listOf(GradientConfig(type = GradientType.RADIAL, colors = listOf(0x3076FF03.toInt(), 0x00000000.toInt()), radiusX = 0.6f, radiusY = 0.6f)),
            cornerRadius = CornerRadiusConfig.all(8f)
        ),
        // 57
        SamplePreset(
            name = "Lava",
            gradients = listOf(GradientConfig(type = GradientType.RADIAL, colors = listOf(0xFFFFEB3B.toInt(), 0xFFFF5722.toInt(), 0xFFB71C1C.toInt()), centerY = 0.8f, radiusX = 0.7f, radiusY = 0.7f)),
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 28f, color = 0x60FF5722.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 58
        SamplePreset(
            name = "Depth",
            solidBg = Color.WHITE,
            shadows = listOf(
                ShadowConfig(offsetX = -20f, offsetY = 20f, blurRadius = 40f, color = 0x18000000.toInt()),
                ShadowConfig(offsetX = -5f, offsetY = 5f, blurRadius = 10f, color = 0x10000000.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 59
        SamplePreset(
            name = "Frosted",
            solidBg = Color.TRANSPARENT,
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0x80FFFFFF.toInt(), 0x40FFFFFF.toInt()), angle = 135f)),
            shadows = listOf(
                ShadowConfig(type = ShadowType.INNER, blurRadius = 1f, spreadRadius = 1f, color = 0x40FFFFFF.toInt()),
                ShadowConfig(offsetY = 8f, blurRadius = 24f, color = 0x20000000.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(20f)
        ),
        // 60
        SamplePreset(
            name = "Material You",
            solidBg = 0xFFD0BCFF.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 2f, blurRadius = 6f, color = 0x25000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 61
        SamplePreset(
            name = "Blurred BG",
            solidBg = 0xFFF5F5F5.toInt(),
            shadows = listOf(
                ShadowConfig(offsetY = 50f, blurRadius = 100f, color = 0x15000000.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(24f)
        ),
        // 62
        SamplePreset(
            name = "Tag",
            solidBg = 0xFFF44336.toInt(),
            cornerRadius = CornerRadiusConfig(topLeft = 4f, topRight = 100f, bottomRight = 100f, bottomLeft = 4f)
        ),
        // 63
        SamplePreset(
            name = "Leaf",
            solidBg = 0xFF4CAF50.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 12f, color = 0x404CAF50.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 4f, topRight = 40f, bottomRight = 4f, bottomLeft = 40f)
        ),
        // 64
        SamplePreset(
            name = "Gradient Border",
            solidBg = 0xFF1A1A2E.toInt(),
            shadows = listOf(ShadowConfig(type = ShadowType.INNER, blurRadius = 2f, spreadRadius = 2f, color = Color.TRANSPARENT)),
            gradients = listOf(GradientConfig(type = GradientType.SWEEP, colors = listOf(0xFFFF0080.toInt(), 0xFF7928CA.toInt(), 0xFF00D4FF.toInt(), 0xFFFF0080.toInt()), opacity = 0.6f)),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 65
        SamplePreset(
            name = "Sunrise",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFFF512F.toInt(), 0xFFDD2476.toInt()), angle = 45f)),
            shadows = listOf(ShadowConfig(offsetY = 10f, blurRadius = 30f, color = 0x50FF512F.toInt())),
            cornerRadius = CornerRadiusConfig.all(100f)
        ),
        // 66
        SamplePreset(
            name = "Cotton Candy",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFF8BBD0.toInt(), 0xFFE1BEE7.toInt(), 0xFFBBDEFB.toInt()), angle = 120f)),
            cornerRadius = CornerRadiusConfig.all(24f, smoothing = 0.8f)
        ),
        // 67
        SamplePreset(
            name = "Monochrome",
            solidBg = 0xFF424242.toInt(),
            shadows = listOf(
                ShadowConfig(offsetY = 4f, blurRadius = 12f, color = 0xFF212121.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = 1f, blurRadius = 0f, color = 0x20FFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(8f)
        ),
        // 68
        SamplePreset(
            name = "Notification",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = 2f, blurRadius = 8f, color = 0x18000000.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 4f, topRight = 16f, bottomRight = 16f, bottomLeft = 16f)
        ),
        // 69
        SamplePreset(
            name = "Chat Bubble",
            solidBg = 0xFF2196F3.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 2f, blurRadius = 6f, color = 0x302196F3.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 16f, topRight = 16f, bottomRight = 4f, bottomLeft = 16f)
        ),
        // 70
        SamplePreset(
            name = "Plasma",
            solidBg = 0xFF0D0D0D.toInt(),
            gradients = listOf(
                GradientConfig(type = GradientType.RADIAL, colors = listOf(0x80FF0080.toInt(), 0x00FF0080.toInt()), centerX = 0.2f, centerY = 0.3f, radiusX = 0.5f, radiusY = 0.5f),
                GradientConfig(type = GradientType.RADIAL, colors = listOf(0x8000BFFF.toInt(), 0x0000BFFF.toInt()), centerX = 0.8f, centerY = 0.7f, radiusX = 0.5f, radiusY = 0.5f),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 71
        SamplePreset(
            name = "Vignette",
            solidBg = 0xFFF5F5F5.toInt(),
            gradients = listOf(GradientConfig(type = GradientType.RADIAL, colors = listOf(0x00000000.toInt(), 0x30000000.toInt()), radiusX = 0.7f, radiusY = 0.7f)),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 72
        SamplePreset(
            name = "Gem",
            gradients = listOf(
                GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFF1A237E.toInt(), 0xFF4A148C.toInt()), angle = 135f),
                GradientConfig(type = GradientType.RADIAL, colors = listOf(0x60FFFFFF.toInt(), 0x00FFFFFF.toInt()), centerX = 0.25f, centerY = 0.25f, radiusX = 0.3f, radiusY = 0.3f),
            ),
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 24f, color = 0x604A148C.toInt())),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 73
        SamplePreset(
            name = "Gradient Shadow",
            solidBg = Color.WHITE,
            shadows = listOf(
                ShadowConfig(offsetX = -8f, offsetY = 8f, blurRadius = 20f, color = 0x60E91E63.toInt()),
                ShadowConfig(offsetX = 8f, offsetY = 8f, blurRadius = 20f, color = 0x602196F3.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 74
        SamplePreset(
            name = "Warm Glow",
            solidBg = 0xFFFFF8E1.toInt(),
            shadows = listOf(ShadowConfig(blurRadius = 24f, spreadRadius = 4f, color = 0x40FFAB00.toInt())),
            cornerRadius = CornerRadiusConfig.all(20f, smoothing = 0.5f)
        ),
        // 75
        SamplePreset(
            name = "Cool Glow",
            solidBg = 0xFFE1F5FE.toInt(),
            shadows = listOf(ShadowConfig(blurRadius = 24f, spreadRadius = 4f, color = 0x400288D1.toInt())),
            cornerRadius = CornerRadiusConfig.all(20f, smoothing = 0.5f)
        ),
        // 76
        SamplePreset(
            name = "Eclipse",
            solidBg = 0xFF000000.toInt(),
            shadows = listOf(ShadowConfig(blurRadius = 40f, spreadRadius = 8f, color = 0xFFFFD600.toInt())),
            cornerRadius = CornerRadiusConfig.all(100f)
        ),
        // 77
        SamplePreset(
            name = "Blueprint",
            solidBg = 0xFF1565C0.toInt(),
            shadows = listOf(ShadowConfig(type = ShadowType.INNER, blurRadius = 1f, spreadRadius = 1f, color = 0x400D47A1.toInt())),
            cornerRadius = CornerRadiusConfig.all(4f)
        ),
        // 78
        SamplePreset(
            name = "Marble",
            solidBg = 0xFFF5F5F5.toInt(),
            gradients = listOf(
                GradientConfig(type = GradientType.DIAMOND, colors = listOf(0x10000000.toInt(), 0x00000000.toInt()), radiusX = 0.3f, radiusY = 0.8f, rotation = 30f),
                GradientConfig(type = GradientType.DIAMOND, colors = listOf(0x10000000.toInt(), 0x00000000.toInt()), centerX = 0.7f, centerY = 0.6f, radiusX = 0.4f, radiusY = 0.3f, rotation = 120f),
            ),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 79
        SamplePreset(
            name = "Fabric",
            solidBg = 0xFF795548.toInt(),
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0x10FFFFFF.toInt(), 0x00FFFFFF.toInt(), 0x10FFFFFF.toInt(), 0x00FFFFFF.toInt()), angle = 45f)),
            cornerRadius = CornerRadiusConfig.all(8f)
        ),
        // 80
        SamplePreset(
            name = "Holographic",
            gradients = listOf(
                GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFFF6B6B.toInt(), 0xFFFFE66D.toInt(), 0xFF88D8B0.toInt()), angle = 135f),
                GradientConfig(type = GradientType.SWEEP, colors = listOf(0x40FFFFFF.toInt(), 0x00FFFFFF.toInt(), 0x40FFFFFF.toInt(), 0x00FFFFFF.toInt()), opacity = 0.4f),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 81
        SamplePreset(
            name = "Vinyl",
            solidBg = 0xFF212121.toInt(),
            gradients = listOf(GradientConfig(type = GradientType.SWEEP, colors = listOf(0x20FFFFFF.toInt(), 0x05FFFFFF.toInt(), 0x20FFFFFF.toInt(), 0x05FFFFFF.toInt(), 0x20FFFFFF.toInt(), 0x05FFFFFF.toInt()))),
            cornerRadius = CornerRadiusConfig.all(100f)
        ),
        // 82
        SamplePreset(
            name = "Minimal",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = 1f, blurRadius = 2f, color = 0x15000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(8f)
        ),
        // 83
        SamplePreset(
            name = "Heavy",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetY = 16f, blurRadius = 48f, spreadRadius = -8f, color = 0x60000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(24f)
        ),
        // 84
        SamplePreset(
            name = "Left Shadow",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetX = -12f, offsetY = 0f, blurRadius = 20f, color = 0x30000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 85
        SamplePreset(
            name = "Right Shadow",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(offsetX = 12f, offsetY = 0f, blurRadius = 20f, color = 0x30000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 86
        SamplePreset(
            name = "All Sides",
            solidBg = Color.WHITE,
            shadows = listOf(ShadowConfig(blurRadius = 20f, color = 0x25000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 87
        SamplePreset(
            name = "Teal Card",
            solidBg = 0xFF00897B.toInt(),
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 18f, color = 0x5000897B.toInt())),
            cornerRadius = CornerRadiusConfig.all(12f),
            rippleColor = 0x40FFFFFF.toInt()
        ),
        // 88
        SamplePreset(
            name = "Berry",
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0xFFAD1457.toInt(), 0xFF6A1B9A.toInt()), angle = 135f)),
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 24f, color = 0x506A1B9A.toInt())),
            cornerRadius = CornerRadiusConfig.all(20f)
        ),
        // 89
        SamplePreset(
            name = "Amber Alert",
            solidBg = 0xFFFF6F00.toInt(),
            shadows = listOf(
                ShadowConfig(blurRadius = 16f, spreadRadius = 2f, color = 0x80FF6F00.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(8f)
        ),
        // 90
        SamplePreset(
            name = "3D Button",
            solidBg = 0xFF43A047.toInt(),
            shadows = listOf(
                ShadowConfig(offsetY = 6f, blurRadius = 0f, spreadRadius = 0f, color = 0xFF2E7D32.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = -2f, blurRadius = 4f, color = 0x40000000.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = 2f, blurRadius = 4f, color = 0x30FFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),

        // ===== Drawable Background Samples =====

        // 91
        SamplePreset(
            name = "Nature Card",
            drawableRes = R.drawable.sample_bg_nature,
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 20f, color = 0x50388E3C.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 92
        SamplePreset(
            name = "Sky Card",
            drawableRes = R.drawable.sample_bg_sky,
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 20f, color = 0x501565C0.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 93
        SamplePreset(
            name = "Sunset Photo",
            drawableRes = R.drawable.sample_bg_sunset,
            shadows = listOf(ShadowConfig(offsetY = 8f, blurRadius = 24f, color = 0x50D32F2F.toInt())),
            cornerRadius = CornerRadiusConfig.all(20f, smoothing = 0.6f)
        ),
        // 94
        SamplePreset(
            name = "Night BG + Glow",
            drawableRes = R.drawable.sample_bg_night,
            shadows = listOf(
                ShadowConfig(blurRadius = 20f, spreadRadius = 2f, color = 0x601A237E.toInt()),
                ShadowConfig(type = ShadowType.INNER, blurRadius = 8f, color = 0x30FFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 95
        SamplePreset(
            name = "Warm BG + Pill",
            drawableRes = R.drawable.sample_bg_warm,
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 14f, color = 0x40FF8A65.toInt())),
            cornerRadius = CornerRadiusConfig.all(100f)
        ),
        // 96
        SamplePreset(
            name = "BG + Gradient Overlay",
            drawableRes = R.drawable.sample_bg,
            gradients = listOf(GradientConfig(type = GradientType.LINEAR, colors = listOf(0x80000000.toInt(), 0x00000000.toInt()), angle = 0f)),
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 18f, color = 0x40000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(16f)
        ),
        // 97
        SamplePreset(
            name = "BG + Inner Shadow",
            drawableRes = R.drawable.sample_bg_sky,
            shadows = listOf(
                ShadowConfig(type = ShadowType.INNER, offsetY = 4f, blurRadius = 12f, color = 0x60000000.toInt()),
                ShadowConfig(type = ShadowType.INNER, offsetY = -2f, blurRadius = 6f, color = 0x30FFFFFF.toInt()),
            ),
            cornerRadius = CornerRadiusConfig.all(12f)
        ),
        // 98
        SamplePreset(
            name = "BG + Superellipse",
            drawableRes = R.drawable.sample_bg_nature,
            shadows = listOf(ShadowConfig(offsetY = 4f, blurRadius = 16f, color = 0x30000000.toInt())),
            cornerRadius = CornerRadiusConfig.all(28f, smoothing = 1f)
        ),
        // 99
        SamplePreset(
            name = "BG + Ripple",
            drawableRes = R.drawable.sample_bg_sunset,
            cornerRadius = CornerRadiusConfig.all(16f),
            rippleColor = 0x40FFFFFF.toInt()
        ),
        // 100
        SamplePreset(
            name = "BG + Mixed Corners",
            drawableRes = R.drawable.sample_bg_night,
            shadows = listOf(ShadowConfig(offsetY = 6f, blurRadius = 20f, color = 0x401A237E.toInt())),
            cornerRadius = CornerRadiusConfig(topLeft = 32f, topRight = 8f, bottomRight = 32f, bottomLeft = 8f)
        ),
    )
}
