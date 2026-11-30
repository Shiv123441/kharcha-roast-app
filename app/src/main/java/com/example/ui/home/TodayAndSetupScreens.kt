package com.example.ui.home

import android.graphics.BlurMaskFilter
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.AppPreferencesRepository
import com.example.data.ExpenseCategory
import com.example.data.OwedEntry
import com.example.data.TodayExpense
import com.example.data.WorthItRating
import com.example.data.monthlyFixedCostsTotal
import com.example.data.monthlySubscriptionsTotal
import com.example.data.sortedByNextRenewal
import com.example.ui.insights.InsightsScreen
import com.example.ui.intro.IntroConfig
import com.example.ui.rewards.RewardsScreen
import com.example.ui.roast.FrostedRoastNotificationBanner
import com.example.ui.roast.RoastScreen
import com.example.ui.roast.RoastViewModel
import com.example.ui.setup.SetupScreen
import com.example.ui.theme.BorderStrokeColor
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.MutedText
import com.example.ui.theme.NeonLime
import com.example.ui.theme.VoidBackground

enum class MainTab(
  val labelRes: Int,
  val icon: ImageVector,
  val testTag: String,
) {
  TODAY(R.string.nav_today, Icons.Outlined.Today, "nav_today"),
  ROAST(R.string.nav_roast, Icons.Outlined.LocalFireDepartment, "nav_roast"),
  INSIGHTS(R.string.nav_insights, Icons.Outlined.Insights, "nav_insights"),
  REWARDS(R.string.nav_rewards, Icons.Outlined.EmojiEvents, "nav_rewards"),
  SETUP(R.string.nav_setup, Icons.Outlined.Tune, "nav_setup"),
}

