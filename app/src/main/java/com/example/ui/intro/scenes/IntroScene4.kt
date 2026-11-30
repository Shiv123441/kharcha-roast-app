package com.example.ui.intro.scenes

import android.graphics.BlurMaskFilter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.intro.IntroConfig
import com.example.ui.intro.formatRupeesEnIn
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.MutedText
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnDarkText
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.RupeeRoastTheme
import com.example.ui.theme.UnboundedFontFamily
import com.example.ui.theme.VoidBackground
import kotlinx.coroutines.delay

private val SweatDropColor = Color(0xFF5CE1FF)

@Composable
fun IntroScene4(
  modifier: Modifier = Modifier,
  introConfig: IntroConfig = IntroConfig(),
  reducedMotion: Boolean = false,
) {
  var isDoubting by remember(reducedMotion) { mutableStateOf(false) }
  val popScale = remember(reducedMotion) { Animatable(if (reducedMotion) 1f else 0.25f) }

  LaunchedEffect(reducedMotion) {
    if (!reducedMotion) {
      popScale.animateTo(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
      )
    }
  }

  LaunchedEffect(Unit) {
    delay(1500L)
    isDoubting = true
  }

  val lifeTextColor by
    animateColorAsState(
      targetValue = if (isDoubting) MutedText.copy(alpha = 0.48f) else OnDarkText,
      animationSpec = tween(durationMillis = if (reducedMotion) 0 else 280),
      label = "scene4_life_color",
    )

  val headerAmount = buildAnnotatedString {
    withStyle(
      SpanStyle(
        color = NeonLime,
        fontFamily = UnboundedFontFamily,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        shadow = Shadow(color = NeonLime.copy(alpha = 0.55f), offset = Offset.Zero, blurRadius = 26f),
      )
    ) {
      append(formatRupeesEnIn(introConfig.dailyBudget))
    }
    withStyle(
      SpanStyle(
        color = MutedText,
        fontFamily = FigtreeFontFamily,
        fontSize = 17.sp,
        fontWeight = FontWeight.Medium,
      )
    ) {
      append(stringResource(R.string.scene4_amount_unit))
    }
  }

  val captions =
    listOf(
      buildAnnotatedString {
        append(stringResource(R.string.scene4_caption_1_prefix))
        withStyle(SpanStyle(color = NeonLime)) {
          append(stringResource(R.string.scene4_caption_1_highlight))
        }
      },
      buildAnnotatedString {
        withStyle(SpanStyle(color = NeonLime)) {
          append(stringResource(R.string.scene4_caption_2_highlight))
        }
      },
    )

  Box(
    modifier = modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
  ) {
    Text(
      text = headerAmount,
      style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
      textAlign = TextAlign.Center,
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.TopCenter)
          .padding(top = 12.dp)
          .testTag("scene4_per_day_header"),
    )

    Column(
      modifier = Modifier.align(Alignment.Center).padding(bottom = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier.size(210.dp).graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
          },
        contentAlignment = Alignment.Center,
      ) {
        TwinklingSparkles(
          reducedMotion = reducedMotion,
          visible = !isDoubting,
          modifier = Modifier.fillMaxSize(),
        )

        SmileyCharacter(
          isDoubting = isDoubting,
          reducedMotion = reducedMotion,
          modifier = Modifier.size(144.dp).testTag("scene4_smiley_face"),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = stringResource(R.string.scene4_life_is_good),
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontFamily = UnboundedFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
          ),
        color = lifeTextColor,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("scene4_life_is_good"),
      )

      Box(
        modifier = Modifier.height(26.dp).padding(top = 4.dp),
        contentAlignment = Alignment.Center,
      ) {
        androidx.compose.animation.AnimatedVisibility(
          visible = isDoubting,
          enter =
            if (reducedMotion) EnterTransition.None
            else fadeIn(tween(240)) + slideInVertically(tween(240)) { -it / 3 },
          exit = if (reducedMotion) ExitTransition.None else fadeOut(),
        ) {
          Text(
            text = stringResource(R.string.scene4_right_subtext),
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
              ),
            color = MutedText,
            modifier = Modifier.testTag("scene4_right_subtext"),
          )
        }
      }
    }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.BottomCenter)
          .padding(bottom = 28.dp),
      contentAlignment = Alignment.Center,
    ) {
      AnimatedContent(
        targetState = if (isDoubting) 1 else 0,
        transitionSpec = {
          if (reducedMotion) {
            EnterTransition.None togetherWith ExitTransition.None
          } else {
            (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 }) togetherWith
              (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 4 })
          }
        },
        label = "scene4_caption_transition",
      ) { idx ->
        Text(
          text = captions[idx],
          style =
            MaterialTheme.typography.bodyLarge.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 18.sp,
              lineHeight = 25.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = OnDarkText,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().testTag("scene4_caption"),
        )
      }
    }
  }
}

