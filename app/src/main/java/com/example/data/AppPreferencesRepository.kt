package com.example.data

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.CategoryBills
import com.example.ui.theme.CategoryFood
import com.example.ui.theme.CategoryOther
import com.example.ui.theme.CategoryShopping
import com.example.ui.theme.CategorySubscriptions
import com.example.ui.theme.CategoryTransport
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

enum class ExpenseCategory(
  @StringRes val labelRes: Int,
  val icon: ImageVector,
  val chartColor: Color,
) {
  FOOD(R.string.cat_food, Icons.Outlined.Restaurant, CategoryFood),
  SHOPPING(R.string.cat_shopping, Icons.Outlined.ShoppingBag, CategoryShopping),
  SUBSCRIPTIONS(R.string.cat_subscriptions, Icons.Outlined.Subscriptions, CategorySubscriptions),
  TRANSPORT(R.string.cat_transport, Icons.Outlined.DirectionsCar, CategoryTransport),
  BILLS(R.string.cat_bills, Icons.Outlined.ReceiptLong, CategoryBills),
  OTHER(R.string.cat_other, Icons.Outlined.Category, CategoryOther),
}

enum class WorthItRating {
  WORTH_IT,
  REGRET,
}

enum class RoastTone(@StringRes val labelRes: Int) {
  GENTLE(R.string.roast_tone_gentle),
  SAVAGE(R.string.roast_tone_savage),
  HINGLISH(R.string.roast_tone_hinglish),
}

enum class RewardBadgeId {
  FIRST_DAY_UNDER,
  THREE_DAY_STREAK,
  SEVEN_DAY_STREAK,
  NO_SWIGGY_WEEK,
  COFFEE_CUTTER,
  REGRET_FREE_DAY,
}

data class TodayExpense(
  val id: String,
  val name: String,
  val amount: Int,
  val category: ExpenseCategory,
  val timestampMillis: Long,
  val isUpiPerson: Boolean = false,
  val worthItRating: WorthItRating? = null,
)

data class OwedEntry(
  val id: String,
  val personName: String,
  val amount: Int,
  val timestampMillis: Long,
)

data class RoastVerdict(
  val id: String,
  val dateKey: String,
  val displayDate: String,
  val dailyBudget: Int,
  val spent: Int,
  val isOverBudget: Boolean,
  val tone: RoastTone,
  val message: String,
  val usedFallback: Boolean,
  val timestampMillis: Long,
)

data class SavingsGoal(
  val name: String = "Goa trip",
  val targetAmount: Int = 20000,
)

data class QuickExpenseChip(
  val name: String,
  val amount: Int,
  val category: ExpenseCategory,
)

enum class BillingCycle(@StringRes val labelRes: Int) {
  MONTHLY(R.string.sub_cycle_monthly),
  YEARLY(R.string.sub_cycle_yearly),
}

data class SubscriptionItem(
  val id: String,
  val name: String,
  val amount: Int,
  val cycle: BillingCycle,
  val renewalYear: Int,
  val renewalMonth: Int,
  val renewalDay: Int,
)

data class ResolvedSubscription(
  val item: SubscriptionItem,
  val nextRenewalMillis: Long,
  val daysUntilRenewal: Int,
  val monthlyEquivalent: Int,
)

data class FixedCostItem(
  val id: String,
  val name: String,
  val monthlyAmount: Int,
)

fun List<FixedCostItem>.monthlyFixedCostsTotal(): Int {
  return sumOf { it.monthlyAmount }
}

fun SubscriptionItem.monthlyEquivalentExact(): Double {
  return when (cycle) {
    BillingCycle.MONTHLY -> amount.toDouble()
    BillingCycle.YEARLY -> amount.toDouble() / 12.0
  }
}

fun List<SubscriptionItem>.monthlySubscriptionsTotal(): Int {
  return sumOf { it.monthlyEquivalentExact() }.roundToInt()
}

