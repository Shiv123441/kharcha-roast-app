package com.example.ui.home

import android.graphics.BlurMaskFilter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CallMade
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SouthEast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.ripple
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.AppPreferencesRepository
import com.example.data.DayDotStatus
import com.example.data.ExpenseCategory
import com.example.data.FourteenDayDot
import com.example.data.LoggedDaySummary
import com.example.data.OwedEntry
import com.example.data.QuickExpenseChip
import com.example.data.ResolvedSubscription
import com.example.data.RoastVerdict
import com.example.data.TodayExpense
import com.example.data.WorthItRating
import com.example.data.computeStreakAndDots
import com.example.services.SmsParserUiState
import com.example.services.SmsParserViewModel
import com.example.services.SmsTransactionType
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
import com.example.ui.theme.UnboundedFontFamily
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay

private data class QuickAddPreset(
  val nameRes: Int,
  val amount: Int,
  val category: ExpenseCategory,
)

private val QuickAddPresets =
  listOf(
    QuickAddPreset(R.string.quick_coffee, 250, ExpenseCategory.FOOD),
    QuickAddPreset(R.string.quick_blinkit, 600, ExpenseCategory.SHOPPING),
    QuickAddPreset(R.string.quick_zepto, 400, ExpenseCategory.SHOPPING),
    QuickAddPreset(R.string.quick_swiggy, 500, ExpenseCategory.FOOD),
    QuickAddPreset(R.string.quick_cab, 200, ExpenseCategory.TRANSPORT),
  )

private enum class AddSheetMode {
  SPENT,
  SENT_TO_SOMEONE,
  PASTE_SMS,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TodayScreen(
  introConfig: IntroConfig,
  expenses: List<TodayExpense>,
  expenseHistory: List<TodayExpense> = expenses,
  roastVerdicts: List<RoastVerdict> = emptyList(),
  owedToMe: List<OwedEntry>,
  recentRecipients: List<String>,
  recoveredToday: Int,
  upcomingRenewals: List<ResolvedSubscription> = emptyList(),
  quickChipAmounts: Map<String, Int> = emptyMap(),
  customQuickChips: List<QuickExpenseChip> = emptyList(),
  onOpenSetup: () -> Unit = {},
  onOpenRoast: () -> Unit = {},
  onAddExpense: (name: String, amount: Int, category: ExpenseCategory) -> Unit,
  onQuickAddExpense: (name: String, amount: Int, category: ExpenseCategory) -> TodayExpense? = { n, a, c ->
    onAddExpense(n, a, c)
    null
  },
  onUpdateQuickChipAmount: (name: String, newAmount: Int, category: ExpenseCategory) -> Unit = { _, _, _ -> },
  onAddExpensesBatch: (List<AppPreferencesRepository.NewExpenseInput>) -> Unit = {},
  onAddSentMoney: (personName: String, amount: Int, isLent: Boolean) -> Unit,
  onRateExpense: (id: String, rating: WorthItRating) -> Unit,
  onMarkOwedPaidBack: (id: String) -> Unit,
  onDeleteExpense: (id: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
  val dayOfMonth = remember { Calendar.getInstance().get(Calendar.DAY_OF_MONTH) }
  val daysInMonth = remember { Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH) }

  val dailyBudget = introConfig.dailyBudget
  val totalSpent = remember(expenses) { expenses.sumOf { it.amount } }
  val remainingTarget = dailyBudget - totalSpent + recoveredToday

  val animatedRemaining by
    animateIntAsState(
      targetValue = remainingTarget,
      animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
      label = "today_remaining_count",
    )
  val animatedSpent by
    animateIntAsState(
      targetValue = totalSpent,
      animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
      label = "today_spent_count",
    )

  val rawFraction =
    if (dailyBudget > 0) remainingTarget.toFloat() / dailyBudget.toFloat() else 0f
  val isOverBudget = remainingTarget < 0
  val targetBarScale = if (isOverBudget) 1f else rawFraction.coerceIn(0f, 1f)
  val animatedBarScale by
    animateFloatAsState(
      targetValue = targetBarScale,
      animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
      label = "today_budget_bar_scale",
    )

  val budgetStatusColor by
    animateColorAsState(
      targetValue =
        when {
          isOverBudget -> RoastError
          rawFraction <= 0.60f -> AmberWarning
          else -> NeonLime
        },
      animationSpec = tween(durationMillis = 280),
      label = "today_budget_status_color",
    )

  val monthlyFormatted = indianFormatter.format(introConfig.monthlyIncome)
  val remainingText =
    if (animatedRemaining < 0) {
      "-₹${indianFormatter.format(-animatedRemaining)}"
    } else {
      "₹${indianFormatter.format(animatedRemaining)}"
    }

  var showAddSheet by rememberSaveable { mutableStateOf(false) }
  var undoToastExpense by remember { mutableStateOf<TodayExpense?>(null) }
  var editingQuickChip by remember { mutableStateOf<QuickExpenseChip?>(null) }

  LaunchedEffect(undoToastExpense?.id) {
    if (undoToastExpense != null) {
      delay(4000L)
      undoToastExpense = null
    }
  }

  val builtInChips =
    QuickAddPresets.map { preset ->
      val label = stringResource(preset.nameRes)
      val effectiveAmount = quickChipAmounts[label.lowercase()] ?: preset.amount
      QuickExpenseChip(name = label, amount = effectiveAmount, category = preset.category)
    }
  val resolvedCustomChips =
    remember(customQuickChips, quickChipAmounts) {
      customQuickChips.map { chip ->
        val override = quickChipAmounts[chip.name.lowercase()]
        if (override != null) chip.copy(amount = override) else chip
      }
    }
  val allQuickChips =
    remember(builtInChips, resolvedCustomChips) { builtInChips + resolvedCustomChips }

  val streakResult =
    remember(expenseHistory, roastVerdicts, dailyBudget) {
      computeStreakAndDots(
        expenseHistory = expenseHistory,
        verdicts = roastVerdicts,
        dailyBudget = dailyBudget,
      )
    }
  val yesterdayKey = remember {
    val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
  }
  val yesterdaySummary = streakResult.loggedDaysByDate[yesterdayKey]
  val lastSevenDaysDots = remember(streakResult) { streakResult.dots.takeLast(7) }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "header") {
        Text(
          text = stringResource(R.string.nav_today),
          style = MaterialTheme.typography.headlineMedium,
          color = OnDarkText,
          modifier = Modifier.padding(bottom = 4.dp).testTag("today_screen_title"),
        )
      }

