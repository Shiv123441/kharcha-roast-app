package com.example.ui.setup

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BillingCycle
import com.example.data.ResolvedSubscription
import com.example.data.SubscriptionItem
import com.example.data.monthlySubscriptionsTotal
import com.example.data.sortedByNextRenewal
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderStrokeColor
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FieldSurface
import com.example.ui.theme.FigtreeFontFamily
import com.example.ui.theme.MutedText
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnDarkText
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.RoastError
import com.example.ui.theme.UnboundedFontFamily
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

@Composable
fun SubscriptionsSectionCard(
  subscriptions: List<SubscriptionItem>,
  smartBudgetMode: Boolean,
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
  modifier: Modifier = Modifier,
) {
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val dateFormatter = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }

  val sortedSubs = remember(subscriptions) { subscriptions.sortedByNextRenewal() }
  val monthlyTotal = remember(subscriptions) { subscriptions.monthlySubscriptionsTotal() }
  val dailyImpact = remember(monthlyTotal) { (monthlyTotal / 30f).roundToInt() }

  var showAddSheet by rememberSaveable { mutableStateOf(false) }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("setup_subscriptions_card"),
    shape = RoundedCornerShape(20.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.setup_subs_section),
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
          onClick = { showAddSheet = true },
          shape = RoundedCornerShape(50),
          color = NeonLime.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.7f)),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("add_subscription_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = null,
              tint = NeonLime,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.setup_subs_add),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                ),
              color = NeonLime,
            )
          }
        }
      }

      // Monthly total summary block
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = FieldSurface,
        border = BorderStroke(1.dp, BorderStrokeColor),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = stringResource(R.string.setup_subs_total_label),
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
              color = MutedText,
            )
            if (smartBudgetMode && monthlyTotal > 0) {
              Text(
                text =
                  stringResource(
                    R.string.setup_subs_daily_impact,
                    indianFormatter.format(dailyImpact),
                  ),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontFeatureSettings = "tnum",
                  ),
                color = NeonLime,
              )
            }
          }

          Text(
            text =
              stringResource(
                R.string.setup_subs_monthly_total,
                indianFormatter.format(monthlyTotal),
              ),
            style =
              MaterialTheme.typography.titleMedium.copy(
                fontFamily = UnboundedFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
            color = if (monthlyTotal > 0) OnDarkText else MutedText,
            modifier = Modifier.testTag("subscriptions_monthly_total"),
          )
        }
      }

      if (sortedSubs.isEmpty()) {
        Text(
          text = stringResource(R.string.setup_subs_empty),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp),
          color = MutedText,
          modifier = Modifier.testTag("subscriptions_empty_state"),
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          sortedSubs.forEachIndexed { index, resolved ->
            if (index > 0) {
              HorizontalDivider(thickness = 1.dp, color = BorderStrokeColor)
            }
            SubscriptionRow(
              resolved = resolved,
              indianFormatter = indianFormatter,
              dateFormatter = dateFormatter,
              onDelete = { onDeleteSubscription(resolved.item.id) },
            )
          }
        }
      }
    }
  }

  if (showAddSheet) {
    AddSubscriptionBottomSheet(
      onDismiss = { showAddSheet = false },
      onSave = { name, amount, cycle, year, month, day ->
        onAddSubscription(name, amount, cycle, year, month, day)
        showAddSheet = false
      },
    )
  }
}

