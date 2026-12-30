package eu.kanade.presentation.riftia

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.R
import kotlin.math.pow

/**
 * Riftia cinematic launch splash overlay.
 *
 * Timeline (1820 ms total):
 * - 0..160 ms:    1px vertical hairline tear ignites down the center of #000000.
 * - 160..660 ms:  Black glass panes split outward, revealing deep violet light behind the seam.
 * - 260..1180 ms: Camera pushes through the seam — the folded-ribbon "R" flies into focus from
 *                 deep Z-space (scale, perspective, rack-focus blur on API 31+) while "iftia"
 *                 remains locked flush on the foreground plane.
 * - 1180..1380 ms: Crisp 200 ms beat with both layers snapped onto the exact same optical axis.
 * - 1380..1820 ms: Camera pulls straight through the locked wordmark into the live app.
 */
@Composable
fun RiftiaSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val reduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }

    // Master linear clock in milliseconds: 0f -> 1820f
    val clockMs = remember { Animatable(0f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            onFinished()
            return@LaunchedEffect
        }
        clockMs.animateTo(
            targetValue = TOTAL_DURATION_MS.toFloat(),
            animationSpec = tween(
                durationMillis = TOTAL_DURATION_MS,
                easing = LinearEasing,
            ),
        )
        onFinished()
    }

    val t = clockMs.value

    // Phase progress helpers
    val tearGrow = segment(t, 0f, 160f)
    val tearEase = easeOutExpo(tearGrow)

    val glassSplit = segment(t, 160f, 680f)
    val glassSplitEase = easeInOutCubic(glassSplit)

    val violetGlow = segment(t, 110f, 640f)
    val violetGlowEase = easeOutCubic(violetGlow)

    // "iftia" stays locked flush on the foreground plane (z=0, scale=1)
    val iftiaReveal = easeOutCubic(segment(t, 440f, 920f))

    // Folded-ribbon "R" flies into focus from deep Z-space onto the exact optical axis
    val rFlight = segment(t, 300f, 1180f)
    val rScaleEase = easeOutQuart(rFlight)
    val rScale = lerp(0.14f, 1.0f, rScaleEase)
    val rAlpha = easeOutCubic(segment(t, 300f, 660f))
    val rRotY = lerp(-20f, 0f, easeOutQuint(rFlight))
    val rBlurPx = with(density) { (lerp(14f, 0f, easeOutCubic(rFlight))).dp.toPx() }
    val rTrailAlpha = ((1f - rFlight) * rAlpha * 0.85f).coerceIn(0f, 1f)

    // Crisp 200ms beat optical-axis lock flash (1180..1380ms)
    val lockPing = when {
        t < LOCK_START_MS -> 0f
        t < LOCK_START_MS + 35f -> (t - LOCK_START_MS) / 35f
        t < LOCK_END_MS -> 1f - ((t - (LOCK_START_MS + 35f)) / (LOCK_BEAT_MS - 35f))
        else -> 0f
    }.coerceIn(0f, 1f)

    // Pull straight into the app (1380..1820ms)
    val exit = segment(t, LOCK_END_MS, TOTAL_DURATION_MS.toFloat())
    val exitEase = easeInCubic(exit)
    val worldScale = lerp(1.0f, 1.28f, exitEase)
    val overlayAlpha = 1f - easeInOutCubic(segment(t, LOCK_END_MS + 60f, TOTAL_DURATION_MS.toFloat()))

    // Optical lockup sizing matching the exact source ratios (R: 492x567, iftia: 806x402, gap: 45)
    // Source R crop includes soft glow padding around the ribbon, so height is visually matched.
    val rDisplayHeight = 96.dp
    val rDisplayWidth = 84.dp
    val iftiaDisplayHeight = 56.dp
    val iftiaDisplayWidth = 112.dp
    val opticalGap = 2.dp

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha }
            .background(Color.Black)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onFinished,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // 1. Deep violet portal chamber revealed behind the splitting black glass
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = worldScale
                    scaleY = worldScale
                },
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val portalRadius = maxOf(size.width, size.height) * lerp(0.18f, 0.78f, violetGlowEase)

            if (violetGlowEase > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF7B3FE4).copy(alpha = 0.55f * violetGlowEase),
                            0.28f to Color(0xFF3E167A).copy(alpha = 0.48f * violetGlowEase),
                            0.62f to Color(0xFF140729).copy(alpha = 0.65f * violetGlowEase),
                            1.0f to Color.Black,
                        ),
                        center = Offset(cx, cy),
                        radius = portalRadius,
                    ),
                )

                // Subtle cyan core energy echoing the folded-ribbon R's heart
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00D4FF).copy(alpha = (0.30f * violetGlowEase) + (0.28f * lockPing)),
                            Color(0xFF6D28D9).copy(alpha = 0.14f * violetGlowEase),
                            Color.Transparent,
                        ),
                        center = Offset(cx - 28.dp.toPx(), cy),
                        radius = size.minDimension * 0.42f,
                    ),
                    radius = size.minDimension * 0.42f,
                    center = Offset(cx - 28.dp.toPx(), cy),
                )
            }

            // Volumetric speed-light rays trailing behind R while in deep Z-space
            if (rTrailAlpha > 0.01f) {
                val rCenterX = cx - (iftiaDisplayWidth.toPx() * 0.48f)
                val rayW = lerp(10f, 110f, 1f - rFlight)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF22D3EE).copy(alpha = 0.35f * rTrailAlpha),
                            Color(0xFF8B5CF6).copy(alpha = 0.25f * rTrailAlpha),
                            Color.Transparent,
                        ),
                        center = Offset(rCenterX, cy),
                        radius = rayW * 2.1f,
                    ),
                    radius = rayW * 2.1f,
                    center = Offset(rCenterX, cy),
                )
            }
        }

        // 2. Black glass halves parting outward from the exact vertical center seam
        Canvas(modifier = Modifier.fillMaxSize()) {
            val halfW = size.width / 2f
            val seamGap = size.width * 0.56f * glassSplitEase
            val paneFade = (1f - easeInCubic(segment(t, 520f, 900f))).coerceIn(0f, 1f)
            if (paneFade > 0.005f) {
                val leftEdge = halfW - seamGap
                val rightEdge = halfW + seamGap
                // Left black glass pane
                if (leftEdge > 0f) {
                    drawRect(
                        color = Color.Black.copy(alpha = paneFade),
                        topLeft = Offset.Zero,
                        size = Size(leftEdge, size.height),
                    )
                }
                // Right black glass pane
                if (rightEdge < size.width) {
                    drawRect(
                        color = Color.Black.copy(alpha = paneFade),
                        topLeft = Offset(rightEdge, 0f),
                        size = Size(size.width - rightEdge, size.height),
                    )
                }
                // Specular violet-white edge highlights along the torn glass lips
                if (glassSplitEase > 0.01f) {
                    val edgeAlpha = (0.72f * (1f - glassSplit * 0.65f)) * paneFade
                    val edgeColor = Color(0xFFD6BCFA).copy(alpha = edgeAlpha)
                    val edgeStroke = 1.dp.toPx()
                    drawRect(
                        color = edgeColor,
                        topLeft = Offset(leftEdge - edgeStroke, 0f),
                        size = Size(edgeStroke, size.height),
                    )
                    drawRect(
                        color = edgeColor,
                        topLeft = Offset(rightEdge, 0f),
                        size = Size(edgeStroke, size.height),
                    )
                }
            }
        }

        // 3. Initial 1px hair-thin vertical tear down the exact center of #000000
        if (t < 640f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val halfHeight = (size.height * 0.5f) * tearEase
                val tearFade = (1f - segment(t, 280f, 620f)).coerceIn(0f, 1f)
                // Soft outer violet bleed around the 1px tear
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF7C3AED).copy(alpha = 0.55f * tearFade),
                            Color(0xFFC4B5FD).copy(alpha = 0.90f * tearFade),
                            Color(0xFF7C3AED).copy(alpha = 0.55f * tearFade),
                            Color.Transparent,
                        ),
                        startX = cx - 18.dp.toPx(),
                        endX = cx + 18.dp.toPx(),
                    ),
                    topLeft = Offset(cx - 18.dp.toPx(), cy - halfHeight),
                    size = Size(36.dp.toPx(), halfHeight * 2f),
                )
                // Razor-sharp 1px vertical tear line
                drawRect(
                    color = Color(0xFFF3E8FF).copy(alpha = tearFade),
                    topLeft = Offset(cx - 0.5f, cy - halfHeight),
                    size = Size(1f, halfHeight * 2f),
                )
            }
        }

        // 4. Unified optical-axis lockup container: R flies from deep Z-space while "iftia" stays locked flush
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = worldScale
                    scaleY = worldScale
                },
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                // Folded-ribbon "R" flying out from deep Z-space onto the optical axis
                Image(
                    painter = painterResource(id = R.drawable.riftia_splash_r),
                    contentDescription = "Riftia",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(width = rDisplayWidth, height = rDisplayHeight)
                        .graphicsLayer {
                            alpha = rAlpha
                            scaleX = rScale
                            scaleY = rScale
                            rotationY = rRotY
                            cameraDistance = 14f * density.density
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && rBlurPx > 0.35f) {
                                renderEffect = RenderEffect
                                    .createBlurEffect(rBlurPx, rBlurPx, Shader.TileMode.DECAL)
                                    .asComposeRenderEffect()
                            }
                        },
                )

                Spacer(modifier = Modifier.width(opticalGap))

                // "iftia" locked flush on the foreground plane (z=0, scale=1, zero drift)
                Image(
                    painter = painterResource(id = R.drawable.riftia_splash_iftia),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .width(iftiaDisplayWidth)
                        .height(iftiaDisplayHeight)
                        .graphicsLayer {
                            alpha = iftiaReveal
                        },
                )
            }

            // Crisp cyan-white optical-axis snap glint during the 200ms lock beat
            if (lockPing > 0.01f) {
                Canvas(
                    modifier = Modifier
                        .size(width = 36.dp, height = rDisplayHeight * 1.18f),
                ) {
                    val seamX = size.width / 2f - 10.dp.toPx()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF67E8F9).copy(alpha = 0.78f * lockPing),
                                Color.White.copy(alpha = 0.92f * lockPing),
                                Color(0xFFA78BFA).copy(alpha = 0.72f * lockPing),
                                Color.Transparent,
                            ),
                        ),
                        topLeft = Offset(seamX, 0f),
                        size = Size(1.5.dp.toPx(), size.height),
                    )
                }
            }
        }
    }
}

private const val LOCK_START_MS = 1180f
private const val LOCK_BEAT_MS = 200f
private const val LOCK_END_MS = LOCK_START_MS + LOCK_BEAT_MS // 1380f
private const val TOTAL_DURATION_MS = 1820

private fun segment(timeMs: Float, startMs: Float, endMs: Float): Float {
    return ((timeMs - startMs) / (endMs - startMs)).coerceIn(0f, 1f)
}

private fun lerp(a: Float, b: Float, f: Float): Float = a + (b - a) * f

private fun easeOutCubic(x: Float): Float = 1f - (1f - x).pow(3)
private fun easeOutQuart(x: Float): Float = 1f - (1f - x).pow(4)
private fun easeOutQuint(x: Float): Float = 1f - (1f - x).pow(5)
private fun easeInCubic(x: Float): Float = x * x * x
private fun easeInOutCubic(x: Float): Float {
    return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
}
private fun easeOutExpo(x: Float): Float = if (x >= 1f) 1f else 1f - 2f.pow(-10f * x)