      if (upcomingRenewals.isNotEmpty()) {
        item(key = "upcoming_renewal_banner") {
          UpcomingRenewalAmberBanner(
            upcomingRenewals = upcomingRenewals,
            indianFormatter = indianFormatter,
            onClick = onOpenSetup,
          )
        }
      }

      item(key = "budget_card") {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("today_budget_card"),
          shape = RoundedCornerShape(20.dp),
          color = CardSurface,
          border =
            BorderStroke(
              1.dp,
              if (isOverBudget) RoastError.copy(alpha = 0.55f) else BorderStrokeColor,
            ),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text =
                  stringResource(
                    if (isOverBudget) R.string.today_over_budget else R.string.today_left_to_spend
                  ),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.8.sp,
                  ),
                color = if (isOverBudget) RoastError else MutedText,
              )

              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF281E5C),
                border = BorderStroke(1.dp, PurpleGlow),
              ) {
                Text(
                  text = stringResource(R.string.today_day_of_month, dayOfMonth, daysInMonth),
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

            Text(
              text = remainingText,
              style =
                MaterialTheme.typography.displaySmall.copy(
                  fontFamily = UnboundedFontFamily,
                  fontSize = 32.sp,
                  lineHeight = 38.sp,
                  fontWeight = FontWeight.Bold,
                  fontFeatureSettings = "tnum",
                ),
              color = budgetStatusColor,
              modifier = Modifier.testTag("today_daily_budget_amount"),
            )

            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(BorderStrokeColor)
                  .testTag("today_budget_bar"),
            ) {
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .graphicsLayer {
                      scaleX = animatedBarScale
                      transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .clip(RoundedCornerShape(3.dp))
                    .background(budgetStatusColor),
              )
            }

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
                    letterSpacing = 1.5.sp,
                  ),
                color = MutedText,
              )
              Text(
                text = "₹${indianFormatter.format(animatedSpent)}",
                style =
                  MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                  ),
                color = RoastError,
                modifier = Modifier.testTag("today_spent_amount"),
              )
            }

            Text(
              text =
                if (introConfig.isCustomIncome) {
                  stringResource(R.string.today_subtitle_custom, monthlyFormatted)
                } else {
                  stringResource(R.string.today_subtitle_example)
                },
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
              color = MutedText,
              modifier = Modifier.testTag("today_income_source_label"),
            )

            if (introConfig.smartBudgetMode && introConfig.monthlySubscriptionsTotal > 0) {
              Text(
                text =
                  stringResource(
                    R.string.today_smart_subs_note,
                    indianFormatter.format(introConfig.monthlySubscriptionsTotal),
                  ),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 11.sp,
                    fontFeatureSettings = "tnum",
                  ),
                color = NeonLime.copy(alpha = 0.85f),
                modifier = Modifier.testTag("today_smart_subs_note"),
              )
            }
          }
        }
      }

      // Quick-add chip row directly under budget card
      item(key = "today_quick_add_chips") {
        LazyRow(
          modifier = Modifier.fillMaxWidth().testTag("today_quick_add_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(items = allQuickChips, key = { it.name.lowercase() }) { chip ->
            Surface(
              shape = RoundedCornerShape(50),
              color = FieldSurface,
              border = BorderStroke(1.dp, BorderStrokeColor),
              modifier =
                Modifier.heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(50))
                  .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = NeonLime),
                    onClick = {
                      val added = onQuickAddExpense(chip.name, chip.amount, chip.category)
                      if (added != null) {
                        undoToastExpense = added
                      }
                    },
                    onLongClick = { editingQuickChip = chip },
                  )
                  .testTag("today_quick_chip_${chip.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Text(
                  text = chip.name,
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = FigtreeFontFamily,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                    ),
                  color = OnDarkText,
                )
                Text(
                  text = "₹${indianFormatter.format(chip.amount)}",
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = FigtreeFontFamily,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      fontFeatureSettings = "tnum",
                    ),
                  color = NeonLime,
                )
              }
            }
          }
        }
      }

      if (owedToMe.isNotEmpty()) {
        item(key = "owed_to_me_card") {
          OwedToMeCard(
            owedEntries = owedToMe,
            indianFormatter = indianFormatter,
            onGotItBack = onMarkOwedPaidBack,
            modifier =
              Modifier.animateItem(
                fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                placementSpec =
                  spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow,
                  ),
              ),
          )
        }
      }

      // Small Yesterday card above transactions (tapping opens Roast tab)
      item(key = "yesterday_summary_card") {
        YesterdaySummaryCard(
          yesterdaySummary = yesterdaySummary,
          dailyBudget = dailyBudget,
          indianFormatter = indianFormatter,
          onClick = onOpenRoast,
        )
      }

      // Mini 7-day bar strip between the card and transactions
      item(key = "mini_seven_day_strip") {
        MiniSevenDayBarStrip(
          dots = lastSevenDaysDots,
          loggedDaysByDate = streakResult.loggedDaysByDate,
          dailyBudget = dailyBudget,
          indianFormatter = indianFormatter,
        )
      }

      item(key = "transactions_header") {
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
          modifier = Modifier.padding(top = 6.dp, start = 2.dp),
        )
      }

      if (expenses.isEmpty()) {
        item(key = "empty_transactions") {
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("today_empty_transactions"),
            shape = RoundedCornerShape(16.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, BorderStrokeColor),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(R.string.scene5_empty_transactions),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = OnDarkText,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = stringResource(R.string.today_empty_hint),
                  style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                  color = MutedText,
                  modifier = Modifier.weight(1f),
                )
                Icon(
                  imageVector = Icons.Outlined.SouthEast,
                  contentDescription = null,
                  tint = NeonLime,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
      } else {
        items(items = expenses, key = { it.id }) { expense ->
          val dismissState =
            rememberSwipeToDismissBoxState(
              confirmValueChange = { value ->
                if (value == SwipeToDismissBoxValue.EndToStart) {
                  onDeleteExpense(expense.id)
                  true
                } else {
                  false
                }
              }
            )

          SwipeToDismissBox(
            state = dismissState,
            enableDismissFromStartToEnd = false,
            enableDismissFromEndToStart = true,
            modifier =
              Modifier.animateItem(
                fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                placementSpec =
                  spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow,
                  ),
              ),
            backgroundContent = {
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(RoastError.copy(alpha = 0.2f))
                    .border(1.dp, RoastError.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd,
              ) {
                Icon(
                  imageVector = Icons.Outlined.Delete,
                  contentDescription = stringResource(R.string.delete_expense_cd),
                  tint = RoastError,
                )
              }
            },
          ) {
            TodayExpenseRow(
              expense = expense,
              formattedAmount = indianFormatter.format(expense.amount),
              formattedTime = timeFormatter.format(Date(expense.timestampMillis)),
              onRate = { rating -> onRateExpense(expense.id, rating) },
            )
          }
        }
      }
    }

    // Small "Added" toast with Undo button next to floating + button
    AnimatedVisibility(
      visible = undoToastExpense != null,
      enter = slideInVertically { it } + fadeIn(tween(180)),
      exit = slideOutVertically { it } + fadeOut(tween(160)),
      modifier =
        Modifier.align(Alignment.BottomStart)
          .padding(start = 20.dp, end = 92.dp, bottom = 22.dp),
    ) {
      undoToastExpense?.let { added ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = CardSurface,
          border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.7f)),
          shadowElevation = 6.dp,
          modifier = Modifier.testTag("today_quick_add_undo_toast"),
        ) {
          Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text =
                stringResource(
                  R.string.today_quick_chip_added,
                  added.name,
                  indianFormatter.format(added.amount),
                ),
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  fontFeatureSettings = "tnum",
                ),
              color = OnDarkText,
              modifier = Modifier.weight(1f, fill = false),
            )
            TextButton(
              onClick = {
                onDeleteExpense(added.id)
                undoToastExpense = null
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("today_quick_add_undo_button"),
            ) {
              Text(
                text = stringResource(R.string.today_undo),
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

    // Floating round 60dp lime "+" button with glow above tab bar
    Box(
      modifier =
        Modifier.align(Alignment.BottomEnd)
          .padding(end = 20.dp, bottom = 16.dp),
    ) {
      val fabInteraction = remember { MutableInteractionSource() }
      Surface(
        onClick = { showAddSheet = true },
        interactionSource = fabInteraction,
        shape = CircleShape,
        color = NeonLime,
        contentColor = OnNeonLime,
        modifier =
          Modifier.size(60.dp)
            .drawBehind {
              drawIntoCanvas { canvas ->
                val glowPaint = Paint().apply { color = NeonLime.copy(alpha = 0.45f) }
                glowPaint.asFrameworkPaint().maskFilter =
                  BlurMaskFilter(16.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                canvas.drawCircle(
                  center = center,
                  radius = size.minDimension * 0.52f,
                  paint = glowPaint,
                )
              }
            }
            .testTag("today_add_fab"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = stringResource(R.string.today_add_expense_cd),
            tint = OnNeonLime,
            modifier = Modifier.size(28.dp),
          )
        }
      }
    }
  }

  editingQuickChip?.let { chipToEdit ->
    EditQuickChipAmountDialog(
      chip = chipToEdit,
      onDismiss = { editingQuickChip = null },
      onSave = { newAmount ->
        onUpdateQuickChipAmount(chipToEdit.name, newAmount, chipToEdit.category)
        editingQuickChip = null
      },
    )
  }

  if (showAddSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val smsParserViewModel: SmsParserViewModel = viewModel()
    val smsUiState by smsParserViewModel.uiState.collectAsStateWithLifecycle()

    ModalBottomSheet(
      onDismissRequest = { showAddSheet = false },
      sheetState = sheetState,
      containerColor = CardSurface,
      contentColor = OnDarkText,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
      AddExpenseSheetContent(
        recentRecipients = recentRecipients,
        smsUiState = smsUiState,
        onExtractSms = smsParserViewModel::parseSms,
        onEditSmsSource = smsParserViewModel::resetToInput,
        onToggleSmsItemSelection = smsParserViewModel::toggleItemSelection,
        onUpdateSmsMerchant = smsParserViewModel::updateItemMerchant,
        onUpdateSmsAmount = smsParserViewModel::updateItemAmount,
        onUpdateSmsCategory = smsParserViewModel::updateItemCategory,
        onUpdateSmsDate = smsParserViewModel::updateItemDate,
        onToggleSmsType = smsParserViewModel::toggleItemType,
        onSaveParsedSms = { selected ->
          val batch =
            selected.mapNotNull { item ->
              val amt = item.parsedAmount ?: return@mapNotNull null
              AppPreferencesRepository.NewExpenseInput(
                name = item.merchant.trim(),
                amount = amt,
                category = item.category,
                isUpiPerson = item.type == SmsTransactionType.UPI_PERSON,
              )
            }
          onAddExpensesBatch(batch)
          smsParserViewModel.resetToInput()
          showAddSheet = false
        },
        onSaveExpense = { name, amount, category ->
          onAddExpense(name, amount, category)
          showAddSheet = false
        },
        onSaveSentMoney = { personName, amount, isLent ->
          onAddSentMoney(personName, amount, isLent)
          showAddSheet = false
        },
      )
    }
  }
}

@Composable
private fun UpcomingRenewalAmberBanner(
  upcomingRenewals: List<ResolvedSubscription>,
  indianFormatter: NumberFormat,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val first = upcomingRenewals.first()
  val formattedAmount = indianFormatter.format(first.item.amount)
  val headline =
    when (first.daysUntilRenewal) {
      0 -> stringResource(R.string.today_renewal_today, first.item.name, formattedAmount)
      1 -> stringResource(R.string.today_renewal_tomorrow, first.item.name, formattedAmount)
      else ->
        stringResource(
          R.string.today_renewal_in_days,
          first.item.name,
          formattedAmount,
          first.daysUntilRenewal,
        )
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = AmberWarning.copy(alpha = 0.13f),
    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.65f)),
    modifier = modifier.fillMaxWidth().testTag("today_upcoming_renewal_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.NotificationsActive,
        contentDescription = null,
        tint = AmberWarning,
        modifier = Modifier.size(18.dp),
      )

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = headline,
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = AmberWarning,
        )
        if (upcomingRenewals.size > 1) {
          Text(
            text = stringResource(R.string.today_renewal_more, upcomingRenewals.size - 1),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = OnDarkText.copy(alpha = 0.78f),
          )
        }
      }
    }
  }
}

