package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.abs

data class GlassNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

/**
 * Bilah navigasi kaca melayang gaya iOS: pill penuh, margin samping 19dp,
 * terangkat di atas gesture bar, pill pilihan meluncur dengan spring
 * under-damped + squash-and-stretch mengikuti kecepatan perjalanan.
 * Saat liquid glass mati, bar yang sama tampil solid ringan.
 */
@Composable
fun GlassNavBar(
    destinations: List<GlassNavDestination>,
    selectedRoute: String?,
    backdrop: BackdropState?,
    glassEnabled: Boolean,
    glassPerformance: Boolean,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = destinations.indexOfFirst { it.route == selectedRoute }
        .coerceAtLeast(0)
    val travel by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
        label = "navPillTravel"
    )
    // Squash-and-stretch: makin jauh pill dari tujuan, makin melebar-pipih.
    val deviation = (abs(travel - selectedIndex) * 0.14f).coerceAtMost(0.16f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 19.dp, end = 19.dp, bottom = 6.dp)
    ) {
        GlassSurface(
            backdrop = backdrop,
            glassEnabled = glassEnabled,
            glassPerformance = glassPerformance,
            shape = RoundedCornerShape(percent = 50),
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 30.dp,
            // Sorotan specular kaca mengikuti pusat pill pilihan.
            highlightFraction = (travel + 0.5f) / destinations.size
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val tabWidth = maxWidth / destinations.size
                // Pill pilihan yang terangkat di dalam bar.
                Box(
                    modifier = Modifier
                        .offset(x = tabWidth * travel)
                        .padding(4.dp)
                        .width(tabWidth - 8.dp)
                        .height(52.dp)
                        .graphicsLayer {
                            scaleX = 1f + deviation
                            scaleY = 1f - deviation
                        }
                        .clip(RoundedCornerShape(percent = 50))
                        .background(
                            // Pill pilihan "terangkat": putih tembus pandang,
                            // lebih pekat di tema terang (gaya BitChord/iOS).
                            Color.White.copy(
                                alpha = when {
                                    !glassEnabled -> 0.10f
                                    MaterialTheme.colorScheme.surface.luminance() > 0.5f -> 0.50f
                                    else -> 0.14f
                                }
                            )
                        )
                        .border(
                            width = 0.5.dp,
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(percent = 50)
                        )
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    destinations.forEach { dest ->
                        val selected = dest.route == selectedRoute
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(60.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onNavigate(dest.route) }
                                .testTag(dest.testTag),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(top = 7.dp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = if (selected) {
                                            dest.selectedIcon
                                        } else {
                                            dest.unselectedIcon
                                        },
                                        contentDescription = dest.label,
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                        },
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
