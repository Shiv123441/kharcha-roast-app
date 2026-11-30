package com.example.ui.rewards

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SentimentSatisfiedAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DayDotStatus
import com.example.data.ExpenseCategory
import com.example.data.FourteenDayDot
import com.example.data.RewardBadgeId
import com.example.data.RoastVerdict
import com.example.data.SavingsGoal
import com.example.data.TodayExpense
import com.example.data.computeStreakAndDots
import com.example.data.evaluateEarnedBadges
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
import com.example.ui.theme.UnboundedFontFamily
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private data class BadgeMeta(
  val id: RewardBadgeId,
  @StringRes val titleRes: Int,
  @StringRes val ruleRes: Int,
  val icon: ImageVector,
)

private val AllRewardBadges =
  listOf(
    BadgeMeta(
      id = RewardBadgeId.FIRST_DAY_UNDER,
      titleRes = R.string.badge_first_day_title,
      ruleRes = R.string.badge_first_day_rule,
      icon = Icons.Outlined.CheckCircle,
    ),
    BadgeMeta(
      id = RewardBadgeId.THREE_DAY_STREAK,
      titleRes = R.string.badge_3_day_title,
      ruleRes = R.string.badge_3_day_rule,
      icon = Icons.Outlined.LocalFireDepartment,
    ),
    BadgeMeta(
      id = RewardBadgeId.SEVEN_DAY_STREAK,
      titleRes = R.string.badge_7_day_title,
      ruleRes = R.string.badge_7_day_rule,
      icon = Icons.Outlined.EmojiEvents,
    ),
    BadgeMeta(
      id = RewardBadgeId.NO_SWIGGY_WEEK,
      titleRes = R.string.badge_no_swiggy_title,
      ruleRes = R.string.badge_no_swiggy_rule,
      icon = Icons.Outlined.Restaurant,
    ),
    BadgeMeta(
      id = RewardBadgeId.COFFEE_CUTTER,
      titleRes = R.string.badge_coffee_cutter_title,
      ruleRes = R.string.badge_coffee_cutter_rule,
      icon = Icons.Outlined.Coffee,
    ),
    BadgeMeta(
      id = RewardBadgeId.REGRET_FREE_DAY,
      titleRes = R.string.badge_regret_free_title,
      ruleRes = R.string.badge_regret_free_rule,
      icon = Icons.Outlined.SentimentSatisfiedAlt,
    ),
  )

private data class WeeklyChallengeData(
  val category: ExpenseCategory,
  val spent: Int,
  val limit: Int,
)

private data class ConfettiParticle(
  val angleRad: Float,
  val speed: Float,
  val color: Color,
  val sizeDp: Float,
  val rotationSpeed: Float,
)

