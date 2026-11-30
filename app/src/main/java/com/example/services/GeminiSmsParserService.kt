package com.example.services

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExpenseCategory
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val SMS_TAG = "GeminiSmsParser"

enum class SmsTransactionType {
  DEBIT,
  UPI_PERSON,
}

data class ParsedSmsTransaction(
  val id: String = UUID.randomUUID().toString(),
  val merchant: String,
  val amountText: String,
  val category: ExpenseCategory,
  val date: String,
  val type: SmsTransactionType,
  val isSelected: Boolean = true,
) {
  val parsedAmount: Int?
    get() = amountText.toIntOrNull()?.takeIf { it > 0 }
}

sealed interface SmsParserUiState {
  data object Idle : SmsParserUiState

  data object Loading : SmsParserUiState

  data class Success(val items: List<ParsedSmsTransaction>) : SmsParserUiState

  data class Error(val message: String) : SmsParserUiState
}

class GeminiSmsParserService {

  private val smsTransactionSchema =
    Schema.obj(
      properties =
        mapOf(
          "transactions" to
            Schema.array(
              items =
                Schema.obj(
                  properties =
                    mapOf(
                      "merchant" to
                        Schema.string(
                          description =
                            "Clean merchant, store, or person name (e.g. Swiggy, Blinkit, Uber, Rohan)"
                        ),
                      "amount" to
                        Schema.integer(
                          description = "Debited amount in whole Indian rupees (rounded positive integer)"
                        ),
                      "category" to
                        Schema.enumeration(
                          values =
                            listOf(
                              "Food",
                              "Shopping",
                              "Subscriptions",
                              "Transport",
                              "Bills",
                              "Other",
                            ),
                          description = "Best matching expense category",
                        ),
                      "date" to
                        Schema.string(
                          description =
                            "Transaction date in YYYY-MM-DD format if stated in the message, otherwise today's date"
                        ),
                      "type" to
                        Schema.enumeration(
                          values = listOf("debit", "upi_person"),
                          description =
                            "Use 'upi_person' if paid to an individual person via UPI; use 'debit' for merchants, stores, apps, or bills",
                        ),
                    )
                ),
              description =
                "Extracted outgoing spending/debit transactions. Exclude credits, refunds, salary, OTPs, promotional offers, and balance alerts.",
            )
        )
    )

  private val model by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig =
        generationConfig {
          responseMimeType = "application/json"
          responseSchema = smsTransactionSchema
          temperature = 0.1f
        },
    )
  }

  suspend fun parseBankAndUpiSms(rawSmsText: String): List<ParsedSmsTransaction> {
    val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val prompt =
      """
      Extract all outgoing spending transactions from the pasted Indian bank or UPI SMS messages below.
      Today's date is $todayDate.

      Strict rules:
      1. Extract ONLY actual debits, card spends, or outgoing UPI payments.
      2. IGNORE credits, incoming UPI transfers, salary deposits, cashback, refunds, OTPs, login codes, bill reminders, available balance alerts, and promotional/marketing messages.
      3. Clean up noisy VPA/UPI merchant strings into readable names (e.g. "SWIGGY@ICICI" -> "Swiggy", "ZOMATO LIMITED" -> "Zomato", "ROHAN SHARMA" -> "Rohan Sharma").
      4. Round amounts to the nearest whole rupee integer. Ignore any item with amount <= 0.
      5. Set "type" to "upi_person" when sent to an individual person, or "debit" for merchants/apps/bills/services.
      6. Return an empty "transactions" array if no outgoing spends are found.

      Messages:
      $rawSmsText
      """.trimIndent()

    val response =
      withTimeout(15_000L) {
        model.generateContent(prompt)
      }

    val jsonString =
      response.text ?: throw IllegalStateException("Gemini returned an empty response.")

    val root = JSONObject(jsonString)
    val array = root.optJSONArray("transactions") ?: return emptyList()

    return buildList {
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val merchant = obj.optString("merchant").trim()
        val amount = obj.optInt("amount", 0)
        if (merchant.isEmpty() || amount <= 0) continue

        val categoryStr = obj.optString("category", "Other")
        val category = mapCategory(categoryStr)
        val dateStr = obj.optString("date", todayDate).trim().ifEmpty { todayDate }
        val typeStr = obj.optString("type", "debit").trim().lowercase()
        val txType =
          if (typeStr == "upi_person") SmsTransactionType.UPI_PERSON else SmsTransactionType.DEBIT

        add(
          ParsedSmsTransaction(
            merchant = merchant,
            amountText = amount.toString(),
            category = category,
            date = dateStr,
            type = txType,
            isSelected = true,
          )
        )
      }
    }
  }

  private fun mapCategory(raw: String): ExpenseCategory {
    return when (raw.trim().lowercase()) {
      "food" -> ExpenseCategory.FOOD
      "shopping" -> ExpenseCategory.SHOPPING
      "subscriptions" -> ExpenseCategory.SUBSCRIPTIONS
      "transport" -> ExpenseCategory.TRANSPORT
      "bills" -> ExpenseCategory.BILLS
      else -> ExpenseCategory.OTHER
    }
  }
}