@Composable
private fun SubscriptionRow(
  resolved: ResolvedSubscription,
  indianFormatter: NumberFormat,
  dateFormatter: SimpleDateFormat,
  onDelete: () -> Unit,
) {
  val item = resolved.item
  val isDueSoon = resolved.daysUntilRenewal in 0..3
  val formattedDate = dateFormatter.format(Date(resolved.nextRenewalMillis))
  val dueLabel =
    when (resolved.daysUntilRenewal) {
      0 -> stringResource(R.string.sub_renews_today)
      1 -> stringResource(R.string.sub_renews_tomorrow)
      else -> stringResource(R.string.sub_renews_in_days, resolved.daysUntilRenewal)
    }

  Row(
    modifier = Modifier.fillMaxWidth().testTag("subscription_row_${item.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFF281E5C))
          .border(1.dp, PurpleGlow, RoundedCornerShape(10.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Outlined.Subscriptions,
        contentDescription = null,
        tint = Color(0xFFC3B5FF),
        modifier = Modifier.size(19.dp),
      )
    }

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = item.name,
          style =
            MaterialTheme.typography.bodyMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
            ),
          color = OnDarkText,
        )
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = FieldSurface,
          border = BorderStroke(1.dp, BorderStrokeColor),
        ) {
          Text(
            text = stringResource(item.cycle.labelRes),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
              ),
            color = MutedText,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }

      Text(
        text = "$formattedDate · $dueLabel",
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
        color = if (isDueSoon) AmberWarning else MutedText,
      )
    }

    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text =
          if (item.cycle == BillingCycle.MONTHLY) {
            stringResource(R.string.sub_per_month_short, indianFormatter.format(item.amount))
          } else {
            stringResource(R.string.sub_per_year_short, indianFormatter.format(item.amount))
          },
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
          ),
        color = OnDarkText,
      )
      if (item.cycle == BillingCycle.YEARLY) {
        Text(
          text =
            stringResource(
              R.string.sub_equiv_monthly,
              indianFormatter.format(resolved.monthlyEquivalent),
            ),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontSize = 10.sp,
              fontFeatureSettings = "tnum",
            ),
          color = MutedText,
        )
      }
    }

    IconButton(
      onClick = onDelete,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_subscription_${item.id}"),
    ) {
      Icon(
        imageVector = Icons.Outlined.Delete,
        contentDescription = stringResource(R.string.sub_delete_cd),
        tint = MutedText,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSubscriptionBottomSheet(
  onDismiss: () -> Unit,
  onSave:
    (
      name: String,
      amount: Int,
      cycle: BillingCycle,
      renewalYear: Int,
      renewalMonth: Int,
      renewalDay: Int,
    ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val focusManager = LocalFocusManager.current

  val todayCal = remember { Calendar.getInstance() }
  var nameInput by rememberSaveable { mutableStateOf("") }
  var amountInput by rememberSaveable { mutableStateOf("") }
  var selectedCycle by rememberSaveable { mutableStateOf(BillingCycle.MONTHLY) }
  var renewalYear by rememberSaveable { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
  var renewalMonth by rememberSaveable { mutableIntStateOf(todayCal.get(Calendar.MONTH) + 1) }
  var renewalDay by rememberSaveable { mutableIntStateOf(todayCal.get(Calendar.DAY_OF_MONTH)) }

  var showDatePicker by rememberSaveable { mutableStateOf(false) }
  var showValidationError by remember { mutableStateOf(false) }

  val formattedSelectedDate =
    remember(renewalYear, renewalMonth, renewalDay) {
      val cal =
        Calendar.getInstance().apply {
          set(Calendar.YEAR, renewalYear)
          set(Calendar.MONTH, renewalMonth - 1)
          set(Calendar.DAY_OF_MONTH, renewalDay)
        }
      SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(cal.time)
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CardSurface,
    contentColor = OnDarkText,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .imePadding()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = stringResource(R.string.sub_sheet_title),
        style = MaterialTheme.typography.titleLarge,
        color = OnDarkText,
      )

      SubInputField(
        value = nameInput,
        onValueChange = {
          nameInput = it
          showValidationError = false
        },
        label = stringResource(R.string.sub_name_label),
        placeholder = stringResource(R.string.sub_name_placeholder),
        keyboardType = KeyboardType.Text,
        capitalization = KeyboardCapitalization.Words,
        imeAction = ImeAction.Next,
        onDone = {},
        testTag = "sub_name_input",
      )

      SubInputField(
        value = amountInput,
        onValueChange = { raw ->
          amountInput = raw.filter { it.isDigit() }.take(7)
          showValidationError = false
        },
        label = stringResource(R.string.sub_amount_label),
        placeholder = "649",
        keyboardType = KeyboardType.Number,
        capitalization = KeyboardCapitalization.None,
        imeAction = ImeAction.Done,
        onDone = { focusManager.clearFocus() },
        testTag = "sub_amount_input",
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.sub_cycle_label),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              letterSpacing = 1.6.sp,
            ),
          color = MutedText,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BillingCycle.entries.forEach { cycle ->
            val selected = cycle == selectedCycle
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selected) NeonLime.copy(alpha = 0.16f) else FieldSurface,
              border = BorderStroke(1.dp, if (selected) NeonLime else BorderStrokeColor),
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = NeonLime),
                  ) {
                    selectedCycle = cycle
                  }
                  .testTag("sub_cycle_${cycle.name.lowercase()}"),
            ) {
              Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(cycle.labelRes),
                  style =
                    MaterialTheme.typography.labelLarge.copy(
                      fontFamily = FigtreeFontFamily,
                      fontSize = 13.sp,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                  color = if (selected) NeonLime else OnDarkText,
                )
              }
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.sub_renewal_date_label),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              letterSpacing = 1.6.sp,
            ),
          color = MutedText,
        )

        Surface(
          onClick = {
            focusManager.clearFocus()
            showDatePicker = true
          },
          shape = RoundedCornerShape(14.dp),
          color = FieldSurface,
          border = BorderStroke(1.dp, BorderStrokeColor),
          modifier = Modifier.fillMaxWidth().testTag("sub_date_picker_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.CalendarMonth,
                contentDescription = null,
                tint = NeonLime,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = formattedSelectedDate,
                style =
                  MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = FigtreeFontFamily,
                    fontWeight = FontWeight.SemiBold,
                  ),
                color = OnDarkText,
              )
            }
            Text(
              text = stringResource(R.string.sub_change_date),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                ),
              color = NeonLime,
            )
          }
        }
      }

      AnimatedVisibility(visible = showValidationError) {
        Text(
          text = stringResource(R.string.sub_error_invalid),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          color = RoastError,
        )
      }

      Button(
        onClick = {
          val cleanName = nameInput.trim()
          val parsedAmount = amountInput.toIntOrNull()
          if (cleanName.isEmpty() || parsedAmount == null || parsedAmount <= 0) {
            showValidationError = true
          } else {
            focusManager.clearFocus()
            onSave(cleanName, parsedAmount, selectedCycle, renewalYear, renewalMonth, renewalDay)
          }
        },
        shape = RoundedCornerShape(14.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = NeonLime,
            contentColor = OnNeonLime,
          ),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_subscription_button"),
      ) {
        Text(
          text = stringResource(R.string.sub_save_button),
          style = MaterialTheme.typography.labelLarge,
          color = OnNeonLime,
        )
      }
    }
  }

  if (showDatePicker) {
    val initialUtcMillis =
      remember(renewalYear, renewalMonth, renewalDay) {
        Calendar.getInstance(TimeZone.getTimeZone("UTC"))
          .apply {
            clear()
            set(Calendar.YEAR, renewalYear)
            set(Calendar.MONTH, renewalMonth - 1)
            set(Calendar.DAY_OF_MONTH, renewalDay)
          }
          .timeInMillis
      }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      colors = DatePickerDefaults.colors(containerColor = CardSurface),
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { utcMillis ->
              val utcCal =
                Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
              renewalYear = utcCal.get(Calendar.YEAR)
              renewalMonth = utcCal.get(Calendar.MONTH) + 1
              renewalDay = utcCal.get(Calendar.DAY_OF_MONTH)
            }
            showDatePicker = false
          }
        ) {
          Text(text = stringResource(R.string.rewards_goal_save), color = NeonLime)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) {
          Text(text = stringResource(R.string.rewards_goal_cancel), color = MutedText)
        }
      },
    ) {
      DatePicker(
        state = datePickerState,
        colors =
          DatePickerDefaults.colors(
            containerColor = CardSurface,
            titleContentColor = OnDarkText,
            headlineContentColor = OnDarkText,
            weekdayContentColor = MutedText,
            subheadContentColor = MutedText,
            yearContentColor = OnDarkText,
            currentYearContentColor = NeonLime,
            selectedYearContentColor = OnNeonLime,
            selectedYearContainerColor = NeonLime,
            dayContentColor = OnDarkText,
            selectedDayContentColor = OnNeonLime,
            selectedDayContainerColor = NeonLime,
            todayContentColor = NeonLime,
            todayDateBorderColor = NeonLime,
          ),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  keyboardType: KeyboardType,
  capitalization: KeyboardCapitalization,
  imeAction: ImeAction,
  onDone: () -> Unit,
  testTag: String,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val colors =
    OutlinedTextFieldDefaults.colors(
      focusedContainerColor = FieldSurface,
      unfocusedContainerColor = FieldSurface,
      focusedBorderColor = NeonLime,
      unfocusedBorderColor = BorderStrokeColor,
      focusedTextColor = OnDarkText,
      unfocusedTextColor = OnDarkText,
      cursorColor = NeonLime,
      focusedLabelColor = NeonLime,
      unfocusedLabelColor = MutedText,
      focusedPlaceholderColor = MutedText.copy(alpha = 0.55f),
      unfocusedPlaceholderColor = MutedText.copy(alpha = 0.55f),
    )

  BasicTextField(
    value = value,
    onValueChange = onValueChange,
    singleLine = true,
    textStyle = MaterialTheme.typography.bodyLarge.copy(color = OnDarkText),
    cursorBrush = SolidColor(NeonLime),
    keyboardOptions =
      KeyboardOptions(
        capitalization = capitalization,
        keyboardType = keyboardType,
        imeAction = imeAction,
      ),
    keyboardActions = KeyboardActions(onDone = { onDone() }),
    interactionSource = interactionSource,
    modifier = Modifier.fillMaxWidth().height(54.dp).testTag(testTag),
  ) { innerTextField ->
    OutlinedTextFieldDefaults.DecorationBox(
      value = value,
      innerTextField = innerTextField,
      enabled = true,
      singleLine = true,
      visualTransformation = VisualTransformation.None,
      interactionSource = interactionSource,
      label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
      placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyLarge) },
      colors = colors,
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
      container = {
        OutlinedTextFieldDefaults.Container(
          enabled = true,
          isError = false,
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