@Composable
private fun SmileyCharacter(
  isDoubting: Boolean,
  reducedMotion: Boolean,
  modifier: Modifier = Modifier,
) {
  val glassesOffsetDp by
    animateDpAsState(
      targetValue = if (isDoubting) (-34).dp else 0.dp,
      animationSpec =
        if (reducedMotion) snap()
        else spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
      label = "sunglasses_lift",
    )
  val glassesRotation by
    animateFloatAsState(
      targetValue = if (isDoubting) -8f else 0f,
      animationSpec =
        if (reducedMotion) snap()
        else spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
      label = "sunglasses_tilt",
    )
  val mouthMorph by
    animateFloatAsState(
      targetValue = if (isDoubting) 1f else 0f,
      animationSpec = tween(durationMillis = if (reducedMotion) 0 else 280, easing = FastOutSlowInEasing),
      label = "mouth_morph",
    )
  val sweatProgress by
    animateFloatAsState(
      targetValue = if (isDoubting) 1f else 0f,
      animationSpec = tween(durationMillis = if (reducedMotion) 0 else 550, easing = FastOutSlowInEasing),
      label = "sweat_drop",
    )

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val radius = size.minDimension / 2f
    val center = Offset(w / 2f, h / 2f)

    // Soft outer lime glow
    drawIntoCanvas { canvas ->
      val glowPaint = Paint().apply { color = NeonLime.copy(alpha = 0.28f) }
      glowPaint.asFrameworkPaint().maskFilter =
        BlurMaskFilter(18.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
      canvas.drawCircle(center, radius * 0.96f, glowPaint)
    }

    // Lime smiley circle
    drawCircle(color = NeonLime, radius = radius, center = center)

    // Worried eyes + eyebrows (revealed as sunglasses slide up)
    val eyeY = h * 0.42f
    val leftEyeX = w * 0.36f
    val rightEyeX = w * 0.64f
    val eyeRadius = 5.5.dp.toPx()

    drawCircle(color = OnNeonLime, radius = eyeRadius, center = Offset(leftEyeX, eyeY))
    drawCircle(color = OnNeonLime, radius = eyeRadius, center = Offset(rightEyeX, eyeY))

    if (mouthMorph > 0.1f) {
      val browAlpha = mouthMorph.coerceIn(0f, 1f)
      drawLine(
        color = OnNeonLime.copy(alpha = browAlpha),
        start = Offset(leftEyeX - 9.dp.toPx(), eyeY - 12.dp.toPx()),
        end = Offset(leftEyeX + 7.dp.toPx(), eyeY - 15.dp.toPx()),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = OnNeonLime.copy(alpha = browAlpha),
        start = Offset(rightEyeX - 7.dp.toPx(), eyeY - 15.dp.toPx()),
        end = Offset(rightEyeX + 9.dp.toPx(), eyeY - 12.dp.toPx()),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    // Mouth morphing from big smile (mouthMorph=0) to worried frown (mouthMorph=1)
    val mouthLeftX = w * 0.30f
    val mouthRightX = w * 0.70f
    val mouthBaseY = h * 0.66f
    val smileCtrlY = h * 0.85f
    val worryCtrlY = h * 0.54f
    val currentCtrlY = smileCtrlY + (worryCtrlY - smileCtrlY) * mouthMorph
    val currentEndY = mouthBaseY + 6.dp.toPx() * mouthMorph

    val mouthPath =
      Path().apply {
        moveTo(mouthLeftX, currentEndY)
        quadraticTo(w * 0.5f, currentCtrlY, mouthRightX, currentEndY)
      }
    drawPath(
      path = mouthPath,
      color = OnNeonLime,
      style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round),
    )

    // Sunglasses layer (slides up and tilts slightly on doubt)
    val liftPx = glassesOffsetDp.toPx()
    rotate(degrees = glassesRotation, pivot = Offset(w * 0.5f, h * 0.42f + liftPx)) {
      val lensW = w * 0.34f
      val lensH = h * 0.22f
      val lensY = h * 0.31f + liftPx
      val leftLensX = w * 0.13f
      val rightLensX = w * 0.53f
      val lensRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())

      // Bridge + temples
      drawLine(
        color = VoidBackground,
        start = Offset(leftLensX + lensW - 2.dp.toPx(), lensY + lensH * 0.32f),
        end = Offset(rightLensX + 2.dp.toPx(), lensY + lensH * 0.32f),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = VoidBackground,
        start = Offset(w * 0.03f, lensY + lensH * 0.25f),
        end = Offset(leftLensX + 2.dp.toPx(), lensY + lensH * 0.3f),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = VoidBackground,
        start = Offset(rightLensX + lensW - 2.dp.toPx(), lensY + lensH * 0.3f),
        end = Offset(w * 0.97f, lensY + lensH * 0.25f),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round,
      )

      // Lenses
      drawRoundRect(
        color = VoidBackground,
        topLeft = Offset(leftLensX, lensY),
        size = Size(lensW, lensH),
        cornerRadius = lensRadius,
      )
      drawRoundRect(
        color = VoidBackground,
        topLeft = Offset(rightLensX, lensY),
        size = Size(lensW, lensH),
        cornerRadius = lensRadius,
      )

      // Subtle glossy shine on lenses
      drawLine(
        color = Color.White.copy(alpha = 0.28f),
        start = Offset(leftLensX + lensW * 0.22f, lensY + lensH * 0.72f),
        end = Offset(leftLensX + lensW * 0.48f, lensY + lensH * 0.22f),
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = Color.White.copy(alpha = 0.28f),
        start = Offset(rightLensX + lensW * 0.22f, lensY + lensH * 0.72f),
        end = Offset(rightLensX + lensW * 0.48f, lensY + lensH * 0.22f),
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    // Sweat drop sliding down right temple when doubting
    if (sweatProgress > 0.01f) {
      val dropX = w * 0.85f
      val dropY = h * 0.26f + sweatProgress * 28.dp.toPx()
      val dropScale = (sweatProgress * 1.4f).coerceIn(0f, 1f)
      val dropH = 18.dp.toPx() * dropScale
      val dropW = 11.dp.toPx() * dropScale

      val dropPath =
        Path().apply {
          moveTo(dropX, dropY - dropH * 0.5f)
          cubicTo(
            dropX + dropW * 0.75f,
            dropY + dropH * 0.1f,
            dropX + dropW * 0.5f,
            dropY + dropH * 0.55f,
            dropX,
            dropY + dropH * 0.55f,
          )
          cubicTo(
            dropX - dropW * 0.5f,
            dropY + dropH * 0.55f,
            dropX - dropW * 0.75f,
            dropY + dropH * 0.1f,
            dropX,
            dropY - dropH * 0.5f,
          )
          close()
        }
      drawPath(
        path = dropPath,
        color = SweatDropColor.copy(alpha = sweatProgress.coerceIn(0f, 1f)),
      )
    }
  }
}

@Composable
private fun TwinklingSparkles(
  reducedMotion: Boolean,
  visible: Boolean,
  modifier: Modifier = Modifier,
) {
  val twinkleAlpha by
    animateFloatAsState(
      targetValue = if (visible) 1f else 0f,
      animationSpec = tween(durationMillis = if (reducedMotion) 0 else 250),
      label = "sparkles_visibility",
    )

  val pulse =
    if (reducedMotion) {
      1f
    } else {
      val infinite = rememberInfiniteTransition(label = "sparkles_pulse")
      val anim by
        infinite.animateFloat(
          initialValue = 0.45f,
          targetValue = 1.1f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "sparkle_scale",
        )
      anim
    }

  Canvas(modifier = modifier.graphicsLayer { alpha = twinkleAlpha }) {
    val w = size.width
    val h = size.height
    val points =
      listOf(
        Triple(Offset(w * 0.12f, h * 0.22f), 9.dp.toPx() * pulse, 1f),
        Triple(Offset(w * 0.88f, h * 0.20f), 11.dp.toPx() * (1.5f - pulse * 0.45f), 0.9f),
        Triple(Offset(w * 0.08f, h * 0.74f), 8.dp.toPx() * (1.45f - pulse * 0.4f), 0.85f),
        Triple(Offset(w * 0.90f, h * 0.76f), 10.dp.toPx() * pulse, 0.95f),
      )

    for ((pos, r, a) in points) {
      val star =
        Path().apply {
          moveTo(pos.x, pos.y - r)
          quadraticTo(pos.x, pos.y, pos.x + r, pos.y)
          quadraticTo(pos.x, pos.y, pos.x, pos.y + r)
          quadraticTo(pos.x, pos.y, pos.x - r, pos.y)
          quadraticTo(pos.x, pos.y, pos.x, pos.y - r)
          close()
        }
      drawPath(star, color = NeonLime.copy(alpha = a))
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun IntroScene4Preview() {
  RupeeRoastTheme {
    Box(modifier = Modifier.fillMaxSize().background(VoidBackground)) {
      IntroScene4()
    }
  }
}