@Composable
fun MainAppScreen(
  userEmail: String,
  prefsRepository: AppPreferencesRepository,
  savedMonthlyIncome: Int?,
  todayExpenses: List<TodayExpense>,
  owedToMe: List<OwedEntry>,
  recentRecipients: List<String>,
  recoveredToday: Int,
  onAddExpense: (name: String, amount: Int, category: ExpenseCategory) -> Unit,
  onAddSentMoney: (personName: String, amount: Int, isLent: Boolean) -> Unit,
  onRateExpense: (id: String, rating: WorthItRating) -> Unit,
  onMarkOwedPaidBack: (id: String) -> Unit,
  onDeleteExpense: (id: String) -> Unit,
  onSaveIncome: (Int) -> Unit,
  onClearIncome: () -> Unit,
  onReplayIntro: () -> Unit,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by rememberSaveable { mutableStateOf(MainTab.TODAY) }
  val prefsState by prefsRepository.state.collectAsStateWithLifecycle()
  val monthlyFixedCostsTotal =
    remember(prefsState.fixedCosts) { prefsState.fixedCosts.monthlyFixedCostsTotal() }
  val monthlySubsTotal =
    remember(prefsState.subscriptions) { prefsState.subscriptions.monthlySubscriptionsTotal() }
  val upcomingRenewals =
    remember(prefsState.subscriptions) {
      prefsState.subscriptions.sortedByNextRenewal().filter { it.daysUntilRenewal in 0..3 }
    }
  val introConfig =
    remember(
      savedMonthlyIncome,
      monthlyFixedCostsTotal,
      monthlySubsTotal,
      prefsState.monthlySavingsGoal,
      prefsState.smartBudgetMode,
    ) {
      IntroConfig.fromSavedIncome(
        savedMonthlyIncome = savedMonthlyIncome,
        monthlyFixedCostsTotal = monthlyFixedCostsTotal,
        monthlySubscriptionsTotal = monthlySubsTotal,
        monthlySavingsGoal = prefsState.monthlySavingsGoal,
        smartBudgetMode = prefsState.smartBudgetMode,
      )
    }
  val roastViewModel: RoastViewModel = viewModel()
  val roastUiState by roastViewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(prefsRepository) {
    roastViewModel.syncLatestVerdictForToday(prefsRepository)
  }

  BackHandler(enabled = selectedTab != MainTab.TODAY) {
    selectedTab = MainTab.TODAY
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = VoidBackground,
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = {
      RupeeRoastBottomBar(
        selectedTab = selectedTab,
        onSelectTab = { selectedTab = it },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      when (selectedTab) {
        MainTab.TODAY ->
          TodayScreen(
            introConfig = introConfig,
            expenses = todayExpenses,
            expenseHistory = prefsState.expenseHistory,
            roastVerdicts = prefsState.roastVerdicts,
            owedToMe = owedToMe,
            recentRecipients = recentRecipients,
            recoveredToday = recoveredToday,
            upcomingRenewals = upcomingRenewals,
            quickChipAmounts = prefsState.quickChipAmounts,
            customQuickChips = prefsState.customQuickChips,
            onOpenSetup = { selectedTab = MainTab.SETUP },
            onOpenRoast = { selectedTab = MainTab.ROAST },
            onAddExpense = onAddExpense,
            onQuickAddExpense = prefsRepository::addQuickExpense,
            onUpdateQuickChipAmount = prefsRepository::updateQuickChipAmount,
            onAddExpensesBatch = prefsRepository::addExpensesBatch,
            onAddSentMoney = onAddSentMoney,
            onRateExpense = onRateExpense,
            onMarkOwedPaidBack = onMarkOwedPaidBack,
            onDeleteExpense = onDeleteExpense,
            modifier = Modifier.widthIn(max = 430.dp).fillMaxSize(),
          )
        MainTab.ROAST ->
          RoastScreen(
            introConfig = introConfig,
            expenses = todayExpenses,
            selectedTone = prefsState.selectedRoastTone,
            verdicts = prefsState.roastVerdicts,
            roastUiState = roastUiState,
            onSelectTone = { tone ->
              prefsRepository.setSelectedRoastTone(tone)
              if (roastUiState.activeVerdict != null) {
                roastViewModel.generateRoast(
                  repository = prefsRepository,
                  dailyBudget = introConfig.dailyBudget,
                  expenses = todayExpenses,
                  tone = tone,
                  isAuto9PmTrigger = false,
                )
              }
            },
            onEndMyDay = {
              roastViewModel.handleEndMyDayClick(
                repository = prefsRepository,
                dailyBudget = introConfig.dailyBudget,
                expenses = todayExpenses,
                tone = prefsState.selectedRoastTone,
              )
            },
            onRoastAgain = {
              roastViewModel.generateRoast(
                repository = prefsRepository,
                dailyBudget = introConfig.dailyBudget,
                expenses = todayExpenses,
                tone = prefsState.selectedRoastTone,
                isAuto9PmTrigger = false,
              )
            },
            onClearZeroSpendPrompt = roastViewModel::clearZeroSpendPrompt,
            modifier = Modifier.widthIn(max = 430.dp).fillMaxSize(),
          )
        MainTab.INSIGHTS ->
          InsightsScreen(
            monthlyIncome = introConfig.monthlyIncome,
            dailyBudget = introConfig.dailyBudget,
            weeklyExpenses = prefsState.weeklyExpenses,
            monthlyExpenses = prefsState.monthlyExpenses,
            expenseHistory = prefsState.expenseHistory,
            roastVerdicts = prefsState.roastVerdicts,
            modifier = Modifier.widthIn(max = 430.dp).fillMaxSize(),
          )
        MainTab.REWARDS ->
          RewardsScreen(
            dailyBudget = introConfig.dailyBudget,
            weeklyExpenses = prefsState.weeklyExpenses,
            expenseHistory = prefsState.expenseHistory,
            roastVerdicts = prefsState.roastVerdicts,
            persistedUnlockedBadges = prefsState.unlockedBadges,
            celebratedBadges = prefsState.celebratedBadges,
            savingsGoal = prefsState.savingsGoal,
            onSyncUnlockedBadges = prefsRepository::recordUnlockedBadges,
            onMarkBadgesCelebrated = prefsRepository::markBadgesCelebrated,
            onSaveSavingsGoal = prefsRepository::saveSavingsGoal,
            modifier = Modifier.widthIn(max = 430.dp).fillMaxSize(),
          )
        MainTab.SETUP ->
          SetupScreen(
            userEmail = userEmail,
            savedMonthlyIncome = savedMonthlyIncome,
            smartBudgetMode = prefsState.smartBudgetMode,
            fixedCosts = prefsState.fixedCosts,
            monthlySavingsGoal = prefsState.monthlySavingsGoal,
            subscriptions = prefsState.subscriptions,
            onSaveIncome = onSaveIncome,
            onClearIncome = onClearIncome,
            onSaveMonthlySavingsGoal = prefsRepository::saveMonthlySavingsGoal,
            onSetSmartBudgetMode = prefsRepository::setSmartBudgetMode,
            onAddFixedCost = prefsRepository::addFixedCost,
            onUpdateFixedCost = prefsRepository::updateFixedCost,
            onDeleteFixedCost = prefsRepository::deleteFixedCost,
            onAddSubscription = prefsRepository::addSubscription,
            onDeleteSubscription = prefsRepository::deleteSubscription,
            onBuildCsvExport = prefsRepository::buildCsvExport,
            onDeleteAllData = {
              prefsRepository.deleteAllData()
              roastViewModel.resetSessionState()
            },
            onReplayIntro = onReplayIntro,
            onLogout = onLogout,
            modifier = Modifier.widthIn(max = 430.dp).fillMaxSize(),
          )
      }

      AnimatedVisibility(
        visible =
          roastUiState.showAutoNotificationBanner &&
            roastUiState.activeVerdict != null &&
            selectedTab != MainTab.ROAST,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 430.dp),
      ) {
        roastUiState.activeVerdict?.let { verdict ->
          FrostedRoastNotificationBanner(
            verdict = verdict,
            onClick = {
              roastViewModel.dismissAutoBanner()
              selectedTab = MainTab.ROAST
            },
            onDismiss = { roastViewModel.dismissAutoBanner() },
          )
        }
      }
    }
  }
}