@Composable
fun RewardsScreen(
  dailyBudget: Int,
  weeklyExpenses: List<TodayExpense>,
  expenseHistory: List<TodayExpense>,
  roastVerdicts: List<RoastVerdict>,
  persistedUnlockedBadges: Set<RewardBadgeId>,
  celebratedBadges: Set<RewardBadgeId>,
  savingsGoal: SavingsGoal,
  onSyncUnlockedBadges: (Set<RewardBadgeId>) -> Set<RewardBadgeId>,
  onMarkBadgesCelebrated: (Set<RewardBadgeId>) -> Unit,
  onSaveSavingsGoal: (name: String, targetAmount: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }

  val streakResult =
    remember(expenseHistory, roastVerdicts, dailyBudget) {
      computeStreakAndDots(expenseHistory, roastVerdicts, dailyBudget)
    }

  val fourteenDayDots = streakResult.dots
  val currentStreak = streakResult.currentStreak

  val newlyEvaluatedBadges =
    remember(streakResult) {
      evaluateEarnedBadges(streakResult)
    }
  val effectiveUnlockedBadges = persistedUnlockedBadges + newlyEvaluatedBadges

  var showConfetti by remember { mutableStateOf(false) }
  var newlyUnlockedBannerBadge by remember { mutableStateOf<RewardBadgeId?>(null) }

  LaunchedEffect(effectiveUnlockedBadges) {
    val uncelebrated = onSyncUnlockedBadges(effectiveUnlockedBadges)
    if (uncelebrated.isNotEmpty()) {
      newlyUnlockedBannerBadge = uncelebrated.first()
      showConfetti = true
      delay(1600L)
      showConfetti = false
      onMarkBadgesCelebrated(uncelebrated)
      delay(2200L)
      newlyUnlockedBannerBadge = null
    }
  }

  val weeklyChallenge =
    remember(weeklyExpenses, dailyBudget) {
      computeWeeklyChallenge(weeklyExpenses, dailyBudget)
    }

  val totalSavedInJar = streakResult.totalJarSavings

  var showGoalDialog by rememberSaveable { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize().testTag("rewards_screen")) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 36.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "rewards_header") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.rewards_title),
            style = MaterialTheme.typography.headlineMedium,
            color = OnDarkText,
            modifier = Modifier.testTag("rewards_screen_title"),
          )
          Text(
            text = stringResource(R.string.rewards_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MutedText,
          )
        }
      }

      item(key = "unlocked_banner") {
        AnimatedVisibility(
          visible = newlyUnlockedBannerBadge != null,
          enter = slideInVertically { -it } + fadeIn(),
          exit = fadeOut(),
        ) {
          newlyUnlockedBannerBadge?.let { badgeId ->
            val meta = AllRewardBadges.first { it.id == badgeId }
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = NeonLime.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, NeonLime),
              modifier = Modifier.fillMaxWidth().testTag("badge_unlocked_banner"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = meta.icon,
                  contentDescription = null,
                  tint = NeonLime,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = stringResource(R.string.rewards_badge_unlocked_banner, stringResource(meta.titleRes)),
                  style =
                    MaterialTheme.typography.labelLarge.copy(
                      fontFamily = FigtreeFontFamily,
                      fontWeight = FontWeight.Bold,
                    ),
                  color = NeonLime,
                )
              }
            }
          }
        }
      }

      // 1. Streak card with big flame counter & 14-day dot row
      item(key = "streak_card") {
        StreakFlameCard(
          streakDays = currentStreak,
          dots = fourteenDayDots,
        )
      }

      // 2. Weekly challenge card
      item(key = "weekly_challenge") {
        WeeklyChallengeCard(
          challenge = weeklyChallenge,
          indianFormatter = indianFormatter,
        )
      }

      // 3. Savings jar card with animated fill + goal setter
      item(key = "savings_jar") {
        SavingsJarCard(
          totalSaved = totalSavedInJar,
          goal = savingsGoal,
          indianFormatter = indianFormatter,
          onEditGoal = { showGoalDialog = true },
        )
      }

      // 4. Badges section (2-column grid of 6 badges)
      item(key = "badges_header") {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp, start = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.rewards_badges_title),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp,
              ),
            color = MutedText,
          )
          Text(
            text =
              stringResource(
                R.string.rewards_badges_unlocked_count,
                effectiveUnlockedBadges.size,
                AllRewardBadges.size,
              ),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
            color = NeonLime,
          )
        }
      }

      val rows = AllRewardBadges.chunked(2)
      items(rows.size) { rowIndex ->
        val pair = rows[rowIndex]
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          pair.forEach { badge ->
            val unlocked = badge.id in effectiveUnlockedBadges
            BadgeCard(
              badge = badge,
              unlocked = unlocked,
              modifier = Modifier.weight(1f),
            )
          }
          if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }

    if (showConfetti) {
      LimeConfettiBurstOverlay(modifier = Modifier.fillMaxSize())
    }
  }

  if (showGoalDialog) {
    SetSavingsGoalDialog(
      currentGoal = savingsGoal,
      onDismiss = { showGoalDialog = false },
      onSave = { name, amount ->
        onSaveSavingsGoal(name, amount)
        showGoalDialog = false
      },
    )
  }
}

