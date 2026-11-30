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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.intro.IntroConfig
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderStrokeColor
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FieldSurface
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

private const val INITIAL_BUDGET = 3333f
private const val AMBER_THRESHOLD = 2500

private val DivBadgeBg = Color(0xFF281E5C)
private val DivBadgeText = Color(0xFFC3B5FF)

private enum class SpendItemKind {
  COFFEE,
  BLINKIT,
  ZEPTO,
}

private data class SpendTransaction(
  val id: Int,
  val kind: SpendItemKind,
  val nameRes: Int,
  val subLabelRes: Int,
  val amount: Int,
  val icon: ImageVector,
)

private enum class FloatingObjectPhase {
  HIDDEN,
  DROPPED,
  DISMISSED,
}

private enum class FloatingPillPhase {
  HIDDEN,
  RISEN,
  FLYING_UP,
}

@Composable
fun IntroScene5(
  modifier: Modifier = Modifier,
  introConfig: IntroConfig = IntroConfig(),
  reducedMotion: Boolean = false,
) {
  val initialBudget = introConfig.dailyBudget.toFloat()
  val amberThreshold = introConfig.amberThreshold
  val finalBudget = (initialBudget - 1250f).coerceAtLeast(0f)
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }

  val allSpends = remember {
    listOf(
      SpendTransaction(
        id = 1,
        kind = SpendItemKind.COFFEE,
        nameRes = R.string.scene5_coffee_name,
        subLabelRes = R.string.scene5_coffee_sub,
        amount = 250,
        icon = Icons.Outlined.LocalCafe,
      ),
      SpendTransaction(
        id = 2,
        kind = SpendItemKind.BLINKIT,
        nameRes = R.string.scene5_blinkit_name,
        subLabelRes = R.string.scene5_groceries_sub,
        amount = 600,
        icon = Icons.Outlined.ShoppingBag,
      ),
      SpendTransaction(
        id = 3,
        kind = SpendItemKind.ZEPTO,
        nameRes = R.string.scene5_zepto_name,
        subLabelRes = R.string.scene5_groceries_sub,
        amount = 400,
        icon = Icons.Outlined.Bolt,
      ),
    )
  }

  val budgetAnim = remember(reducedMotion, initialBudget) {
    Animatable(if (reducedMotion) finalBudget else initialBudget)
  }
  val spentAnim = remember(reducedMotion) {
    Animatable(if (reducedMotion) 1250f else 0f)
  }

  var committedTransactions by remember(reducedMotion) {
    mutableStateOf(if (reducedMotion) allSpends.reversed() else emptyList())
  }
  var activeDropKind by remember { mutableStateOf<SpendItemKind?>(null) }
  var dropPhase by remember { mutableStateOf(FloatingObjectPhase.HIDDEN) }
  var activePill by remember { mutableStateOf<SpendTransaction?>(null) }
  var pillPhase by remember { mutableStateOf(FloatingPillPhase.HIDDEN) }
  var captionState by remember(reducedMotion) {
    mutableIntStateOf(if (reducedMotion) 4 else 0)
  }
  // captionState: 0=none, 1=Coffee, 2=Blinkit, 3="...AGAIN?", 4=Zepto

  LaunchedEffect(reducedMotion, initialBudget) {
    if (reducedMotion) {
      budgetAnim.snapTo(finalBudget)
      spentAnim.snapTo(1250f)
      committedTransactions = allSpends.reversed()
      captionState = 4
      return@LaunchedEffect
    }

    delay(650L)

    val stepTargets =
      listOf(
        (initialBudget - 250f).coerceAtLeast(0f) to 250f,
        (initialBudget - 850f).coerceAtLeast(0f) to 850f,
        (initialBudget - 1250f).coerceAtLeast(0f) to 1250f,
      )

    allSpends.forEachIndexed { index, spend ->
      if (index == 2) {
        captionState = 3 // "...AGAIN?"
        delay(750L)
      }

      captionState =
        when (index) {
          0 -> 1
          1 -> 2
          else -> 4
        }

      // 1. 3D-looking object drops from above and bounces
      activeDropKind = spend.kind
      dropPhase = FloatingObjectPhase.HIDDEN
      delay(30L)
      dropPhase = FloatingObjectPhase.DROPPED
      delay(650L)

      // 2. Transaction pill rises from bottom
      activePill = spend
      pillPhase = FloatingPillPhase.HIDDEN
      delay(30L)
      pillPhase = FloatingPillPhase.RISEN
      delay(950L)

      // 3. Pill flies up into the list, object dismisses, counters animate
      dropPhase = FloatingObjectPhase.DISMISSED
      pillPhase = FloatingPillPhase.FLYING_UP
      delay(280L)

      committedTransactions = listOf(spend) + committedTransactions
      activePill = null
      pillPhase = FloatingPillPhase.HIDDEN
      activeDropKind = null
      dropPhase = FloatingObjectPhase.HIDDEN

      val (nextBudget, nextSpent) = stepTargets[index]
      launch {
        budgetAnim.animateTo(
          targetValue = nextBudget,
          animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        )
      }
      launch {
        spentAnim.animateTo(
          targetValue = nextSpent,
          animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        )
      }

      delay(750L)
    }
  }

  val currentBudget = budgetAnim.value.roundToInt()
  val currentSpent = spentAnim.value.roundToInt()
  val isAmber = currentBudget < amberThreshold
  val budgetAccentColor by
    animateColorAsState(
      targetValue = if (isAmber) AmberWarning else NeonLime,
      animationSpec = tween(durationMillis = if (reducedMotion) 0 else 280),
      label = "scene5_budget_color",
    )
  val budgetFraction = (budgetAnim.value / initialBudget.coerceAtLeast(1f)).coerceIn(0f, 1f)

  val captionText: AnnotatedString? =
    when (captionState) {
      1 ->
        buildAnnotatedString {
          append(stringResource(R.string.scene5_caption_coffee_prefix))
          withStyle(SpanStyle(color = NeonLime)) {
            append(stringResource(R.string.scene5_caption_coffee_amount))
          }
        }
      2 ->
        buildAnnotatedString {
          append(stringResource(R.string.scene5_caption_blinkit_prefix))
          withStyle(SpanStyle(color = NeonLime)) {
            append(stringResource(R.string.scene5_caption_blinkit_amount))
          }
        }
      3 ->
        buildAnnotatedString {
          withStyle(SpanStyle(color = NeonLime)) {
            append(stringResource(R.string.scene5_again_caption))
          }
        }
      4 ->
        buildAnnotatedString {
          append(stringResource(R.string.scene5_caption_zepto_prefix))
          withStyle(SpanStyle(color = NeonLime)) {
            append(stringResource(R.string.scene5_caption_zepto_amount))
          }
        }
      else -> null
    }

  Box(
    modifier = modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
    ) {
      // Top budget card
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("scene5_budget_card"),
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderStrokeColor),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.scene5_todays_budget),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  letterSpacing = 1.8.sp,
                ),
              color = MutedText,
            )

            Surface(
              shape = RoundedCornerShape(8.dp),
              color = DivBadgeBg,
              border = BorderStroke(1.dp, PurpleGlow),
              modifier = Modifier.testTag("scene5_day11_tag"),
            ) {
              Text(
                text = stringResource(R.string.scene5_day_11),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                  ),
                color = DivBadgeText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = "₹${indianFormatter.format(currentBudget)}",
            style =
              MaterialTheme.typography.displaySmall.copy(
                fontFamily = UnboundedFontFamily,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
            color = budgetAccentColor,
            modifier = Modifier.testTag("scene5_budget_amount"),
          )

          Spacer(modifier = Modifier.height(10.dp))

          // Thin budget progress bar
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(BorderStrokeColor)
                .testTag("scene5_budget_bar"),
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .graphicsLayer {
                    scaleX = budgetFraction
                    transformOrigin = TransformOrigin(0f, 0.5f)
                  }
                  .clip(RoundedCornerShape(3.dp))
                  .background(budgetAccentColor),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.scene5_spent_label),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  letterSpacing = 1.6.sp,
                ),
              color = MutedText,
            )

            Text(
              text = "₹${indianFormatter.format(currentSpent)}",
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold,
                  fontFeatureSettings = "tnum",
                ),
              color = RoastError,
              modifier = Modifier.testTag("scene5_spent_amount"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = stringResource(R.string.scene5_todays_transactions),
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.8.sp,
          ),
        color = MutedText,
        modifier = Modifier.padding(horizontal = 4.dp),
      )

      Spacer(modifier = Modifier.height(8.dp))

      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) {
        if (committedTransactions.isEmpty()) {
          Text(
            text = stringResource(R.string.scene5_empty_transactions),
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 13.sp,
              ),
            color = MutedText.copy(alpha = 0.72f),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp).testTag("scene5_empty_text"),
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().testTag("scene5_transactions_list"),
            userScrollEnabled = false,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(committedTransactions, key = { it.id }) { tx ->
              TransactionRow(
                tx = tx,
                formattedAmount = indianFormatter.format(tx.amount),
                modifier = Modifier.animateItem(),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(54.dp))
    }

    // Floating drop object + rising pill staging area near lower center
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.BottomCenter)
          .padding(bottom = 72.dp)
          .zIndex(2f),
      contentAlignment = Alignment.BottomCenter,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        activeDropKind?.let { kind ->
          val dropTranslationY by
            animateFloatAsState(
              targetValue =
                when (dropPhase) {
                  FloatingObjectPhase.HIDDEN -> -130f
                  FloatingObjectPhase.DROPPED -> 0f
                  FloatingObjectPhase.DISMISSED -> -20f
                },
              animationSpec =
                if (dropPhase == FloatingObjectPhase.DROPPED) {
                  spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow)
                } else {
                  tween(200)
                },
              label = "drop_object_y",
            )
          val dropAlpha by
            animateFloatAsState(
              targetValue = if (dropPhase == FloatingObjectPhase.DROPPED) 1f else 0f,
              animationSpec = tween(200),
              label = "drop_object_alpha",
            )
          val dropScale by
            animateFloatAsState(
              targetValue = if (dropPhase == FloatingObjectPhase.DROPPED) 1f else 0.75f,
              animationSpec = tween(200),
              label = "drop_object_scale",
            )

          Box(
            modifier =
              Modifier.graphicsLayer {
                translationY = dropTranslationY.dp.toPx()
                alpha = dropAlpha
                scaleX = dropScale
                scaleY = dropScale
              }
          ) {
            when (kind) {
              SpendItemKind.COFFEE -> CoffeeCup3D()
              SpendItemKind.BLINKIT -> PaperGroceryBag3D()
              SpendItemKind.ZEPTO -> PurpleBag3D()
            }
          }
        }

        activePill?.let { pillTx ->
          val pillTranslationY by
            animateFloatAsState(
              targetValue =
                when (pillPhase) {
                  FloatingPillPhase.HIDDEN -> 90f
                  FloatingPillPhase.RISEN -> 0f
                  FloatingPillPhase.FLYING_UP -> -180f
                },
              animationSpec =
                when (pillPhase) {
                  FloatingPillPhase.RISEN ->
                    spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                  FloatingPillPhase.FLYING_UP ->
                    tween(durationMillis = 280, easing = FastOutSlowInEasing)
                  FloatingPillPhase.HIDDEN -> snap()
                },
              label = "pill_fly_y",
            )
          val pillAlpha by
            animateFloatAsState(
              targetValue =
                when (pillPhase) {
                  FloatingPillPhase.RISEN -> 1f
                  FloatingPillPhase.FLYING_UP -> 0f
                  FloatingPillPhase.HIDDEN -> 0f
                },
              animationSpec = tween(220),
              label = "pill_alpha",
            )
          val pillScale by
            animateFloatAsState(
              targetValue = if (pillPhase == FloatingPillPhase.FLYING_UP) 0.88f else 1f,
              animationSpec = tween(260),
              label = "pill_scale",
            )

          TransactionRow(
            tx = pillTx,
            formattedAmount = indianFormatter.format(pillTx.amount),
            modifier =
              Modifier.fillMaxWidth()
                .graphicsLayer {
                  translationY = pillTranslationY.dp.toPx()
                  alpha = pillAlpha
                  scaleX = pillScale
                  scaleY = pillScale
                }
                .testTag("scene5_floating_pill"),
          )
        }
      }
    }

    // Bottom caption
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .align(Alignment.BottomCenter)
          .padding(bottom = 18.dp),
      contentAlignment = Alignment.Center,
    ) {
      AnimatedContent(
        targetState = captionText,
        transitionSpec = {
          if (reducedMotion) {
            EnterTransition.None togetherWith ExitTransition.None
          } else {
            (fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 3 }) togetherWith
              (fadeOut(tween(150)) + slideOutVertically(tween(150)) { -it / 4 })
          }
        },
        label = "scene5_caption_transition",
      ) { text ->
        if (text != null) {
          val isAgain = captionState == 3
          Text(
            text = text,
            style =
              MaterialTheme.typography.bodyLarge.copy(
                fontFamily = if (isAgain) UnboundedFontFamily else FigtreeFontFamily,
                fontSize = if (isAgain) 15.sp else 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = if (isAgain) 2.sp else 0.sp,
              ),
            color = OnDarkText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("scene5_caption"),
          )
        }
      }
    }
  }
}

