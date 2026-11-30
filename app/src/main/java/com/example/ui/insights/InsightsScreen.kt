package com.example.ui.insights

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.SentimentDissatisfied
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.ExpenseCategory
import com.example.data.LoggedDaySummary
import com.example.data.RoastVerdict
import com.example.data.TodayExpense
import com.example.data.WorthItRating
import com.example.data.computeStreakAndDots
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class DonutRange {
  WEEK,
  MONTH,
}

private data class DaySpendPoint(
  val dateKey: String,
  val shortLabel: String,
  val displayDate: String,
  val spend: Int,
  val isLogged: Boolean = spend > 0,
)

private data class PlaceSpendSummary(
  val name: String,
  val totalAmount: Int,
  val count: Int,
)

@Composable
fun InsightsScreen(
  monthlyIncome: Int,
  dailyBudget: Int,
  weeklyExpenses: List<TodayExpense>,
  monthlyExpenses: List<TodayExpense>,
  expenseHistory: List<TodayExpense>,
  roastVerdicts: List<RoastVerdict>,
  modifier: Modifier = Modifier,
  insightsViewModel: InsightsViewModel = viewModel(),
) {
  val uiState by insightsViewModel.uiState.collectAsStateWithLifecycle()
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val dateFormatter = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

  var selectedDonutRange by rememberSaveable { mutableStateOf(DonutRange.WEEK) }

  val streakResult =
    remember(expenseHistory, monthlyExpenses, weeklyExpenses, roastVerdicts, dailyBudget) {
      val sourceHistory =
        when {
          expenseHistory.isNotEmpty() -> expenseHistory
          monthlyExpenses.isNotEmpty() -> monthlyExpenses
          else -> weeklyExpenses
        }
      computeStreakAndDots(
        expenseHistory = sourceHistory,
        verdicts = roastVerdicts,
        dailyBudget = dailyBudget,
      )
    }
  val underBudgetStreak = streakResult.currentStreak

  val sevenDayPoints =
    remember(weeklyExpenses, streakResult.loggedDaysByDate) {
      buildLast7DaysSpend(weeklyExpenses, streakResult.loggedDaysByDate)
    }
  val logged7DayCount = remember(sevenDayPoints) { sevenDayPoints.count { it.isLogged } }

  val monthlyActiveDays =
    remember(monthlyExpenses) {
      buildActiveDayTotals(monthlyExpenses)
    }

  val loggedComparisonDays =
    remember(streakResult.loggedDaysByDate, monthlyExpenses, weeklyExpenses) {
      if (streakResult.loggedDaysByDate.isNotEmpty()) {
        buildComparisonDaysFromSummaries(streakResult.loggedDaysByDate.values)
      } else {
        buildActiveDayTotals(if (monthlyExpenses.isNotEmpty()) monthlyExpenses else weeklyExpenses)
      }
    }
  val worstDay =
    remember(loggedComparisonDays) {
      if (loggedComparisonDays.size >= 2) loggedComparisonDays.maxByOrNull { it.spend } else null
    }
  val bestDay =
    remember(loggedComparisonDays) {
      if (loggedComparisonDays.size >= 2) loggedComparisonDays.minByOrNull { it.spend } else null
    }

  val topPlaces =
    remember(monthlyExpenses, weeklyExpenses, expenseHistory) {
      val source =
        when {
          monthlyExpenses.isNotEmpty() -> monthlyExpenses
          weeklyExpenses.isNotEmpty() -> weeklyExpenses
          else -> expenseHistory
        }
      source
        .filter { it.name.isNotBlank() }
        .groupBy { it.name.trim().lowercase(Locale.getDefault()) }
        .map { (_, list) ->
          PlaceSpendSummary(
            name = list.first().name.trim(),
            totalAmount = list.sumOf { it.amount },
            count = list.size,
          )
        }
        .sortedByDescending { it.totalAmount }
        .take(3)
    }

  val donutSource =
    if (selectedDonutRange == DonutRange.WEEK) weeklyExpenses else monthlyExpenses

  val regretExpenses =
    remember(weeklyExpenses) {
      weeklyExpenses.filter { it.worthItRating == WorthItRating.REGRET }
    }
  val totalWeeklySpend = remember(weeklyExpenses) { weeklyExpenses.sumOf { it.amount } }
  val totalRegret = remember(regretExpenses) { regretExpenses.sumOf { it.amount } }
  val topRegretCategoryEntry =
    remember(regretExpenses) {
      regretExpenses
        .groupBy { it.category }
        .maxByOrNull { (_, list) -> list.sumOf { it.amount } }
    }

  LaunchedEffect(regretExpenses) {
    insightsViewModel.refreshRegretInsight(weeklyExpenses)
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("insights_screen"),
    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 36.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item(key = "insights_header") {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.insights_title),
          style = MaterialTheme.typography.headlineMedium,
          color = OnDarkText,
          modifier = Modifier.testTag("insights_screen_title"),
        )
        Text(
          text = stringResource(R.string.insights_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MutedText,
        )
      }
    }

    // 1. "Where did my money go?" Gemini monthly summary button + result card
    item(key = "where_money_go") {
      val hasEnoughLoggedDays = monthlyActiveDays.size >= 2
      WhereDidMyMoneyGoSection(
        canUnlock = hasEnoughLoggedDays,
        isLoading = uiState.isLoadingMonthlySummary,
        summaryText = uiState.monthlySummaryText,
        usedFallback = uiState.monthlySummaryUsedFallback,
        showEmptyPrompt = uiState.monthlySummaryEmptyPrompt,
        onClick = {
          insightsViewModel.askWhereDidMyMoneyGo(
            monthlyIncome = monthlyIncome,
            dailyBudget = dailyBudget,
            monthlyExpenses = monthlyExpenses,
          )
        },
      )
    }

    // 2. 7-day bar chart vs daily budget line
    item(key = "seven_day_bar_chart") {
      SevenDaySpendChartCard(
        points = sevenDayPoints,
        dailyBudget = dailyBudget,
        loggedDayCount = logged7DayCount,
        indianFormatter = indianFormatter,
      )
    }

    // 3. Category donut chart with Week / Month switch
    item(key = "category_donut_chart") {
      CategoryDonutCard(
        expenses = donutSource,
        selectedRange = selectedDonutRange,
        onSelectRange = { selectedDonutRange = it },
        indianFormatter = indianFormatter,
      )
    }

    // 4. Worst day + Best day cards side by side
    item(key = "worst_best_days") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        HighlightDayCard(
          title = stringResource(R.string.insights_worst_day),
          dayPoint = worstDay,
          accentColor = RoastError,
          icon = Icons.Outlined.TrendingUp,
          indianFormatter = indianFormatter,
          modifier = Modifier.weight(1f).testTag("insights_worst_day_card"),
        )
        HighlightDayCard(
          title = stringResource(R.string.insights_best_day),
          dayPoint = bestDay,
          accentColor = NeonLime,
          icon = Icons.Outlined.TrendingDown,
          indianFormatter = indianFormatter,
          modifier = Modifier.weight(1f).testTag("insights_best_day_card"),
        )
      }
    }

    // 5. Current under-budget streak card
    item(key = "under_budget_streak") {
      StreakCard(
        streakDays = underBudgetStreak,
        dailyBudget = dailyBudget,
        indianFormatter = indianFormatter,
      )
    }

    // 6. Top 3 places I spend card
    item(key = "top_three_places") {
      TopThreePlacesCard(
        places = topPlaces,
        indianFormatter = indianFormatter,
      )
    }

    // 7. Regret meter card
    item(key = "regret_meter_card") {
      RegretMeterCard(
        totalRegret = totalRegret,
        totalWeeklySpend = totalWeeklySpend,
        topRegretCategoryEntry = topRegretCategoryEntry,
        isLoadingInsight = uiState.isLoadingInsight,
        insightLine = uiState.insightLine,
        indianFormatter = indianFormatter,
      )
    }

    if (regretExpenses.isNotEmpty()) {
      item(key = "regret_items_header") {
        Text(
          text = stringResource(R.string.regret_items_header),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = MutedText,
          modifier = Modifier.padding(top = 4.dp, start = 2.dp),
        )
      }

      items(items = regretExpenses, key = { it.id }) { tx ->
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("regret_item_${tx.id}"),
          shape = RoundedCornerShape(14.dp),
          color = CardSurface,
          border = BorderStroke(1.dp, BorderStrokeColor),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(RoastError.copy(alpha = 0.14f))
                  .border(1.dp, RoastError.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = tx.category.icon,
                contentDescription = null,
                tint = RoastError,
                modifier = Modifier.size(18.dp),
              )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = tx.name,
                style =
                  MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                color = OnDarkText,
              )
              Text(
                text = "${stringResource(tx.category.labelRes)} · ${dateFormatter.format(Date(tx.timestampMillis))}",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MutedText,
              )
            }

            Text(
              text = "-₹${indianFormatter.format(tx.amount)}",
              style =
                MaterialTheme.typography.bodyLarge.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  fontFeatureSettings = "tnum",
                ),
              color = RoastError,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WhereDidMyMoneyGoSection(
  canUnlock: Boolean,
  isLoading: Boolean,
  summaryText: String,
  usedFallback: Boolean,
  showEmptyPrompt: Boolean,
  onClick: () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Button(
      onClick = onClick,
      enabled = canUnlock && !isLoading,
      shape = RoundedCornerShape(14.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = NeonLime,
          contentColor = OnNeonLime,
          disabledContainerColor = if (isLoading) NeonLime.copy(alpha = 0.5f) else FieldSurface,
          disabledContentColor = if (isLoading) OnNeonLime.copy(alpha = 0.7f) else MutedText,
        ),
      modifier =
        Modifier.fillMaxWidth()
          .height(52.dp)
          .testTag("where_did_money_go_button"),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.AutoAwesome,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text =
            if (isLoading) {
              stringResource(R.string.insights_where_money_loading)
            } else {
              stringResource(R.string.insights_where_money_button)
            },
          style =
            MaterialTheme.typography.labelLarge.copy(
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
            ),
        )
      }
    }

    if (!canUnlock && !isLoading) {
      Text(
        text = stringResource(R.string.insights_where_money_unlock),
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
        color = MutedText,
        modifier = Modifier.padding(start = 2.dp).testTag("where_did_money_unlock_hint"),
      )
    }

    AnimatedVisibility(
      visible = isLoading || summaryText.isNotBlank() || showEmptyPrompt,
      enter = fadeIn(tween(220)) + expandVertically(),
      exit = fadeOut(tween(150)) + shrinkVertically(),
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth().testTag("where_did_money_go_card"),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.75f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.insights_where_money_card_title),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
              ),
            color = Color(0xFFC3B5FF),
          )

          when {
            isLoading -> {
              val transition = rememberInfiniteTransition(label = "summary_shimmer")
              val alpha by
                transition.animateFloat(
                  initialValue = 0.3f,
                  targetValue = 0.85f,
                  animationSpec =
                    infiniteRepeatable(
                      animation = tween(650, easing = FastOutSlowInEasing),
                      repeatMode = RepeatMode.Reverse,
                    ),
                  label = "summary_alpha",
                )
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(4) { idx ->
                  Box(
                    modifier =
                      Modifier.fillMaxWidth(if (idx == 3) 0.75f else 1f)
                        .height(11.dp)
                        .graphicsLayer { this.alpha = alpha }
                        .clip(RoundedCornerShape(5.dp))
                        .background(BorderStrokeColor),
                  )
                }
              }
            }
            showEmptyPrompt -> {
              Text(
                text = stringResource(R.string.insights_where_money_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText,
              )
            }
            else -> {
              if (usedFallback) {
                Text(
                  text = stringResource(R.string.gemini_fallback_notice),
                  style =
                    MaterialTheme.typography.bodyMedium.copy(
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Medium,
                    ),
                  color = AmberWarning,
                  modifier = Modifier.testTag("where_did_money_go_fallback_notice"),
                )
              }
              Text(
                text = summaryText,
                style =
                  MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                  ),
                color = OnDarkText,
                modifier = Modifier.testTag("where_did_money_go_text"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SevenDaySpendChartCard(
  points: List<DaySpendPoint>,
  dailyBudget: Int,
  loggedDayCount: Int,
  indianFormatter: NumberFormat,
) {
  val highestSpentDay = remember(points) { points.maxOfOrNull { it.spend } ?: 0 }
  val scaleMax =
    remember(dailyBudget, highestSpentDay) {
      maxOf(dailyBudget, highestSpentDay, 1).toFloat()
    }

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("insights_7day_chart_card"),
    shape = RoundedCornerShape(20.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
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
          text = stringResource(R.string.insights_7day_title),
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
          text = stringResource(R.string.insights_budget_line_label, indianFormatter.format(dailyBudget)),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontFeatureSettings = "tnum",
            ),
          color = Color(0xFFC3B5FF),
        )
      }

      if (loggedDayCount < 2) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = FieldSurface,
          border = BorderStroke(1.dp, BorderStrokeColor),
          modifier = Modifier.fillMaxWidth().testTag("insights_7day_empty"),
        ) {
          Text(
            text = stringResource(R.string.insights_7day_empty),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = MutedText,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        val barProgress by
          animateFloatAsState(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            label = "bar_anim",
          )
        val plotHeightDp = 136f
        val headroomDp = 28f

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height((plotHeightDp + headroomDp).dp),
          ) {
            // Baseline and midpoint guide behind bars
            Canvas(
              modifier =
                Modifier.fillMaxWidth()
                  .height(plotHeightDp.dp)
                  .align(Alignment.BottomCenter),
            ) {
              drawLine(
                color = BorderStrokeColor.copy(alpha = 0.7f),
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 1.dp.toPx(),
              )
              drawLine(
                color = BorderStrokeColor.copy(alpha = 0.25f),
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 1.dp.toPx(),
              )
            }

            // Bars + amount labels directly above each bar that has spending
            Row(
              modifier = Modifier.fillMaxSize(),
              verticalAlignment = Alignment.Bottom,
            ) {
              points.forEach { point ->
                val isOver = point.spend > dailyBudget
                val barColor =
                  when {
                    point.spend > dailyBudget -> RoastError
                    point.spend > 0 -> NeonLime
                    point.isLogged -> NeonLime.copy(alpha = 0.45f)
                    else -> BorderStrokeColor.copy(alpha = 0.55f)
                  }
                val rawFraction = (point.spend.toFloat() / scaleMax).coerceIn(0f, 1f) * barProgress
                val barHeight =
                  if (point.spend > 0) {
                    (plotHeightDp * rawFraction).coerceAtLeast(8f).dp
                  } else {
                    4.dp
                  }

                Column(
                  modifier = Modifier.weight(1f).fillMaxHeight(),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Bottom,
                ) {
                  if (point.spend > 0) {
                    Text(
                      text = formatCompactRupees(point.spend),
                      style =
                        MaterialTheme.typography.labelMedium.copy(
                          fontFamily = FigtreeFontFamily,
                          fontSize = 10.sp,
                          fontWeight = FontWeight.Bold,
                          fontFeatureSettings = "tnum",
                        ),
                      color = if (isOver) RoastError else NeonLime,
                      maxLines = 1,
                      softWrap = false,
                      modifier =
                        Modifier.padding(bottom = 4.dp)
                          .testTag("insights_bar_amount_${point.dateKey}"),
                    )
                  }
                  Box(
                    modifier =
                      Modifier.width(22.dp)
                        .height(barHeight)
                        .clip(
                          RoundedCornerShape(
                            topStart = 6.dp,
                            topEnd = 6.dp,
                            bottomStart = 2.dp,
                            bottomEnd = 2.dp,
                          )
                        )
                        .background(barColor)
                        .testTag("insights_bar_${point.dateKey}"),
                  )
                }
              }
            }

            // Dashed daily budget line at its true proportional height
            Canvas(
              modifier =
                Modifier.fillMaxWidth()
                  .height(plotHeightDp.dp)
                  .align(Alignment.BottomCenter),
            ) {
              val budgetFraction = (dailyBudget.toFloat() / scaleMax).coerceIn(0f, 1f)
              val budgetY =
                (size.height * (1f - budgetFraction)).coerceIn(1.dp.toPx(), size.height - 1.dp.toPx())
              drawLine(
                color = Color(0xFFC3B5FF).copy(alpha = 0.92f),
                start = Offset(0f, budgetY),
                end = Offset(size.width, budgetY),
                strokeWidth = 1.75.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
              )
            }
          }

          Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { point ->
              Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = point.shortLabel,
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = FigtreeFontFamily,
                      fontSize = 11.sp,
                      fontWeight = if (point.shortLabel == "Today") FontWeight.Bold else FontWeight.Medium,
                    ),
                  color = if (point.shortLabel == "Today") NeonLime else MutedText,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CategoryDonutCard(
  expenses: List<TodayExpense>,
  selectedRange: DonutRange,
  onSelectRange: (DonutRange) -> Unit,
  indianFormatter: NumberFormat,
) {
  val total = remember(expenses) { expenses.sumOf { it.amount } }
  val slices =
    remember(expenses) {
      ExpenseCategory.entries
        .mapNotNull { category ->
          val sum = expenses.filter { it.category == category }.sumOf { it.amount }
          if (sum > 0) category to sum else null
        }
        .sortedByDescending { it.second }
    }

  val sweepAnim by
    animateFloatAsState(
      targetValue = if (slices.size >= 2 && total > 0) 1f else 0f,
      animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
      label = "donut_sweep",
    )

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("insights_donut_card"),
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
          text = stringResource(R.string.insights_donut_title),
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
          shape = RoundedCornerShape(10.dp),
          color = FieldSurface,
          border = BorderStroke(1.dp, BorderStrokeColor),
        ) {
          Row(modifier = Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            DonutRangePill(
              label = stringResource(R.string.insights_range_week),
              selected = selectedRange == DonutRange.WEEK,
              onClick = { onSelectRange(DonutRange.WEEK) },
              modifier = Modifier.testTag("donut_range_week"),
            )
            DonutRangePill(
              label = stringResource(R.string.insights_range_month),
              selected = selectedRange == DonutRange.MONTH,
              onClick = { onSelectRange(DonutRange.MONTH) },
              modifier = Modifier.testTag("donut_range_month"),
            )
          }
        }
      }

      if (total <= 0) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = FieldSurface,
          border = BorderStroke(1.dp, BorderStrokeColor),
          modifier = Modifier.fillMaxWidth().testTag("insights_donut_empty"),
        ) {
          Text(
            text =
              stringResource(
                if (selectedRange == DonutRange.WEEK) {
                  R.string.insights_donut_empty_week
                } else {
                  R.string.insights_donut_empty_month
                }
              ),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = MutedText,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else if (slices.size == 1) {
        val (onlyCategory, onlyAmount) = slices.first()
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = FieldSurface,
          border = BorderStroke(1.dp, onlyCategory.chartColor.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth().testTag("insights_donut_single_category"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(12.dp)
                    .clip(CircleShape)
                    .background(onlyCategory.chartColor),
              )
              Text(
                text = stringResource(onlyCategory.labelRes),
                style =
                  MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                color = OnDarkText,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = "₹${indianFormatter.format(onlyAmount)} · 100%",
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                  ),
                color = onlyCategory.chartColor,
              )
            }
            Text(
              text =
                stringResource(
                  R.string.insights_donut_single_category,
                  stringResource(onlyCategory.labelRes),
                ),
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp),
              color = MutedText,
            )
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          Box(
            modifier = Modifier.size(136.dp),
            contentAlignment = Alignment.Center,
          ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
              val strokeWidth = 20.dp.toPx()
              drawArc(
                color = BorderStrokeColor.copy(alpha = 0.35f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth),
              )

              var startAngle = -90f
              val gapDegrees = 4f
              val availableDegrees = 360f - gapDegrees * slices.size
              slices.forEach { (category, amount) ->
                val sliceSweep = (amount.toFloat() / total.toFloat()) * availableDegrees * sweepAnim
                drawArc(
                  color = category.chartColor,
                  startAngle = startAngle,
                  sweepAngle = sliceSweep,
                  useCenter = false,
                  style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
                startAngle += sliceSweep + gapDegrees
              }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = formatCompactRupees(total),
                style =
                  MaterialTheme.typography.titleMedium.copy(
                    fontFamily = UnboundedFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                  ),
                color = OnDarkText,
              )
              Text(
                text =
                  stringResource(
                    if (selectedRange == DonutRange.WEEK) {
                      R.string.insights_range_week
                    } else {
                      R.string.insights_range_month
                    }
                  ).uppercase(Locale.getDefault()),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                  ),
                color = MutedText,
              )
            }
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            slices.forEach { (category, amount) ->
              val pct = ((amount.toFloat() / total.toFloat()) * 100f).toInt().coerceAtLeast(1)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(10.dp)
                      .clip(CircleShape)
                      .background(category.chartColor),
                )
                Text(
                  text = stringResource(category.labelRes),
                  style =
                    MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = FigtreeFontFamily,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Medium,
                    ),
                  color = OnDarkText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                Text(
                  text = "₹${indianFormatter.format(amount)} · $pct%",
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = FigtreeFontFamily,
                      fontSize = 11.sp,
                      fontFeatureSettings = "tnum",
                    ),
                  color = MutedText,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DonutRangePill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(8.dp))
        .background(if (selected) NeonLime else Color.Transparent)
        .clickable(onClick = onClick)
        .padding(horizontal = 12.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontFamily = FigtreeFontFamily,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
        ),
      color = if (selected) OnNeonLime else MutedText,
    )
  }
}