@Composable
private fun StreakFlameCard(
  streakDays: Int,
  dots: List<FourteenDayDot>,
) {
  val pulseTransition = rememberInfiniteTransition(label = "streak_flame_pulse")
  val flameScale by
    pulseTransition.animateFloat(
      initialValue = 0.96f,
      targetValue = 1.07f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "flame_scale",
    )

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("rewards_streak_card"),
    shape = RoundedCornerShape(22.dp),
    color = CardSurface,
    border =
      BorderStroke(
        1.dp,
        if (streakDays > 0) NeonLime.copy(alpha = 0.55f) else BorderStrokeColor,
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Box(
          modifier =
            Modifier.size(64.dp)
              .graphicsLayer {
                if (streakDays > 0) {
                  scaleX = flameScale
                  scaleY = flameScale
                }
              }
              .clip(CircleShape)
              .background(if (streakDays > 0) NeonLime.copy(alpha = 0.16f) else FieldSurface)
              .border(
                1.5.dp,
                if (streakDays > 0) NeonLime else BorderStrokeColor,
                CircleShape,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.LocalFireDepartment,
            contentDescription = null,
            tint = if (streakDays > 0) NeonLime else MutedText,
            modifier = Modifier.size(34.dp),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.rewards_streak_label),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp,
              ),
            color = MutedText,
          )
          Text(
            text = streakDays.toString(),
            style =
              MaterialTheme.typography.displayMedium.copy(
                fontFamily = UnboundedFontFamily,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
            color = if (streakDays > 0) NeonLime else OnDarkText,
            modifier = Modifier.testTag("rewards_streak_count"),
          )
          Text(
            text =
              stringResource(
                if (streakDays == 1) R.string.rewards_streak_day_singular
                else R.string.rewards_streak_day_plural
              ),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = MutedText,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.rewards_14_day_label),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 10.sp,
              letterSpacing = 1.5.sp,
            ),
          color = MutedText,
        )

        Row(
          modifier = Modifier.fillMaxWidth().testTag("rewards_14_day_dots"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          dots.forEach { dot ->
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(14.dp)
                    .clip(CircleShape)
                    .background(
                      when (dot.status) {
                        DayDotStatus.HIT -> NeonLime
                        DayDotStatus.MISS -> RoastError
                        DayDotStatus.EMPTY -> Color.Transparent
                      }
                    )
                    .border(
                      width = 1.5.dp,
                      color =
                        when (dot.status) {
                          DayDotStatus.HIT -> NeonLime
                          DayDotStatus.MISS -> RoastError
                          DayDotStatus.EMPTY -> BorderStrokeColor
                        },
                      shape = CircleShape,
                    ),
              )
              Text(
                text = dot.dayInitial,
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 9.sp,
                    fontWeight = if (dot.isToday) FontWeight.Bold else FontWeight.Normal,
                  ),
                color = if (dot.isToday) NeonLime else MutedText,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun WeeklyChallengeCard(
  challenge: WeeklyChallengeData,
  indianFormatter: NumberFormat,
) {
  val fraction = (challenge.spent.toFloat() / challenge.limit.toFloat()).coerceIn(0f, 1f)
  val animatedBarScale by
    animateFloatAsState(
      targetValue = fraction,
      animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
      label = "challenge_bar_scale",
    )
  val isOver = challenge.spent > challenge.limit
  val barColor =
    when {
      isOver -> RoastError
      fraction >= 0.65f -> AmberWarning
      else -> NeonLime
    }

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("rewards_weekly_challenge_card"),
    shape = RoundedCornerShape(20.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.rewards_challenge_title),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = Color(0xFFC3B5FF),
        )
        Icon(
          imageVector = challenge.category.icon,
          contentDescription = null,
          tint = challenge.category.chartColor,
          modifier = Modifier.size(18.dp),
        )
      }

      Text(
        text =
          stringResource(
            R.string.rewards_challenge_prompt,
            indianFormatter.format(challenge.limit),
            stringResource(challenge.category.labelRes),
          ),
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = OnDarkText,
        modifier = Modifier.testTag("rewards_challenge_title"),
      )

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(BorderStrokeColor),
      ) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .graphicsLayer {
                scaleX = animatedBarScale
                transformOrigin = TransformOrigin(0f, 0.5f)
              }
              .clip(RoundedCornerShape(4.dp))
              .background(barColor),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text =
            stringResource(
              R.string.rewards_challenge_progress,
              indianFormatter.format(challenge.spent),
              indianFormatter.format(challenge.limit),
            ),
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontSize = 12.sp,
              fontFeatureSettings = "tnum",
            ),
          color = MutedText,
        )
        Text(
          text =
            if (isOver) {
              stringResource(R.string.rewards_challenge_over, indianFormatter.format(challenge.spent - challenge.limit))
            } else {
              stringResource(R.string.rewards_challenge_on_track, indianFormatter.format(challenge.limit - challenge.spent))
            },
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = barColor,
        )
      }
    }
  }
}

