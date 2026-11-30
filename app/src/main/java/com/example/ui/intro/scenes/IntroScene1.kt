package com.example.ui.intro.scenes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.theme.BorderStrokeColor
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.MutedText
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnDarkText
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.RoastError
import com.example.ui.theme.RupeeRoastTheme
import com.example.ui.theme.UnboundedFontFamily
import com.example.ui.theme.VoidBackground
import com.example.ui.theme.WalletClasp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val START_BALANCE = 20420f
private const val END_BALANCE = 5000f
private const val LOW_BALANCE_THRESHOLD = 10000

private data class FlyingNoteSpec(
  val delayMs: Long,
  val durationMs: Int,
  val startX: Dp,
  val ctrlX: Dp,
  val endX: Dp,
  val ctrlY: Dp,
  val endY: Dp,
  val endRotationDeg: Float,
)

private val FlyingNotes =
  listOf(
    FlyingNoteSpec(
      delayMs = 250L,
      durationMs = 1500,
      startX = (-14).dp,
      ctrlX = (-56).dp,
      endX = (-74).dp,
      ctrlY = (-78).dp,
      endY = (-138).dp,
      endRotationDeg = -26f,
    ),
    FlyingNoteSpec(
      delayMs = 1000L,
      durationMs = 1500,
      startX = 10.dp,
      ctrlX = 58.dp,
      endX = 72.dp,
      ctrlY = (-88).dp,
      endY = (-148).dp,
      endRotationDeg = 24f,
    ),
    FlyingNoteSpec(
      delayMs = 1750L,
      durationMs = 1500,
      startX = 0.dp,
      ctrlX = (-26).dp,
      endX = 14.dp,
      ctrlY = (-95).dp,
      endY = (-156).dp,
      endRotationDeg = 15f,
    ),
  )

