package com.example.ui.intro.scenes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.intro.IntroConfig
import com.example.ui.intro.formatRupeesEnIn
import com.example.ui.theme.BorderStrokeColor
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FieldSurface
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.MutedText
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnDarkText
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.RupeeRoastTheme
import com.example.ui.theme.UnboundedFontFamily
import com.example.ui.theme.VoidBackground
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TOTAL_DAYS = 30
private const val GRID_COLUMNS = 6
private const val GRID_ROWS = 5
private const val FOCUS_DAY = 11

private val TileFilledBg = Color(0xFF072916)
private val DivBadgeBg = Color(0xFF281E5C)
private val DivBadgeText = Color(0xFFC3B5FF)

@Composable
fun IntroScene3(
  modifier: Modifier = Modifier,
  introConfig: IntroConfig = IntroConfig(),
  reducedMotion: Boolean = false,
) {
  val startIncome = introConfig.monthlyIncome.toFloat()
  val perDayAmount = introConfig.dailyBudget.toFloat()
  val formattedPerDay = remember(introConfig.dailyBudget) { formatRupeesEnIn(introConfig.dailyBudget) }
  val formattedMonthly = remember(introConfig.monthlyIncome) { formatRupeesEnIn(introConfig.monthlyIncome) }

  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val headerAmount = remember(reducedMotion, startIncome, perDayAmount) {
    Animatable(if (reducedMotion) perDayAmount else startIncome)
  }
  var filledTilesCount by remember(reducedMotion) {
    mutableIntStateOf(if (reducedMotion) TOTAL_DAYS else 0)
  }
  var isGridFull by remember(reducedMotion) { mutableStateOf(reducedMotion) }
  var isZoomedIn by remember(reducedMotion) { mutableStateOf(reducedMotion) }
  var captionIndex by remember { mutableIntStateOf(0) }

  LaunchedEffect(reducedMotion, startIncome, perDayAmount) {
    if (reducedMotion) {
      filledTilesCount = TOTAL_DAYS
      isGridFull = true
      isZoomedIn = true
      headerAmount.snapTo(perDayAmount)
    } else {
      launch {
        delay(120L)
        headerAmount.animateTo(
          targetValue = perDayAmount,
          animationSpec = tween(durationMillis = TOTAL_DAYS * 40, easing = FastOutSlowInEasing),
        )
      }
      launch {
        delay(120L)
        for (day in 1..TOTAL_DAYS) {
          filledTilesCount = day
          delay(40L)
        }
        isGridFull = true
      }
      launch {
        delay(1450L)
        captionIndex = 1
        delay(1300L)
        isZoomedIn = true
      }
    }
  }

  var cardSize by remember { mutableStateOf(IntSize.Zero) }
  var cardCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
  var tile11CenterInCard by remember { mutableStateOf(Offset.Zero) }

  val targetScale = if (isZoomedIn) 2.95f else 1f
  val animatedScale by
    animateFloatAsState(
      targetValue = targetScale,
      animationSpec =
        if (reducedMotion) snap()
        else spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
      label = "scene3_zoom_scale",
    )

  val targetTranslationX =
    if (isZoomedIn && cardSize.width > 0 && tile11CenterInCard != Offset.Zero) {
      -(tile11CenterInCard.x - cardSize.width / 2f) * targetScale
    } else {
      0f
    }
  val targetTranslationY =
    if (isZoomedIn && cardSize.height > 0 && tile11CenterInCard != Offset.Zero) {
      -(tile11CenterInCard.y - cardSize.height / 2f) * targetScale
    } else {
      0f
    }

  val animatedTx by
    animateFloatAsState(
      targetValue = targetTranslationX,
      animationSpec =
        if (reducedMotion) snap()
        else spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
      label = "scene3_zoom_tx",
    )
  val animatedTy by
    animateFloatAsState(
      targetValue = targetTranslationY,
      animationSpec =
        if (reducedMotion) snap()
        else spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
      label = "scene3_zoom_ty",
    )

  val captions =
    listOf(
      buildAnnotatedString {
        append(stringResource(R.string.scene3_caption_1_prefix))
        withStyle(SpanStyle(color = NeonLime)) {
          append(formattedPerDay)
        }
      },
      buildAnnotatedString {
        withStyle(SpanStyle(color = NeonLime)) {
          append(stringResource(R.string.scene3_caption_2_highlight))
        }
      },
    )

  Box(
    modifier = modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
  ) {
    Box(
      modifier = Modifier.align(Alignment.Center).padding(bottom = 26.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        modifier =
          Modifier.widthIn(max = 336.dp)
            .fillMaxWidth()
            .onSizeChanged { cardSize = it }
            .graphicsLayer {
              scaleX = animatedScale
              scaleY = animatedScale
              translationX = animatedTx
              translationY = animatedTy
            }
            .testTag("scene3_calendar_card"),
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderStrokeColor),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .onGloballyPositioned { coords -> cardCoords = coords }
              .padding(horizontal = 14.dp, vertical = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          val headerAlpha by
            animateFloatAsState(
              targetValue = if (isZoomedIn) 0.12f else 1f,
              animationSpec = tween(durationMillis = if (reducedMotion) 0 else 280),
              label = "scene3_header_alpha",
            )

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
              Modifier.fillMaxWidth()
                .graphicsLayer { alpha = headerAlpha }
                .then(if (isZoomedIn) Modifier.blur(3.dp) else Modifier),
          ) {
            AnimatedContent(
              targetState = isGridFull,
              transitionSpec = {
                if (reducedMotion) {
                  EnterTransition.None togetherWith ExitTransition.None
                } else {
                  fadeIn(tween(200)) togetherWith fadeOut(tween(160))
                }
              },
              label = "scene3_top_label_transition",
            ) { full ->
              Text(
                text =
                  stringResource(
                    if (full) R.string.scene3_label_per_day else R.string.scene3_label_monthly
                  ),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                  ),
                color = if (full) NeonLime else MutedText,
                modifier = Modifier.testTag("scene3_header_label"),
              )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val displayAmount =
                if (isGridFull) introConfig.dailyBudget else headerAmount.value.roundToInt()
              Text(
                text = "₹${indianFormatter.format(displayAmount)}",
                style =
                  MaterialTheme.typography.titleLarge.copy(
                    fontFamily = UnboundedFontFamily,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                  ),
                color = if (isGridFull) NeonLime else OnDarkText,
                modifier = Modifier.testTag("scene3_header_amount"),
              )

              androidx.compose.animation.AnimatedVisibility(
                visible = isGridFull,
                enter =
                  if (reducedMotion) {
                    EnterTransition.None
                  } else {
                    scaleIn(
                      animationSpec =
                        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                      initialScale = 0.6f,
                    ) + fadeIn(tween(160))
                  },
                exit = if (reducedMotion) ExitTransition.None else fadeOut(),
              ) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = DivBadgeBg,
                  border = BorderStroke(1.dp, PurpleGlow),
                  modifier = Modifier.testTag("scene3_div_30_badge"),
                ) {
                  Text(
                    text = stringResource(R.string.scene3_div_30),
                    style =
                      MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FigtreeFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                      ),
                    color = DivBadgeText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // 6 x 5 Grid of 30 tiles
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            for (row in 0 until GRID_ROWS) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                for (col in 0 until GRID_COLUMNS) {
                  val dayNumber = row * GRID_COLUMNS + col + 1
                  val isFilled = dayNumber <= filledTilesCount
                  val isFocusTile = dayNumber == FOCUS_DAY

                  DayTile(
                    dayNumber = dayNumber,
                    tileAmountText = formattedPerDay,
                    isFilled = isFilled,
                    isDimmed = isZoomedIn && !isFocusTile,
                    reducedMotion = reducedMotion,
                    modifier =
                      Modifier.weight(1f)
                        .height(42.dp)
                        .then(
                          if (isFocusTile) {
                            Modifier.onGloballyPositioned { tileCoords ->
                              val parent = cardCoords
                              if (parent != null && parent.isAttached && tileCoords.isAttached) {
                                val tileCenter =
                                  Offset(
                                    tileCoords.size.width / 2f,
                                    tileCoords.size.height / 2f,
                                  )
                                tile11CenterInCard = parent.localPositionOf(tileCoords, tileCenter)
                              }
                            }
                          } else {
                            Modifier
                          }
                        ),
                  )
                }
              }
            }
          }
        }
      }

      // Crisp unscaled zoom callouts centered above & below Tile 11
      androidx.compose.animation.AnimatedVisibility(
        visible = isZoomedIn,
        enter =
          if (reducedMotion) EnterTransition.None
          else fadeIn(tween(300, delayMillis = 160)),
        exit = if (reducedMotion) ExitTransition.None else fadeOut(),
        modifier = Modifier.zIndex(2f),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = stringResource(R.string.scene3_zoom_day_label),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = UnboundedFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
              ),
            color = NeonLime,
            modifier =
              Modifier.offset(y = (-92).dp)
                .clip(RoundedCornerShape(50))
                .background(VoidBackground.copy(alpha = 0.85f))
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .testTag("scene3_zoom_day_label"),
          )

          Spacer(modifier = Modifier.height(130.dp))

          Text(
            text = stringResource(R.string.scene3_custom_zoom_math, formattedMonthly, formattedPerDay),
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 12.sp,
                fontFeatureSettings = "tnum",
              ),
            color = MutedText,
            textAlign = TextAlign.Center,
            modifier =
              Modifier.offset(y = 22.dp)
                .clip(RoundedCornerShape(50))
                .background(VoidBackground.copy(alpha = 0.85f))
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .testTag("scene3_zoom_math_label"),
          )
        }
      }
    }

    // Bottom captions (fade out during zoom-in so bottom math text stays clean)
    AnimatedVisibility(
      visible = !isZoomedIn,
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
        label = "scene3_caption_transition",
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
          modifier = Modifier.fillMaxWidth().testTag("scene3_caption"),
        )
      }
    }
  }
}