@Composable
private fun SavingsJarCard(
  totalSaved: Int,
  goal: SavingsGoal,
  indianFormatter: NumberFormat,
  onEditGoal: () -> Unit,
) {
  val animatedSaved by
    animateIntAsState(
      targetValue = totalSaved,
      animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
      label = "jar_saved_count",
    )
  val rawFraction =
    if (goal.targetAmount > 0) {
      (totalSaved.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f)
    } else {
      0f
    }
  val fillFraction by
    animateFloatAsState(
      targetValue = rawFraction,
      animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
      label = "jar_liquid_fill",
    )

  val waveTransition = rememberInfiniteTransition(label = "jar_wave")
  val wavePhase by
    waveTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2200, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "wave_phase",
    )

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("rewards_savings_jar_card"),
    shape = RoundedCornerShape(20.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.rewards_jar_title),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = MutedText,
        )

        OutlinedButton(
          onClick = onEditGoal,
          shape = RoundedCornerShape(50),
          border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.55f)),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier.height(34.dp).testTag("edit_savings_goal_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = null,
              tint = NeonLime,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = stringResource(R.string.rewards_jar_edit_goal),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                ),
              color = NeonLime,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Animated glass jar Canvas
        Canvas(
          modifier =
            Modifier.width(78.dp)
              .height(106.dp)
              .testTag("savings_jar_graphic"),
        ) {
          val neckWidth = size.width * 0.58f
          val neckLeft = (size.width - neckWidth) / 2f
          val neckHeight = size.height * 0.12f
          val bodyTop = neckHeight + 4.dp.toPx()
          val bodyRect = Rect(4.dp.toPx(), bodyTop, size.width - 4.dp.toPx(), size.height - 4.dp.toPx())

          val jarBodyPath =
            Path().apply {
              addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                  rect = bodyRect,
                  cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                )
              )
            }

          // Background glass fill
          drawPath(jarBodyPath, color = FieldSurface)

          // Liquid wave inside jar
          if (fillFraction > 0.005f) {
            clipPath(jarBodyPath) {
              val liquidHeight = bodyRect.height * fillFraction.coerceIn(0.05f, 1f)
              val surfaceY = bodyRect.bottom - liquidHeight
              val waveAmp = 3.dp.toPx()
              val wavePath =
                Path().apply {
                  moveTo(bodyRect.left, bodyRect.bottom)
                  lineTo(bodyRect.left, surfaceY)
                  val steps = 24
                  for (i in 0..steps) {
                    val x = bodyRect.left + (bodyRect.width * i / steps)
                    val y = surfaceY + sin(wavePhase + i * 0.45f) * waveAmp
                    lineTo(x, y)
                  }
                  lineTo(bodyRect.right, bodyRect.bottom)
                  close()
                }
              drawPath(wavePath, color = NeonLime.copy(alpha = 0.72f))
            }
          }

          // Jar outline + lid
          drawPath(
            jarBodyPath,
            color = Color.White.copy(alpha = 0.25f),
            style = Stroke(width = 2.dp.toPx()),
          )
          drawRoundRect(
            color = BorderStrokeColor,
            topLeft = Offset(neckLeft, 0f),
            size = Size(neckWidth, neckHeight),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
          )
          drawRoundRect(
            color = PurpleGlow.copy(alpha = 0.7f),
            topLeft = Offset(neckLeft, 0f),
            size = Size(neckWidth, neckHeight),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx()),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
          Text(
            text = stringResource(R.string.rewards_jar_saved_label, indianFormatter.format(animatedSaved)),
            style =
              MaterialTheme.typography.titleLarge.copy(
                fontFamily = UnboundedFontFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
            color = NeonLime,
            modifier = Modifier.testTag("savings_jar_saved_amount"),
          )

          Text(
            text =
              stringResource(
                R.string.rewards_jar_goal_label,
                goal.name,
                indianFormatter.format(goal.targetAmount),
              ),
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
              ),
            color = OnDarkText,
            modifier = Modifier.testTag("savings_jar_goal_text"),
          )

          val pct = (rawFraction * 100f).toInt()
          Text(
            text = "$pct% of goal · ${stringResource(R.string.rewards_jar_hint)}",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 17.sp),
            color = MutedText,
          )
        }
      }
    }
  }
}