@Composable
private fun OwedToMeCard(
  owedEntries: List<OwedEntry>,
  indianFormatter: NumberFormat,
  onGotItBack: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val totalOwed = remember(owedEntries) { owedEntries.sumOf { it.amount } }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("owed_to_me_card"),
    shape = RoundedCornerShape(20.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.7f)),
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
          text = stringResource(R.string.owed_to_me_title),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = Color(0xFFC3B5FF),
        )

        Text(
          text = "₹${indianFormatter.format(totalOwed)}",
          style =
            MaterialTheme.typography.titleMedium.copy(
              fontFamily = UnboundedFontFamily,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = NeonLime,
          modifier = Modifier.testTag("owed_total_amount"),
        )
      }

      owedEntries.forEachIndexed { index, entry ->
        if (index > 0) {
          HorizontalDivider(thickness = 1.dp, color = BorderStrokeColor)
        }

        val daysAgo = remember(entry.timestampMillis) { computeCalendarDaysAgo(entry.timestampMillis) }
        val daysLabel =
          when {
            daysAgo <= 0 -> stringResource(R.string.owed_today)
            daysAgo == 1 -> stringResource(R.string.owed_one_day_ago)
            else -> stringResource(R.string.owed_days_ago, daysAgo)
          }

        Row(
          modifier = Modifier.fillMaxWidth().testTag("owed_row_${entry.id}"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF281E5C))
                .border(1.dp, PurpleGlow, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.Person,
              contentDescription = null,
              tint = Color(0xFFC3B5FF),
              modifier = Modifier.size(19.dp),
            )
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = entry.personName,
                style =
                  MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                color = OnDarkText,
              )
              UpiTagPill()
            }
            Text(
              text = "₹${indianFormatter.format(entry.amount)} · $daysLabel",
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 12.sp,
                  fontFeatureSettings = "tnum",
                ),
              color = MutedText,
            )
          }

          Surface(
            onClick = { onGotItBack(entry.id) },
            shape = RoundedCornerShape(50),
            color = NeonLime.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.7f)),
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag("got_it_back_${entry.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = NeonLime,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = stringResource(R.string.owed_got_it_back),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                color = NeonLime,
              )
            }
          }
        }
      }
    }
  }
}

