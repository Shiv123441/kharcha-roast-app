package com.example.ui.roast

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferencesRepository
import com.example.data.RoastTone
import com.example.data.RoastVerdict
import com.example.data.TodayExpense
import com.example.services.GeminiRoastService
import com.example.services.RoastGenerationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val ROAST_VM_TAG = "RoastViewModel"

data class RoastUiState(
  val isLoading: Boolean = false,
  val activeVerdict: RoastVerdict? = null,
  val showAutoNotificationBanner: Boolean = false,
  val zeroSpendPromptShown: Boolean = false,
)

class RoastViewModel(
  private val geminiRoastService: GeminiRoastService = GeminiRoastService(),
) : ViewModel() {

  private val _uiState = MutableStateFlow(RoastUiState())
  val uiState: StateFlow<RoastUiState> = _uiState.asStateFlow()

  private var activeJob: Job? = null

  fun syncLatestVerdictForToday(repository: AppPreferencesRepository) {
    val todayKey = repository.currentDateKey()
    val todayVerdict = repository.state.value.roastVerdicts.firstOrNull { it.dateKey == todayKey }
    if (_uiState.value.activeVerdict == null && todayVerdict != null) {
      _uiState.update { it.copy(activeVerdict = todayVerdict) }
    }
  }

  fun dismissAutoBanner() {
    _uiState.update { it.copy(showAutoNotificationBanner = false) }
  }

  fun resetSessionState() {
    activeJob?.cancel()
    _uiState.value = RoastUiState()
  }

  fun clearZeroSpendPrompt() {
    if (_uiState.value.zeroSpendPromptShown) {
      _uiState.update { it.copy(zeroSpendPromptShown = false) }
    }
  }

  fun handleEndMyDayClick(
    repository: AppPreferencesRepository,
    dailyBudget: Int,
    expenses: List<TodayExpense>,
    tone: RoastTone,
  ) {
    if (_uiState.value.isLoading) return
    if (expenses.isEmpty() && !_uiState.value.zeroSpendPromptShown) {
      _uiState.update { it.copy(zeroSpendPromptShown = true) }
      return
    }
    generateRoast(
      repository = repository,
      dailyBudget = dailyBudget,
      expenses = expenses,
      tone = tone,
      isAuto9PmTrigger = false,
    )
  }

  fun generateRoast(
    repository: AppPreferencesRepository,
    dailyBudget: Int,
    expenses: List<TodayExpense>,
    tone: RoastTone,
    isAuto9PmTrigger: Boolean = false,
  ) {
    activeJob?.cancel()
    activeJob =
      viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, zeroSpendPromptShown = false) }
        val totalSpent = expenses.sumOf { it.amount }
        val result =
          try {
            geminiRoastService.generateDailyRoast(
              dailyBudget = dailyBudget,
              expenses = expenses,
              tone = tone,
            )
          } catch (e: CancellationException) {
            _uiState.update { it.copy(isLoading = false) }
            throw e
          } catch (e: Exception) {
            Log.e(ROAST_VM_TAG, "Unexpected roast failure [${e::class.java.simpleName}]: ${e.message}", e)
            RoastGenerationResult(
              text =
                geminiRoastService.buildFallbackRoast(
                  dailyBudget = dailyBudget,
                  totalSpent = totalSpent,
                  expenses = expenses,
                  tone = tone,
                ),
              usedFallback = true,
            )
          }
        val savedVerdict =
          repository.saveRoastVerdict(
            dailyBudget = dailyBudget,
            spent = totalSpent,
            tone = tone,
            message = result.text,
            usedFallback = result.usedFallback,
            markAutoShown = isAuto9PmTrigger,
          )
        _uiState.update {
          it.copy(
            isLoading = false,
            activeVerdict = savedVerdict,
            showAutoNotificationBanner = isAuto9PmTrigger || it.showAutoNotificationBanner,
          )
        }
      }
  }
}
