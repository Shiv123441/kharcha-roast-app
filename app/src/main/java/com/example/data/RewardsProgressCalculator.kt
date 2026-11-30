package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class DayDotStatus {
  HIT,
  MISS,
  EMPTY,
}

data class FourteenDayDot(
  val dateKey: String,
  val dayInitial: String,
  val isToday: Boolean,
  val status: DayDotStatus,
)

data class LoggedDaySummary(
  val dateKey: String,
  val spent: Int,
  val budget: Int,
  val expenses: List<TodayExpense>,
  val hasVerdict: Boolean,
) {
  val isUnderBudget: Boolean
    get() = spent <= budget

  val status: DayDotStatus
    get() = if (isUnderBudget) DayDotStatus.HIT else DayDotStatus.MISS
}

data class StreakAndDotsResult(
  val currentStreak: Int,
  val maxConsecutiveUnderBudgetDays: Int,
  val dots: List<FourteenDayDot>,
  val loggedDaysByDate: Map<String, LoggedDaySummary>,
  val totalJarSavings: Int,
)

/**
 * Single source of truth for streak, 14-day dots, badge eligibility, and savings jar.
 *
 * Rules:
 * - A day is logged only if at least one expense was added that day or a RoastVerdict was saved for it.
 * - A day is under budget only if it is logged AND spent <= that day's budget.
 * - Unlogged days are neutral: they do not add to or break the streak, and add nothing to the jar.
 */
fun computeStreakAndDots(
  expenseHistory: List<TodayExpense>,
  verdicts: List<RoastVerdict>,
  dailyBudget: Int,
  nowMillis: Long = System.currentTimeMillis(),
): StreakAndDotsResult {
  val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  val dayLetterFormat = SimpleDateFormat("EEEEE", Locale.getDefault())
  val todayKey = keyFormat.format(Date(nowMillis))

  val expensesByDate =
    expenseHistory
      .groupBy { keyFormat.format(Date(it.timestampMillis)) }
      .filterKeys { it <= todayKey }

  val verdictsByDate =
    verdicts
      .filter { it.dateKey <= todayKey }
      .associateBy { it.dateKey }

  val allLoggedKeys = (expensesByDate.keys + verdictsByDate.keys).sorted()
  val loggedDaysByDate = LinkedHashMap<String, LoggedDaySummary>(allLoggedKeys.size)

  for (key in allLoggedKeys) {
    val dayExpenses = expensesByDate[key].orEmpty()
    val verdict = verdictsByDate[key]
    if (dayExpenses.isEmpty() && verdict == null) continue

    val spent =
      if (dayExpenses.isNotEmpty()) {
        dayExpenses.sumOf { it.amount }
      } else {
        verdict!!.spent
      }
    val effectiveBudget =
      if (key != todayKey && verdict != null && verdict.dailyBudget > 0) {
        verdict.dailyBudget
      } else {
        dailyBudget
      }

    loggedDaysByDate[key] =
      LoggedDaySummary(
        dateKey = key,
        spent = spent,
        budget = effectiveBudget,
        expenses = dayExpenses,
        hasVerdict = verdict != null,
      )
  }

  val dots =
    (13 downTo 0).map { daysBack ->
      val cal =
        Calendar.getInstance().apply {
          timeInMillis = nowMillis
          add(Calendar.DAY_OF_YEAR, -daysBack)
        }
      val date = cal.time
      val key = keyFormat.format(date)
      val status = loggedDaysByDate[key]?.status ?: DayDotStatus.EMPTY

      FourteenDayDot(
        dateKey = key,
        dayInitial = if (daysBack == 0) "T" else dayLetterFormat.format(date),
        isToday = daysBack == 0,
        status = status,
      )
    }

  var currentStreak = 0
  for (key in allLoggedKeys.asReversed()) {
    val day = loggedDaysByDate[key] ?: continue
    if (day.isUnderBudget) {
      currentStreak++
    } else {
      break
    }
  }

  var running = 0
  var maxConsecutiveUnderBudgetDays = 0
  for (key in allLoggedKeys) {
    val day = loggedDaysByDate[key] ?: continue
    if (day.isUnderBudget) {
      running++
      if (running > maxConsecutiveUnderBudgetDays) {
        maxConsecutiveUnderBudgetDays = running
      }
    } else {
      running = 0
    }
  }

  val totalJarSavings =
    loggedDaysByDate.values.sumOf { day ->
      if (day.isUnderBudget) (day.budget - day.spent).coerceAtLeast(0) else 0
    }

  return StreakAndDotsResult(
    currentStreak = currentStreak,
    maxConsecutiveUnderBudgetDays = maxConsecutiveUnderBudgetDays,
    dots = dots,
    loggedDaysByDate = loggedDaysByDate,
    totalJarSavings = totalJarSavings,
  )
}

fun evaluateEarnedBadges(streakResult: StreakAndDotsResult): Set<RewardBadgeId> {
  val loggedDays = streakResult.loggedDaysByDate.values.toList()
  if (loggedDays.isEmpty()) return emptySet()

  val earned = mutableSetOf<RewardBadgeId>()

  // First Day Under: 1 logged day under budget
  if (loggedDays.any { it.isUnderBudget }) {
    earned += RewardBadgeId.FIRST_DAY_UNDER
  }

  // 3-Day Streak and 7-Day Streak: that many logged days in a row under budget
  if (streakResult.maxConsecutiveUnderBudgetDays >= 3) {
    earned += RewardBadgeId.THREE_DAY_STREAK
  }
  if (streakResult.maxConsecutiveUnderBudgetDays >= 7) {
    earned += RewardBadgeId.SEVEN_DAY_STREAK
  }

  // Regret Free Day: a logged day with >= 1 expense marked Worth it and 0 marked Regret
  val hasRegretFreeDay =
    loggedDays.any { day ->
      day.expenses.isNotEmpty() &&
        day.expenses.any { it.worthItRating == WorthItRating.WORTH_IT } &&
        day.expenses.none { it.worthItRating == WorthItRating.REGRET }
    }
  if (hasRegretFreeDay) {
    earned += RewardBadgeId.REGRET_FREE_DAY
  }

  // No Swiggy Week: 7 logged days with no expense named Swiggy
  var swiggyFreeLoggedStreak = 0
  var maxSwiggyFreeLoggedStreak = 0
  for (day in loggedDays) {
    val hasSwiggy = day.expenses.any { it.name.contains("swiggy", ignoreCase = true) }
    if (!hasSwiggy) {
      swiggyFreeLoggedStreak++
      if (swiggyFreeLoggedStreak > maxSwiggyFreeLoggedStreak) {
        maxSwiggyFreeLoggedStreak = swiggyFreeLoggedStreak
      }
    } else {
      swiggyFreeLoggedStreak = 0
    }
  }
  if (maxSwiggyFreeLoggedStreak >= 7) {
    earned += RewardBadgeId.NO_SWIGGY_WEEK
  }

  // Coffee Cutter: a day with no coffee after 3 earlier days that had coffee
  var earlierCoffeeDays = 0
  var earnedCoffeeCutter = false
  for (day in loggedDays) {
    val hasCoffee = day.expenses.any { it.name.contains("coffee", ignoreCase = true) }
    if (hasCoffee) {
      earlierCoffeeDays++
    } else if (earlierCoffeeDays >= 3) {
      earnedCoffeeCutter = true
      break
    }
  }
  if (earnedCoffeeCutter) {
    earned += RewardBadgeId.COFFEE_CUTTER
  }

  return earned
}