@Composable
private fun TransactionRow(
  tx: SpendTransaction,
  formattedAmount: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(DivBadgeBg)
            .border(1.dp, PurpleGlow, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = tx.icon,
          contentDescription = null,
          tint = DivBadgeText,
          modifier = Modifier.size(18.dp),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(tx.nameRes),
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = OnDarkText,
        )
        Text(
          text = stringResource(tx.subLabelRes),
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
            ),
          color = MutedText,
        )
      }

      Text(
        text = "-₹$formattedAmount",
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
          ),
        color = RoastError,
      )
    }
  }
}

@Composable
private fun CoffeeCup3D(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.size(86.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Rising steam wisps
      for (i in 0..2) {
        val sx = w * (0.36f + i * 0.14f)
        val path =
          Path().apply {
            moveTo(sx, h * 0.22f)
            cubicTo(sx - 5.dp.toPx(), h * 0.14f, sx + 5.dp.toPx(), h * 0.08f, sx, h * 0.02f)
          }
        drawPath(
          path = path,
          color = Color.White.copy(alpha = 0.5f),
          style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
      }

      // Cup tapered 3D body
      val cupPath =
        Path().apply {
          moveTo(w * 0.24f, h * 0.34f)
          lineTo(w * 0.76f, h * 0.34f)
          lineTo(w * 0.69f, h * 0.90f)
          lineTo(w * 0.31f, h * 0.90f)
          close()
        }
      drawPath(
        path = cupPath,
        brush =
          Brush.horizontalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFDADAE8)),
          ),
      )

      // 3D sleeve band
      val sleevePath =
        Path().apply {
          moveTo(w * 0.26f, h * 0.50f)
          lineTo(w * 0.74f, h * 0.50f)
          lineTo(w * 0.715f, h * 0.74f)
          lineTo(w * 0.285f, h * 0.74f)
          close()
        }
      drawPath(path = sleevePath, color = Color(0xFFC28E5C))

      // Lid with 3D rim
      drawRoundRect(
        color = Color(0xFFEAEAF4),
        topLeft = Offset(w * 0.20f, h * 0.26f),
        size = Size(w * 0.60f, h * 0.10f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
      )
      drawRoundRect(
        color = Color(0xFFFFFFFF),
        topLeft = Offset(w * 0.25f, h * 0.21f),
        size = Size(w * 0.50f, h * 0.07f),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
      )
    }

    // Lime ₹250 sticker
    Surface(
      shape = RoundedCornerShape(6.dp),
      color = NeonLime,
      modifier = Modifier.padding(top = 12.dp),
    ) {
      Text(
        text = "₹250",
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = OnNeonLime,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      )
    }
  }
}

