package com.example.ui.insights

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TodayExpense
import com.example.data.WorthItRating
import com.example.services.GeminiRoastService
import com.example.services.MonthlySummaryResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val INSIGHTS_VM_TAG = "InsightsViewModel"

data class InsightsUiState(
  val isLoadingInsight: Boolean = false,
  val insightLine: String = "",
  val isLoadingMonthlySummary: Boolean = false,
  val monthlySummaryText: String = "",
  val monthlySummaryUsedFallback: Boolean = false,
  val monthlySummaryEmptyPrompt: Boolean = false,
)

class InsightsViewModel(
  private val geminiRoastService: GeminiRoastService = GeminiRoastService(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(InsightsUiState())
  val uiState: StateFlow<InsightsUiState> = _uiState.asStateFlow()

  private var summaryJob: Job? = null

  fun refreshRegretInsight(weeklyExpenses: List<TodayExpense>) {
    val regrets = weeklyExpenses.filter { it.worthItRating == WorthItRating.REGRET }
    val localLine =
      if (regrets.isEmpty()) {
        ""
      } else {
        geminiRoastService.buildFallbackRegretInsight(regrets)
      }
    _uiState.update { it.copy(isLoadingInsight = false, insightLine = localLine) }
  }

  fun askWhereDidMyMoneyGo(
    monthlyIncome: Int,
    dailyBudget: Int,
    monthlyExpenses: List<TodayExpense>,
  ) {
    val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val loggedDayCount = monthlyExpenses.map { keyFormat.format(Date(it.timestampMillis)) }.distinct().size
    if (monthlyExpenses.isEmpty() || loggedDayCount < 2) {
      _uiState.update {
        it.copy(
          isLoadingMonthlySummary = false,
          monthlySummaryText = "",
          monthlySummaryUsedFallback = false,
          monthlySummaryEmptyPrompt = true,
        )
      }
      return
    }

    summaryJob?.cancel()
    summaryJob =
      viewModelScope.launch {
        _uiState.update {
          it.copy(
            isLoadingMonthlySummary = true,
            monthlySummaryUsedFallback = false,
            monthlySummaryEmptyPrompt = false,
          )
        }
        val result =
          try {
            geminiRoastService.generateMonthlySummary(
              monthlyIncome = monthlyIncome,
              dailyBudget = dailyBudget,
              monthlyExpenses = monthlyExpenses,
            )
          } catch (e: CancellationException) {
            _uiState.update { it.copy(isLoadingMonthlySummary = false) }
            throw e
          } catch (e: Exception) {
            Log.e(INSIGHTS_VM_TAG, "Monthly summary unexpected error [${e::class.java.simpleName}]: ${e.message}", e)
            MonthlySummaryResult(
              text =
                geminiRoastService.buildFallbackMonthlySummary(
                  monthlyIncome = monthlyIncome,
                  dailyBudget = dailyBudget,
                  monthlyExpenses = monthlyExpenses,
                ),
              usedFallback = true,
            )
          }
        _uiState.update {
          it.copy(
            isLoadingMonthlySummary = false,
            monthlySummaryText = result.text,
            monthlySummaryUsedFallback = result.usedFallback,
            monthlySummaryEmptyPrompt = false,
          )
        }
      }
  }
}
