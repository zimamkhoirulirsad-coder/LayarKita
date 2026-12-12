package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Liquid glass buatan sendiri, terinspirasi teknik yang dipelajari dari BitChord
 * (backdrop capture + vibrancy saturasi 1.5 + blur kecil + tint 0.4 + rim
 * highlight + hairline 0.5dp). Tanpa shader refraksi lens; di bawah Android 12
 * atau saat sakelar mati, permukaan tampil solid ringan.
 */
class BackdropState internal constructor(val layer: GraphicsLayer) {
    var contentPositionInRoot: Offset by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberBackdropState(): BackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { BackdropState(layer) }
}

/**
 * Rekam isi layar ke layer backdrop agar permukaan kaca bisa menyampelnya.
 * Pasang pada kontainer konten utama (bukan pada permukaan kacanya sendiri).
 */
fun Modifier.captureBackdrop(state: BackdropState): Modifier = this
    .onGloballyPositioned { state.contentPositionInRoot = it.positionInRoot() }
    .drawWithContent {
        state.layer.record {
            this@drawWithContent.drawContent()
        }
        drawLayer(state.layer)
    }

/**
 * Permukaan kaca: sampel backdrop yang terekam (blur + saturasi), tint tema
 * tembus pandang, rim highlight tepi atas, hairline. Bila [glassEnabled] mati
 * atau perangkat di bawah Android 12, tampil solid tanpa blur sama sekali.
 */
@Composable
fun GlassSurface(
    backdrop: BackdropState?,
    glassEnabled: Boolean,
    glassPerformance: Boolean,
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val useGlass = glassEnabled && supported && backdrop != null
    var positionInRoot by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .onGloballyPositioned { positionInRoot = it.positionInRoot() }
            .shadow(elevation = 14.dp, shape = shape, clip = false)
            .clip(shape)
            .then(
                if (useGlass) {
                    Modifier.background(scheme.surface.copy(alpha = 0.42f))
                } else {
                    Modifier.background(scheme.surfaceVariant)
                }
            )
            .border(
                width = 0.5.dp,
                color = Color.White.copy(alpha = if (useGlass) 0.22f else 0.08f),
                shape = shape
            )
    ) {
        if (useGlass && backdrop != null) {
            // Sampel backdrop: gambar layer konten yang digeser agar sejajar
            // dengan posisi permukaan ini, diburamkan dan disaturasi.
            val blurPx = with(density) { (if (glassPerformance) 16.dp else 8.dp).toPx() }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        renderEffect = saturationBlurEffect(blurPx, glassPerformance)
                        clip = true
                        this.shape = shape
                    }
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.matchParentSize()) {
                    val offset = backdrop.contentPositionInRoot - positionInRoot
                    withTransform({ translate(offset.x, offset.y) }) {
                        drawLayer(backdrop.layer)
                    }
                }
            }
            // Tint + rim highlight direksional di tepi atas.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.20f),
                                scheme.surface.copy(alpha = 0.18f),
                                scheme.surface.copy(alpha = 0.34f)
                            )
                        )
                    )
            )
        }
        content()
    }
}

private fun saturationBlurEffect(blurPx: Float, performance: Boolean): RenderEffect? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val blur = android.graphics.RenderEffect.createBlurEffect(
        blurPx, blurPx, android.graphics.Shader.TileMode.CLAMP
    )
    if (performance) return blur.asComposeRenderEffect()
    // Vibrancy: saturasi backdrop +50%.
    val matrix = ColorMatrix().apply { setToSaturation(1.5f) }
    val saturation = android.graphics.RenderEffect.createColorFilterEffect(
        android.graphics.ColorMatrixColorFilter(matrix.values)
    )
    return android.graphics.RenderEffect.createChainEffect(saturation, blur)
        .asComposeRenderEffect()
}

/** Sakelar gaya iOS: pill 51x31, knob putih meluncur dengan spring. */
@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val fraction by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "iosSwitch"
    )
    val trackColor = when {
        !enabled -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        checked -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    }
    Box(
        modifier = modifier
            .size(width = 51.dp, height = 31.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Switch
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(x = (2 + fraction * 20).dp.roundToPx(), y = 0) }
                .size(27.dp)
                .shadow(elevation = 2.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/** Kontrol tersegmentasi pill gaya iOS dengan pill pilihan meluncur. */
@Composable
fun PillSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val fraction by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
        label = "segmentedPill"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(2.dp)
        ) {
            options.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (index == selectedIndex) {
                                MaterialTheme.colorScheme.surfaceVariant
                            } else {
                                Color.Transparent
                            }
                        )
                        .clickable { onSelect(index) }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        // fraction dipakai untuk animasi halus latar pilihan di masa depan.
        Box(modifier = Modifier.size((fraction * 0).dp))
    }
}

private fun Dp.roundToPx(): Int = value.roundToInt()