@Composable
private fun HighlightDayCard(
  title: String,
  dayPoint: DaySpendPoint?,
  accentColor: Color,
  icon: ImageVector,
  indianFormatter: NumberFormat,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 10.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.4.sp,
            ),
          color = MutedText,
        )
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(16.dp),
        )
      }

      if (dayPoint == null) {
        Text(
          text = "—",
          style =
            MaterialTheme.typography.titleLarge.copy(
              fontFamily = UnboundedFontFamily,
              fontWeight = FontWeight.Bold,
            ),
          color = MutedText,
        )
        Text(
          text = stringResource(R.string.insights_need_two_days),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          color = MutedText,
        )
      } else {
        Text(
          text = "₹${indianFormatter.format(dayPoint.spend)}",
          style =
            MaterialTheme.typography.titleLarge.copy(
              fontFamily = UnboundedFontFamily,
              fontSize = 20.sp,
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = accentColor,
        )
        Text(
          text = dayPoint.displayDate,
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
            ),
          color = OnDarkText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun StreakCard(
  streakDays: Int,
  dailyBudget: Int,
  indianFormatter: NumberFormat,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("insights_streak_card"),
    shape = RoundedCornerShape(18.dp),
    color = CardSurface,
    border =
      BorderStroke(
        1.dp,
        if (streakDays > 0) NeonLime.copy(alpha = 0.45f) else BorderStrokeColor,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              if (streakDays > 0) NeonLime.copy(alpha = 0.14f) else FieldSurface
            )
            .border(
              1.dp,
              if (streakDays > 0) NeonLime.copy(alpha = 0.55f) else BorderStrokeColor,
              RoundedCornerShape(12.dp),
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.LocalFireDepartment,
          contentDescription = null,
          tint = if (streakDays > 0) NeonLime else MutedText,
          modifier = Modifier.size(22.dp),
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = stringResource(R.string.insights_streak_title),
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
          text =
            when (streakDays) {
              0 -> stringResource(R.string.insights_streak_empty)
              1 -> stringResource(R.string.insights_streak_days_one)
              else -> stringResource(R.string.insights_streak_days_many, streakDays)
            },
          style =
            if (streakDays > 0) {
              MaterialTheme.typography.titleLarge.copy(
                fontFamily = UnboundedFontFamily,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
              )
            } else {
              MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp)
            },
          color = if (streakDays > 0) NeonLime else MutedText,
        )
        if (streakDays > 0) {
          Text(
            text = stringResource(R.string.insights_streak_active, indianFormatter.format(dailyBudget)),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = MutedText,
          )
        }
      }
    }
  }
}