@Composable
private fun RupeeRoastBottomBar(
  selectedTab: MainTab,
  onSelectTab: (MainTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = CardSurface,
  ) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      HorizontalDivider(thickness = 1.dp, color = BorderStrokeColor)
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MainTab.entries.forEach { tab ->
          val isSelected = tab == selectedTab
          val tintColor = if (isSelected) NeonLime else MutedText
          val interactionSource = remember { MutableInteractionSource() }

          Column(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                  interactionSource = interactionSource,
                  indication = ripple(bounded = true, color = NeonLime),
                  onClick = { onSelectTab(tab) },
                )
                .padding(vertical = 6.dp)
                .testTag(tab.testTag),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(28.dp).then(
                  if (isSelected) {
                    Modifier.drawBehind {
                      drawIntoCanvas { canvas ->
                        val glowPaint = Paint().apply {
                          color = NeonLime.copy(alpha = 0.42f)
                        }
                        glowPaint.asFrameworkPaint().maskFilter =
                          BlurMaskFilter(10.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                        canvas.drawCircle(
                          center = center,
                          radius = 12.dp.toPx(),
                          paint = glowPaint,
                        )
                      }
                    }
                  } else {
                    Modifier
                  }
                ),
            ) {
              Icon(
                imageVector = tab.icon,
                contentDescription = stringResource(tab.labelRes),
                tint = tintColor,
                modifier = Modifier.size(22.dp),
              )
            }

            Text(
              text = stringResource(tab.labelRes),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 11.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
              color = tintColor,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}