@Composable
private fun DayTile(
  dayNumber: Int,
  tileAmountText: String,
  isFilled: Boolean,
  isDimmed: Boolean,
  reducedMotion: Boolean,
  modifier: Modifier = Modifier,
) {
  val bgColor by
    animateColorAsState(
      targetValue = if (isFilled) TileFilledBg else FieldSurface,
      animationSpec = tween(durationMillis = if (reducedMotion) 0 else 150),
      label = "tile_bg_$dayNumber",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (isFilled) NeonLime else BorderStrokeColor,
      animationSpec = tween(durationMillis = if (reducedMotion) 0 else 150),
      label = "tile_border_$dayNumber",
    )
  val tileAlpha by
    animateFloatAsState(
      targetValue = if (isDimmed) 0.14f else 1f,
      animationSpec = tween(durationMillis = if (reducedMotion) 0 else 280),
      label = "tile_alpha_$dayNumber",
    )

  Box(
    modifier =
      modifier
        .graphicsLayer { alpha = tileAlpha }
        .then(if (isDimmed) Modifier.blur(2.5.dp) else Modifier)
        .clip(RoundedCornerShape(8.dp))
        .background(bgColor)
        .border(1.dp, borderColor, RoundedCornerShape(8.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = if (isFilled) tileAmountText else dayNumber.toString(),
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontFamily = FigtreeFontFamily,
          fontSize = if (isFilled) 9.sp else 11.sp,
          fontWeight = if (isFilled) FontWeight.Bold else FontWeight.Medium,
          letterSpacing = (-0.2).sp,
          fontFeatureSettings = "tnum",
        ),
      color = if (isFilled) NeonLime else MutedText,
      maxLines = 1,
      softWrap = false,
      textAlign = TextAlign.Center,
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun IntroScene3Preview() {
  RupeeRoastTheme {
    Box(modifier = Modifier.fillMaxSize().background(VoidBackground)) {
      IntroScene3()
    }
  }
}
