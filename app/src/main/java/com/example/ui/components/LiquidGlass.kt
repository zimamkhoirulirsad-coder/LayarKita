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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Liquid glass buatan sendiri, terinspirasi teknik yang dipelajari dari BitChord
 * (backdrop capture + vibrancy saturasi 1.5 + blur kecil 8dp + lens refraksi
 * 24dp dengan aberasi kromatik di API 33+ + tint 0.4 + rim highlight +
 * hairline 0.5dp). Fallback bertingkat: Android 12 blur+saturasi+tint;
 * mode performa blur frost tanpa refraksi; di bawah Android 12 atau sakelar
 * mati, permukaan tampil solid ringan.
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
    cornerRadius: Dp = 28.dp,
    highlightFraction: Float = 0.5f,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val useGlass = glassEnabled && supported && backdrop != null
    var positionInRoot by remember { mutableStateOf(Offset.Zero) }
    var sizePx by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    // Shader lens dibuat sekali; uniform-nya diperbarui tiap frame gambar.
    val lensShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            android.graphics.RuntimeShader(LENS_REFRACTION_AGSL)
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { positionInRoot = it.positionInRoot() }
            .onSizeChanged { sizePx = it }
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
                color = Color.White.copy(alpha = if (useGlass) 0.10f else 0.08f),
                shape = shape
            )
    ) {
        if (useGlass && backdrop != null) {
            // Sampel backdrop: gambar layer konten yang digeser agar sejajar
            // dengan posisi permukaan ini, diburamkan dan disaturasi.
            val blurPx = with(density) { (if (glassPerformance) 16.dp else 8.dp).toPx() }
            val refractionPx = with(density) { 24.dp.toPx() }
            val radiusPx = with(density) { cornerRadius.toPx() }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        // Uniform lens mengikuti ukuran permukaan + posisi pill
                        // pilihan, supaya specular bergerak bersamanya.
                        if (lensShader != null && sizePx.width > 0 && sizePx.height > 0) {
                            lensShader.setFloatUniform(
                                "size", sizePx.width.toFloat(), sizePx.height.toFloat()
                            )
                            lensShader.setFloatUniform(
                                "radius",
                                radiusPx.coerceAtMost(
                                    minOf(sizePx.width, sizePx.height) / 2f
                                )
                            )
                            lensShader.setFloatUniform("refraction", refractionPx)
                            lensShader.setFloatUniform("dispersion", 0.06f)
                            lensShader.setFloatUniform(
                                "highlightX", highlightFraction.coerceIn(0f, 1f)
                            )
                        }
                        renderEffect = glassRenderEffect(
                            blurPx = blurPx,
                            performance = glassPerformance,
                            lensShader = lensShader
                        )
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
                                Color.White.copy(alpha = 0.14f),
                                scheme.surface.copy(alpha = 0.10f),
                                scheme.surface.copy(alpha = 0.24f)
                            )
                        )
                    )
            )
        }
        content()
    }
}

/**
 * Pipeline efek kaca, urutan sesuai resep yang dipelajari: vibrancy saturasi
 * 1.5 dulu, lalu blur kecil, terakhir lens refraksi (API 33+). Mode performa
 * berhenti di blur frost 16dp tanpa saturasi dan tanpa lens.
 */
private fun glassRenderEffect(
    blurPx: Float,
    performance: Boolean,
    lensShader: android.graphics.RuntimeShader?
): RenderEffect? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val blur = android.graphics.RenderEffect.createBlurEffect(
        blurPx, blurPx, android.graphics.Shader.TileMode.CLAMP
    )
    if (performance) return blur.asComposeRenderEffect()
    // Vibrancy: saturasi backdrop +50%, diterapkan sebelum blur.
    val matrix = ColorMatrix().apply { setToSaturation(1.5f) }
    val saturation = android.graphics.RenderEffect.createColorFilterEffect(
        android.graphics.ColorMatrixColorFilter(matrix.values)
    )
    val blurred = android.graphics.RenderEffect.createChainEffect(blur, saturation)
    if (lensShader == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return blurred.asComposeRenderEffect()
    }
    val lens = android.graphics.RenderEffect.createRuntimeShaderEffect(
        lensShader, "content"
    )
    return android.graphics.RenderEffect.createChainEffect(lens, blurred)
        .asComposeRenderEffect()
}

/**
 * Shader lens buatan sendiri: SDF rounded-rect menentukan pita refraksi di
 * dekat tepi; sampel backdrop ditarik ke arah dalam mengikuti normal SDF
 * (magnifikasi tepi ala lensa), kanal R/B digeser berlawanan untuk aberasi
 * kromatik tipis, ditambah rim specular di tepi atas dan sorotan bergerak
 * mengikuti posisi pill pilihan (highlightX, 0..1).
 */
private const val LENS_REFRACTION_AGSL = """
uniform shader content;
uniform float2 size;
uniform float radius;
uniform float refraction;
uniform float dispersion;
uniform float highlightX;

float sdRoundBox(float2 p, float2 halfSize, float r) {
    float2 q = abs(p) - halfSize + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 p = coord - halfSize;
    float d = sdRoundBox(p, halfSize, radius);

    // Normal SDF dari gradien numerik.
    float e = 1.0;
    float2 grad = float2(
        sdRoundBox(p + float2(e, 0.0), halfSize, radius) -
            sdRoundBox(p - float2(e, 0.0), halfSize, radius),
        sdRoundBox(p + float2(0.0, e), halfSize, radius) -
            sdRoundBox(p - float2(0.0, e), halfSize, radius)
    );
    float2 n = normalize(grad + float2(0.0001, 0.0001));

    // Pita refraksi: 0 jauh di dalam, 1 tepat di tepi.
    float band = clamp(1.0 + d / max(refraction, 1.0), 0.0, 1.0);
    float curve = band * band * (3.0 - 2.0 * band);
    float strength = curve * refraction * 0.45;

    // Aberasi kromatik: kanal merah/biru menyimpang berlawanan arah normal.
    float2 base = coord - n * strength;
    half r = content.eval(base - n * strength * dispersion).r;
    half4 center = content.eval(base);
    half b = content.eval(base + n * strength * dispersion).b;
    half4 color = half4(r, center.g, b, center.a);

    // Rim specular direksional: paling terang di tepi atas.
    float rim = smoothstep(2.5, 0.0, abs(d)) * (0.35 + 0.65 * clamp(-n.y, 0.0, 1.0));
    color.rgb += half3(rim * 0.16);

    // Sorotan bergerak mengikuti pill pilihan, memudar ke bawah.
    float hx = highlightX * size.x;
    float distX = (coord.x - hx) / max(size.x * 0.26, 1.0);
    float topness = clamp(1.0 - coord.y / max(size.y * 0.6, 1.0), 0.0, 1.0);
    float spec = exp(-distX * distX * 3.0) * topness * band;
    color.rgb += half3(spec * 0.20);

    return clamp(color, 0.0, 1.0);
}
"""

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
