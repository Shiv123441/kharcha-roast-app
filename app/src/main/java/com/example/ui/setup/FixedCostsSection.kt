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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.FixedCostItem
import com.example.data.monthlyFixedCostsTotal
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
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FixedCostsSectionCard(
  fixedCosts: List<FixedCostItem>,
  smartBudgetMode: Boolean,
  daysInMonth: Int,
  onAddFixedCost: (name: String, monthlyAmount: Int) -> Unit,
  onUpdateFixedCost: (id: String, name: String, monthlyAmount: Int) -> Unit,
  onDeleteFixedCost: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val monthlyTotal = remember(fixedCosts) { fixedCosts.monthlyFixedCostsTotal() }
  val dailyImpact =
    remember(monthlyTotal, daysInMonth) {
      (monthlyTotal.toFloat() / daysInMonth.coerceAtLeast(28).toFloat()).roundToInt()
    }

  var showAddSheet by rememberSaveable { mutableStateOf(false) }
  var editingItem by remember { mutableStateOf<FixedCostItem?>(null) }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("setup_fixed_costs_card"),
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
          text = stringResource(R.string.setup_fixed_costs_section),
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
          modifier = Modifier.minimumInteractiveComponentSize().testTag("add_fixed_cost_button"),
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
              text = stringResource(R.string.setup_fixed_costs_total_label),
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
              color = MutedText,
            )
            if (smartBudgetMode && monthlyTotal > 0) {
              Text(
                text =
                  stringResource(
                    R.string.setup_fixed_costs_daily_impact,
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
                R.string.setup_fixed_costs_monthly_total,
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
            modifier = Modifier.testTag("fixed_costs_monthly_total"),
          )
        }
      }

      if (fixedCosts.isEmpty()) {
        Text(
          text = stringResource(R.string.setup_fixed_costs_empty),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp),
          color = MutedText,
          modifier = Modifier.testTag("fixed_costs_empty_state"),
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          fixedCosts.forEachIndexed { index, item ->
            if (index > 0) {
              HorizontalDivider(thickness = 1.dp, color = BorderStrokeColor)
            }
            FixedCostRow(
              item = item,
              indianFormatter = indianFormatter,
              onEdit = { editingItem = item },
              onDelete = { onDeleteFixedCost(item.id) },
            )
          }
        }
      }
    }
  }

  if (showAddSheet || editingItem != null) {
    val activeEdit = editingItem
    AddOrEditFixedCostBottomSheet(
      initialItem = activeEdit,
      onDismiss = {
        showAddSheet = false
        editingItem = null
      },
      onSave = { name, amount ->
        if (activeEdit == null) {
          onAddFixedCost(name, amount)
        } else {
          onUpdateFixedCost(activeEdit.id, name, amount)
        }
        showAddSheet = false
        editingItem = null
      },
    )
  }
}

@Composable
private fun FixedCostRow(
  item: FixedCostItem,
  indianFormatter: NumberFormat,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().testTag("fixed_cost_row_${item.id}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(NeonLime.copy(alpha = 0.12f))
          .border(1.dp, NeonLime.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Outlined.ReceiptLong,
        contentDescription = null,
        tint = NeonLime,
        modifier = Modifier.size(18.dp),
      )
    }

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
      Text(
        text =
          stringResource(
            R.string.fixed_cost_per_month_short,
            indianFormatter.format(item.monthlyAmount),
          ),
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
          ),
        color = MutedText,
      )
    }

    IconButton(
      onClick = onEdit,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("edit_fixed_cost_${item.id}"),
    ) {
      Icon(
        imageVector = Icons.Outlined.Edit,
        contentDescription = stringResource(R.string.fixed_cost_edit_cd),
        tint = OnDarkText,
        modifier = Modifier.size(18.dp),
      )
    }

    IconButton(
      onClick = onDelete,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_fixed_cost_${item.id}"),
    ) {
      Icon(
        imageVector = Icons.Outlined.Delete,
        contentDescription = stringResource(R.string.fixed_cost_delete_cd),
        tint = MutedText,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddOrEditFixedCostBottomSheet(
  initialItem: FixedCostItem?,
  onDismiss: () -> Unit,
  onSave: (name: String, monthlyAmount: Int) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val focusManager = LocalFocusManager.current

  var nameInput by rememberSaveable(initialItem?.id) { mutableStateOf(initialItem?.name ?: "") }
  var amountInput by rememberSaveable(initialItem?.id) {
    mutableStateOf(initialItem?.monthlyAmount?.toString() ?: "")
  }
  var showValidationError by remember { mutableStateOf(false) }

  val presets =
    listOf(
      stringResource(R.string.fixed_cost_preset_rent),
      stringResource(R.string.fixed_cost_preset_emi),
      stringResource(R.string.fixed_cost_preset_sip),
      stringResource(R.string.fixed_cost_preset_electricity),
    )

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
        text =
          stringResource(
            if (initialItem == null) {
              R.string.fixed_cost_sheet_add_title
            } else {
              R.string.fixed_cost_sheet_edit_title
            }
          ),
        style = MaterialTheme.typography.titleLarge,
        color = OnDarkText,
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.fixed_cost_presets_label),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              letterSpacing = 1.6.sp,
            ),
          color = MutedText,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          presets.forEach { preset ->
            val selected = nameInput.trim().equals(preset, ignoreCase = true)
            Surface(
              shape = RoundedCornerShape(50),
              color = if (selected) NeonLime.copy(alpha = 0.16f) else FieldSurface,
              border = BorderStroke(1.dp, if (selected) NeonLime else BorderStrokeColor),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(50))
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = NeonLime),
                  ) {
                    nameInput = preset
                    showValidationError = false
                  }
                  .testTag("fixed_cost_preset_${preset.lowercase()}"),
            ) {
              Text(
                text = preset,
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  ),
                color = if (selected) NeonLime else OnDarkText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              )
            }
          }
        }
      }

      FixedCostInputField(
        value = nameInput,
        onValueChange = {
          nameInput = it
          showValidationError = false
        },
        label = stringResource(R.string.fixed_cost_name_label),
        placeholder = stringResource(R.string.fixed_cost_name_placeholder),
        keyboardType = KeyboardType.Text,
        capitalization = KeyboardCapitalization.Words,
        imeAction = ImeAction.Next,
        onDone = {},
        testTag = "fixed_cost_name_input",
      )

      FixedCostInputField(
        value = amountInput,
        onValueChange = { raw ->
          amountInput = raw.filter { it.isDigit() }.take(8)
          showValidationError = false
        },
        label = stringResource(R.string.fixed_cost_amount_label),
        placeholder = "20000",
        keyboardType = KeyboardType.Number,
        capitalization = KeyboardCapitalization.None,
        imeAction = ImeAction.Done,
        onDone = { focusManager.clearFocus() },
        testTag = "fixed_cost_amount_input",
      )

      AnimatedVisibility(visible = showValidationError) {
        Text(
          text = stringResource(R.string.fixed_cost_error_invalid),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          color = RoastError,
          modifier = Modifier.testTag("fixed_cost_error"),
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
            onSave(cleanName, parsedAmount)
          }
        },
        shape = RoundedCornerShape(14.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = NeonLime,
            contentColor = OnNeonLime,
          ),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_fixed_cost_button"),
      ) {
        Text(
          text = stringResource(R.string.fixed_cost_save_button),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = OnNeonLime,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FixedCostInputField(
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