fun resolveSubscription(
  item: SubscriptionItem,
  nowMillis: Long = System.currentTimeMillis(),
): ResolvedSubscription {
  val todayCal =
    Calendar.getInstance().apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

  val candidate =
    Calendar.getInstance().apply {
      set(Calendar.YEAR, item.renewalYear)
      set(Calendar.MONTH, (item.renewalMonth - 1).coerceIn(0, 11))
      set(Calendar.DAY_OF_MONTH, 1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
      set(Calendar.DAY_OF_MONTH, item.renewalDay.coerceIn(1, maxDay))
    }

  var guard = 0
  while (candidate.timeInMillis < todayCal.timeInMillis && guard < 1200) {
    guard++
    candidate.set(Calendar.DAY_OF_MONTH, 1)
    when (item.cycle) {
      BillingCycle.MONTHLY -> candidate.add(Calendar.MONTH, 1)
      BillingCycle.YEARLY -> candidate.add(Calendar.YEAR, 1)
    }
    val maxDay = candidate.getActualMaximum(Calendar.DAY_OF_MONTH)
    candidate.set(Calendar.DAY_OF_MONTH, item.renewalDay.coerceIn(1, maxDay))
  }

  val diffMillis = (candidate.timeInMillis - todayCal.timeInMillis).coerceAtLeast(0L)
  val daysUntil =
    ((diffMillis + TimeUnit.HOURS.toMillis(12)) / TimeUnit.DAYS.toMillis(1)).toInt()

  return ResolvedSubscription(
    item = item,
    nextRenewalMillis = candidate.timeInMillis,
    daysUntilRenewal = daysUntil,
    monthlyEquivalent = item.monthlyEquivalentExact().roundToInt(),
  )
}

fun List<SubscriptionItem>.sortedByNextRenewal(
  nowMillis: Long = System.currentTimeMillis(),
): List<ResolvedSubscription> {
  return map { resolveSubscription(it, nowMillis) }
    .sortedWith(compareBy<ResolvedSubscription> { it.daysUntilRenewal }.thenByDescending { it.item.amount })
}

data class AppPreferencesState(
  val introSeen: Boolean = false,
  val loggedInEmail: String? = null,
  val savedMonthlyIncome: Int? = null,
  val smartBudgetMode: Boolean = true,
  val fixedCosts: List<FixedCostItem> = emptyList(),
  val monthlySavingsGoal: Int = 0,
  val subscriptions: List<SubscriptionItem> = emptyList(),
  val todayExpenses: List<TodayExpense> = emptyList(),
  val weeklyExpenses: List<TodayExpense> = emptyList(),
  val monthlyExpenses: List<TodayExpense> = emptyList(),
  val expenseHistory: List<TodayExpense> = emptyList(),
  val owedToMe: List<OwedEntry> = emptyList(),
  val recentRecipients: List<String> = emptyList(),
  val recoveredToday: Int = 0,
  val roastVerdicts: List<RoastVerdict> = emptyList(),
  val selectedRoastTone: RoastTone = RoastTone.SAVAGE,
  val lastAutoRoastDate: String? = null,
  val unlockedBadges: Set<RewardBadgeId> = emptySet(),
  val celebratedBadges: Set<RewardBadgeId> = emptySet(),
  val savingsGoal: SavingsGoal = SavingsGoal(),
  val quickChipAmounts: Map<String, Int> = emptyMap(),
  val customQuickChips: List<QuickExpenseChip> = emptyList(),
)

class AppPreferencesRepository(context: Context) {

  private val prefs =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _state = MutableStateFlow(readInitialState())
  val state: StateFlow<AppPreferencesState> = _state.asStateFlow()

  fun currentDateKey(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
  }

  fun currentDisplayDate(): String {
    return SimpleDateFormat("MMM d", Locale.getDefault()).format(Date())
  }

  private fun historyCutoffMillis(): Long {
    return System.currentTimeMillis() - TimeUnit.DAYS.toMillis(35)
  }

  private fun sevenDaysStartMillis(): Long {
    val cal =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, -6)
      }
    return cal.timeInMillis
  }

  private fun currentMonthStartMillis(): Long {
    val cal =
      Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    return cal.timeInMillis
  }

  private fun computeWeekly(history: List<TodayExpense>): List<TodayExpense> {
    val weekStart = sevenDaysStartMillis()
    return history.filter { it.timestampMillis >= weekStart }
  }

  private fun computeMonthly(history: List<TodayExpense>): List<TodayExpense> {
    val monthStart = currentMonthStartMillis()
    return history.filter { it.timestampMillis >= monthStart }
  }

  private fun readInitialState(): AppPreferencesState {
    val introSeen = prefs.getBoolean(KEY_INTRO_SEEN, false)
    val loggedInEmail =
      prefs.getString(KEY_LOGGED_IN_EMAIL, null)?.trim()?.takeIf { it.isNotEmpty() }
    val savedIncome =
      if (prefs.contains(KEY_MONTHLY_INCOME)) {
        prefs.getInt(KEY_MONTHLY_INCOME, 0).takeIf { it > 0 }
      } else {
        null
      }

    val storedDate = prefs.getString(KEY_EXPENSES_DATE, null)
    val currentDate = currentDateKey()
    val expenses: List<TodayExpense>
    val recoveredToday: Int
    if (storedDate == currentDate) {
      expenses = parseExpensesJson(prefs.getString(KEY_TODAY_EXPENSES, null))
      recoveredToday = prefs.getInt(KEY_RECOVERED_TODAY, 0).coerceAtLeast(0)
    } else {
      if (storedDate != null) {
        prefs
          .edit()
          .remove(KEY_TODAY_EXPENSES)
          .remove(KEY_RECOVERED_TODAY)
          .putString(KEY_EXPENSES_DATE, currentDate)
          .apply()
      }
      expenses = emptyList()
      recoveredToday = 0
    }

    val cutoff = historyCutoffMillis()
    val storedHistory =
      parseExpensesJson(
        prefs.getString(KEY_EXPENSE_HISTORY, null)
          ?: prefs.getString(KEY_WEEKLY_EXPENSES, null)
      )
        .filter { it.timestampMillis >= cutoff }
    val mergedHistory =
      (expenses + storedHistory.filter { old -> expenses.none { it.id == old.id } })
        .filter { it.timestampMillis >= cutoff }
        .sortedByDescending { it.timestampMillis }
    persistExpenseHistory(mergedHistory)

    val owedToMe = parseOwedJson(prefs.getString(KEY_OWED_TO_ME, null))
    val recentRecipients = parseRecipientsJson(prefs.getString(KEY_RECENT_RECIPIENTS, null))
    val roastVerdicts = parseVerdictsJson(prefs.getString(KEY_ROAST_VERDICTS, null))
    val toneName = prefs.getString(KEY_SELECTED_TONE, RoastTone.SAVAGE.name)
    val selectedTone =
      RoastTone.entries.firstOrNull { it.name == toneName } ?: RoastTone.SAVAGE
    val lastAutoRoastDate = prefs.getString(KEY_LAST_AUTO_ROAST_DATE, null)

    val rawUnlockedBadges = parseBadgeSet(prefs.getString(KEY_UNLOCKED_BADGES, null))
    val rawCelebratedBadges = parseBadgeSet(prefs.getString(KEY_CELEBRATED_BADGES, null))
    val goalName =
      prefs.getString(KEY_SAVINGS_GOAL_NAME, "Goa trip")?.takeIf { it.isNotBlank() } ?: "Goa trip"
    val goalAmount = prefs.getInt(KEY_SAVINGS_GOAL_AMOUNT, 20000).coerceAtLeast(100)
    val smartBudgetMode = prefs.getBoolean(KEY_SMART_BUDGET_MODE, true)
    val fixedCosts = parseFixedCostsJson(prefs.getString(KEY_FIXED_COSTS, null))
    val monthlySavingsGoal = prefs.getInt(KEY_MONTHLY_SAVINGS_GOAL, 0).coerceAtLeast(0)
    val subscriptions = parseSubscriptionsJson(prefs.getString(KEY_SUBSCRIPTIONS, null))

    val unlockedBadges: Set<RewardBadgeId>
    val celebratedBadges: Set<RewardBadgeId>
    if (!prefs.getBoolean(KEY_BADGE_LOGIC_V2_MIGRATED, false)) {
      val monthlyBase = savedIncome ?: 100_000
      val subsDeduction =
        if (smartBudgetMode) {
          fixedCosts.monthlyFixedCostsTotal() +
            subscriptions.monthlySubscriptionsTotal() +
            monthlySavingsGoal
        } else {
          0
        }
      val daysInMonth =
        Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(28)
      val effectiveDailyBudget =
        ((monthlyBase - subsDeduction).coerceAtLeast(0) / daysInMonth.toDouble())
          .roundToInt()
          .coerceAtLeast(if (smartBudgetMode && monthlyBase - subsDeduction <= 0) 0 else 1)
      val realStreak = computeStreakAndDots(mergedHistory, roastVerdicts, effectiveDailyBudget)
      val validBadges = evaluateEarnedBadges(realStreak)
      unlockedBadges = validBadges
      celebratedBadges = rawCelebratedBadges.intersect(validBadges)
      persistBadgeSet(KEY_UNLOCKED_BADGES, unlockedBadges)
      persistBadgeSet(KEY_CELEBRATED_BADGES, celebratedBadges)
      prefs.edit().putBoolean(KEY_BADGE_LOGIC_V2_MIGRATED, true).apply()
    } else {
      unlockedBadges = rawUnlockedBadges
      celebratedBadges = rawCelebratedBadges
    }

    val quickChipAmounts = parseQuickChipAmounts(prefs.getString(KEY_QUICK_CHIP_AMOUNTS, null))
    val customQuickChips = parseCustomQuickChips(prefs.getString(KEY_CUSTOM_QUICK_CHIPS, null))

    return AppPreferencesState(
      introSeen = introSeen,
      loggedInEmail = loggedInEmail,
      savedMonthlyIncome = savedIncome,
      smartBudgetMode = smartBudgetMode,
      fixedCosts = fixedCosts,
      monthlySavingsGoal = monthlySavingsGoal,
      subscriptions = subscriptions,
      todayExpenses = expenses,
      weeklyExpenses = computeWeekly(mergedHistory),
      monthlyExpenses = computeMonthly(mergedHistory),
      expenseHistory = mergedHistory,
      owedToMe = owedToMe,
      recentRecipients = recentRecipients,
      recoveredToday = recoveredToday,
      roastVerdicts = roastVerdicts,
      selectedRoastTone = selectedTone,
      lastAutoRoastDate = lastAutoRoastDate,
      unlockedBadges = unlockedBadges,
      celebratedBadges = celebratedBadges,
      savingsGoal = SavingsGoal(name = goalName, targetAmount = goalAmount),
      quickChipAmounts = quickChipAmounts,
      customQuickChips = customQuickChips,
    )
  }

  fun markIntroSeen() {
    prefs.edit().putBoolean(KEY_INTRO_SEEN, true).apply()
    _state.update { it.copy(introSeen = true) }
  }

  fun saveLoggedInEmail(email: String) {
    val cleanEmail = email.trim()
    if (cleanEmail.isEmpty()) return
    prefs.edit().putString(KEY_LOGGED_IN_EMAIL, cleanEmail).apply()
    _state.update { it.copy(loggedInEmail = cleanEmail) }
  }

  fun clearLoggedInEmail() {
    prefs.edit().remove(KEY_LOGGED_IN_EMAIL).apply()
    _state.update { it.copy(loggedInEmail = null) }
  }

  fun saveMonthlyIncome(amount: Int) {
    if (amount <= 0) return
    prefs.edit().putInt(KEY_MONTHLY_INCOME, amount).apply()
    _state.update { it.copy(savedMonthlyIncome = amount) }
  }

  fun clearMonthlyIncome() {
    prefs.edit().remove(KEY_MONTHLY_INCOME).apply()
    _state.update { it.copy(savedMonthlyIncome = null) }
  }

  fun addExpense(
    name: String,
    amount: Int,
    category: ExpenseCategory,
    isUpiPerson: Boolean = false,
  ) {
    addExpenseInternal(
      name = name,
      amount = amount,
      category = category,
      isUpiPerson = isUpiPerson,
      recordCustomChip = !isUpiPerson,
    )
  }

  fun addQuickExpense(
    name: String,
    amount: Int,
    category: ExpenseCategory,
  ): TodayExpense? {
    return addExpenseInternal(
      name = name,
      amount = amount,
      category = category,
      isUpiPerson = false,
      recordCustomChip = false,
    )
  }

  fun updateQuickChipAmount(
    name: String,
    newAmount: Int,
    category: ExpenseCategory,
  ) {
    val cleanName = name.trim()
    if (cleanName.isEmpty() || newAmount <= 0) return
    val key = cleanName.lowercase()
    val updatedAmounts = _state.value.quickChipAmounts + (key to newAmount)
    persistQuickChipAmounts(updatedAmounts)

    val updatedCustom =
      _state.value.customQuickChips.map { chip ->
        if (chip.name.equals(cleanName, ignoreCase = true)) {
          chip.copy(amount = newAmount)
        } else {
          chip
        }
      }
    persistCustomQuickChips(updatedCustom)

    _state.update {
      it.copy(
        quickChipAmounts = updatedAmounts,
        customQuickChips = updatedCustom,
      )
    }
  }

  private fun addExpenseInternal(
    name: String,
    amount: Int,
    category: ExpenseCategory,
    isUpiPerson: Boolean,
    recordCustomChip: Boolean,
  ): TodayExpense? {
    if (amount <= 0) return null
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return null
    val newExpense =
      TodayExpense(
        id = UUID.randomUUID().toString(),
        name = cleanName,
        amount = amount,
        category = category,
        timestampMillis = System.currentTimeMillis(),
        isUpiPerson = isUpiPerson,
      )
    val updatedToday = listOf(newExpense) + _state.value.todayExpenses
    val cutoff = historyCutoffMillis()
    val updatedHistory =
      (listOf(newExpense) + loadCurrentHistory()).filter { it.timestampMillis >= cutoff }
    persistExpenses(updatedToday, _state.value.recoveredToday)
    persistExpenseHistory(updatedHistory)

    val updatedCustomChips =
      if (recordCustomChip) {
        mergeCustomChips(_state.value.customQuickChips, listOf(newExpense))
      } else {
        _state.value.customQuickChips
      }
    if (updatedCustomChips != _state.value.customQuickChips) {
      persistCustomQuickChips(updatedCustomChips)
    }

    _state.update {
      it.copy(
        todayExpenses = updatedToday,
        weeklyExpenses = computeWeekly(updatedHistory),
        monthlyExpenses = computeMonthly(updatedHistory),
        expenseHistory = updatedHistory,
        customQuickChips = updatedCustomChips,
      )
    }
    return newExpense
  }

  data class NewExpenseInput(
    val name: String,
    val amount: Int,
    val category: ExpenseCategory,
    val isUpiPerson: Boolean = false,
  )

  fun addExpensesBatch(items: List<NewExpenseInput>) {
    val baseNow = System.currentTimeMillis()
    val validExpenses =
      items.mapIndexedNotNull { idx, input ->
        val cleanName = input.name.trim()
        if (cleanName.isEmpty() || input.amount <= 0) {
          null
        } else {
          TodayExpense(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            amount = input.amount,
            category = input.category,
            timestampMillis = baseNow - idx,
            isUpiPerson = input.isUpiPerson,
          )
        }
      }
    if (validExpenses.isEmpty()) return

    val updatedToday = validExpenses + _state.value.todayExpenses
    val cutoff = historyCutoffMillis()
    val updatedHistory =
      (validExpenses + loadCurrentHistory()).filter { it.timestampMillis >= cutoff }
    persistExpenses(updatedToday, _state.value.recoveredToday)
    persistExpenseHistory(updatedHistory)
    val updatedCustomChips = mergeCustomChips(_state.value.customQuickChips, validExpenses)
    if (updatedCustomChips != _state.value.customQuickChips) {
      persistCustomQuickChips(updatedCustomChips)
    }
    _state.update {
      it.copy(
        todayExpenses = updatedToday,
        weeklyExpenses = computeWeekly(updatedHistory),
        monthlyExpenses = computeMonthly(updatedHistory),
        expenseHistory = updatedHistory,
        customQuickChips = updatedCustomChips,
      )
    }
  }

  fun addSentMoney(personName: String, amount: Int, isLent: Boolean) {
    val cleanName = personName.trim()
    if (cleanName.isEmpty() || amount <= 0) return

    val updatedRecipients =
      (listOf(cleanName) +
          _state.value.recentRecipients.filterNot { it.equals(cleanName, ignoreCase = true) })
        .take(12)
    persistRecipients(updatedRecipients)

    if (isLent) {
      val newOwed =
        OwedEntry(
          id = UUID.randomUUID().toString(),
          personName = cleanName,
          amount = amount,
          timestampMillis = System.currentTimeMillis(),
        )
      val updatedOwed = listOf(newOwed) + _state.value.owedToMe
      persistOwed(updatedOwed)
      _state.update {
        it.copy(
          owedToMe = updatedOwed,
          recentRecipients = updatedRecipients,
        )
      }
    } else {
      val newExpense =
        TodayExpense(
          id = UUID.randomUUID().toString(),
          name = cleanName,
          amount = amount,
          category = ExpenseCategory.OTHER,
          timestampMillis = System.currentTimeMillis(),
          isUpiPerson = true,
        )
      val updatedExpenses = listOf(newExpense) + _state.value.todayExpenses
      val cutoff = historyCutoffMillis()
      val updatedHistory =
        (listOf(newExpense) + loadCurrentHistory()).filter { it.timestampMillis >= cutoff }
      persistExpenses(updatedExpenses, _state.value.recoveredToday)
      persistExpenseHistory(updatedHistory)
      _state.update {
        it.copy(
          todayExpenses = updatedExpenses,
          weeklyExpenses = computeWeekly(updatedHistory),
          monthlyExpenses = computeMonthly(updatedHistory),
          expenseHistory = updatedHistory,
          recentRecipients = updatedRecipients,
        )
      }
    }
  }

  fun rateExpense(id: String, rating: WorthItRating) {
    val updatedToday =
      _state.value.todayExpenses.map { tx ->
        if (tx.id == id) tx.copy(worthItRating = rating) else tx
      }
    val updatedHistory =
      loadCurrentHistory().map { tx ->
        if (tx.id == id) tx.copy(worthItRating = rating) else tx
      }
    persistExpenses(updatedToday, _state.value.recoveredToday)
    persistExpenseHistory(updatedHistory)
    _state.update {
      it.copy(
        todayExpenses = updatedToday,
        weeklyExpenses = computeWeekly(updatedHistory),
        monthlyExpenses = computeMonthly(updatedHistory),
        expenseHistory = updatedHistory,
      )
    }
  }

  fun markOwedPaidBack(id: String) {
    val entry = _state.value.owedToMe.firstOrNull { it.id == id } ?: return
    val updatedOwed = _state.value.owedToMe.filterNot { it.id == id }
    val updatedRecovered = _state.value.recoveredToday + entry.amount
    persistOwed(updatedOwed)
    persistExpenses(_state.value.todayExpenses, updatedRecovered)
    _state.update {
      it.copy(
        owedToMe = updatedOwed,
        recoveredToday = updatedRecovered,
      )
    }
  }

  fun deleteExpense(id: String) {
    val updatedToday = _state.value.todayExpenses.filterNot { it.id == id }
    val updatedHistory = loadCurrentHistory().filterNot { it.id == id }
    persistExpenses(updatedToday, _state.value.recoveredToday)
    persistExpenseHistory(updatedHistory)
    _state.update {
      it.copy(
        todayExpenses = updatedToday,
        weeklyExpenses = computeWeekly(updatedHistory),
        monthlyExpenses = computeMonthly(updatedHistory),
        expenseHistory = updatedHistory,
      )
    }
  }

  fun setSelectedRoastTone(tone: RoastTone) {
    prefs.edit().putString(KEY_SELECTED_TONE, tone.name).apply()
    _state.update { it.copy(selectedRoastTone = tone) }
  }

  fun saveRoastVerdict(
    dailyBudget: Int,
    spent: Int,
    tone: RoastTone,
    message: String,
    usedFallback: Boolean,
    markAutoShown: Boolean = false,
  ): RoastVerdict {
    val dateKey = currentDateKey()
    val verdict =
      RoastVerdict(
        id = UUID.randomUUID().toString(),
        dateKey = dateKey,
        displayDate = currentDisplayDate(),
        dailyBudget = dailyBudget,
        spent = spent,
        isOverBudget = spent > dailyBudget,
        tone = tone,
        message = message,
        usedFallback = usedFallback,
        timestampMillis = System.currentTimeMillis(),
      )
    val updated =
      (listOf(verdict) + _state.value.roastVerdicts.filterNot { it.dateKey == dateKey }).take(7)
    persistVerdicts(updated)
    if (markAutoShown) {
      prefs.edit().putString(KEY_LAST_AUTO_ROAST_DATE, dateKey).apply()
    }
    _state.update {
      it.copy(
        roastVerdicts = updated,
        lastAutoRoastDate = if (markAutoShown) dateKey else it.lastAutoRoastDate,
      )
    }
    return verdict
  }

  fun recordUnlockedBadges(newBadges: Set<RewardBadgeId>): Set<RewardBadgeId> {
    if (newBadges.isEmpty()) return emptySet()
    val existing = _state.value.unlockedBadges
    val combined = existing + newBadges
    if (combined != existing) {
      persistBadgeSet(KEY_UNLOCKED_BADGES, combined)
      _state.update { it.copy(unlockedBadges = combined) }
    }
    val uncelebrated = combined - _state.value.celebratedBadges
    return uncelebrated
  }

  fun markBadgesCelebrated(badges: Set<RewardBadgeId>) {
    if (badges.isEmpty()) return
    val combined = _state.value.celebratedBadges + badges
    persistBadgeSet(KEY_CELEBRATED_BADGES, combined)
    _state.update { it.copy(celebratedBadges = combined) }
  }

  fun saveSavingsGoal(name: String, targetAmount: Int) {
    val cleanName = name.trim()
    if (cleanName.isEmpty() || targetAmount <= 0) return
    prefs
      .edit()
      .putString(KEY_SAVINGS_GOAL_NAME, cleanName)
      .putInt(KEY_SAVINGS_GOAL_AMOUNT, targetAmount)
      .apply()
    _state.update {
      it.copy(savingsGoal = SavingsGoal(name = cleanName, targetAmount = targetAmount))
    }
  }

  fun setSmartBudgetMode(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_SMART_BUDGET_MODE, enabled).apply()
    _state.update { it.copy(smartBudgetMode = enabled) }
  }

  fun saveMonthlySavingsGoal(amount: Int) {
    val sanitized = amount.coerceAtLeast(0)
    prefs.edit().putInt(KEY_MONTHLY_SAVINGS_GOAL, sanitized).apply()
    _state.update { it.copy(monthlySavingsGoal = sanitized) }
  }

  fun addFixedCost(name: String, monthlyAmount: Int) {
    val cleanName = name.trim()
    if (cleanName.isEmpty() || monthlyAmount <= 0) return
    val item =
      FixedCostItem(
        id = UUID.randomUUID().toString(),
        name = cleanName,
        monthlyAmount = monthlyAmount,
      )
    val updated = listOf(item) + _state.value.fixedCosts
    persistFixedCosts(updated)
    _state.update { it.copy(fixedCosts = updated) }
  }

  fun updateFixedCost(id: String, name: String, monthlyAmount: Int) {
    val cleanName = name.trim()
    if (cleanName.isEmpty() || monthlyAmount <= 0) return
    val updated =
      _state.value.fixedCosts.map { existing ->
        if (existing.id == id) {
          existing.copy(name = cleanName, monthlyAmount = monthlyAmount)
        } else {
          existing
        }
      }
    persistFixedCosts(updated)
    _state.update { it.copy(fixedCosts = updated) }
  }

  fun deleteFixedCost(id: String) {
    val updated = _state.value.fixedCosts.filterNot { it.id == id }
    persistFixedCosts(updated)
    _state.update { it.copy(fixedCosts = updated) }
  }

  fun addSubscription(
    name: String,
    amount: Int,
    cycle: BillingCycle,
    renewalYear: Int,
    renewalMonth: Int,
    renewalDay: Int,
  ) {
    val cleanName = name.trim()
    if (cleanName.isEmpty() || amount <= 0) return
    val newSub =
      SubscriptionItem(
        id = UUID.randomUUID().toString(),
        name = cleanName,
        amount = amount,
        cycle = cycle,
        renewalYear = renewalYear,
        renewalMonth = renewalMonth.coerceIn(1, 12),
        renewalDay = renewalDay.coerceIn(1, 31),
      )
    val updated = listOf(newSub) + _state.value.subscriptions
    persistSubscriptions(updated)
    _state.update { it.copy(subscriptions = updated) }
  }

  fun deleteSubscription(id: String) {
    val updated = _state.value.subscriptions.filterNot { it.id == id }
    persistSubscriptions(updated)
    _state.update { it.copy(subscriptions = updated) }
  }

  fun deleteAllData() {
    val keepIntroSeen = _state.value.introSeen
    val keepLoggedInEmail = _state.value.loggedInEmail
    prefs
      .edit()
      .clear()
      .putBoolean(KEY_INTRO_SEEN, keepIntroSeen)
      .apply {
        if (!keepLoggedInEmail.isNullOrBlank()) {
          putString(KEY_LOGGED_IN_EMAIL, keepLoggedInEmail)
        }
      }
      .putBoolean(KEY_BADGE_LOGIC_V2_MIGRATED, true)
      .apply()
    _state.value =
      AppPreferencesState(
        introSeen = keepIntroSeen,
        loggedInEmail = keepLoggedInEmail,
      )
  }

  fun buildCsvExport(): Pair<String, Int> {
    val snapshot = _state.value
    val dateTimeFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
    val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val sb = StringBuilder()
    sb.appendLine("Type,Date,Name,Category,Amount,WorthIt,Details")

    var count = 0
    snapshot.expenseHistory.sortedByDescending { it.timestampMillis }.forEach { tx ->
      val worthItText =
        when (tx.worthItRating) {
          WorthItRating.WORTH_IT -> "Worth it"
          WorthItRating.REGRET -> "Regret"
          null -> ""
        }
      sb.appendLine(
        csvRow(
          "Expense",
          dateTimeFmt.format(Date(tx.timestampMillis)),
          tx.name,
          tx.category.name,
          tx.amount.toString(),
          worthItText,
          if (tx.isUpiPerson) "UPI transfer" else "Direct spend",
        )
      )
      count++
    }

    snapshot.fixedCosts.forEach { cost ->
      sb.appendLine(
        csvRow(
          "FixedCost",
          "",
          cost.name,
          "FIXED_COST",
          cost.monthlyAmount.toString(),
          "",
          "Monthly fixed cost",
        )
      )
      count++
    }

    snapshot.subscriptions.sortedByNextRenewal().forEach { resolved ->
      val sub = resolved.item
      sb.appendLine(
        csvRow(
          "Subscription",
          dateFmt.format(Date(resolved.nextRenewalMillis)),
          sub.name,
          "SUBSCRIPTION",
          sub.amount.toString(),
          "",
          "${sub.cycle.name} (equiv Rs ${resolved.monthlyEquivalent}/mo)",
        )
      )
      count++
    }

    snapshot.owedToMe.forEach { owed ->
      sb.appendLine(
        csvRow(
          "OwedToMe",
          dateTimeFmt.format(Date(owed.timestampMillis)),
          owed.personName,
          "OWED",
          owed.amount.toString(),
          "",
          "Pending payback",
        )
      )
      count++
    }

    snapshot.roastVerdicts.forEach { verdict ->
      sb.appendLine(
        csvRow(
          "RoastVerdict",
          verdict.dateKey,
          "Nightly Roast",
          verdict.tone.name,
          verdict.spent.toString(),
          "",
          "Budget ${verdict.dailyBudget} | ${verdict.message}",
        )
      )
      count++
    }

    sb.appendLine(
      csvRow(
        "Profile",
        currentDateKey(),
        "Monthly Income & Goal",
        if (snapshot.smartBudgetMode) "SMART" else "SIMPLE",
        (snapshot.savedMonthlyIncome ?: 100_000).toString(),
        "",
        "MonthlySavingsGoal=${snapshot.monthlySavingsGoal}; JarGoal=${snapshot.savingsGoal.name}:${snapshot.savingsGoal.targetAmount}",
      )
    )
    count++

    return sb.toString() to count
  }

  private fun csvRow(vararg cols: String): String {
    return cols.joinToString(",") { raw ->
      val cleaned = raw.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
      "\"${cleaned.replace("\"", "\"\"")}\""
    }
  }

  private fun loadCurrentHistory(): List<TodayExpense> {
    val raw = prefs.getString(KEY_EXPENSE_HISTORY, null)
    return if (!raw.isNullOrBlank()) {
      parseExpensesJson(raw)
    } else {
      _state.value.expenseHistory.ifEmpty { _state.value.weeklyExpenses }
    }
  }

  private fun serializeExpenses(expenses: List<TodayExpense>): String {
    val array = JSONArray()
    expenses.forEach { tx ->
      val obj =
        JSONObject().apply {
          put("id", tx.id)
          put("name", tx.name)
          put("amount", tx.amount)
          put("category", tx.category.name)
          put("timestampMillis", tx.timestampMillis)
          put("isUpiPerson", tx.isUpiPerson)
          if (tx.worthItRating != null) {
            put("worthItRating", tx.worthItRating.name)
          }
        }
      array.put(obj)
    }
    return array.toString()
  }

  private fun persistExpenses(expenses: List<TodayExpense>, recoveredToday: Int) {
    prefs
      .edit()
      .putString(KEY_EXPENSES_DATE, currentDateKey())
      .putString(KEY_TODAY_EXPENSES, serializeExpenses(expenses))
      .putInt(KEY_RECOVERED_TODAY, recoveredToday)
      .apply()
  }

  private fun persistExpenseHistory(expenses: List<TodayExpense>) {
    val serialized = serializeExpenses(expenses)
    prefs
      .edit()
      .putString(KEY_EXPENSE_HISTORY, serialized)
      .putString(KEY_WEEKLY_EXPENSES, serializeExpenses(computeWeekly(expenses)))
      .apply()
  }

  private fun persistOwed(owedList: List<OwedEntry>) {
    val array = JSONArray()
    owedList.forEach { entry ->
      val obj =
        JSONObject().apply {
          put("id", entry.id)
          put("personName", entry.personName)
          put("amount", entry.amount)
          put("timestampMillis", entry.timestampMillis)
        }
      array.put(obj)
    }
    prefs.edit().putString(KEY_OWED_TO_ME, array.toString()).apply()
  }

  private fun persistRecipients(recipients: List<String>) {
    val array = JSONArray()
    recipients.forEach { array.put(it) }
    prefs.edit().putString(KEY_RECENT_RECIPIENTS, array.toString()).apply()
  }

  private fun persistVerdicts(verdicts: List<RoastVerdict>) {
    val array = JSONArray()
    verdicts.forEach { verdict ->
      val obj =
        JSONObject().apply {
          put("id", verdict.id)
          put("dateKey", verdict.dateKey)
          put("displayDate", verdict.displayDate)
          put("dailyBudget", verdict.dailyBudget)
          put("spent", verdict.spent)
          put("isOverBudget", verdict.isOverBudget)
          put("tone", verdict.tone.name)
          put("message", verdict.message)
          put("usedFallback", verdict.usedFallback)
          put("timestampMillis", verdict.timestampMillis)
        }
      array.put(obj)
    }
    prefs.edit().putString(KEY_ROAST_VERDICTS, array.toString()).apply()
  }

  private fun persistBadgeSet(key: String, badges: Set<RewardBadgeId>) {
    val array = JSONArray()
    badges.forEach { array.put(it.name) }
    prefs.edit().putString(key, array.toString()).apply()
  }

  private fun parseBadgeSet(raw: String?): Set<RewardBadgeId> {
    if (raw.isNullOrBlank()) return emptySet()
    return runCatching {
      val array = JSONArray(raw)
      buildSet {
        for (i in 0 until array.length()) {
          val name = array.optString(i)
          RewardBadgeId.entries.firstOrNull { it.name == name }?.let { add(it) }
        }
      }
    }.getOrDefault(emptySet())
  }

  private fun parseExpensesJson(raw: String?): List<TodayExpense> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
          val name = obj.optString("name").takeIf { it.isNotBlank() } ?: continue
          val amount = obj.optInt("amount", 0)
          if (amount <= 0) continue
          val catName = obj.optString("category", ExpenseCategory.OTHER.name)
          val category =
            ExpenseCategory.entries.firstOrNull { it.name == catName } ?: ExpenseCategory.OTHER
          val ts = obj.optLong("timestampMillis", System.currentTimeMillis())
          val isUpiPerson = obj.optBoolean("isUpiPerson", false)
          val ratingStr = obj.optString("worthItRating", "")
          val rating = WorthItRating.entries.firstOrNull { it.name == ratingStr }
          add(
            TodayExpense(
              id = id,
              name = name,
              amount = amount,
              category = category,
              timestampMillis = ts,
              isUpiPerson = isUpiPerson,
              worthItRating = rating,
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun parseOwedJson(raw: String?): List<OwedEntry> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
          val personName = obj.optString("personName").takeIf { it.isNotBlank() } ?: continue
          val amount = obj.optInt("amount", 0)
          if (amount <= 0) continue
          val ts = obj.optLong("timestampMillis", System.currentTimeMillis())
          add(
            OwedEntry(
              id = id,
              personName = personName,
              amount = amount,
              timestampMillis = ts,
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun parseRecipientsJson(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val value = array.optString(i).trim()
          if (value.isNotEmpty()) add(value)
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun parseVerdictsJson(raw: String?): List<RoastVerdict> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
          val dateKey = obj.optString("dateKey").takeIf { it.isNotBlank() } ?: continue
          val displayDate = obj.optString("displayDate").takeIf { it.isNotBlank() } ?: dateKey
          val dailyBudget = obj.optInt("dailyBudget", 0)
          val spent = obj.optInt("spent", 0)
          val isOverBudget = obj.optBoolean("isOverBudget", spent > dailyBudget)
          val toneName = obj.optString("tone", RoastTone.SAVAGE.name)
          val tone = RoastTone.entries.firstOrNull { it.name == toneName } ?: RoastTone.SAVAGE
          val message = obj.optString("message").takeIf { it.isNotBlank() } ?: continue
          val usedFallback = obj.optBoolean("usedFallback", false)
          val ts = obj.optLong("timestampMillis", System.currentTimeMillis())
          add(
            RoastVerdict(
              id = id,
              dateKey = dateKey,
              displayDate = displayDate,
              dailyBudget = dailyBudget,
              spent = spent,
              isOverBudget = isOverBudget,
              tone = tone,
              message = message,
              usedFallback = usedFallback,
              timestampMillis = ts,
            )
          )
        }
      }.take(7)
    }.getOrDefault(emptyList())
  }

  private fun persistFixedCosts(items: List<FixedCostItem>) {
    val array = JSONArray()
    items.forEach { item ->
      val obj =
        JSONObject().apply {
          put("id", item.id)
          put("name", item.name)
          put("monthlyAmount", item.monthlyAmount)
        }
      array.put(obj)
    }
    prefs.edit().putString(KEY_FIXED_COSTS, array.toString()).apply()
  }

  private fun parseFixedCostsJson(raw: String?): List<FixedCostItem> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
          val name = obj.optString("name").trim().takeIf { it.isNotEmpty() } ?: continue
          val amount = obj.optInt("monthlyAmount", 0)
          if (amount <= 0) continue
          add(FixedCostItem(id = id, name = name, monthlyAmount = amount))
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun persistSubscriptions(subscriptions: List<SubscriptionItem>) {
    val array = JSONArray()
    subscriptions.forEach { sub ->
      val obj =
        JSONObject().apply {
          put("id", sub.id)
          put("name", sub.name)
          put("amount", sub.amount)
          put("cycle", sub.cycle.name)
          put("renewalYear", sub.renewalYear)
          put("renewalMonth", sub.renewalMonth)
          put("renewalDay", sub.renewalDay)
        }
      array.put(obj)
    }
    prefs.edit().putString(KEY_SUBSCRIPTIONS, array.toString()).apply()
  }

  private fun parseSubscriptionsJson(raw: String?): List<SubscriptionItem> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
          val name = obj.optString("name").takeIf { it.isNotBlank() } ?: continue
          val amount = obj.optInt("amount", 0)
          if (amount <= 0) continue
          val cycleStr = obj.optString("cycle", BillingCycle.MONTHLY.name)
          val cycle = BillingCycle.entries.firstOrNull { it.name == cycleStr } ?: BillingCycle.MONTHLY
          val year = obj.optInt("renewalYear", 2026)
          val month = obj.optInt("renewalMonth", 1).coerceIn(1, 12)
          val day = obj.optInt("renewalDay", 1).coerceIn(1, 31)
          add(
            SubscriptionItem(
              id = id,
              name = name,
              amount = amount,
              cycle = cycle,
              renewalYear = year,
              renewalMonth = month,
              renewalDay = day,
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun mergeCustomChips(
    existing: List<QuickExpenseChip>,
    addedExpenses: List<TodayExpense>,
  ): List<QuickExpenseChip> {
    val customAdditions =
      addedExpenses
        .filter { !it.isUpiPerson && it.name.trim().lowercase() !in BUILT_IN_PRESET_NAMES }
        .map { QuickExpenseChip(name = it.name.trim(), amount = it.amount, category = it.category) }
    if (customAdditions.isEmpty()) return existing

    val merged = mutableListOf<QuickExpenseChip>()
    (customAdditions + existing).forEach { chip ->
      if (merged.none { it.name.equals(chip.name, ignoreCase = true) }) {
        merged.add(chip)
      }
    }
    return merged.take(5)
  }

  private fun persistQuickChipAmounts(amounts: Map<String, Int>) {
    val obj = JSONObject()
    amounts.forEach { (k, v) -> obj.put(k, v) }
    prefs.edit().putString(KEY_QUICK_CHIP_AMOUNTS, obj.toString()).apply()
  }

  private fun parseQuickChipAmounts(raw: String?): Map<String, Int> {
    if (raw.isNullOrBlank()) return emptyMap()
    return runCatching {
      val obj = JSONObject(raw)
      buildMap {
        val keys = obj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          val v = obj.optInt(k, 0)
          if (v > 0) put(k.lowercase(), v)
        }
      }
    }.getOrDefault(emptyMap())
  }

  private fun persistCustomQuickChips(chips: List<QuickExpenseChip>) {
    val array = JSONArray()
    chips.forEach { chip ->
      val obj =
        JSONObject().apply {
          put("name", chip.name)
          put("amount", chip.amount)
          put("category", chip.category.name)
        }
      array.put(obj)
    }
    prefs.edit().putString(KEY_CUSTOM_QUICK_CHIPS, array.toString()).apply()
  }

  private fun parseCustomQuickChips(raw: String?): List<QuickExpenseChip> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val name = obj.optString("name").trim().takeIf { it.isNotEmpty() } ?: continue
          val amount = obj.optInt("amount", 0)
          if (amount <= 0) continue
          val catName = obj.optString("category", ExpenseCategory.OTHER.name)
          val category =
            ExpenseCategory.entries.firstOrNull { it.name == catName } ?: ExpenseCategory.OTHER
          add(QuickExpenseChip(name = name, amount = amount, category = category))
        }
      }.take(5)
    }.getOrDefault(emptyList())
  }

  private companion object {
    val BUILT_IN_PRESET_NAMES = setOf("coffee", "blinkit", "zepto", "swiggy", "cab")
    const val PREFS_NAME = "rupee_roast_local_storage"
    const val KEY_INTRO_SEEN = "introSeen"
    const val KEY_LOGGED_IN_EMAIL = "loggedInEmail"
    const val KEY_MONTHLY_INCOME = "monthlyIncome"
    const val KEY_SMART_BUDGET_MODE = "smartBudgetMode"
    const val KEY_FIXED_COSTS = "fixedCosts"
    const val KEY_MONTHLY_SAVINGS_GOAL = "monthlySavingsGoal"
    const val KEY_SUBSCRIPTIONS = "subscriptions"
    const val KEY_EXPENSES_DATE = "todayExpensesDate"
    const val KEY_TODAY_EXPENSES = "todayExpenses"
    const val KEY_WEEKLY_EXPENSES = "weeklyExpenses"
    const val KEY_EXPENSE_HISTORY = "expenseHistory"
    const val KEY_RECOVERED_TODAY = "recoveredToday"
    const val KEY_OWED_TO_ME = "owedToMe"
    const val KEY_RECENT_RECIPIENTS = "recentRecipients"
    const val KEY_ROAST_VERDICTS = "roastVerdicts"
    const val KEY_SELECTED_TONE = "selectedRoastTone"
    const val KEY_LAST_AUTO_ROAST_DATE = "lastAutoRoastDate"
    const val KEY_UNLOCKED_BADGES = "unlockedBadges"
    const val KEY_CELEBRATED_BADGES = "celebratedBadges"
    const val KEY_BADGE_LOGIC_V2_MIGRATED = "badgeLogicV2Migrated"
    const val KEY_SAVINGS_GOAL_NAME = "savingsGoalName"
    const val KEY_SAVINGS_GOAL_AMOUNT = "savingsGoalAmount"
    const val KEY_QUICK_CHIP_AMOUNTS = "quickChipAmounts"
    const val KEY_CUSTOM_QUICK_CHIPS = "customQuickChips"
  }
}