class SmsParserViewModel : ViewModel() {

  private val parserService = GeminiSmsParserService()

  private val _uiState = MutableStateFlow<SmsParserUiState>(SmsParserUiState.Idle)
  val uiState: StateFlow<SmsParserUiState> = _uiState.asStateFlow()

  fun parseSms(rawText: String) {
    val clean = rawText.trim()
    if (clean.isEmpty()) return

    viewModelScope.launch {
      _uiState.value = SmsParserUiState.Loading
      try {
        val parsed = parserService.parseBankAndUpiSms(clean)
        _uiState.value = SmsParserUiState.Success(parsed)
      } catch (e: TimeoutCancellationException) {
        Log.e(SMS_TAG, "SMS parsing timed out after 15s: ${e.message}", e)
        _uiState.value =
          SmsParserUiState.Error("Gemini request timed out after 15 seconds. Please try again.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(SMS_TAG, "Failed to parse SMS messages via Gemini [${e::class.java.simpleName}]: ${e.message}", e)
        _uiState.value =
          SmsParserUiState.Error(e.localizedMessage ?: "Failed to parse SMS messages.")
      }
    }
  }

  fun toggleItemSelection(id: String) {
    val current = _uiState.value as? SmsParserUiState.Success ?: return
    _uiState.value =
      SmsParserUiState.Success(
        current.items.map { item ->
          if (item.id == id) item.copy(isSelected = !item.isSelected) else item
        }
      )
  }

  fun updateItemMerchant(id: String, merchant: String) {
    val current = _uiState.value as? SmsParserUiState.Success ?: return
    _uiState.value =
      SmsParserUiState.Success(
        current.items.map { item ->
          if (item.id == id) item.copy(merchant = merchant) else item
        }
      )
  }

  fun updateItemAmount(id: String, amountText: String) {
    val current = _uiState.value as? SmsParserUiState.Success ?: return
    val digitsOnly = amountText.filter { it.isDigit() }.take(7)
    _uiState.value =
      SmsParserUiState.Success(
        current.items.map { item ->
          if (item.id == id) item.copy(amountText = digitsOnly) else item
        }
      )
  }

  fun updateItemCategory(id: String, category: ExpenseCategory) {
    val current = _uiState.value as? SmsParserUiState.Success ?: return
    _uiState.value =
      SmsParserUiState.Success(
        current.items.map { item ->
          if (item.id == id) item.copy(category = category) else item
        }
      )
  }

  fun updateItemDate(id: String, date: String) {
    val current = _uiState.value as? SmsParserUiState.Success ?: return
    _uiState.value =
      SmsParserUiState.Success(
        current.items.map { item ->
          if (item.id == id) item.copy(date = date.take(16)) else item
        }
      )
  }

  fun toggleItemType(id: String) {
    val current = _uiState.value as? SmsParserUiState.Success ?: return
    _uiState.value =
      SmsParserUiState.Success(
        current.items.map { item ->
          if (item.id == id) {
            val next =
              if (item.type == SmsTransactionType.DEBIT) {
                SmsTransactionType.UPI_PERSON
              } else {
                SmsTransactionType.DEBIT
              }
            item.copy(type = next)
          } else {
            item
          }
        }
      )
  }

  fun resetToInput() {
    _uiState.value = SmsParserUiState.Idle
  }
}
