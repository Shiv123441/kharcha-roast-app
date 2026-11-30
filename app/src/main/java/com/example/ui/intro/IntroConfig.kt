package com.example.ui.intro

import android.content.Context
import androidx.compose.ui.text.font.createFontFamilyResolver
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.UnboundedFontFamily
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun currentDaysInMonth(): Int {
  return Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH).coerceAtLeast(28)
}

data class IntroConfig(
  val monthlyIncome: Int = EXAMPLE_MONTHLY_INCOME,
  val isCustomIncome: Boolean = false,
  val monthlyFixedCostsTotal: Int = 0,
  val monthlySubscriptionsTotal: Int = 0,
  val monthlySavingsGoal: Int = 0,
  val smartBudgetMode: Boolean = true,
  val daysInMonth: Int = currentDaysInMonth(),
) {
  val rawMonthlySpendable: Int
    get() =
      if (smartBudgetMode) {
        monthlyIncome - monthlyFixedCostsTotal - monthlySubscriptionsTotal - monthlySavingsGoal
      } else {
        monthlyIncome
      }

  val isSmartBudgetExhausted: Boolean
    get() = smartBudgetMode && rawMonthlySpendable <= 0

  val effectiveMonthlySpendable: Int
    get() = rawMonthlySpendable.coerceAtLeast(0)

  val dailyBudget: Int
    get() =
      if (smartBudgetMode) {
        if (rawMonthlySpendable <= 0) {
          0
        } else {
          (rawMonthlySpendable.toFloat() / daysInMonth.toFloat()).roundToInt()
        }
      } else {
        (monthlyIncome / daysInMonth.toFloat()).roundToInt().coerceAtLeast(1)
      }

  val amberThreshold: Int
    get() = minOf(2500, (dailyBudget * 0.75f).roundToInt())

  companion object {
    const val EXAMPLE_MONTHLY_INCOME = 100000

    fun fromSavedIncome(
      savedMonthlyIncome: Int?,
      monthlyFixedCostsTotal: Int = 0,
      monthlySubscriptionsTotal: Int = 0,
      monthlySavingsGoal: Int = 0,
      smartBudgetMode: Boolean = true,
      daysInMonth: Int = currentDaysInMonth(),
    ): IntroConfig {
      return if (savedMonthlyIncome != null && savedMonthlyIncome > 0) {
        IntroConfig(
          monthlyIncome = savedMonthlyIncome,
          isCustomIncome = true,
          monthlyFixedCostsTotal = monthlyFixedCostsTotal,
          monthlySubscriptionsTotal = monthlySubscriptionsTotal,
          monthlySavingsGoal = monthlySavingsGoal,
          smartBudgetMode = smartBudgetMode,
          daysInMonth = daysInMonth,
        )
      } else {
        IntroConfig(
          monthlyIncome = EXAMPLE_MONTHLY_INCOME,
          isCustomIncome = false,
          monthlyFixedCostsTotal = monthlyFixedCostsTotal,
          monthlySubscriptionsTotal = monthlySubscriptionsTotal,
          monthlySavingsGoal = monthlySavingsGoal,
          smartBudgetMode = smartBudgetMode,
          daysInMonth = daysInMonth,
        )
      }
    }
  }
}

fun formatRupeesEnIn(amount: Int): String {
  val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
  return "₹${formatter.format(amount)}"
}

suspend fun preloadIntroFonts(context: Context) {
  withContext(Dispatchers.Default) {
    runCatching {
      val resolver = createFontFamilyResolver(context.applicationContext)
      resolver.resolve(UnboundedFontFamily).value
      resolver.resolve(FigtreeFontFamily).value
    }
  }
}