@Composable
private fun BadgeCard(
  badge: BadgeMeta,
  unlocked: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.testTag("badge_card_${badge.id.name.lowercase()}"),
    shape = RoundedCornerShape(18.dp),
    color = if (unlocked) CardSurface else FieldSurface,
    border =
      BorderStroke(
        width = 1.dp,
        color = if (unlocked) NeonLime.copy(alpha = 0.65f) else BorderStrokeColor,
      ),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(14.dp)
          .graphicsLayer { alpha = if (unlocked) 1f else 0.58f },
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(if (unlocked) NeonLime.copy(alpha = 0.16f) else CardSurface)
              .border(
                1.dp,
                if (unlocked) NeonLime else BorderStrokeColor,
                RoundedCornerShape(10.dp),
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = badge.icon,
            contentDescription = null,
            tint = if (unlocked) NeonLime else MutedText,
            modifier = Modifier.size(18.dp),
          )
        }

        if (!unlocked) {
          Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = MutedText,
            modifier = Modifier.size(14.dp),
          )
        }
      }

      Text(
        text = stringResource(badge.titleRes),
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = if (unlocked) OnDarkText else MutedText,
      )

      Text(
        text = stringResource(badge.ruleRes),
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 11.sp,
            lineHeight = 15.sp,
          ),
        color = if (unlocked) NeonLime.copy(alpha = 0.9f) else MutedText,
      )
    }
  }
}

