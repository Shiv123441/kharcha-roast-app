package com.example.ui.intro

import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.intro.scenes.IntroScene1
import com.example.ui.intro.scenes.IntroScene2
import com.example.ui.intro.scenes.IntroScene3
import com.example.ui.intro.scenes.IntroScene4
import com.example.ui.intro.scenes.IntroScene5
import com.example.ui.theme.BorderStrokeColor
import com.example.ui.theme.MutedText
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnDarkText
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.RupeeRoastTheme
import com.example.ui.theme.VoidBackground

private const val SCENE_COUNT = 5
private val SCENE_DURATIONS_MS = listOf(6600, 3500, 4600, 3500, 11200)

@Composable
fun IntroScreen(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
  introConfig: IntroConfig = IntroConfig(),
) {
  val context = LocalContext.current
  val reducedMotion =
    remember(context) {
      runCatching {
        Settings.Global.getFloat(
          context.contentResolver,
          Settings.Global.ANIMATOR_DURATION_SCALE,
          1f,
        ) == 0f
      }.getOrDefault(false)
    }

  var fontsReady by remember { mutableStateOf(false) }
  var currentSceneIndex by rememberSaveable { mutableIntStateOf(0) }
  val activeSceneProgress = remember { Animatable(0f) }

  LaunchedEffect(context) {
    preloadIntroFonts(context)
    fontsReady = true
  }

  LaunchedEffect(fontsReady, currentSceneIndex) {
    if (!fontsReady) return@LaunchedEffect
    activeSceneProgress.snapTo(0f)
    activeSceneProgress.animateTo(
      targetValue = 1f,
      animationSpec =
        tween(
          durationMillis = SCENE_DURATIONS_MS.getOrElse(currentSceneIndex) { 2800 },
          easing = LinearEasing,
        ),
    )
    if (currentSceneIndex < SCENE_COUNT - 1) {
      currentSceneIndex += 1
    } else {
      onFinished()
    }
  }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().background(VoidBackground),
    contentAlignment = Alignment.Center,
  ) {
    val isWideScreen = maxWidth > 430.dp
    val stageModifier =
      if (isWideScreen) {
        Modifier.widthIn(max = 430.dp)
          .fillMaxHeight()
          .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true)
      } else {
        Modifier.widthIn(max = 430.dp).fillMaxSize()
      }

    Column(
      modifier =
        stageModifier
          .background(VoidBackground)
          .drawBehind {
            val topCenter = Offset(size.width * 0.5f, size.height * 0.14f)
            val topRadius = size.maxDimension * 0.48f
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(PurpleGlow.copy(alpha = 0.25f), Color.Transparent),
                  center = topCenter,
                  radius = topRadius,
                ),
              center = topCenter,
              radius = topRadius,
            )
          }
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        IntroProgressBar(
          sceneCount = SCENE_COUNT,
          currentSceneIndex = currentSceneIndex,
          activeProgress = activeSceneProgress.value,
          modifier = Modifier.fillMaxWidth().testTag("intro_progress_bar"),
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
          TextButton(
            onClick = onFinished,
            modifier =
              Modifier.align(Alignment.CenterEnd)
                .minimumInteractiveComponentSize()
                .testTag("intro_skip_button"),
          ) {
            Text(
              text = stringResource(R.string.intro_skip),
              style =
                MaterialTheme.typography.labelLarge.copy(
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                ),
              color = OnDarkText,
            )
          }
        }
      }

      Box(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .clickable(
              enabled = fontsReady,
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
            ) {
              if (currentSceneIndex < SCENE_COUNT - 1) {
                currentSceneIndex += 1
              } else {
                onFinished()
              }
            }
            .testTag("intro_scene_stage"),
      ) {
        if (fontsReady) {
          AnimatedContent(
            targetState = currentSceneIndex,
            transitionSpec = {
              if (reducedMotion) {
                EnterTransition.None togetherWith ExitTransition.None
              } else {
                fadeIn(animationSpec = tween(durationMillis = 360)) togetherWith
                  fadeOut(animationSpec = tween(durationMillis = 280))
              }
            },
            label = "intro_scene_transition",
            modifier = Modifier.fillMaxSize(),
          ) { sceneIndex ->
            when (sceneIndex) {
              0 -> IntroScene1(reducedMotion = reducedMotion)
              1 -> IntroScene2(introConfig = introConfig, reducedMotion = reducedMotion)
              2 -> IntroScene3(introConfig = introConfig, reducedMotion = reducedMotion)
              3 -> IntroScene4(introConfig = introConfig, reducedMotion = reducedMotion)
              else -> IntroScene5(introConfig = introConfig, reducedMotion = reducedMotion)
            }
          }

          Text(
            text = stringResource(R.string.intro_tap_hint),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = MutedText.copy(alpha = 0.65f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun IntroProgressBar(
  sceneCount: Int,
  currentSceneIndex: Int,
  activeProgress: Float,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    for (index in 0 until sceneCount) {
      val fillFraction =
        when {
          index < currentSceneIndex -> 1f
          index == currentSceneIndex -> activeProgress.coerceIn(0f, 1f)
          else -> 0f
        }
      Box(
        modifier =
          Modifier.weight(1f)
            .height(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(BorderStrokeColor),
      ) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .graphicsLayer {
                scaleX = fillFraction
                transformOrigin = TransformOrigin(0f, 0.5f)
              }
              .clip(RoundedCornerShape(2.dp))
              .background(NeonLime),
        )
      }
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun IntroScreenPreview() {
  RupeeRoastTheme {
    IntroScreen(onFinished = {})
  }
}
