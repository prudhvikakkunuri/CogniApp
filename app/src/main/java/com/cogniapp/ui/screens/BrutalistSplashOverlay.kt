package com.cogniapp.ui.screens

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cogniapp.R
import com.cogniapp.ui.theme.BrutalistBadge
import com.cogniapp.ui.theme.CogniTheme
import com.cogniapp.ui.theme.brutalistBorderColor
import com.cogniapp.ui.theme.brutalistFrame
import com.cogniapp.ui.theme.brutalistShadowColor
import kotlinx.coroutines.delay

/**
 * Fast (~850 ms) Neo-Brutalist Compose launch overlay.
 *
 * - Plays once per cold launch (guarded by `rememberSaveable` in `MainActivity`).
 * - Respects system reduced motion (`ANIMATOR_DURATION_SCALE == 0f`) by skipping immediately.
 * - Supports tap-to-skip anywhere on screen.
 */
@Composable
fun BrutalistSplashOverlay(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val animationsDisabled = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }

    var visible by remember { mutableStateOf(true) }
    val scale = remember { Animatable(0.84f) }
    val wordmarkAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (animationsDisabled) {
            onFinished()
            return@LaunchedEffect
        }
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        wordmarkAlpha.animateTo(1f, animationSpec = tween(durationMillis = 180))
        delay(420L)
        visible = false
        delay(160L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(160))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CogniTheme.colors.background)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        visible = false
                        onFinished()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .scale(scale.value)
                        .size(104.dp)
                        .brutalistFrame(
                            backgroundColor = CogniTheme.colors.primaryAction,
                            borderColor = brutalistBorderColor(),
                            shadowColor = brutalistShadowColor(),
                            borderWidth = 2.5.dp,
                            offsetX = 5.dp,
                            offsetY = 5.dp,
                            cornerRadius = 8.dp
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_cogni_logo),
                        contentDescription = "CogniApp logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(6.dp))
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .alpha(wordmarkAlpha.value)
                        .offset(y = (1f - wordmarkAlpha.value).dp * 8)
                ) {
                    Text(
                        text = "CogniApp",
                        style = CogniTheme.typography.headlineMedium.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = CogniTheme.colors.primaryInk
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    BrutalistBadge(
                        text = "Fun Clue & Guessing Game",
                        containerColor = CogniTheme.colors.selectedOptionBg,
                        contentColor = CogniTheme.colors.primaryInk,
                        borderColor = brutalistBorderColor()
                    )
                }
            }
        }
    }
}