@Composable
private fun TopThreePlacesCard(
  places: List<PlaceSpendSummary>,
  indianFormatter: NumberFormat,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("insights_top_places_card"),
    shape = RoundedCornerShape(20.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(R.string.insights_top_places_title),
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.8.sp,
          ),
        color = MutedText,
      )

      if (places.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = FieldSurface,
          border = BorderStroke(1.dp, BorderStrokeColor),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = stringResource(R.string.insights_top_places_empty),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = MutedText,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        places.forEachIndexed { index, place ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(32.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(Color(0xFF281E5C))
                  .border(1.dp, PurpleGlow, RoundedCornerShape(10.dp)),
              contentAlignment = Alignment.Center,
            ) {
              if (index == 0) {
                Icon(
                  imageVector = Icons.Outlined.Storefront,
                  contentDescription = null,
                  tint = NeonLime,
                  modifier = Modifier.size(16.dp),
                )
              } else {
                Text(
                  text = "${index + 1}",
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = UnboundedFontFamily,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                    ),
                  color = Color(0xFFC3B5FF),
                )
              }
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = place.name,
                style =
                  MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                color = OnDarkText,
              )
              Text(
                text = stringResource(R.string.insights_place_count, place.count),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MutedText,
              )
            }

            Text(
              text = "₹${indianFormatter.format(place.totalAmount)}",
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontFeatureSettings = "tnum",
                ),
              color = OnDarkText,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RegretMeterCard(
  totalRegret: Int,
  totalWeeklySpend: Int,
  topRegretCategoryEntry: Map.Entry<ExpenseCategory, List<TodayExpense>>?,
  isLoadingInsight: Boolean,
  insightLine: String,
  indianFormatter: NumberFormat,
) {
  val animatedRegretTotal by
    animateIntAsState(
      targetValue = totalRegret,
      animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
      label = "regret_total_anim",
    )

  val regretFraction =
    if (totalWeeklySpend > 0) {
      (totalRegret.toFloat() / totalWeeklySpend.toFloat()).coerceIn(0f, 1f)
    } else {
      0f
    }
  val animatedMeterScale by
    animateFloatAsState(
      targetValue = regretFraction,
      animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
      label = "regret_meter_scale",
    )
  val meterPercent = (regretFraction * 100f).toInt()

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("regret_meter_card"),
    shape = RoundedCornerShape(20.dp),
    color = CardSurface,
    border =
      BorderStroke(
        1.dp,
        if (totalRegret > 0) RoastError.copy(alpha = 0.5f) else BorderStrokeColor,
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.regret_meter_title),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = if (totalRegret > 0) RoastError else MutedText,
        )

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFF281E5C),
          border = BorderStroke(1.dp, PurpleGlow),
        ) {
          Text(
            text = stringResource(R.string.regret_meter_this_week),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
              ),
            color = Color(0xFFC3B5FF),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "₹${indianFormatter.format(animatedRegretTotal)}",
          style =
            MaterialTheme.typography.displaySmall.copy(
              fontFamily = UnboundedFontFamily,
              fontSize = 32.sp,
              lineHeight = 38.sp,
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = if (totalRegret > 0) RoastError else NeonLime,
          modifier = Modifier.testTag("regret_total_amount"),
        )
        Text(
          text =
            if (totalWeeklySpend > 0) {
              stringResource(
                R.string.regret_share_of_spend,
                meterPercent,
                indianFormatter.format(totalWeeklySpend),
              )
            } else {
              stringResource(R.string.regret_total_label)
            },
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontSize = 12.sp,
              fontFeatureSettings = "tnum",
            ),
          color = MutedText,
        )
      }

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
                scaleX = animatedMeterScale
                transformOrigin = TransformOrigin(0f, 0.5f)
              }
              .clip(RoundedCornerShape(4.dp))
              .background(
                when {
                  regretFraction >= 0.4f -> RoastError
                  regretFraction > 0f -> AmberWarning
                  else -> NeonLime
                }
              ),
        )
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = FieldSurface,
        border = BorderStroke(1.dp, BorderStrokeColor),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          val topCat = topRegretCategoryEntry?.key
          val topCatAmount = topRegretCategoryEntry?.value?.sumOf { it.amount } ?: 0
          Box(
            modifier =
              Modifier.size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF281E5C))
                .border(1.dp, PurpleGlow, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = topCat?.icon ?: Icons.Outlined.SentimentDissatisfied,
              contentDescription = null,
              tint = Color(0xFFC3B5FF),
              modifier = Modifier.size(18.dp),
            )
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(R.string.regret_top_category_label),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 10.sp,
                  letterSpacing = 1.4.sp,
                ),
              color = MutedText,
            )
            Text(
              text =
                if (topCat != null) {
                  stringResource(topCat.labelRes)
                } else {
                  stringResource(R.string.regret_none_yet)
                },
              style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
              color = OnDarkText,
              modifier = Modifier.testTag("regret_top_category"),
            )
          }

          if (topCat != null) {
            Text(
              text = "₹${indianFormatter.format(topCatAmount)}",
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontFeatureSettings = "tnum",
                ),
              color = RoastError,
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF1A192D),
        border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth().testTag("regret_gemini_insight_box"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = NeonLime,
            modifier = Modifier.size(18.dp),
          )

          if (isLoadingInsight) {
            val pulseTransition = rememberInfiniteTransition(label = "insight_loading")
            val pulseAlpha by
              pulseTransition.animateFloat(
                initialValue = 0.35f,
                targetValue = 0.9f,
                animationSpec =
                  infiniteRepeatable(
                    animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                  ),
                label = "insight_pulse",
              )
            Box(
              modifier =
                Modifier.fillMaxWidth(0.85f)
                  .height(12.dp)
                  .graphicsLayer { alpha = pulseAlpha }
                  .clip(RoundedCornerShape(6.dp))
                  .background(BorderStrokeColor),
            )
          } else {
            Text(
              text =
                insightLine.ifBlank {
                  stringResource(R.string.regret_empty_insight)
                },
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  fontWeight = FontWeight.Medium,
                ),
              color = if (insightLine.isNotBlank()) OnDarkText else MutedText,
              modifier = Modifier.testTag("regret_insight_text"),
            )
          }
        }
      }
    }
  }
}

