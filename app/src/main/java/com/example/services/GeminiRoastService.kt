package com.example.services

import android.util.Log
import com.example.data.ExpenseCategory
import com.example.data.RoastTone
import com.example.data.TodayExpense
import com.example.data.WorthItRating
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiRoastService"
private const val GEMINI_TIMEOUT_MS = 15_000L

data class RoastGenerationResult(
  val text: String,
  val usedFallback: Boolean,
)

data class MonthlySummaryResult(
  val text: String,
  val usedFallback: Boolean,
)

class GeminiRoastService {

  private val model by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig =
        generationConfig {
          temperature = 0.85f
          maxOutputTokens = 220
        },
    )
  }

  private val indianFormatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))

  suspend fun generateDailyRoast(
    dailyBudget: Int,
    expenses: List<TodayExpense>,
    tone: RoastTone,
  ): RoastGenerationResult {
    val totalSpent = expenses.sumOf { it.amount }
    val prompt =
      buildPrivacySafePrompt(
        dailyBudget = dailyBudget,
        totalSpent = totalSpent,
        expenses = expenses,
        tone = tone,
      )

    return try {
      val response =
        withTimeout(GEMINI_TIMEOUT_MS) {
          model.generateContent(prompt)
        }
      val text = response.text?.trim().orEmpty()
      if (text.isNotBlank()) {
        RoastGenerationResult(text = text, usedFallback = false)
      } else {
        Log.w(TAG, "Gemini returned blank roast response, using fallback.")
        RoastGenerationResult(
          text = buildFallbackRoast(dailyBudget, totalSpent, expenses, tone),
          usedFallback = true,
        )
      }
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Gemini daily roast timed out after 15s: ${e.message}", e)
      RoastGenerationResult(
        text = buildFallbackRoast(dailyBudget, totalSpent, expenses, tone),
        usedFallback = true,
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Gemini daily roast failed [${e::class.java.simpleName}]: ${e.message}", e)
      RoastGenerationResult(
        text = buildFallbackRoast(dailyBudget, totalSpent, expenses, tone),
        usedFallback = true,
      )
    }
  }

  suspend fun generateRegretInsight(
    regretExpenses: List<TodayExpense>,
  ): String {
    if (regretExpenses.isEmpty()) return ""

    val timeFormat = SimpleDateFormat("h a", Locale.getDefault())
    val summaryLines =
      regretExpenses
        .sortedByDescending { it.timestampMillis }
        .take(25)
        .joinToString("\n") { tx ->
          val cal = Calendar.getInstance().apply { timeInMillis = tx.timestampMillis }
          val hour = cal.get(Calendar.HOUR_OF_DAY)
          val timeBucket =
            when {
              hour >= 23 || hour < 4 -> "after 11 PM"
              hour >= 20 -> "late evening (${timeFormat.format(Date(tx.timestampMillis))})"
              hour < 12 -> "morning (${timeFormat.format(Date(tx.timestampMillis))})"
              else -> "around ${timeFormat.format(Date(tx.timestampMillis))}"
            }
          "- ${tx.name} (${tx.category.name.lowercase()}): ₹${indianFormatter.format(tx.amount)} at $timeBucket"
        }

    val prompt =
      """
      You are Kharcha Roast's spending pattern analyst.
      Write ONE short, punchy sentence (max 14 words) summarizing the user's biggest regret pattern from this week's regret-marked expenses.
      Example style: "You regret most of your Swiggy orders after 11 PM."
      Output plain text only—no quotes, no markdown, no emojis.

      This week's regret expenses:
      $summaryLines
      """.trimIndent()

    return try {
      val response =
        withTimeout(GEMINI_TIMEOUT_MS) {
          model.generateContent(prompt)
        }
      val text = response.text?.trim().orEmpty()
      if (text.isNotBlank()) text else buildFallbackRegretInsight(regretExpenses)
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Gemini regret insight timed out after 15s: ${e.message}", e)
      buildFallbackRegretInsight(regretExpenses)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Gemini regret insight failed [${e::class.java.simpleName}]: ${e.message}", e)
      buildFallbackRegretInsight(regretExpenses)
    }
  }

  fun buildFallbackRegretInsight(regretExpenses: List<TodayExpense>): String {
    if (regretExpenses.isEmpty()) return ""
    val topMerchant =
      regretExpenses
        .groupBy { it.name.trim() }
        .maxByOrNull { (_, list) -> list.sumOf { it.amount } }
        ?.key
    val topList =
      if (topMerchant != null) {
        regretExpenses.filter { it.name.equals(topMerchant, ignoreCase = true) }
      } else {
        regretExpenses
      }
    val lateCount =
      topList.count { tx ->
        val hour = Calendar.getInstance().apply { timeInMillis = tx.timestampMillis }.get(Calendar.HOUR_OF_DAY)
        hour >= 21 || hour < 4
      }
    return if (topMerchant != null && lateCount > 0) {
      "You regret most of your $topMerchant orders late at night."
    } else if (topMerchant != null && topList.size > 1) {
      "Most of your regret this week came from repeat $topMerchant spends."
    } else {
      val topCat =
        regretExpenses
          .groupBy { it.category }
          .maxByOrNull { (_, list) -> list.sumOf { it.amount } }
          ?.key
          ?.name
          ?.lowercase() ?: "impulse"
      val total = indianFormatter.format(regretExpenses.sumOf { it.amount })
      "₹$total of regret this week clustered around $topCat spends."
    }
  }

  suspend fun generateMonthlySummary(
    monthlyIncome: Int,
    dailyBudget: Int,
    monthlyExpenses: List<TodayExpense>,
  ): MonthlySummaryResult {
    if (monthlyExpenses.isEmpty()) return MonthlySummaryResult(text = "", usedFallback = false)

    val totalSpent = monthlyExpenses.sumOf { it.amount }
    val categoryTotals =
      monthlyExpenses
        .groupBy { it.category }
        .entries
        .sortedByDescending { (_, list) -> list.sumOf { it.amount } }
        .joinToString("\n") { (cat, list) ->
          "- ${cat.name.lowercase().replaceFirstChar { it.uppercase() }}: ₹${indianFormatter.format(list.sumOf { it.amount })} (${list.size} items)"
        }

    val topMerchants =
      monthlyExpenses
        .groupBy { it.name.trim() }
        .entries
        .sortedByDescending { (_, list) -> list.sumOf { it.amount } }
        .take(5)
        .joinToString("\n") { (merchant, list) ->
          "- $merchant: ₹${indianFormatter.format(list.sumOf { it.amount })} (${list.size}x)"
        }

    val prompt =
      """
      You are Kharcha Roast, a helpful personal finance friend.
      Write a plain-language summary of this month in EXACTLY 4 short lines:
      Line 1: State total spent this month vs the ₹${indianFormatter.format(monthlyIncome)} monthly income (₹${indianFormatter.format(dailyBudget)}/day target).
      Line 2: Call out the biggest spending category and top merchant/place.
      Line 3: Note one honest pattern (frequency, weekend/small leaks, or whether they're pacing well).
      Line 4: Tip: Give ONE realistic, specific tip they can actually do this week.

      Rules:
      - Plain text only, 4 lines separated by newlines. No markdown, no bold, no bullet symbols.
      - Never shame essentials like rent, medicine, or groceries.

      This month's data:
      Total spent so far: ₹${indianFormatter.format(totalSpent)} across ${monthlyExpenses.size} expenses
      Categories:
      $categoryTotals
      Top places:
      $topMerchants
      """.trimIndent()

    return try {
      val response =
        withTimeout(GEMINI_TIMEOUT_MS) {
          model.generateContent(prompt)
        }
      val text = response.text?.trim().orEmpty()
      if (text.isNotBlank()) {
        MonthlySummaryResult(text = text, usedFallback = false)
      } else {
        Log.w(TAG, "Gemini monthly summary returned blank response, using fallback.")
        MonthlySummaryResult(
          text = buildFallbackMonthlySummary(monthlyIncome, dailyBudget, monthlyExpenses),
          usedFallback = true,
        )
      }
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "Gemini monthly summary timed out after 15s: ${e.message}", e)
      MonthlySummaryResult(
        text = buildFallbackMonthlySummary(monthlyIncome, dailyBudget, monthlyExpenses),
        usedFallback = true,
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Gemini monthly summary failed [${e::class.java.simpleName}]: ${e.message}", e)
      MonthlySummaryResult(
        text = buildFallbackMonthlySummary(monthlyIncome, dailyBudget, monthlyExpenses),
        usedFallback = true,
      )
    }
  }

  fun buildFallbackMonthlySummary(
    monthlyIncome: Int,
    dailyBudget: Int,
    monthlyExpenses: List<TodayExpense>,
  ): String {
    val totalSpent = monthlyExpenses.sumOf { it.amount }
    val topCatEntry =
      monthlyExpenses
        .groupBy { it.category }
        .maxByOrNull { (_, list) -> list.sumOf { it.amount } }
    val topCatName =
      topCatEntry?.key?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Everyday"
    val topCatSum = topCatEntry?.value?.sumOf { it.amount } ?: totalSpent
    val pctOfIncome = ((totalSpent.toFloat() / monthlyIncome.coerceAtLeast(1)) * 100f).toInt()

    val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val totalsByDay =
      monthlyExpenses
        .groupBy { keyFormat.format(Date(it.timestampMillis)) }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
    val totalLoggedDays = totalsByDay.size
    val daysUnderBudget = totalsByDay.values.count { it <= dailyBudget }

    return listOf(
      "Total spent this month: ₹${indianFormatter.format(totalSpent)} across ${monthlyExpenses.size} expenses ($pctOfIncome% of your ₹${indianFormatter.format(monthlyIncome)} income).",
      "Top category: $topCatName made up ₹${indianFormatter.format(topCatSum)} of your spending.",
      "Days under budget: $daysUnderBudget of $totalLoggedDays logged days stayed under your ₹${indianFormatter.format(dailyBudget)} daily limit.",
    ).joinToString("\n")
  }

  private fun buildPrivacySafePrompt(
    dailyBudget: Int,
    totalSpent: Int,
    expenses: List<TodayExpense>,
    tone: RoastTone,
  ): String {
    val diff = totalSpent - dailyBudget
    val budgetStatus =
      if (diff > 0) {
        "OVER BUDGET by ₹${indianFormatter.format(diff)}"
      } else {
        "UNDER BUDGET with ₹${indianFormatter.format(-diff)} left"
      }

    val regretExpenses = expenses.filter { it.worthItRating == WorthItRating.REGRET }
    val regretTotal = regretExpenses.sumOf { it.amount }

    // Send ONLY totals, categories, and merchant/item names.
    val categoryTotals =
      expenses
        .groupBy { it.category }
        .entries
        .sortedByDescending { entry -> entry.value.sumOf { it.amount } }
        .joinToString("\n") { (cat, list) ->
          "- ${cat.name.lowercase().replaceFirstChar { it.uppercase() }}: ₹${indianFormatter.format(list.sumOf { it.amount })}"
        }
        .ifBlank { "- None: ₹0" }

    val merchantItems =
      expenses
        .sortedByDescending { it.amount }
        .joinToString("\n") { tx ->
          val tag =
            when (tx.worthItRating) {
              WorthItRating.REGRET -> " [marked REGRET]"
              WorthItRating.WORTH_IT -> " [marked WORTH IT]"
              null -> ""
            }
          "- ${tx.name} (${tx.category.name.lowercase()}): ₹${indianFormatter.format(tx.amount)}$tag"
        }
        .ifBlank { "- No spends recorded today" }

    val regretNote =
      if (regretTotal > 0) {
        "Regret spending today: ₹${indianFormatter.format(regretTotal)} across ${regretExpenses.joinToString(", ") { it.name }}."
      } else {
        "Regret spending today: ₹0."
      }

    val toneGuidance =
      when (tone) {
        RoastTone.GENTLE ->
          "Tone: Gentle, warm, supportive friend. If over budget, softly call out the leak without guilt. If under budget, give sincere, warm praise."
        RoastTone.SAVAGE ->
          "Tone: Savage, witty, hilarious best friend. Lightly roast impulsive leaks with playful sarcasm. If under budget, give funny, genuinely impressed praise."
        RoastTone.HINGLISH ->
          "Tone: Conversational Indian Hinglish (natural mix of Hindi words in Latin script like bhai/yaar/arre/ekdum/kya scene hai + English), funny like a close college friend. If under budget, give enthusiastic Hinglish praise."
      }

    return """
      You are Kharcha Roast, a personal spending companion.
      Write EXACTLY 2 to 3 short sentences reacting to today's spending.
      $toneGuidance

      Strict rules:
      1. Name the biggest non-essential spending leak (category or habit) and mention at least ONE specific merchant or item from the list below. If there are ₹0 spends, playfully celebrate the zero-spend day in the selected tone.
      2. NEVER shame essentials such as rent, medicine, pharmacy, doctor, bills, or groceries (including Blinkit/Zepto/BigBasket groceries if applicable—focus on treats, coffee, delivery splurges, shopping, or cab rides instead).
      3. If regret spending today is above ₹0, explicitly weave that in (e.g., mentioning "₹${indianFormatter.format(regretTotal)} of today's spending was regret").
      4. If under budget, give real, genuine praise in the selected tone.
      5. Output plain text only—no markdown, no bullet points, no hashtags.

      Today's summary:
      Daily budget: ₹${indianFormatter.format(dailyBudget)}
      Total spent: ₹${indianFormatter.format(totalSpent)}
      $regretNote
      Status: $budgetStatus

      Category totals:
      $categoryTotals

      Items / merchants:
      $merchantItems
    """.trimIndent()
  }

  private fun isEssentialItem(expense: TodayExpense): Boolean {
    if (expense.category == ExpenseCategory.BILLS) return true
    val lower = expense.name.lowercase()
    return ESSENTIAL_KEYWORDS.any { keyword -> lower.contains(keyword) }
  }

  fun buildFallbackRoast(
    dailyBudget: Int,
    totalSpent: Int,
    expenses: List<TodayExpense>,
    tone: RoastTone,
  ): String {
    val isOver = totalSpent > dailyBudget
    val nonEssentials = expenses.filterNot(::isEssentialItem).sortedByDescending { it.amount }
    val topLeak = nonEssentials.firstOrNull() ?: expenses.maxByOrNull { it.amount }
    val topCategory =
      (nonEssentials.ifEmpty { expenses })
        .groupBy { it.category }
        .maxByOrNull { (_, list) -> list.sumOf { it.amount } }
        ?.key
        ?.name
        ?.lowercase()
        ?.replaceFirstChar { it.uppercase() } ?: "Impulse"

    val spentStr = "₹${indianFormatter.format(totalSpent)}"
    val budgetStr = "₹${indianFormatter.format(dailyBudget)}"
    val regretTotal =
      expenses.filter { it.worthItRating == WorthItRating.REGRET }.sumOf { it.amount }
    val regretClause =
      if (regretTotal > 0) {
        " ₹${indianFormatter.format(regretTotal)} of today's spending was regret."
      } else {
        ""
      }

    if (expenses.isEmpty()) {
      return when (tone) {
        RoastTone.GENTLE ->
          "Not a single rupee spent today against your $budgetStr budget. That’s quiet, effortless discipline—take a bow."
        RoastTone.SAVAGE ->
          "Zero rupees spent out of $budgetStr? Did you lose your UPI PIN or actually unlock self-control? Either way, respect."
        RoastTone.HINGLISH ->
          "Aaj ₹0 kharch kiya $budgetStr ke budget mein se—bhai, UPI server down tha kya? Jokes apart, ekdum solid control hai yaar!"
      }
    }

    val itemName = topLeak?.name ?: "today's treat"
    val itemAmount = "₹${indianFormatter.format(topLeak?.amount ?: totalSpent)}"

    return if (isOver) {
      when (tone) {
        RoastTone.GENTLE ->
          "You landed at $spentStr against your $budgetStr limit today, with $topCategory taking the biggest slice. $itemName ($itemAmount) tipped the balance—tomorrow is a clean slate.$regretClause"
        RoastTone.SAVAGE ->
          "You blew past $budgetStr to $spentStr, and $topCategory is the prime suspect. That $itemAmount drop on $itemName really thought it was a tiny treat, huh?$regretClause"
        RoastTone.HINGLISH ->
          "Budget $budgetStr tha aur aap $spentStr pe pahunch gaye, aur sabse bada leak $topCategory raha. $itemName pe $itemAmount uda ke wallet ko full tension de di yaar!$regretClause"
      }
    } else {
      val savedStr = "₹${indianFormatter.format(dailyBudget - totalSpent)}"
      when (tone) {
        RoastTone.GENTLE ->
          "Nice work finishing at $spentStr under your $budgetStr daily budget, leaving $savedStr untouched. $topCategory was your biggest category, and even with $itemName ($itemAmount) you stayed in control.$regretClause"
        RoastTone.SAVAGE ->
          "Look at you surviving on $spentStr out of $budgetStr and stashing $savedStr away. Even with $topCategory leading via $itemName ($itemAmount), you didn't wreck the budget—respect.$regretClause"
        RoastTone.HINGLISH ->
          "Kya baat hai, $budgetStr ke budget mein sirf $spentStr kharch kiya aur $savedStr bacha liya! $topCategory mein $itemName ($itemAmount) ke baad bhi aaj full discipline dikhaya.$regretClause"
      }
    }
  }

  private companion object {
    val ESSENTIAL_KEYWORDS =
      listOf(
        "rent",
        "medicine",
        "pharmacy",
        "chemist",
        "doctor",
        "hospital",
        "clinic",
        "grocery",
        "groceries",
        "blinkit",
        "zepto",
        "bigbasket",
        "milk",
        "vegetable",
        "bill",
        "electricity",
        "water",
        "wifi",
      )
  }
}