@Composable
fun IntroScene1(
  modifier: Modifier = Modifier,
  reducedMotion: Boolean = false,
) {
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val balanceAnim = remember(reducedMotion) {
    Animatable(if (reducedMotion) END_BALANCE else START_BALANCE)
  }
  val noteProgressList = remember(reducedMotion) {
    List(FlyingNotes.size) { Animatable(0f) }
  }
  var captionIndex by remember { mutableIntStateOf(0) }
  var showFinale by remember { mutableStateOf(false) }

  LaunchedEffect(reducedMotion) {
    if (reducedMotion) {
      balanceAnim.snapTo(END_BALANCE)
      noteProgressList.forEach { it.snapTo(0f) }
    } else {
      launch {
        delay(220L)
        balanceAnim.animateTo(
          targetValue = END_BALANCE,
          animationSpec = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
        )
      }
      FlyingNotes.forEachIndexed { index, spec ->
        launch {
          delay(spec.delayMs)
          noteProgressList[index].animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = spec.durationMs, easing = LinearEasing),
          )
        }
      }
    }
  }

  LaunchedEffect(Unit) {
    for (step in 1..3) {
      delay(1100L)
      captionIndex = step
    }
    delay(1100L)
    showFinale = true
  }

  val currentBalance = balanceAnim.value.roundToInt()
  val isLowBalance = currentBalance < LOW_BALANCE_THRESHOLD
  val balanceColor by
    animateColorAsState(
      targetValue = if (isLowBalance) RoastError else OnDarkText,
      animationSpec = tween(durationMillis = if (reducedMotion) 0 else 220),
      label = "wallet_balance_color",
    )

  val walletScale by
    animateFloatAsState(
      targetValue = if (showFinale) 0.78f else 1f,
      animationSpec =
        if (reducedMotion) snap()
        else spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow),
      label = "wallet_finale_scale",
    )

  val walletOffsetY by
    animateDpAsState(
      targetValue = if (showFinale) 52.dp else 0.dp,
      animationSpec =
        if (reducedMotion) snap()
        else spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
      label = "wallet_finale_offset",
    )

  val captions =
    listOf(
      buildAnnotatedString {
        append(stringResource(R.string.scene1_caption_1_prefix))
        withStyle(SpanStyle(color = NeonLime)) {
          append(stringResource(R.string.scene1_caption_1_highlight))
        }
      },
      buildAnnotatedString {
        append(stringResource(R.string.scene1_caption_2_prefix))
        withStyle(SpanStyle(color = NeonLime)) {
          append(stringResource(R.string.scene1_caption_2_highlight))
        }
        append(stringResource(R.string.scene1_caption_2_suffix))
      },
      buildAnnotatedString {
        append(stringResource(R.string.scene1_caption_3_prefix))
        withStyle(SpanStyle(color = NeonLime)) {
          append(stringResource(R.string.scene1_caption_3_highlight))
        }
      },
      buildAnnotatedString {
        append(stringResource(R.string.scene1_caption_4_prefix))
        withStyle(SpanStyle(color = NeonLime)) {
          append(stringResource(R.string.scene1_caption_4_highlight))
        }
      },
    )

  val finaleTitle = buildAnnotatedString {
    append(stringResource(R.string.scene1_finale_title_prefix))
    withStyle(SpanStyle(color = NeonLime)) {
      append(stringResource(R.string.scene1_finale_title_highlight))
    }
  }

  Box(
    modifier = modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
  ) {
    AnimatedVisibility(
      visible = !showFinale,
      enter = if (reducedMotion) EnterTransition.None else fadeIn(),
      exit = if (reducedMotion) ExitTransition.None else fadeOut(tween(220)),
      modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp),
    ) {
      Text(
        text = stringResource(R.string.scene1_top_label),
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 3.sp,
          ),
        color = MutedText,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("scene1_top_label"),
      )
    }

    // Finale large title above lowered wallet
    AnimatedVisibility(
      visible = showFinale,
      enter =
        if (reducedMotion) EnterTransition.None
        else fadeIn(tween(320)) + slideInVertically(tween(320)) { -it / 4 },
      exit = if (reducedMotion) ExitTransition.None else fadeOut(),
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.TopCenter)
          .padding(top = 24.dp),
    ) {
      Text(
        text = finaleTitle,
        style =
          MaterialTheme.typography.headlineLarge.copy(
            fontFamily = UnboundedFontFamily,
            fontSize = 27.sp,
            lineHeight = 35.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = OnDarkText,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().testTag("scene1_finale_title"),
      )
    }

    // Center stage: huge faint purple "?" behind wallet + flying notes + wallet + emoji + crickets
    Box(
      modifier = Modifier.align(Alignment.Center).padding(top = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      AnimatedVisibility(
        visible = showFinale,
        enter =
          if (reducedMotion) EnterTransition.None
          else fadeIn(tween(380)) + scaleIn(tween(380), initialScale = 0.85f),
        exit = if (reducedMotion) ExitTransition.None else fadeOut(),
        modifier =
          Modifier.graphicsLayer {
            translationY = (walletOffsetY - 12.dp).toPx()
          }.zIndex(0f),
      ) {
        Text(
          text = "?",
          style =
            MaterialTheme.typography.displayLarge.copy(
              fontFamily = UnboundedFontFamily,
              fontSize = 196.sp,
              lineHeight = 196.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = PurpleGlow.copy(alpha = 0.24f),
          modifier = Modifier.testTag("scene1_huge_question_mark"),
        )
      }

      if (!reducedMotion) {
        FlyingNotes.forEachIndexed { index, spec ->
          val t = noteProgressList[index].value
          if (t > 0f && t < 1f) {
            FlyingBanknote(
              progress = t,
              spec = spec,
              modifier = Modifier.align(Alignment.TopCenter).zIndex(0f),
            )
          }
        }
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
          Modifier.zIndex(1f).graphicsLayer {
            translationY = walletOffsetY.toPx()
          },
      ) {
        Box(
          contentAlignment = Alignment.TopEnd,
          modifier =
            Modifier.graphicsLayer {
              scaleX = walletScale
              scaleY = walletScale
            },
        ) {
          WalletBalanceCard(
            formattedBalance = "₹${indianFormatter.format(currentBalance)}",
            balanceColor = balanceColor,
            modifier = Modifier.testTag("scene1_wallet_card"),
          )

          androidx.compose.animation.AnimatedVisibility(
            visible = showFinale,
            enter =
              if (reducedMotion) {
                EnterTransition.None
              } else {
                scaleIn(
                  animationSpec =
                    spring(
                      dampingRatio = 0.42f,
                      stiffness = Spring.StiffnessMedium,
                    ),
                  initialScale = 0.2f,
                ) + fadeIn(tween(150))
              },
            exit = if (reducedMotion) ExitTransition.None else fadeOut(),
            modifier = Modifier.offset(x = 12.dp, y = (-16).dp).zIndex(2f),
          ) {
            Surface(
              shape = CircleShape,
              color = CardSurface,
              border = BorderStroke(1.dp, BorderStrokeColor),
              modifier = Modifier.size(44.dp).testTag("scene1_annoyed_emoji"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "\uD83D\uDE12",
                  fontSize = 22.sp,
                )
              }
            }
          }
        }

        AnimatedVisibility(
          visible = showFinale,
          enter = if (reducedMotion) EnterTransition.None else fadeIn(tween(350, delayMillis = 220)),
          exit = if (reducedMotion) ExitTransition.None else fadeOut(),
        ) {
          Text(
            text = stringResource(R.string.scene1_finale_crickets),
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                letterSpacing = 1.sp,
              ),
            color = MutedText.copy(alpha = 0.78f),
            modifier = Modifier.padding(top = 6.dp).testTag("scene1_crickets_label"),
          )
        }
      }
    }

    AnimatedVisibility(
      visible = !showFinale,
      enter = if (reducedMotion) EnterTransition.None else fadeIn(),
      exit = if (reducedMotion) ExitTransition.None else fadeOut(tween(200)),
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.BottomCenter)
          .padding(bottom = 28.dp),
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
        label = "scene1_caption_transition",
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
          modifier = Modifier.fillMaxWidth().testTag("scene1_caption"),
        )
      }
    }
  }
}

