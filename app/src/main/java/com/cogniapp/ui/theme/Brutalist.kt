package com.cogniapp.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pure Jetpack Compose Neo-Brutalist primitives (zero external UI dependencies).
 *
 * Design traits:
 * - Slightly curved corners: `8.dp` for cards/buttons/dialogs, `6.dp` for badges/chips
 * - Bold `2.dp–2.5.dp` solid high-contrast borders
 * - Hard offset solid drop shadows (`offsetX = 3.dp–4.dp, offsetY = 3.dp–4.dp`)
 * - Uppercase tracked labels and tabular numerals (`tnum`) for scores
 */
fun Modifier.brutalistFrame(
    backgroundColor: Color,
    borderColor: Color,
    shadowColor: Color = BrutalistInk,
    borderWidth: Dp = 2.dp,
    offsetX: Dp = 3.dp,
    offsetY: Dp = 3.dp,
    cornerRadius: Dp = 8.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .drawBehind {
            if (offsetX.value > 0f || offsetY.value > 0f) {
                val radiusPx = cornerRadius.toPx()
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(offsetX.toPx(), offsetY.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(radiusPx, radiusPx)
                )
            }
        }
        .background(backgroundColor, shape)
        .border(borderWidth, borderColor, shape)
}

@Composable
fun brutalistBorderColor(): Color = if (CogniTheme.colors.isDark) BrutalistDarkInk else BrutalistInk

@Composable
fun brutalistShadowColor(): Color = if (CogniTheme.colors.isDark) Color(0xFF000000) else BrutalistInk

/**
 * Slightly curved (`6.dp`) Neo-Brutalist uppercase badge with crisp solid border.
 */
@Composable
fun BrutalistBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color = brutalistBorderColor(),
    modifier: Modifier = Modifier
) {
    val chipShape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .background(containerColor, chipShape)
            .border(1.5.dp, borderColor, chipShape)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = CogniTheme.typography.labelLarge.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            ),
            color = contentColor,
            maxLines = 1,
            softWrap = false
        )
    }
}
