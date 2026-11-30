package com.example.ui.setup

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BillingCycle
import com.example.data.FixedCostItem
import com.example.data.SubscriptionItem
import com.example.data.monthlyFixedCostsTotal
import com.example.data.monthlySubscriptionsTotal
import com.example.ui.intro.IntroConfig
import com.example.ui.intro.currentDaysInMonth
import com.example.ui.theme.BorderStrokeColor
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FieldSurface
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.MutedText
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnDarkText
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.RoastError
import com.example.ui.theme.UnboundedFontFamily
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
  userEmail: String,
  savedMonthlyIncome: Int?,
  smartBudgetMode: Boolean,
  fixedCosts: List<FixedCostItem>,
  monthlySavingsGoal: Int,
  subscriptions: List<SubscriptionItem>,
  onSaveIncome: (Int) -> Unit,
  onClearIncome: () -> Unit,
  onSaveMonthlySavingsGoal: (Int) -> Unit,
  onSetSmartBudgetMode: (Boolean) -> Unit,
  onAddFixedCost: (name: String, monthlyAmount: Int) -> Unit,
  onUpdateFixedCost: (id: String, name: String, monthlyAmount: Int) -> Unit,
  onDeleteFixedCost: (String) -> Unit,
  onAddSubscription:
    (
      name: String,
      amount: Int,
      cycle: BillingCycle,
      renewalYear: Int,
      renewalMonth: Int,
      renewalDay: Int,
    ) -> Unit,
  onDeleteSubscription: (String) -> Unit,
  onBuildCsvExport: () -> Pair<String, Int>,
  onDeleteAllData: () -> Unit,
  onReplayIntro: () -> Unit,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val scope = rememberCoroutineScope()
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val daysInMonth = remember { currentDaysInMonth() }

  val monthlyFixedTotal = remember(fixedCosts) { fixedCosts.monthlyFixedCostsTotal() }
  val monthlySubsTotal = remember(subscriptions) { subscriptions.monthlySubscriptionsTotal() }
  val currentConfig =
    remember(
      savedMonthlyIncome,
      monthlyFixedTotal,
      monthlySubsTotal,
      monthlySavingsGoal,
      smartBudgetMode,
      daysInMonth,
    ) {
      IntroConfig.fromSavedIncome(
        savedMonthlyIncome = savedMonthlyIncome,
        monthlyFixedCostsTotal = monthlyFixedTotal,
        monthlySubscriptionsTotal = monthlySubsTotal,
        monthlySavingsGoal = monthlySavingsGoal,
        smartBudgetMode = smartBudgetMode,
        daysInMonth = daysInMonth,
      )
    }

  var incomeInput by rememberSaveable {
    mutableStateOf(savedMonthlyIncome?.toString() ?: "")
  }
  var incomeError by remember { mutableStateOf(false) }
  var justSavedIncome by remember { mutableStateOf(false) }

  var savingsGoalInput by rememberSaveable {
    mutableStateOf(if (monthlySavingsGoal > 0) monthlySavingsGoal.toString() else "")
  }

  // Keep fields synchronized when external reset / deleteAllData occurs
  LaunchedEffect(savedMonthlyIncome) {
    if (savedMonthlyIncome == null) {
      incomeInput = ""
      incomeError = false
      justSavedIncome = false
    } else if (incomeInput.toIntOrNull() != savedMonthlyIncome) {
      incomeInput = savedMonthlyIncome.toString()
    }
  }

  LaunchedEffect(monthlySavingsGoal) {
    val currentVal = savingsGoalInput.toIntOrNull() ?: 0
    if (currentVal != monthlySavingsGoal) {
      savingsGoalInput = if (monthlySavingsGoal > 0) monthlySavingsGoal.toString() else ""
    }
  }

  // Auto-save income 600 ms after typing stops
  LaunchedEffect(incomeInput) {
    val expected = savedMonthlyIncome?.toString() ?: ""
    if (incomeInput == expected) return@LaunchedEffect
    delay(600L)
    val parsed = incomeInput.filter { it.isDigit() }.toIntOrNull()
    if (incomeInput.isEmpty()) {
      incomeError = false
      justSavedIncome = false
    } else if (parsed == null || parsed <= 0) {
      incomeError = true
      justSavedIncome = false
    } else {
      incomeError = false
      justSavedIncome = true
      onSaveIncome(parsed)
    }
  }

  var pendingCsvPayload by remember { mutableStateOf<Pair<String, Int>?>(null) }
  var dataStatusMessage by remember { mutableStateOf<String?>(null) }
  var dataStatusIsError by remember { mutableStateOf(false) }
  var showDeleteConfirmDialog by rememberSaveable { mutableStateOf(false) }

  val csvCreateLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
      val payload = pendingCsvPayload ?: return@rememberLauncherForActivityResult
      pendingCsvPayload = null
      if (uri == null) return@rememberLauncherForActivityResult
      scope.launch {
        val ok = DataCsvExportHelper.writeCsvToUri(context, uri, payload.first)
        if (ok) {
          dataStatusMessage = context.getString(R.string.setup_export_success, payload.second)
          dataStatusIsError = false
        } else {
          dataStatusMessage = context.getString(R.string.setup_export_error)
          dataStatusIsError = true
        }
      }
    }

  Column(
    modifier =
      modifier
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = stringResource(R.string.setup_title),
        style = MaterialTheme.typography.headlineMedium,
        color = OnDarkText,
        modifier = Modifier.testTag("setup_screen_title"),
      )
      Text(
        text = stringResource(R.string.setup_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MutedText,
      )
    }

    // Monthly Income, Savings Goal & Budget Mode card
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      color = CardSurface,
      border = BorderStroke(1.dp, BorderStrokeColor),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.setup_income_section),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = MutedText,
        )

        SetupNumericTextField(
          value = incomeInput,
          onValueChange = { raw ->
            incomeInput = raw.filter { it.isDigit() }.take(8)
            incomeError = false
            justSavedIncome = false
          },
          label = stringResource(R.string.setup_income_label),
          placeholder = stringResource(R.string.setup_income_placeholder),
          isError = incomeError,
          imeAction = ImeAction.Next,
          onDone = {
            focusManager.clearFocus()
            val parsed = incomeInput.toIntOrNull()
            if (parsed != null && parsed > 0) {
              incomeError = false
              justSavedIncome = true
              onSaveIncome(parsed)
            } else if (incomeInput.isNotEmpty()) {
              incomeError = true
            }
          },
          testTag = "setup_income_input",
        )

        AnimatedVisibility(visible = incomeError) {
          Text(
            text = stringResource(R.string.setup_income_error),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = RoastError,
            modifier = Modifier.testTag("setup_income_error"),
          )
        }

        AnimatedVisibility(visible = savedMonthlyIncome != null && !incomeError) {
          savedMonthlyIncome?.let { saved ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.testTag("setup_income_saved_line"),
            ) {
              Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = NeonLime,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text =
                  stringResource(
                    R.string.setup_income_saved,
                    indianFormatter.format(saved),
                    indianFormatter.format(currentConfig.dailyBudget),
                  ),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = if (justSavedIncome) NeonLime else MutedText,
              )
            }
          }
        }

        if (savedMonthlyIncome != null) {
          TextButton(
            onClick = {
              incomeInput = ""
              incomeError = false
              justSavedIncome = false
              onClearIncome()
            },
            modifier =
              Modifier.align(Alignment.End)
                .minimumInteractiveComponentSize()
                .testTag("setup_reset_income"),
          ) {
            Text(
              text = stringResource(R.string.setup_reset_example),
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
              color = MutedText,
            )
          }
        }

        // Monthly savings goal field
        SetupNumericTextField(
          value = savingsGoalInput,
          onValueChange = { raw ->
            val digits = raw.filter { it.isDigit() }.take(8)
            savingsGoalInput = digits
            onSaveMonthlySavingsGoal(digits.toIntOrNull() ?: 0)
          },
          label = stringResource(R.string.setup_savings_goal_label),
          placeholder = stringResource(R.string.setup_savings_goal_placeholder),
          isError = false,
          imeAction = ImeAction.Done,
          onDone = { focusManager.clearFocus() },
          testTag = "setup_savings_goal_input",
        )
        Text(
          text = stringResource(R.string.setup_savings_goal_hint),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
          color = MutedText,
        )

        HorizontalDivider(thickness = 1.dp, color = BorderStrokeColor)

        // Budget mode toggle: Simple vs Smart
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.setup_budget_mode_label),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp,
              ),
            color = MutedText,
          )

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = FieldSurface,
            border = BorderStroke(1.dp, BorderStrokeColor),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(4.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              BudgetModeChip(
                label = stringResource(R.string.setup_mode_simple),
                selected = !smartBudgetMode,
                onClick = { onSetSmartBudgetMode(false) },
                modifier = Modifier.weight(1f).testTag("budget_mode_simple"),
              )
              BudgetModeChip(
                label = stringResource(R.string.setup_mode_smart),
                selected = smartBudgetMode,
                onClick = { onSetSmartBudgetMode(true) },
                modifier = Modifier.weight(1f).testTag("budget_mode_smart"),
              )
            }
          }

          val modeDesc =
            if (!smartBudgetMode) {
              stringResource(
                R.string.setup_mode_simple_desc,
                indianFormatter.format(currentConfig.monthlyIncome),
                currentConfig.daysInMonth,
                indianFormatter.format(currentConfig.dailyBudget),
              )
            } else {
              stringResource(
                R.string.setup_mode_smart_desc,
                indianFormatter.format(currentConfig.monthlyIncome),
                indianFormatter.format(monthlyFixedTotal),
                indianFormatter.format(monthlySubsTotal),
                indianFormatter.format(monthlySavingsGoal),
                currentConfig.daysInMonth,
                indianFormatter.format(currentConfig.dailyBudget),
              )
            }
          val hasDeductions =
            monthlyFixedTotal > 0 || monthlySubsTotal > 0 || monthlySavingsGoal > 0
          Text(
            text = modeDesc,
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontSize = 12.sp,
                fontFeatureSettings = "tnum",
              ),
            color =
              when {
                currentConfig.isSmartBudgetExhausted -> RoastError
                smartBudgetMode && hasDeductions -> NeonLime
                else -> MutedText
              },
            modifier = Modifier.testTag("budget_mode_description"),
          )

          AnimatedVisibility(visible = currentConfig.isSmartBudgetExhausted) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = RoastError.copy(alpha = 0.14f),
              border = BorderStroke(1.dp, RoastError.copy(alpha = 0.65f)),
              modifier = Modifier.fillMaxWidth().testTag("setup_smart_budget_exhausted_error"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.ErrorOutline,
                  contentDescription = null,
                  tint = RoastError,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.setup_smart_budget_exhausted_error),
                  style =
                    MaterialTheme.typography.bodyMedium.copy(
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                    ),
                  color = RoastError,
                )
              }
            }
          }
        }
      }
    }

    // Fixed costs card above Subscriptions
    FixedCostsSectionCard(
      fixedCosts = fixedCosts,
      smartBudgetMode = smartBudgetMode,
      daysInMonth = daysInMonth,
      onAddFixedCost = onAddFixedCost,
      onUpdateFixedCost = onUpdateFixedCost,
      onDeleteFixedCost = onDeleteFixedCost,
    )

    // Subscriptions section card
    SubscriptionsSectionCard(
      subscriptions = subscriptions,
      smartBudgetMode = smartBudgetMode,
      onAddSubscription = onAddSubscription,
      onDeleteSubscription = onDeleteSubscription,
    )

    // Intro Replay card
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      color = CardSurface,
      border = BorderStroke(1.dp, BorderStrokeColor),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.setup_intro_section),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = MutedText,
        )

        Text(
          text = stringResource(R.string.setup_replay_desc),
          style = MaterialTheme.typography.bodyMedium,
          color = MutedText,
        )

        OutlinedButton(
          onClick = onReplayIntro,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.55f)),
          colors =
            ButtonDefaults.outlinedButtonColors(
              containerColor = FieldSurface,
              contentColor = NeonLime,
            ),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("replay_intro_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.PlayCircle,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = stringResource(R.string.setup_replay_intro),
              style = MaterialTheme.typography.labelLarge,
              color = NeonLime,
            )
          }
        }
      }
    }

    // Export CSV & Delete all data card above Account
    Surface(
      modifier = Modifier.fillMaxWidth().testTag("setup_data_card"),
      shape = RoundedCornerShape(20.dp),
      color = CardSurface,
      border = BorderStroke(1.dp, BorderStrokeColor),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.setup_data_section),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = MutedText,
        )

        OutlinedButton(
          onClick = {
            val payload = onBuildCsvExport()
            val fileName =
              "kharcha_roast_${SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())}.csv"
            pendingCsvPayload = payload
            try {
              csvCreateLauncher.launch(fileName)
            } catch (_: ActivityNotFoundException) {
              pendingCsvPayload = null
              scope.launch {
                when (DataCsvExportHelper.shareOrSaveCsvFallback(context, payload.first, fileName)) {
                  is CsvExportOutcome.SharedSheet -> {
                    dataStatusMessage = context.getString(R.string.setup_export_shared)
                    dataStatusIsError = false
                  }
                  is CsvExportOutcome.SavedToDownloads -> {
                    dataStatusMessage = context.getString(R.string.setup_export_saved_downloads)
                    dataStatusIsError = false
                  }
                  else -> {
                    dataStatusMessage = context.getString(R.string.setup_export_error)
                    dataStatusIsError = true
                  }
                }
              }
            }
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.55f)),
          colors =
            ButtonDefaults.outlinedButtonColors(
              containerColor = FieldSurface,
              contentColor = NeonLime,
            ),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("setup_export_csv_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Download,
              contentDescription = null,
              modifier = Modifier.size(19.dp),
            )
            Text(
              text = stringResource(R.string.setup_export_csv),
              style = MaterialTheme.typography.labelLarge,
              color = NeonLime,
            )
          }
        }

        OutlinedButton(
          onClick = { showDeleteConfirmDialog = true },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, RoastError.copy(alpha = 0.65f)),
          colors =
            ButtonDefaults.outlinedButtonColors(
              containerColor = RoastError.copy(alpha = 0.1f),
              contentColor = RoastError,
            ),
          modifier =
            Modifier.fillMaxWidth().height(50.dp).testTag("setup_delete_all_data_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteForever,
              contentDescription = null,
              modifier = Modifier.size(19.dp),
            )
            Text(
              text = stringResource(R.string.setup_delete_all_data),
              style = MaterialTheme.typography.labelLarge,
              color = RoastError,
            )
          }
        }

        AnimatedVisibility(visible = dataStatusMessage != null) {
          dataStatusMessage?.let { msg ->
            Text(
              text = msg,
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
              color = if (dataStatusIsError) RoastError else NeonLime,
              modifier = Modifier.testTag("setup_data_status_message"),
            )
          }
        }
      }
    }

    // Account card
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      color = CardSurface,
      border = BorderStroke(1.dp, BorderStrokeColor),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = stringResource(R.string.setup_account_section),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = MutedText,
        )
        Text(
          text = stringResource(R.string.setup_signed_in_as, userEmail),
          style = MaterialTheme.typography.bodyMedium,
          color = OnDarkText,
        )
        OutlinedButton(
          onClick = onLogout,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, BorderStrokeColor),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("logout_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Logout,
              contentDescription = null,
              tint = OnDarkText,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.logout_button),
              style = MaterialTheme.typography.labelLarge,
              color = OnDarkText,
            )
          }
        }
      }
    }
  }

  if (showDeleteConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirmDialog = false },
      containerColor = CardSurface,
      titleContentColor = OnDarkText,
      textContentColor = OnDarkText,
      modifier = Modifier.testTag("setup_delete_confirm_dialog"),
      title = {
        Text(
          text = stringResource(R.string.setup_delete_confirm_title),
          style =
            MaterialTheme.typography.titleMedium.copy(
              fontFamily = UnboundedFontFamily,
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = OnDarkText,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.setup_delete_confirm_body),
          style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
          color = MutedText,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirmDialog = false
            incomeInput = ""
            savingsGoalInput = ""
            incomeError = false
            justSavedIncome = false
            onDeleteAllData()
            dataStatusMessage = context.getString(R.string.setup_delete_done)
            dataStatusIsError = false
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = RoastError,
              contentColor = Color.White,
            ),
          shape = RoundedCornerShape(10.dp),
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("setup_delete_confirm_button"),
        ) {
          Text(
            text = stringResource(R.string.setup_delete_confirm_action),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDeleteConfirmDialog = false },
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("setup_delete_cancel_button"),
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetupNumericTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  isError: Boolean,
  imeAction: ImeAction,
  onDone: () -> Unit,
  testTag: String,
) {
  val colors =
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
  val interactionSource = remember { MutableInteractionSource() }

  BasicTextField(
    value = value,
    onValueChange = onValueChange,
    singleLine = true,
    textStyle = MaterialTheme.typography.bodyLarge.copy(color = OnDarkText),
    cursorBrush = SolidColor(if (isError) RoastError else NeonLime),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
    keyboardActions = KeyboardActions(onDone = { onDone() }),
    interactionSource = interactionSource,
    modifier = Modifier.padding(top = 4.dp).fillMaxWidth().height(52.dp).testTag(testTag),
  ) { innerTextField ->
    OutlinedTextFieldDefaults.DecorationBox(
      value = value,
      innerTextField = innerTextField,
      enabled = true,
      singleLine = true,
      visualTransformation = VisualTransformation.None,
      interactionSource = interactionSource,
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
      colors = colors,
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
      container = {
        OutlinedTextFieldDefaults.Container(
          enabled = true,
          isError = isError,
          interactionSource = interactionSource,
          colors = colors,
          shape = RoundedCornerShape(14.dp),
          focusedBorderThickness = 2.dp,
          unfocusedBorderThickness = 1.dp,
        )
      },
    )
  }
}

@Composable
private fun BudgetModeChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(9.dp),
    color = if (selected) NeonLime else Color.Transparent,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(9.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(color = NeonLime),
          onClick = onClick,
        ),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style =
          MaterialTheme.typography.labelLarge.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
          ),
        color = if (selected) OnNeonLime else MutedText,
      )
    }
  }
}
