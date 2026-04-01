package com.jsg.shadowlayout.render

import android.graphics.Path
import android.graphics.RectF
import com.jsg.shadowlayout.config.CornerRadiusConfig
import kotlin.math.min

class SuperellipsePath {

    private var cachedPath: Path? = null
    private var cachedBounds: RectF? = null
    private var cachedConfig: CornerRadiusConfig? = null

    fun getOrBuildPath(bounds: RectF, config: CornerRadiusConfig, isEditMode: Boolean = false): Path {
        val effectiveConfig = if (isEditMode) config.copy(smoothing = 0f) else config
        if (cachedPath != null && boundsMatch(cachedBounds, bounds) && cachedConfig == effectiveConfig) {
            return cachedPath!!
        }
        val path = buildPath(bounds, effectiveConfig)
        cachedPath = path
        cachedBounds = RectF(bounds)
        cachedConfig = effectiveConfig
        return path
    }

    private fun boundsMatch(a: RectF?, b: RectF): Boolean =
        a != null && a.left == b.left && a.top == b.top && a.right == b.right && a.bottom == b.bottom

    fun invalidateCache() {
        cachedPath = null
        cachedBounds = null
        cachedConfig = null
    }

    fun buildPath(bounds: RectF, config: CornerRadiusConfig): Path {
        val path = Path()
        if (bounds.width() <= 0f || bounds.height() <= 0f) return path

        if (!config.hasSmoothing()) {
            if (!config.hasRadius()) {
                path.addRect(bounds, Path.Direction.CW)
            } else {
                path.addRoundRect(bounds, config.toRadiiArray(), Path.Direction.CW)
            }
            return path
        }

        buildSuperellipsePath(path, bounds, config)
        return path
    }


    fun buildScaledPath(bounds: RectF, config: CornerRadiusConfig, spread: Float): Path {
        if (spread == 0f) return buildPath(bounds, config)

        // Inset/outset the bounds by spread amount on each side
        val newBounds = RectF(
            bounds.left - spread,
            bounds.top - spread,
            bounds.right + spread,
            bounds.bottom + spread
        )

        // If inset made the rect invalid, return empty path
        if (newBounds.width() <= 0f || newBounds.height() <= 0f) return Path()

        // Adjust corner radii by the same spread amount
        val newConfig = CornerRadiusConfig(
            topLeft = (config.clampedTopLeft + spread).coerceAtLeast(0f),
            topRight = (config.clampedTopRight + spread).coerceAtLeast(0f),
            bottomRight = (config.clampedBottomRight + spread).coerceAtLeast(0f),
            bottomLeft = (config.clampedBottomLeft + spread).coerceAtLeast(0f),
            smoothing = config.smoothing
        )

        return buildPath(newBounds, newConfig)
    }

    private fun buildSuperellipsePath(path: Path, bounds: RectF, config: CornerRadiusConfig) {
        val w = bounds.width()
        val h = bounds.height()
        val smoothing = config.clampedSmoothing
        val maxRadius = min(w, h) / 2f

        val tl = config.clampedTopLeft.coerceAtMost(maxRadius)
        val tr = config.clampedTopRight.coerceAtMost(maxRadius)
        val br = config.clampedBottomRight.coerceAtMost(maxRadius)
        val bl = config.clampedBottomLeft.coerceAtMost(maxRadius)

        val left = bounds.left
        val top = bounds.top
        val right = bounds.right
        val bottom = bounds.bottom

        fun rawArcLength(r: Float): Float = r * (1f + smoothing * 0.6f)
        fun controlDist(r: Float, arc: Float): Float {
            val circularFactor = 0.5522847498f
            val superFactor = circularFactor + smoothing * (1f - circularFactor) * 0.6f
            return arc / (1f + smoothing * 0.6f) * superFactor // scale control dist proportionally with clamped arc
        }

        // Clamp arc lengths so adjacent corners on the same edge don't overlap
        var tlArc = rawArcLength(tl)
        var trArc = rawArcLength(tr)
        var brArc = rawArcLength(br)
        var blArc = rawArcLength(bl)

        // Top edge: tlArc + trArc <= w
        if (tlArc + trArc > w) {
            val scale = w / (tlArc + trArc)
            tlArc *= scale
            trArc *= scale
        }
        // Bottom edge: blArc + brArc <= w
        if (blArc + brArc > w) {
            val scale = w / (blArc + brArc)
            blArc *= scale
            brArc *= scale
        }
        // Right edge: trArc + brArc <= h (use separate vars for vertical)
        var trArcV = rawArcLength(tr)
        var brArcV = rawArcLength(br)
        if (trArcV + brArcV > h) {
            val scale = h / (trArcV + brArcV)
            trArcV *= scale
            brArcV *= scale
        }
        // Left edge: tlArc + blArc <= h
        var tlArcV = rawArcLength(tl)
        var blArcV = rawArcLength(bl)
        if (tlArcV + blArcV > h) {
            val scale = h / (tlArcV + blArcV)
            tlArcV *= scale
            blArcV *= scale
        }

        val tlCtrl = controlDist(tl, min(tlArc, tlArcV))
        val trCtrl = controlDist(tr, min(trArc, trArcV))
        val brCtrl = controlDist(br, min(brArc, brArcV))
        val blCtrl = controlDist(bl, min(blArc, blArcV))

        // Horizontal arcs: tlArc, trArc, brArc, blArc
        // Vertical arcs: tlArcV, trArcV, brArcV, blArcV

        path.moveTo(left + tlArc, top)

        // Top edge → top-right corner
        path.lineTo(right - trArc, top)
        path.cubicTo(
            right - trArc + trCtrl, top,
            right, top + trArcV - trCtrl,
            right, top + trArcV
        )

        // Right edge → bottom-right corner
        path.lineTo(right, bottom - brArcV)
        path.cubicTo(
            right, bottom - brArcV + brCtrl,
            right - brArc + brCtrl, bottom,
            right - brArc, bottom
        )

        // Bottom edge → bottom-left corner
        path.lineTo(left + blArc, bottom)
        path.cubicTo(
            left + blArc - blCtrl, bottom,
            left, bottom - blArcV + blCtrl,
            left, bottom - blArcV
        )

        // Left edge → top-left corner
        path.lineTo(left, top + tlArcV)
        path.cubicTo(
            left, top + tlArcV - tlCtrl,
            left + tlArc - tlCtrl, top,
            left + tlArc, top
        )

        path.close()
    }
}