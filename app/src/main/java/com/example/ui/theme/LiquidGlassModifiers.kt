package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

val LiquidAmberGold = Color(0xFFFFB74D)
val LiquidWarmOrange = Color(0xFFFF8A65)
val LiquidViolet = Color(0xFFA78BFA)
val LiquidIceBlue = Color(0xFF7DD3FC)

data class LiquidGlassPalette(
    val name: String,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val glassSurfaceTop: Color,
    val glassSurfaceBottom: Color,
    val rimHighlight: Color
)

fun getLiquidGlassPalette(themeName: String): LiquidGlassPalette {
    return when (themeName) {
        "Crystal Frost" -> LiquidGlassPalette(
            name = "Crystal Frost",
            primaryAccent = Color(0xFF7DD3FC),
            secondaryAccent = Color(0xFFE0F2FE),
            glassSurfaceTop = Color(0xFF1E293B),
            glassSurfaceBottom = Color(0xFF0F172A),
            rimHighlight = Color.White.copy(alpha = 0.62f)
        )
        "Cyber Cyan" -> LiquidGlassPalette(
            name = "Cyber Cyan",
            primaryAccent = OsosCyan,
            secondaryAccent = Color(0xFF38BDF8),
            glassSurfaceTop = Color(0xFF0F1E36),
            glassSurfaceBottom = Color(0xFF020617),
            rimHighlight = OsosCyan.copy(alpha = 0.65f)
        )
        "Violet Origin" -> LiquidGlassPalette(
            name = "Violet Origin",
            primaryAccent = Color(0xFFC084FC),
            secondaryAccent = Color(0xFFF472B6),
            glassSurfaceTop = Color(0xFF2E1065),
            glassSurfaceBottom = Color(0xFF09051A),
            rimHighlight = Color(0xFFE9D5FF).copy(alpha = 0.58f)
        )
        else -> LiquidGlassPalette(
            name = "Liquid Amber",
            primaryAccent = Color(0xFFFFBE6B),
            secondaryAccent = Color(0xFF7DD3FC),
            glassSurfaceTop = Color(0xFF261E18),
            glassSurfaceBottom = Color(0xFF0C0E14),
            rimHighlight = Color(0xFFFFF3E0).copy(alpha = 0.58f)
        )
    }
}

/**
 * Translucent Liquid Glass card/panel modifier with top-left specular rim reflection.
 */
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(22.dp),
    opacity: Float = 0.55f,
    palette: LiquidGlassPalette = getLiquidGlassPalette("Liquid Amber"),
    borderWidth: Dp = 1.1.dp
): Modifier {
    val safeOpacity = opacity.coerceIn(0.22f, 0.92f)
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = (safeOpacity * 0.24f).coerceIn(0.06f, 0.26f)),
                    palette.glassSurfaceTop.copy(alpha = (safeOpacity * 0.72f).coerceIn(0.18f, 0.75f)),
                    palette.glassSurfaceBottom.copy(alpha = (safeOpacity * 0.88f).coerceIn(0.26f, 0.88f))
                )
            )
        )
        .border(
            width = borderWidth,
            brush = Brush.linearGradient(
                listOf(
                    palette.rimHighlight,
                    palette.primaryAccent.copy(alpha = 0.42f),
                    palette.secondaryAccent.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.14f)
                )
            ),
            shape = shape
        )
}

/**
 * Translucent Liquid Glass button surface modifier ("прозрачни стъклени ефекти по бутоните").
 */