@Composable
private fun LimeConfettiBurstOverlay(modifier: Modifier = Modifier) {
  val progress = remember { Animatable(0f) }
  LaunchedEffect(Unit) {
    progress.animateTo(1f, animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing))
  }

  val particles =
    remember {
      val palette = listOf(NeonLime, Color(0xFF8CFFBA), Color(0xFFC3B5FF), Color.White)
      List(28) { idx ->
        val angle = ((idx * 137.5f) % 360f) * (PI.toFloat() / 180f)
        ConfettiParticle(
          angleRad = angle,
          speed = 180f + (idx % 5) * 75f,
          color = palette[idx % palette.size],
          sizeDp = (6 + (idx % 4) * 2).toFloat(),
          rotationSpeed = if (idx % 2 == 0) 240f else -210f,
        )
      }
    }

  Canvas(modifier = modifier) {
    val t = progress.value
    val origin = Offset(size.width * 0.5f, size.height * 0.24f)
    val alpha = (1f - (t * 1.1f - 0.1f)).coerceIn(0f, 1f)
    particles.forEach { p ->
      val dist = p.speed.dp.toPx() / 2.2f * t
      val gravity = 260f * t * t
      val cx = origin.x + cos(p.angleRad) * dist
      val cy = origin.y + sin(p.angleRad) * dist + gravity
      val s = p.sizeDp.dp.toPx()
      rotate(degrees = p.rotationSpeed * t, pivot = Offset(cx, cy)) {
        drawRoundRect(
          color = p.color.copy(alpha = alpha),
          topLeft = Offset(cx - s / 2f, cy - s / 2f),
          size = Size(s, s * 0.6f),
          cornerRadius = CornerRadius(2f, 2f),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetSavingsGoalDialog(
  currentGoal: SavingsGoal,
  onDismiss: () -> Unit,
  onSave: (name: String, targetAmount: Int) -> Unit,
) {
  var nameInput by rememberSaveable { mutableStateOf(currentGoal.name) }
  var amountInput by rememberSaveable { mutableStateOf(currentGoal.targetAmount.toString()) }
  var showError by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CardSurface,
    titleContentColor = OnDarkText,
    textContentColor = OnDarkText,
    title = {
      Text(
        text = stringResource(R.string.rewards_goal_dialog_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GoalDialogInput(
          value = nameInput,
          onValueChange = {
            nameInput = it
            showError = false
          },
          label = stringResource(R.string.rewards_goal_name_label),
          placeholder = stringResource(R.string.rewards_goal_name_placeholder),
          keyboardType = KeyboardType.Text,
          testTag = "goal_name_input",
        )
        GoalDialogInput(
          value = amountInput,
          onValueChange = { raw ->
            amountInput = raw.filter { it.isDigit() }.take(8)
            showError = false
          },
          label = stringResource(R.string.rewards_goal_amount_label),
          placeholder = stringResource(R.string.rewards_goal_amount_placeholder),
          keyboardType = KeyboardType.Number,
          testTag = "goal_amount_input",
        )
        if (showError) {
          Text(
            text = stringResource(R.string.rewards_goal_error),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = RoastError,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val parsed = amountInput.toIntOrNull()
          if (nameInput.trim().isEmpty() || parsed == null || parsed <= 0) {
            showError = true
          } else {
            onSave(nameInput.trim(), parsed)
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
        modifier = Modifier.testTag("save_goal_button"),
      ) {
        Text(text = stringResource(R.string.rewards_goal_save), fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(R.string.rewards_goal_cancel), color = MutedText)
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalDialogInput(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  keyboardType: KeyboardType,
  testTag: String,
) {
  val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
  val colors =
    OutlinedTextFieldDefaults.colors(
      focusedContainerColor = FieldSurface,
      unfocusedContainerColor = FieldSurface,
      focusedBorderColor = NeonLime,
      unfocusedBorderColor = BorderStrokeColor,
      focusedTextColor = OnDarkText,
      unfocusedTextColor = OnDarkText,
      cursorColor = NeonLime,
      focusedLabelColor = NeonLime,
      unfocusedLabelColor = MutedText,
      focusedPlaceholderColor = MutedText.copy(alpha = 0.55f),
      unfocusedPlaceholderColor = MutedText.copy(alpha = 0.55f),
    )

  BasicTextField(
    value = value,
    onValueChange = onValueChange,
    singleLine = true,
    textStyle = MaterialTheme.typography.bodyLarge.copy(color = OnDarkText),
    cursorBrush = SolidColor(NeonLime),
    keyboardOptions =
      KeyboardOptions(
        capitalization = KeyboardCapitalization.Sentences,
        keyboardType = keyboardType,
        imeAction = ImeAction.Done,
      ),
    interactionSource = interaction,
    modifier = Modifier.fillMaxWidth().height(52.dp).testTag(testTag),
  ) { innerTextField ->
    OutlinedTextFieldDefaults.DecorationBox(
      value = value,
      innerTextField = innerTextField,
      enabled = true,
      singleLine = true,
      visualTransformation = VisualTransformation.None,
      interactionSource = interaction,
      label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
      placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyLarge) },
      colors = colors,
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
      container = {
        OutlinedTextFieldDefaults.Container(
          enabled = true,
          isError = false,
          interactionSource = interaction,
          colors = colors,
          shape = RoundedCornerShape(14.dp),
          focusedBorderThickness = 2.dp,
          unfocusedBorderThickness = 1.dp,
        )
      },
    )
  }
}

private fun computeWeeklyChallenge(
  weeklyExpenses: List<TodayExpense>,
  dailyBudget: Int,
): WeeklyChallengeData {
  val topCategory =
    weeklyExpenses
      .groupBy { it.category }
      .maxByOrNull { (_, list) -> list.sumOf { it.amount } }
      ?.key ?: ExpenseCategory.FOOD

  val categorySpend =
    weeklyExpenses.filter { it.category == topCategory }.sumOf { it.amount }

  val target = ((dailyBudget * 0.45f).toInt().coerceAtLeast(1500) / 100) * 100
  return WeeklyChallengeData(
    category = topCategory,
    spent = categorySpend,
    limit = target,
  )
}