private fun computeCalendarDaysAgo(timestampMillis: Long): Int {
  val nowCal =
    Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
  val thenCal =
    Calendar.getInstance().apply {
      timeInMillis = timestampMillis
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
  val diffMillis = (nowCal.timeInMillis - thenCal.timeInMillis).coerceAtLeast(0L)
  return TimeUnit.MILLISECONDS.toDays(diffMillis).toInt()
}

@Composable
private fun UpiTagPill(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(6.dp),
    color = Color(0xFF281E5C),
    border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.85f)),
  ) {
    Text(
      text = stringResource(R.string.upi_tag),
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontFamily = FigtreeFontFamily,
          fontSize = 9.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.8.sp,
        ),
      color = Color(0xFFC3B5FF),
      modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
    )
  }
}

@Composable
private fun TodayExpenseRow(
  expense: TodayExpense,
  formattedAmount: String,
  formattedTime: String,
  onRate: (WorthItRating) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("today_expense_row_${expense.id}"),
    shape = RoundedCornerShape(14.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(Color(0xFF281E5C))
              .border(1.dp, PurpleGlow, RoundedCornerShape(10.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector =
              if (expense.isUpiPerson) Icons.AutoMirrored.Outlined.CallMade else expense.category.icon,
            contentDescription = null,
            tint = Color(0xFFC3B5FF),
            modifier = Modifier.size(20.dp),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = expense.name,
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                ),
              color = OnDarkText,
            )
            if (expense.isUpiPerson) {
              UpiTagPill(modifier = Modifier.testTag("upi_tag_${expense.id}"))
            }
          }
          Text(
            text = formattedTime,
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 12.sp,
              ),
            color = MutedText,
          )
        }

        Text(
          text = "-₹$formattedAmount",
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

      AnimatedContent(
        targetState = expense.worthItRating,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
        label = "worth_it_rating_${expense.id}",
      ) { rating ->
        if (rating == null) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 50.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = stringResource(R.string.worth_it_prompt),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 11.sp,
                ),
              color = MutedText,
            )

            Surface(
              onClick = { onRate(WorthItRating.WORTH_IT) },
              shape = RoundedCornerShape(50),
              color = NeonLime.copy(alpha = 0.12f),
              border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.5f)),
              modifier = Modifier.testTag("worth_it_${expense.id}"),
            ) {
              Text(
                text = stringResource(R.string.worth_it_yes),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                color = NeonLime,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }

            Surface(
              onClick = { onRate(WorthItRating.REGRET) },
              shape = RoundedCornerShape(50),
              color = RoastError.copy(alpha = 0.12f),
              border = BorderStroke(1.dp, RoastError.copy(alpha = 0.5f)),
              modifier = Modifier.testTag("regret_${expense.id}"),
            ) {
              Text(
                text = stringResource(R.string.worth_it_no),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                color = RoastError,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        } else {
          val isWorthIt = rating == WorthItRating.WORTH_IT
          val pillColor = if (isWorthIt) NeonLime else RoastError
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 50.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              onClick = {
                onRate(if (isWorthIt) WorthItRating.REGRET else WorthItRating.WORTH_IT)
              },
              shape = RoundedCornerShape(50),
              color = pillColor.copy(alpha = 0.12f),
              border = BorderStroke(1.dp, pillColor.copy(alpha = 0.4f)),
              modifier = Modifier.testTag("worth_it_saved_${expense.id}"),
            ) {
              Text(
                text =
                  stringResource(
                    if (isWorthIt) R.string.worth_it_saved_yes else R.string.worth_it_saved_no
                  ),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                color = pillColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun AddExpenseSheetContent(
  recentRecipients: List<String>,
  smsUiState: SmsParserUiState,
  onExtractSms: (String) -> Unit,
  onEditSmsSource: () -> Unit,
  onToggleSmsItemSelection: (String) -> Unit,
  onUpdateSmsMerchant: (String, String) -> Unit,
  onUpdateSmsAmount: (String, String) -> Unit,
  onUpdateSmsCategory: (String, ExpenseCategory) -> Unit,
  onUpdateSmsDate: (String, String) -> Unit,
  onToggleSmsType: (String) -> Unit,
  onSaveParsedSms: (List<com.example.services.ParsedSmsTransaction>) -> Unit,
  onSaveExpense: (name: String, amount: Int, category: ExpenseCategory) -> Unit,
  onSaveSentMoney: (personName: String, amount: Int, isLent: Boolean) -> Unit,
) {
  val focusManager = LocalFocusManager.current
  val amountFocusRequester = remember { FocusRequester() }

  var mode by rememberSaveable { mutableStateOf(AddSheetMode.SPENT) }
  var amountText by rememberSaveable { mutableStateOf("") }
  var nameText by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf(ExpenseCategory.FOOD) }
  var personNameText by rememberSaveable { mutableStateOf("") }
  var isLentChoice by rememberSaveable { mutableStateOf(false) }

  var amountError by remember { mutableStateOf(false) }
  var personError by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    if (mode == AddSheetMode.SPENT) {
      delay(100L)
      runCatching { amountFocusRequester.requestFocus() }
    }
  }

  val fallbackCategoryName = stringResource(selectedCategory.labelRes)

  fun submit() {
    val parsedAmount = amountText.toIntOrNull()
    val hasValidAmount = parsedAmount != null && parsedAmount > 0
    if (mode == AddSheetMode.SPENT) {
      if (!hasValidAmount) {
        amountError = true
        return
      }
      focusManager.clearFocus()
      val finalName = nameText.trim().ifEmpty { fallbackCategoryName }
      onSaveExpense(finalName, parsedAmount!!, selectedCategory)
    } else if (mode == AddSheetMode.SENT_TO_SOMEONE) {
      val cleanPerson = personNameText.trim()
      val hasValidPerson = cleanPerson.isNotEmpty()
      amountError = !hasValidAmount
      personError = !hasValidPerson
      if (!hasValidAmount || !hasValidPerson) return
      focusManager.clearFocus()
      onSaveSentMoney(cleanPerson, parsedAmount!!, isLentChoice)
    }
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .imePadding()
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Mode toggle at the top: "Spent" | "Sent to someone" | "Paste SMS"
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = FieldSurface,
      border = BorderStroke(1.dp, BorderStrokeColor),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        SheetModeToggleButton(
          label = stringResource(R.string.sheet_mode_spent),
          selected = mode == AddSheetMode.SPENT,
          onClick = {
            mode = AddSheetMode.SPENT
            personError = false
          },
          modifier = Modifier.weight(0.8f).testTag("sheet_mode_spent"),
        )
        SheetModeToggleButton(
          label = stringResource(R.string.sheet_mode_sent),
          selected = mode == AddSheetMode.SENT_TO_SOMEONE,
          onClick = { mode = AddSheetMode.SENT_TO_SOMEONE },
          modifier = Modifier.weight(1.35f).testTag("sheet_mode_sent"),
        )
        SheetModeToggleButton(
          label = stringResource(R.string.sheet_mode_paste_sms),
          selected = mode == AddSheetMode.PASTE_SMS,
          onClick = { mode = AddSheetMode.PASTE_SMS },
          modifier = Modifier.weight(1.0f).testTag("sheet_mode_paste_sms"),
        )
      }
    }

    AnimatedContent(
      targetState = mode,
      transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
      label = "add_sheet_mode_transition",
    ) { currentMode ->
      when (currentMode) {
        AddSheetMode.SPENT -> {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          AmountInputBlock(
            amountText = amountText,
            amountError = amountError,
            focusRequester = amountFocusRequester,
            onAmountChanged = {
              amountText = it
              amountError = false
            },
          )

          // Quick-add chips under the amount
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = stringResource(R.string.sheet_quick_add_label),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 11.sp,
                  letterSpacing = 1.6.sp,
                ),
              color = MutedText,
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(QuickAddPresets) { preset ->
                val presetName = stringResource(preset.nameRes)
                val isMatched =
                  nameText.equals(presetName, ignoreCase = true) &&
                    amountText == preset.amount.toString()

                Surface(
                  shape = RoundedCornerShape(50),
                  color = if (isMatched) NeonLime.copy(alpha = 0.16f) else FieldSurface,
                  border =
                    BorderStroke(
                      1.dp,
                      if (isMatched) NeonLime else BorderStrokeColor,
                    ),
                  modifier =
                    Modifier.clip(RoundedCornerShape(50))
                      .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = NeonLime),
                      ) {
                        amountText = preset.amount.toString()
                        nameText = presetName
                        selectedCategory = preset.category
                        amountError = false
                      }
                      .testTag("quick_add_${presetName.lowercase()}"),
                ) {
                  Text(
                    text = "$presetName ₹${preset.amount}",
                    style =
                      MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FigtreeFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                      ),
                    color = if (isMatched) NeonLime else OnDarkText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }
              }
            }
          }

          SheetTextField(
            value = nameText,
            onValueChange = { nameText = it },
            label = stringResource(R.string.sheet_name_label),
            placeholder = stringResource(R.string.sheet_name_placeholder),
            isError = false,
            imeAction = ImeAction.Done,
            onDone = { focusManager.clearFocus() },
            testTag = "sheet_name_input",
          )

          // Category chips
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = stringResource(R.string.sheet_category_label),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 11.sp,
                  letterSpacing = 1.6.sp,
                ),
              color = MutedText,
            )

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ExpenseCategory.entries.forEach { category ->
                val isSelected = category == selectedCategory
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (isSelected) NeonLime.copy(alpha = 0.16f) else FieldSurface,
                  border =
                    BorderStroke(
                      1.dp,
                      if (isSelected) NeonLime else BorderStrokeColor,
                    ),
                  modifier =
                    Modifier.clip(RoundedCornerShape(12.dp))
                      .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = NeonLime),
                      ) {
                        selectedCategory = category
                      }
                      .testTag("category_chip_${category.name.lowercase()}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = category.icon,
                      contentDescription = null,
                      tint = if (isSelected) NeonLime else MutedText,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = stringResource(category.labelRes),
                      style =
                        MaterialTheme.typography.labelMedium.copy(
                          fontFamily = FigtreeFontFamily,
                          fontSize = 12.sp,
                          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                      color = if (isSelected) NeonLime else OnDarkText,
                    )
                  }
                }
              }
            }
          }
        }
        }
        AddSheetMode.SENT_TO_SOMEONE -> {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          // Person's name + error + previous people chips
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SheetTextField(
              value = personNameText,
              onValueChange = {
                personNameText = it
                personError = false
              },
              label = stringResource(R.string.sheet_person_label),
              placeholder = stringResource(R.string.sheet_person_placeholder),
              isError = personError,
              imeAction = ImeAction.Next,
              onDone = { focusManager.clearFocus() },
              testTag = "sheet_person_input",
            )

            androidx.compose.animation.AnimatedVisibility(
              visible = personError,
              enter = fadeIn(),
              exit = fadeOut(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 4.dp).testTag("sheet_person_error"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.ErrorOutline,
                  contentDescription = null,
                  tint = RoastError,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = stringResource(R.string.sheet_person_error),
                  style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                  color = RoastError,
                )
              }
            }
          }

          if (recentRecipients.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = stringResource(R.string.sheet_recent_people_label),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.6.sp,
                  ),
                color = MutedText,
              )

              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentRecipients) { recipient ->
                  val isMatched = personNameText.trim().equals(recipient, ignoreCase = true)
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isMatched) NeonLime.copy(alpha = 0.16f) else FieldSurface,
                    border =
                      BorderStroke(
                        1.dp,
                        if (isMatched) NeonLime else BorderStrokeColor,
                      ),
                    modifier =
                      Modifier.clip(RoundedCornerShape(50))
                        .clickable(
                          interactionSource = remember { MutableInteractionSource() },
                          indication = ripple(color = NeonLime),
                        ) {
                          personNameText = recipient
                          personError = false
                        }
                        .testTag("recent_person_${recipient.lowercase()}"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = if (isMatched) NeonLime else Color(0xFFC3B5FF),
                        modifier = Modifier.size(15.dp),
                      )
                      Text(
                        text = recipient,
                        style =
                          MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FigtreeFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                          ),
                        color = if (isMatched) NeonLime else OnDarkText,
                      )
                    }
                  }
                }
              }
            }
          }

          AmountInputBlock(
            amountText = amountText,
            amountError = amountError,
            focusRequester = amountFocusRequester,
            onAmountChanged = {
              amountText = it
              amountError = false
            },
          )

          // Choice: Gift or shared cost vs Lent, they will pay back
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = stringResource(R.string.sheet_sent_type_label),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 11.sp,
                  letterSpacing = 1.6.sp,
                ),
              color = MutedText,
            )

            SentTypeChoiceCard(
              title = stringResource(R.string.sheet_sent_gift_title),
              subtitle = stringResource(R.string.sheet_sent_gift_subtitle),
              icon = Icons.Outlined.CardGiftcard,
              selected = !isLentChoice,
              onClick = { isLentChoice = false },
              modifier = Modifier.testTag("sent_choice_gift"),
            )

            SentTypeChoiceCard(
              title = stringResource(R.string.sheet_sent_lent_title),
              subtitle = stringResource(R.string.sheet_sent_lent_subtitle),
              icon = Icons.Outlined.AccountBalanceWallet,
              selected = isLentChoice,
              onClick = { isLentChoice = true },
              modifier = Modifier.testTag("sent_choice_lent"),
            )
          }
        }
        }
        AddSheetMode.PASTE_SMS -> {
          PasteSmsSheetContent(
            uiState = smsUiState,
            onExtract = onExtractSms,
            onEditSource = onEditSmsSource,
            onToggleItemSelection = onToggleSmsItemSelection,
            onUpdateMerchant = onUpdateSmsMerchant,
            onUpdateAmount = onUpdateSmsAmount,
            onUpdateCategory = onUpdateSmsCategory,
            onUpdateDate = onUpdateSmsDate,
            onToggleType = onToggleSmsType,
            onSaveSelected = onSaveParsedSms,
          )
        }
      }
    }

    if (mode != AddSheetMode.PASTE_SMS) {
      Button(
        onClick = { submit() },
        shape = RoundedCornerShape(14.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = NeonLime,
            contentColor = OnNeonLime,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .padding(top = 4.dp, bottom = 12.dp)
            .height(54.dp)
            .testTag("save_expense_button"),
      ) {
        Text(
          text =
            stringResource(
              if (mode == AddSheetMode.SPENT) R.string.sheet_save_expense else R.string.sheet_save_sent
            ),
          style =
            MaterialTheme.typography.labelLarge.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
            ),
          color = OnNeonLime,
        )
      }
    }
  }
}