fun Modifier.liquidGlassButton(
    isSelected: Boolean = false,
    accent: Color = LiquidAmberGold,
    shape: Shape = RoundedCornerShape(14.dp),
    opacity: Float = 0.48f
): Modifier {
    val safeOpacity = opacity.coerceIn(0.20f, 0.88f)
    return this
        .clip(shape)
        .background(
            if (isSelected) {
                Brush.linearGradient(
                    listOf(
                        accent.copy(alpha = 0.78f),
                        accent.copy(alpha = 0.46f)
                    )
                )
            } else {
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = (safeOpacity * 0.32f).coerceIn(0.10f, 0.28f)),
                        Color(0xFF1E293B).copy(alpha = (safeOpacity * 0.68f).coerceIn(0.22f, 0.65f))
                    )
                )
            }
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    if (isSelected) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.42f),
                    if (isSelected) accent.copy(alpha = 0.85f) else accent.copy(alpha = 0.28f),
                    Color.White.copy(alpha = 0.14f)
                )
            ),
            shape = shape
        )
}

/**
 * OriginOS 6 inspired dynamic Liquid Depth Wallpaper.
 * Supports: "Liquid Amber" (default matching user screenshots), "Origin Aurora", "Cyber Glass", "Classic Osos".
 */
@Composable
fun OriginLiquidWallpaper(
    theme: String = "Liquid Amber",
    modifier: Modifier = Modifier
) {
    if (theme == "Classic Osos") {
        Box(modifier = modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.osos_wallpaper),
                contentDescription = "Osos Wallpaper",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.42f),
                                Color.Black.copy(alpha = 0.28f),
                                Color.Black.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
        }
        return
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        when (theme) {
            "Origin Aurora" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFFE05A3F),
                            Color(0xFFF39F6C),
                            Color(0xFFFFD8B0),
                            Color(0xFF6B53A8),
                            Color(0xFF28174E)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color.White.copy(alpha = 0.55f),
                            Color(0xFFFFB285).copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.28f, h * 0.42f),
                        radius = w * 0.78f
                    ),
                    center = Offset(w * 0.28f, h * 0.42f),
                    radius = w * 0.78f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFF8B5CF6).copy(alpha = 0.65f),
                            Color(0xFF38BDF8).copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.78f, h * 0.74f),
                        radius = w * 0.85f
                    ),
                    center = Offset(w * 0.78f, h * 0.74f),
                    radius = w * 0.85f
                )
            }

            "Cyber Glass" -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFF040916),
                            Color(0xFF091B38),
                            Color(0xFF060F24)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            OsosCyan.copy(alpha = 0.35f),
                            Color(0xFF3B82F6).copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.75f, h * 0.25f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.75f, h * 0.25f),
                    radius = w * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFA855F7).copy(alpha = 0.38f),
                            Color(0xFFEC4899).copy(alpha = 0.15f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.25f, h * 0.75f),
                        radius = w * 0.78f
                    ),
                    center = Offset(w * 0.25f, h * 0.75f),
                    radius = w * 0.78f
                )
            }

            else -> {
                // "Liquid Amber" — matching the warm luminous OriginOS spheres in the reference screenshot
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFF2B2622),
                            Color(0xFF141110),
                            Color(0xFF191D29),
                            Color(0xFF313547)
                        )
                    )
                )
                // Top-right warm golden halo
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFFFFD18A).copy(alpha = 0.62f),
                            Color(0xFFB87439).copy(alpha = 0.34f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.62f, h * 0.08f),
                        radius = w * 0.85f
                    ),
                    center = Offset(w * 0.62f, h * 0.08f),
                    radius = w * 0.85f
                )
                // Upper-center luminous orb rim
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color(0xFF16100C),
                            Color(0xFF2D1E14).copy(alpha = 0.92f),
                            Color(0xFFFFC978).copy(alpha = 0.58f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.43f),
                        radius = w * 0.64f
                    ),
                    center = Offset(w * 0.5f, h * 0.43f),
                    radius = w * 0.64f
                )
                // Bottom frosted silver-lavender glass sphere
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            Color.White.copy(alpha = 0.52f),
                            Color(0xFFD6C7E8).copy(alpha = 0.34f),
                            Color(0xFF6E7796).copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.82f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.5f, h * 0.82f),
                    radius = w * 0.72f
                )
            }
        }
    }
}