private fun buildLast7DaysSpend(
  expenses: List<TodayExpense>,
  loggedDaysByDate: Map<String, LoggedDaySummary>,
): List<DaySpendPoint> {
  val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  val shortDayFormat = SimpleDateFormat("EEE", Locale.getDefault())
  val displayFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())

  val weeklyTotalsByDate =
    expenses.groupBy { keyFormat.format(Date(it.timestampMillis)) }
      .mapValues { (_, list) -> list.sumOf { it.amount } }

  return (6 downTo 0).map { daysBack ->
    val cal =
      Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -daysBack)
      }
    val date = cal.time
    val key = keyFormat.format(date)
    val loggedSummary = loggedDaysByDate[key]
    val spend = loggedSummary?.spent ?: weeklyTotalsByDate[key] ?: 0
    val isLogged = loggedSummary != null || weeklyTotalsByDate.containsKey(key)
    DaySpendPoint(
      dateKey = key,
      shortLabel = if (daysBack == 0) "Today" else shortDayFormat.format(date),
      displayDate = displayFormat.format(date),
      spend = spend,
      isLogged = isLogged,
    )
  }
}

private fun buildActiveDayTotals(expenses: List<TodayExpense>): List<DaySpendPoint> {
  val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  val shortDayFormat = SimpleDateFormat("EEE", Locale.getDefault())
  val displayFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())

  return expenses
    .groupBy { keyFormat.format(Date(it.timestampMillis)) }
    .map { (key, list) ->
      val sampleDate = Date(list.first().timestampMillis)
      DaySpendPoint(
        dateKey = key,
        shortLabel = shortDayFormat.format(sampleDate),
        displayDate = displayFormat.format(sampleDate),
        spend = list.sumOf { it.amount },
        isLogged = true,
      )
    }
}

private fun buildComparisonDaysFromSummaries(
  summaries: Collection<LoggedDaySummary>,
): List<DaySpendPoint> {
  val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  val shortDayFormat = SimpleDateFormat("EEE", Locale.getDefault())
  val displayFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())

  return summaries.mapNotNull { summary ->
    val parsedDate = runCatching { keyFormat.parse(summary.dateKey) }.getOrNull() ?: return@mapNotNull null
    DaySpendPoint(
      dateKey = summary.dateKey,
      shortLabel = shortDayFormat.format(parsedDate),
      displayDate = displayFormat.format(parsedDate),
      spend = summary.spent,
      isLogged = true,
    )
  }
}

private fun formatCompactRupees(amount: Int): String {
  return when {
    amount >= 100000 -> String.format(Locale.US, "₹%.1fL", amount / 100000f)
    amount >= 1000 -> {
      val k = amount / 1000f
      if (amount % 1000 == 0) "₹${amount / 1000}k" else String.format(Locale.US, "₹%.1fk", k)
    }
    else -> "₹$amount"
  }
}