@Composable
private fun SheetModeToggleButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(10.dp),
    color = if (selected) NeonLime else Color.Transparent,
    modifier = modifier.height(48.dp),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
      Text(
        text = label,
        style =
          MaterialTheme.typography.labelLarge.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
          ),
        color = if (selected) OnNeonLime else MutedText,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SentTypeChoiceCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = if (selected) NeonLime.copy(alpha = 0.14f) else FieldSurface,
    border = BorderStroke(1.dp, if (selected) NeonLime else BorderStrokeColor),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) NeonLime.copy(alpha = 0.2f) else CardSurface),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (selected) NeonLime else MutedText,
          modifier = Modifier.size(18.dp),
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = if (selected) NeonLime else OnDarkText,
        )
        Text(
          text = subtitle,
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 12.sp,
            ),
          color = MutedText,
        )
      }
    }
  }
}

@Composable
private fun AmountInputBlock(
  amountText: String,
  amountError: Boolean,
  focusRequester: FocusRequester,
  onAmountChanged: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = FieldSurface,
      border =
        BorderStroke(
          width = 1.5.dp,
          color = if (amountError) RoastError else NeonLime.copy(alpha = 0.7f),
        ),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "₹",
          style =
            MaterialTheme.typography.displaySmall.copy(
              fontFamily = UnboundedFontFamily,
              fontSize = 30.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = if (amountError) RoastError else NeonLime,
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
          if (amountText.isEmpty()) {
            Text(
              text = stringResource(R.string.sheet_amount_hint),
              style =
                MaterialTheme.typography.displaySmall.copy(
                  fontFamily = UnboundedFontFamily,
                  fontSize = 32.sp,
                  fontWeight = FontWeight.Bold,
                  fontFeatureSettings = "tnum",
                ),
              color = MutedText.copy(alpha = 0.45f),
            )
          }
          BasicTextField(
            value = amountText,
            onValueChange = { raw -> onAmountChanged(raw.filter { it.isDigit() }.take(7)) },
            singleLine = true,
            textStyle =
              MaterialTheme.typography.displaySmall.copy(
                fontFamily = UnboundedFontFamily,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
                color = OnDarkText,
              ),
            cursorBrush = SolidColor(if (amountError) RoastError else NeonLime),
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier =
              Modifier.fillMaxWidth()
                .focusRequester(focusRequester)
                .testTag("sheet_amount_input"),
          )
        }
      }
    }

    AnimatedVisibility(visible = amountError, enter = fadeIn(), exit = fadeOut()) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(start = 4.dp).testTag("sheet_amount_error"),
      ) {
        Icon(
          imageVector = Icons.Outlined.ErrorOutline,
          contentDescription = null,
          tint = RoastError,
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = stringResource(R.string.sheet_amount_error),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          color = RoastError,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  isError: Boolean,
  imeAction: ImeAction,
  onDone: () -> Unit,
  testTag: String,
  keyboardType: KeyboardType = KeyboardType.Text,
) {
  val interaction = remember { MutableInteractionSource() }
  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedContainerColor = FieldSurface,
      unfocusedContainerColor = FieldSurface,
      errorContainerColor = FieldSurface,
      focusedBorderColor = NeonLime,
      unfocusedBorderColor = BorderStrokeColor,
      errorBorderColor = RoastError,
      focusedTextColor = OnDarkText,
      unfocusedTextColor = OnDarkText,
      errorTextColor = OnDarkText,
      cursorColor = NeonLime,
      focusedLabelColor = NeonLime,
      unfocusedLabelColor = MutedText,
      errorLabelColor = RoastError,
      focusedPlaceholderColor = MutedText.copy(alpha = 0.55f),
      unfocusedPlaceholderColor = MutedText.copy(alpha = 0.55f),
    )

  BasicTextField(
    value = value,
    onValueChange = onValueChange,
    singleLine = true,
    textStyle = MaterialTheme.typography.bodyLarge.copy(color = OnDarkText),
    cursorBrush = SolidColor(if (isError) RoastError else NeonLime),
    keyboardOptions =
      KeyboardOptions(
        capitalization =
          if (keyboardType == KeyboardType.Number) {
            KeyboardCapitalization.None
          } else {
            KeyboardCapitalization.Words
          },
        keyboardType = keyboardType,
        imeAction = imeAction,
      ),
    keyboardActions = KeyboardActions(onDone = { onDone() }),
    interactionSource = interaction,
    modifier =
      Modifier.padding(top = 4.dp)
        .fillMaxWidth()
        .height(52.dp)
        .testTag(testTag),
  ) { innerTextField ->
    OutlinedTextFieldDefaults.DecorationBox(
      value = value,
      innerTextField = innerTextField,
      enabled = true,
      singleLine = true,
      visualTransformation = VisualTransformation.None,
      interactionSource = interaction,
      isError = isError,
      label = {
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      placeholder = {
        Text(
          text = placeholder,
          style = MaterialTheme.typography.bodyLarge,
        )
      },
      colors = fieldColors,
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
      container = {
        OutlinedTextFieldDefaults.Container(
          enabled = true,
          isError = isError,
          interactionSource = interaction,
          colors = fieldColors,
          shape = RoundedCornerShape(14.dp),
          focusedBorderThickness = 2.dp,
          unfocusedBorderThickness = 1.dp,
        )
      },
    )
  }
}

@Composable
private fun YesterdaySummaryCard(
  yesterdaySummary: LoggedDaySummary?,
  dailyBudget: Int,
  indianFormatter: NumberFormat,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor =
    when {
      yesterdaySummary == null -> BorderStrokeColor
      yesterdaySummary.isUnderBudget -> NeonLime.copy(alpha = 0.45f)
      else -> RoastError.copy(alpha = 0.45f)
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, borderColor),
    modifier =
      modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("today_yesterday_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (yesterdaySummary != null) {
        val isUnder = yesterdaySummary.isUnderBudget
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(
                if (isUnder) NeonLime.copy(alpha = 0.14f) else RoastError.copy(alpha = 0.14f)
              ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (isUnder) "🎉" else "🤦",
            fontSize = 18.sp,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = stringResource(R.string.today_yesterday_label),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 10.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.5.sp,
            ),
          color = MutedText,
        )
        if (yesterdaySummary != null) {
          val effectiveBudget =
            if (yesterdaySummary.budget > 0) yesterdaySummary.budget else dailyBudget
          Text(
            text =
              stringResource(
                R.string.today_yesterday_spent_vs_budget,
                indianFormatter.format(yesterdaySummary.spent),
                indianFormatter.format(effectiveBudget),
              ),
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
            color = if (yesterdaySummary.isUnderBudget) NeonLime else RoastError,
          )
        } else {
          Text(
            text = stringResource(R.string.today_yesterday_not_logged),
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
              ),
            color = MutedText,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = stringResource(R.string.today_yesterday_tap_roast),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
            ),
          color = MutedText,
        )
        Icon(
          imageVector = Icons.Outlined.ChevronRight,
          contentDescription = null,
          tint = MutedText,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun MiniSevenDayBarStrip(
  dots: List<FourteenDayDot>,
  loggedDaysByDate: Map<String, LoggedDaySummary>,
  dailyBudget: Int,
  indianFormatter: NumberFormat,
  modifier: Modifier = Modifier,
) {
  val maxSpend = dots.maxOfOrNull { loggedDaysByDate[it.dateKey]?.spent ?: 0 } ?: 0
  val scaleMax = maxOf(dailyBudget, maxSpend, 1).toFloat()

  Surface(
    modifier = modifier.fillMaxWidth().testTag("today_mini_7day_strip"),
    shape = RoundedCornerShape(14.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.today_7day_strip_label),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 10.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.5.sp,
            ),
          color = MutedText,
        )
        Text(
          text =
            stringResource(
              R.string.today_per_day_chip,
              indianFormatter.format(dailyBudget),
            ),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontFeatureSettings = "tnum",
            ),
          color = MutedText,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        dots.forEach { dot ->
          val summary = loggedDaysByDate[dot.dateKey]
          val isLogged = summary != null && dot.status != DayDotStatus.EMPTY
          val barColor =
            when (dot.status) {
              DayDotStatus.HIT -> NeonLime
              DayDotStatus.MISS -> RoastError
              DayDotStatus.EMPTY -> BorderStrokeColor
            }
          val fraction =
            if (isLogged && summary != null) {
              (summary.spent.toFloat() / scaleMax).coerceIn(0.18f, 1f)
            } else {
              0.14f
            }
          val barHeight = (28f * fraction).dp

          Column(
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .then(
                  if (dot.isToday) {
                    Modifier.background(NeonLime.copy(alpha = 0.12f))
                      .border(1.dp, NeonLime.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                  } else {
                    Modifier
                  }
                )
                .padding(vertical = 4.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier = Modifier.height(28.dp).fillMaxWidth(),
              contentAlignment = Alignment.BottomCenter,
            ) {
              Box(
                modifier =
                  Modifier.width(12.dp)
                    .height(barHeight)
                    .clip(
                      RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 4.dp,
                        bottomStart = 2.dp,
                        bottomEnd = 2.dp,
                      )
                    )
                    .background(barColor)
                    .testTag("today_mini_bar_${dot.dateKey}"),
              )
            }
            Text(
              text = dot.dayInitial,
              style =
                MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 10.sp,
                  fontWeight = if (dot.isToday) FontWeight.Bold else FontWeight.Medium,
                ),
              color = if (dot.isToday) NeonLime else MutedText,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EditQuickChipAmountDialog(
  chip: QuickExpenseChip,
  onDismiss: () -> Unit,
  onSave: (Int) -> Unit,
) {
  var amountText by remember(chip.name) { mutableStateOf(chip.amount.toString()) }
  var hasError by remember(chip.name) { mutableStateOf(false) }

  val trySave = {
    val parsed = amountText.trim().toIntOrNull()
    if (parsed == null || parsed <= 0) {
      hasError = true
    } else {
      onSave(parsed)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CardSurface,
    titleContentColor = OnDarkText,
    textContentColor = OnDarkText,
    title = {
      Text(
        text = stringResource(R.string.today_edit_chip_title, chip.name),
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontFamily = UnboundedFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = OnDarkText,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SheetTextField(
          value = amountText,
          onValueChange = { raw ->
            amountText = raw.filter { it.isDigit() }.take(7)
            hasError = false
          },
          label = stringResource(R.string.today_edit_chip_amount_label),
          placeholder = chip.amount.toString(),
          isError = hasError,
          imeAction = ImeAction.Done,
          onDone = trySave,
          testTag = "edit_chip_amount_input",
          keyboardType = KeyboardType.Number,
        )
        AnimatedVisibility(visible = hasError, enter = fadeIn(), exit = fadeOut()) {
          Text(
            text = stringResource(R.string.today_edit_chip_error),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = RoastError,
            modifier = Modifier.testTag("edit_chip_amount_error"),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = trySave,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = NeonLime,
            contentColor = OnNeonLime,
          ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("edit_chip_save_button"),
      ) {
        Text(
          text = stringResource(R.string.today_edit_chip_save),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = OnNeonLime,
        )
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("edit_chip_cancel_button"),
      ) {
        Text(
          text = stringResource(R.string.rewards_goal_cancel),
          style = MaterialTheme.typography.labelLarge,
          color = MutedText,
        )
      }
    },
  )
}