@Composable
private fun PaperGroceryBag3D(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.size(86.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Bag handles
      drawArc(
        color = Color(0xFF8C5B32),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.34f, h * 0.14f),
        size = Size(w * 0.32f, h * 0.24f),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
      )

      // Front face
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(Color(0xFFD69F68), Color(0xFFB57C47)),
          ),
        topLeft = Offset(w * 0.18f, h * 0.28f),
        size = Size(w * 0.52f, h * 0.62f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
      )

      // Right 3D side fold
      val sidePath =
        Path().apply {
          moveTo(w * 0.70f, h * 0.28f)
          lineTo(w * 0.84f, h * 0.33f)
          lineTo(w * 0.84f, h * 0.85f)
          lineTo(w * 0.70f, h * 0.90f)
          close()
        }
      drawPath(path = sidePath, color = Color(0xFF8D5E33))

      // Top folded cuff
      drawRoundRect(
        color = Color(0xFFE4B382),
        topLeft = Offset(w * 0.17f, h * 0.26f),
        size = Size(w * 0.54f, h * 0.11f),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
      )
    }

    Surface(
      shape = RoundedCornerShape(6.dp),
      color = NeonLime,
      modifier = Modifier.padding(top = 14.dp, end = 10.dp),
    ) {
      Text(
        text = "₹600",
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = OnNeonLime,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      )
    }
  }
}

@Composable
private fun PurpleBag3D(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.size(86.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Handle
      drawArc(
        color = DivBadgeText,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.34f, h * 0.14f),
        size = Size(w * 0.32f, h * 0.24f),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
      )

      // Front face
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(Color(0xFF6B52E6), WalletClasp),
          ),
        topLeft = Offset(w * 0.18f, h * 0.28f),
        size = Size(w * 0.52f, h * 0.62f),
        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
      )

      // 3D side panel
      val sidePath =
        Path().apply {
          moveTo(w * 0.70f, h * 0.28f)
          lineTo(w * 0.84f, h * 0.33f)
          lineTo(w * 0.84f, h * 0.85f)
          lineTo(w * 0.70f, h * 0.90f)
          close()
        }
      drawPath(path = sidePath, color = PurpleGlow)
    }

    Surface(
      shape = RoundedCornerShape(6.dp),
      color = NeonLime,
      modifier = Modifier.padding(top = 14.dp, end = 10.dp),
    ) {
      Text(
        text = "₹400",
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = OnNeonLime,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      )
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun IntroScene5Preview() {
  RupeeRoastTheme {
    Box(modifier = Modifier.fillMaxSize().background(VoidBackground)) {
      IntroScene5()
    }
  }
}