@Composable
private fun WalletBalanceCard(
  formattedBalance: String,
  balanceColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.width(276.dp),
    shape = RoundedCornerShape(22.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(42.dp)
            .background(
              brush =
                Brush.verticalGradient(
                  colors = listOf(WalletClasp, PurpleGlow),
                )
            )
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier.width(42.dp)
              .height(5.dp)
              .clip(RoundedCornerShape(3.dp))
              .background(Color.White.copy(alpha = 0.25f)),
        )
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = stringResource(R.string.scene1_wallet_label),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 2.sp,
            ),
          color = MutedText,
        )

        Text(
          text = formattedBalance,
          style =
            MaterialTheme.typography.displaySmall.copy(
              fontSize = 32.sp,
              lineHeight = 38.sp,
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = balanceColor,
          textAlign = TextAlign.Center,
          maxLines = 1,
          modifier = Modifier.testTag("scene1_wallet_balance"),
        )
      }
    }
  }
}

@Composable
private fun FlyingBanknote(
  progress: Float,
  spec: FlyingNoteSpec,
  modifier: Modifier = Modifier,
) {
  val oneMinusT = 1f - progress
  val xDp =
    oneMinusT * oneMinusT * spec.startX.value +
      2f * oneMinusT * progress * spec.ctrlX.value +
      progress * progress * spec.endX.value
  val yDp =
    2f * oneMinusT * progress * spec.ctrlY.value +
      progress * progress * spec.endY.value
  val rotation = spec.endRotationDeg * progress
  val alpha =
    when {
      progress < 0.14f -> progress / 0.14f
      progress > 0.65f -> ((1f - progress) / 0.35f).coerceIn(0f, 1f)
      else -> 1f
    }
  val scale = 0.85f + 0.15f * (1f - progress * 0.4f)

  Box(
    modifier =
      modifier
        .graphicsLayer {
          translationX = xDp.dp.toPx()
          translationY = yDp.dp.toPx()
          rotationZ = rotation
          this.alpha = alpha
          scaleX = scale
          scaleY = scale
        }
        .size(width = 74.dp, height = 40.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(NeonLime)
        .border(1.dp, OnNeonLime.copy(alpha = 0.25f), RoundedCornerShape(8.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.size(24.dp)
          .clip(CircleShape)
          .background(OnNeonLime.copy(alpha = 0.14f))
          .border(1.dp, OnNeonLime.copy(alpha = 0.35f), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "₹",
        style =
          MaterialTheme.typography.labelLarge.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = OnNeonLime,
      )
    }
  }
}

@Composable
internal fun IntroScenePlaceholderLayout(
  sceneNumber: Int,
  caption: AnnotatedString,
  modifier: Modifier = Modifier,
  visual: @Composable () -> Unit,
) {
  Box(
    modifier = modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
  ) {
    Column(
      modifier = Modifier.align(Alignment.Center),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      visual()
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = stringResource(R.string.intro_scene_badge, sceneNumber),
        style = MaterialTheme.typography.labelMedium,
        color = MutedText,
      )
    }

    Text(
      text = caption,
      style =
        MaterialTheme.typography.bodyLarge.copy(
          fontSize = 18.sp,
          lineHeight = 25.sp,
          fontWeight = FontWeight.Bold,
        ),
      color = OnDarkText,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(bottom = 28.dp),
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun IntroScene1Preview() {
  RupeeRoastTheme {
    Box(modifier = Modifier.fillMaxSize().background(VoidBackground)) {
      IntroScene1()
    }
  }
}
