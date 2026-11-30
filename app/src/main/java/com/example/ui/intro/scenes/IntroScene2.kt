package com.example.ui.intro.scenes

import android.graphics.BlurMaskFilter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.intro.IntroConfig
import com.example.ui.intro.formatRupeesEnIn
import com.example.ui.theme.BorderStrokeColor
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.MutedText
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnDarkText
import com.example.ui.theme.RupeeRoastTheme
import com.example.ui.theme.UnboundedFontFamily
import com.example.ui.theme.VoidBackground
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun IntroScene2(
  modifier: Modifier = Modifier,
  introConfig: IntroConfig = IntroConfig(),
  reducedMotion: Boolean = false,
) {
  val targetIncome = introConfig.monthlyIncome
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val ringProgress = remember(reducedMotion) {
    Animatable(if (reducedMotion) 1f else 0f)
  }
  var showCreditedPill by remember(reducedMotion) { mutableStateOf(reducedMotion) }
  var captionIndex by remember { mutableIntStateOf(0) }

  LaunchedEffect(reducedMotion) {
    if (reducedMotion) {
      ringProgress.snapTo(1f)
      showCreditedPill = true
    } else {
      delay(150L)
      ringProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1950, easing = FastOutSlowInEasing),
      )
      showCreditedPill = true
    }
  }

  LaunchedEffect(Unit) {
    delay(1600L)
    captionIndex = 1
  }

  val currentIncome = (ringProgress.value * targetIncome).roundToInt()

  val secondCaptionHighlight =
    if (!introConfig.isCustomIncome && targetIncome == IntroConfig.EXAMPLE_MONTHLY_INCOME) {
      stringResource(R.string.scene2_caption_2_highlight)
    } else {
      formatRupeesEnIn(targetIncome)
    }

  val captions =
    listOf(
      buildAnnotatedString {
        append(stringResource(R.string.scene2_caption_1))
      },
      buildAnnotatedString {
        withStyle(SpanStyle(color = NeonLime)) {
          append(secondCaptionHighlight)
        }
        append(stringResource(R.string.scene2_caption_2_suffix))
      },
    )

  Box(
    modifier = modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
  ) {
    Column(
      modifier = Modifier.align(Alignment.Center).padding(bottom = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        modifier = Modifier.width(284.dp).testTag("scene2_income_card"),
        shape = RoundedCornerShape(24.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderStrokeColor),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = stringResource(R.string.scene2_card_label),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.2.sp,
              ),
            color = MutedText,
          )

          Spacer(modifier = Modifier.height(18.dp))

          Box(
            modifier = Modifier.size(180.dp),
            contentAlignment = Alignment.Center,
          ) {
            GlowingIncomeRing(
              progress = ringProgress.value,
              modifier = Modifier.fillMaxSize().testTag("scene2_income_ring"),
            )

            Text(
              text = "₹${indianFormatter.format(currentIncome)}",
              style =
                MaterialTheme.typography.titleLarge.copy(
                  fontFamily = UnboundedFontFamily,
                  fontSize = 23.sp,
                  lineHeight = 28.sp,
                  fontWeight = FontWeight.Bold,
                  fontFeatureSettings = "tnum",
                ),
              color = OnDarkText,
              textAlign = TextAlign.Center,
              maxLines = 1,
              modifier = Modifier.testTag("scene2_income_amount"),
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          Box(
            modifier = Modifier.height(32.dp),
            contentAlignment = Alignment.Center,
          ) {
            androidx.compose.animation.AnimatedVisibility(
              visible = showCreditedPill,
              enter =
                if (reducedMotion) {
                  EnterTransition.None
                } else {
                  scaleIn(
                    animationSpec =
                      spring(
                        dampingRatio = 0.55f,
                        stiffness = Spring.StiffnessMedium,
                      ),
                    initialScale = 0.6f,
                  ) + fadeIn(tween(160))
                },
              exit = if (reducedMotion) ExitTransition.None else fadeOut(),
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = NeonLime.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("scene2_credited_pill"),
              ) {
                Text(
                  text = stringResource(R.string.scene2_salary_credited),
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = FigtreeFontFamily,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                    ),
                  color = NeonLime,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text =
          stringResource(
            if (introConfig.isCustomIncome) {
              R.string.scene2_saved_caption
            } else {
              R.string.scene2_example_caption
            }
          ),
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 12.sp,
          ),
        color = MutedText,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("scene2_example_caption"),
      )
    }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.BottomCenter)
          .padding(bottom = 28.dp),
      contentAlignment = Alignment.Center,
    ) {
      AnimatedContent(
        targetState = captionIndex,
        transitionSpec = {
          if (reducedMotion) {
            EnterTransition.None togetherWith ExitTransition.None
          } else {
            (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 }) togetherWith
              (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 4 })
          }
        },
        label = "scene2_caption_transition",
      ) { idx ->
        Text(
          text = captions[idx.coerceIn(0, captions.lastIndex)],
          style =
            MaterialTheme.typography.bodyLarge.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 18.sp,
              lineHeight = 25.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = OnDarkText,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().testTag("scene2_caption"),
        )
      }
    }
  }
}

@Composable
private fun GlowingIncomeRing(
  progress: Float,
  modifier: Modifier = Modifier,
) {
  val clampedProgress = progress.coerceIn(0f, 1f)

  Canvas(modifier = modifier) {
    val strokePx = 10.dp.toPx()
    val inset = strokePx / 2f + 6.dp.toPx()
    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
    val topLeft = Offset(inset, inset)
    val sweepAngle = 360f * clampedProgress

    // Base track
    drawArc(
      color = BorderStrokeColor,
      startAngle = -90f,
      sweepAngle = 360f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = Stroke(width = strokePx, cap = StrokeCap.Round),
    )

    if (sweepAngle > 0f) {
      // Soft neon lime glow layer
      drawIntoCanvas { canvas ->
        val glowPaint =
          Paint().apply {
            color = NeonLime.copy(alpha = 0.45f)
            style = PaintingStyle.Stroke
            strokeWidth = strokePx * 1.45f
            strokeCap = StrokeCap.Round
          }
        glowPaint.asFrameworkPaint().maskFilter =
          BlurMaskFilter(11.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
        canvas.drawArc(
          left = topLeft.x,
          top = topLeft.y,
          right = topLeft.x + arcSize.width,
          bottom = topLeft.y + arcSize.height,
          startAngle = -90f,
          sweepAngle = sweepAngle,
          useCenter = false,
          paint = glowPaint,
        )
      }

      // Crisp neon lime foreground arc
      drawArc(
        color = NeonLime,
        startAngle = -90f,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun IntroScene2Preview() {
  RupeeRoastTheme {
    Box(modifier = Modifier.fillMaxSize().background(VoidBackground)) {
      IntroScene2()
    }
  }
}
