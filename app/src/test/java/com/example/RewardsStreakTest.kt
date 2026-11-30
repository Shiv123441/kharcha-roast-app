package com.example

import com.example.data.DayDotStatus
import com.example.data.ExpenseCategory
import com.example.data.RewardBadgeId
import com.example.data.RoastTone
import com.example.data.RoastVerdict
import com.example.data.TodayExpense
import com.example.data.WorthItRating
import com.example.data.computeStreakAndDots
import com.example.data.evaluateEarnedBadges
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RewardsStreakTest {

  private val dailyBudget = 3333
  private val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

  private fun fixedNowMillis(): Long {
    return Calendar.getInstance().apply {
      set(2026, Calendar.NOVEMBER, 29, 14, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
  }

  private fun millisDaysAgo(nowMillis: Long, daysAgo: Int): Long {
    return Calendar.getInstance().apply {
      timeInMillis = nowMillis
      add(Calendar.DAY_OF_YEAR, -daysAgo)
    }.timeInMillis
  }

  private fun expense(
    id: String,
    name: String,
    amount: Int,
    timestampMillis: Long,
    category: ExpenseCategory = ExpenseCategory.FOOD,
    worthItRating: WorthItRating? = null,
  ) = TodayExpense(
    id = id,
    name = name,
    amount = amount,
    category = category,
    timestampMillis = timestampMillis,
    worthItRating = worthItRating,
  )

  private fun verdictForDay(
    nowMillis: Long,
    daysAgo: Int,
    spent: Int,
    budget: Int = dailyBudget,
  ): RoastVerdict {
    val ts = millisDaysAgo(nowMillis, daysAgo)
    val key = keyFormat.format(Date(ts))
    return RoastVerdict(
      id = "v-$daysAgo",
      dateKey = key,
      displayDate = key,
      dailyBudget = budget,
      spent = spent,
      isOverBudget = spent > budget,
      tone = RoastTone.SAVAGE,
      message = "Test verdict",
      usedFallback = false,
      timestampMillis = ts,
    )
  }

  @Test
  fun emptyHistory_hasZeroStreakAllEmptyDotsZeroSavingsAndNoBadges() {
    val now = fixedNowMillis()
    val result = computeStreakAndDots(emptyList(), emptyList(), dailyBudget, now)

    assertEquals(0, result.currentStreak)
    assertEquals(14, result.dots.size)
    assertTrue(result.dots.all { it.status == DayDotStatus.EMPTY })
    assertEquals(0, result.totalJarSavings)
    assertTrue(evaluateEarnedBadges(result).isEmpty())
  }

  @Test
  fun singleTenRupeeExpenseFiveDaysAgo_givesOneDayStreakOneDotOneBadgeAndOneDaySavings() {
    val now = fixedNowMillis()
    val fiveDaysAgo = millisDaysAgo(now, 5)
    val expenses = listOf(expense("e1", "Tea", 10, fiveDaysAgo))

    val result = computeStreakAndDots(expenses, emptyList(), dailyBudget, now)
    val badges = evaluateEarnedBadges(result)

    assertEquals(1, result.currentStreak)
    assertEquals(1, result.dots.count { it.status == DayDotStatus.HIT })
    assertEquals(0, result.dots.count { it.status == DayDotStatus.MISS })
    assertEquals(13, result.dots.count { it.status == DayDotStatus.EMPTY })
    assertEquals(DayDotStatus.HIT, result.dots[13 - 5].status)
    assertEquals(dailyBudget - 10, result.totalJarSavings)
    assertEquals(setOf(RewardBadgeId.FIRST_DAY_UNDER), badges)
  }

  @Test
  fun unloggedDaysAreNeutral_doNotAddOrBreakStreakOrAddSavings() {
    val now = fixedNowMillis()
    val expenses =
      listOf(
        expense("e1", "Lunch", 300, millisDaysAgo(now, 4)),
        expense("e2", "Snacks", 100, millisDaysAgo(now, 1)),
      )

    val result = computeStreakAndDots(expenses, emptyList(), dailyBudget, now)

    assertEquals(2, result.currentStreak)
    assertEquals(2, result.dots.count { it.status == DayDotStatus.HIT })
    assertEquals(12, result.dots.count { it.status == DayDotStatus.EMPTY })
    assertEquals((dailyBudget - 300) + (dailyBudget - 100), result.totalJarSavings)
  }

  @Test
  fun overBudgetLoggedDay_breaksStreakAndAddsRedDot() {
    val now = fixedNowMillis()
    val expenses =
      listOf(
        expense("e1", "Lunch", 200, millisDaysAgo(now, 4)),
        expense("e2", "Rent", 5000, millisDaysAgo(now, 2), ExpenseCategory.BILLS),
        expense("e3", "Tea", 50, millisDaysAgo(now, 1)),
      )

    val result = computeStreakAndDots(expenses, emptyList(), dailyBudget, now)

    assertEquals(1, result.currentStreak)
    assertEquals(2, result.dots.count { it.status == DayDotStatus.HIT })
    assertEquals(1, result.dots.count { it.status == DayDotStatus.MISS })
    assertEquals(DayDotStatus.MISS, result.dots[13 - 2].status)
    assertEquals((dailyBudget - 200) + (dailyBudget - 50), result.totalJarSavings)
  }

  @Test
  fun endMyDayVerdictWithZeroExpenses_countsAsLoggedUnderBudgetDay() {
    val now = fixedNowMillis()
    val verdicts = listOf(verdictForDay(now, daysAgo = 0, spent = 0))

    val result = computeStreakAndDots(emptyList(), verdicts, dailyBudget, now)

    assertEquals(1, result.currentStreak)
    assertEquals(DayDotStatus.HIT, result.dots.last().status)
    assertEquals(dailyBudget, result.totalJarSavings)
  }

  @Test
  fun badges_requireRealLoggedDaysAndExactCoffeeAndSwiggyAndRegretRules() {
    val now = fixedNowMillis()
    // 3 earlier coffee days + 4 non-coffee days = 7 logged days total without Swiggy
    val expenses =
      listOf(
        expense("c1", "Morning Coffee", 120, millisDaysAgo(now, 6)),
        expense("c2", "Iced Coffee", 180, millisDaysAgo(now, 5)),
        expense("c3", "Filter Coffee", 80, millisDaysAgo(now, 4)),
        expense("d4", "Metro", 60, millisDaysAgo(now, 3), ExpenseCategory.TRANSPORT),
        expense("d5", "Lunch", 250, millisDaysAgo(now, 2)),
        expense("d6", "Snacks", 90, millisDaysAgo(now, 1)),
        expense(
          "d7",
          "Dinner",
          300,
          millisDaysAgo(now, 0),
          worthItRating = WorthItRating.WORTH_IT,
        ),
      )

    val result = computeStreakAndDots(expenses, emptyList(), dailyBudget, now)
    val badges = evaluateEarnedBadges(result)

    assertEquals(7, result.currentStreak)
    assertTrue(RewardBadgeId.FIRST_DAY_UNDER in badges)
    assertTrue(RewardBadgeId.THREE_DAY_STREAK in badges)
    assertTrue(RewardBadgeId.SEVEN_DAY_STREAK in badges)
    assertTrue(RewardBadgeId.NO_SWIGGY_WEEK in badges)
    assertTrue(RewardBadgeId.COFFEE_CUTTER in badges)
    assertTrue(RewardBadgeId.REGRET_FREE_DAY in badges)

    // Verify COFFEE_CUTTER does NOT unlock after only 2 coffee days + 1 non-coffee day
    val twoCoffeeDays =
      listOf(
        expense("a1", "Coffee", 100, millisDaysAgo(now, 2)),
        expense("a2", "Coffee", 100, millisDaysAgo(now, 1)),
        expense("a3", "Tea", 40, millisDaysAgo(now, 0)),
      )
    val twoCoffeeBadges =
      evaluateEarnedBadges(computeStreakAndDots(twoCoffeeDays, emptyList(), dailyBudget, now))
    assertFalse(RewardBadgeId.COFFEE_CUTTER in twoCoffeeBadges)
    assertTrue(RewardBadgeId.THREE_DAY_STREAK in twoCoffeeBadges)
  }
}
