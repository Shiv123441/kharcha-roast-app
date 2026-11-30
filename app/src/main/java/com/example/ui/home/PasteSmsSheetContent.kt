package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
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
import com.example.data.ExpenseCategory
import com.example.services.ParsedSmsTransaction
import com.example.services.SmsParserUiState
import com.example.services.SmsTransactionType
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

@Composable
fun PasteSmsSheetContent(
  uiState: SmsParserUiState,
  onExtract: (String) -> Unit,
  onEditSource: () -> Unit,
  onToggleItemSelection: (String) -> Unit,
  onUpdateMerchant: (String, String) -> Unit,
  onUpdateAmount: (String, String) -> Unit,
  onUpdateCategory: (String, ExpenseCategory) -> Unit,
  onUpdateDate: (String, String) -> Unit,
  onToggleType: (String) -> Unit,
  onSaveSelected: (List<ParsedSmsTransaction>) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current
  val focusManager = LocalFocusManager.current
  var rawSmsText by rememberSaveable { mutableStateOf("") }
  var showEmptyError by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxWidth().padding(bottom = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    when (uiState) {
      SmsParserUiState.Idle -> {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.sms_input_label),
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
              val clip = clipboardManager.getText()?.text
              if (!clip.isNullOrBlank()) {
                rawSmsText = clip
                showEmptyError = false
              }
            },
            shape = RoundedCornerShape(50),
            color = FieldSurface,
            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.55f)),
            modifier = Modifier.testTag("sms_paste_clipboard_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.ContentPaste,
                contentDescription = null,
                tint = NeonLime,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = stringResource(R.string.sms_paste_clipboard),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                color = NeonLime,
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = FieldSurface,
          border =
            BorderStroke(
              1.dp,
              if (showEmptyError) RoastError else BorderStrokeColor,
            ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 124.dp, max = 200.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
          ) {
            if (rawSmsText.isEmpty()) {
              Text(
                text = stringResource(R.string.sms_input_placeholder),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = MutedText.copy(alpha = 0.6f),
              )
            }
            BasicTextField(
              value = rawSmsText,
              onValueChange = {
                rawSmsText = it
                showEmptyError = false
              },
              textStyle =
                MaterialTheme.typography.bodyMedium.copy(
                  color = OnDarkText,
                  lineHeight = 20.sp,
                ),
              cursorBrush = SolidColor(NeonLime),
              modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp).testTag("sms_raw_input"),
            )
          }
        }

        AnimatedVisibility(visible = showEmptyError, enter = fadeIn(), exit = fadeOut()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.ErrorOutline,
              contentDescription = null,
              tint = RoastError,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = stringResource(R.string.sms_input_empty_error),
              style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
              color = RoastError,
            )
          }
        }

        Button(
          onClick = {
            if (rawSmsText.trim().isEmpty()) {
              showEmptyError = true
            } else {
              focusManager.clearFocus()
              onExtract(rawSmsText)
            }
          },
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = NeonLime,
              contentColor = OnNeonLime,
            ),
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("sms_extract_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.AutoAwesome,
              contentDescription = null,
              tint = OnNeonLime,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.sms_extract_button),
              style =
                MaterialTheme.typography.labelLarge.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                ),
              color = OnNeonLime,
            )
          }
        }
      }

      SmsParserUiState.Loading -> {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = FieldSurface,
          border = BorderStroke(1.dp, PurpleGlow.copy(alpha = 0.65f)),
          modifier = Modifier.fillMaxWidth().testTag("sms_loading_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            CircularProgressIndicator(
              color = NeonLime,
              strokeWidth = 3.dp,
              modifier = Modifier.size(32.dp),
            )
            Text(
              text = stringResource(R.string.sms_loading_label),
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = OnDarkText,
            )
          }
        }
      }

      is SmsParserUiState.Error -> {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = RoastError.copy(alpha = 0.1f),
          border = BorderStroke(1.dp, RoastError.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth().testTag("sms_error_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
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
                text = uiState.message,
                style = MaterialTheme.typography.bodyMedium,
                color = OnDarkText,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = onEditSource,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderStrokeColor),
                modifier = Modifier.weight(1f).height(46.dp),
              ) {
                Text(
                  text = stringResource(R.string.sms_edit_source),
                  color = OnDarkText,
                )
              }
              Button(
                onClick = { onExtract(rawSmsText) },
                shape = RoundedCornerShape(12.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = NeonLime,
                    contentColor = OnNeonLime,
                  ),
                modifier = Modifier.weight(1f).height(46.dp).testTag("sms_retry_button"),
              ) {
                Text(
                  text = stringResource(R.string.sms_retry_button),
                  color = OnNeonLime,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      is SmsParserUiState.Success -> {
        val items = uiState.items
        if (items.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = AmberWarning.copy(alpha = 0.11f),
            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth().testTag("sms_empty_result_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Info,
                  contentDescription = null,
                  tint = AmberWarning,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.sms_no_debits_found),
                  style = MaterialTheme.typography.bodyMedium,
                  color = OnDarkText,
                )
              }

              OutlinedButton(
                onClick = onEditSource,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().height(46.dp),
              ) {
                Text(
                  text = stringResource(R.string.sms_edit_source),
                  color = NeonLime,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        } else {
          val selectedItems =
            items.filter { it.isSelected && it.merchant.trim().isNotEmpty() && it.parsedAmount != null }
          val selectedCount = items.count { it.isSelected }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.sms_confirm_header, selectedCount, items.size),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = FigtreeFontFamily,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.5.sp,
                ),
              color = NeonLime,
            )

            TextButton(
              onClick = onEditSource,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("sms_edit_source_button"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Edit,
                  contentDescription = null,
                  tint = MutedText,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = stringResource(R.string.sms_edit_source),
                  style = MaterialTheme.typography.labelMedium,
                  color = MutedText,
                )
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEachIndexed { index, item ->
              SmsConfirmationItemCard(
                index = index,
                item = item,
                onToggleSelect = { onToggleItemSelection(item.id) },
                onMerchantChange = { onUpdateMerchant(item.id, it) },
                onAmountChange = { onUpdateAmount(item.id, it) },
                onCategoryChange = { onUpdateCategory(item.id, it) },
                onDateChange = { onUpdateDate(item.id, it) },
                onToggleType = { onToggleType(item.id) },
              )
            }
          }

          val canSave = selectedCount > 0 && selectedItems.size == selectedCount
          Button(
            onClick = { onSaveSelected(selectedItems) },
            enabled = canSave,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = NeonLime,
                contentColor = OnNeonLime,
                disabledContainerColor = BorderStrokeColor,
                disabledContentColor = MutedText,
              ),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("sms_save_selected_button"),
          ) {
            Text(
              text =
                if (selectedCount == 0) {
                  stringResource(R.string.sms_select_at_least_one)
                } else {
                  stringResource(R.string.sms_save_selected, selectedCount)
                },
              style =
                MaterialTheme.typography.labelLarge.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                ),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SmsConfirmationItemCard(
  index: Int,
  item: ParsedSmsTransaction,
  onToggleSelect: () -> Unit,
  onMerchantChange: (String) -> Unit,
  onAmountChange: (String) -> Unit,
  onCategoryChange: (ExpenseCategory) -> Unit,
  onDateChange: (String) -> Unit,
  onToggleType: () -> Unit,
) {
  val isAmountValid = item.parsedAmount != null
  val isMerchantValid = item.merchant.trim().isNotEmpty()
  val isValid = isAmountValid && isMerchantValid

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (item.isSelected) FieldSurface else CardSurface,
    border =
      BorderStroke(
        1.dp,
        when {
          !item.isSelected -> BorderStrokeColor
          !isValid -> RoastError.copy(alpha = 0.7f)
          else -> NeonLime.copy(alpha = 0.45f)
        },
      ),
    modifier = Modifier.fillMaxWidth().testTag("sms_confirm_card_$index"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Checkbox(
          checked = item.isSelected,
          onCheckedChange = { onToggleSelect() },
          colors =
            CheckboxDefaults.colors(
              checkedColor = NeonLime,
              checkmarkColor = OnNeonLime,
              uncheckedColor = MutedText,
            ),
          modifier = Modifier.testTag("sms_item_checkbox_$index"),
        )

        Box(modifier = Modifier.weight(1f)) {
          CompactSmsField(
            value = item.merchant,
            onValueChange = onMerchantChange,
            label = stringResource(R.string.sms_merchant_label),
            keyboardType = KeyboardType.Text,
            isError = item.isSelected && !isMerchantValid,
            testTag = "sms_item_merchant_$index",
          )
        }

        Surface(
          onClick = onToggleType,
          shape = RoundedCornerShape(10.dp),
          color =
            if (item.type == SmsTransactionType.UPI_PERSON) {
              PurpleGlow.copy(alpha = 0.35f)
            } else {
              CardSurface
            },
          border =
            BorderStroke(
              1.dp,
              if (item.type == SmsTransactionType.UPI_PERSON) PurpleGlow else BorderStrokeColor,
            ),
          modifier = Modifier.testTag("sms_item_type_$index"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector =
                if (item.type == SmsTransactionType.UPI_PERSON) {
                  Icons.Outlined.Person
                } else {
                  Icons.Outlined.Storefront
                },
              contentDescription = null,
              tint =
                if (item.type == SmsTransactionType.UPI_PERSON) {
                  androidx.compose.ui.graphics.Color(0xFFC3B5FF)
                } else {
                  MutedText
                },
              modifier = Modifier.size(14.dp),
            )
            Text(
              text =
                stringResource(
                  if (item.type == SmsTransactionType.UPI_PERSON) {
                    R.string.sms_type_upi_person
                  } else {
                    R.string.sms_type_debit
                  }
                ),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                ),
              color = OnDarkText,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(modifier = Modifier.weight(1f)) {
          CompactSmsField(
            value = item.amountText,
            onValueChange = onAmountChange,
            label = stringResource(R.string.sms_amount_label),
            keyboardType = KeyboardType.Number,
            isError = item.isSelected && !isAmountValid,
            testTag = "sms_item_amount_$index",
          )
        }
        Box(modifier = Modifier.weight(1f)) {
          CompactSmsField(
            value = item.date,
            onValueChange = onDateChange,
            label = stringResource(R.string.sms_date_label),
            keyboardType = KeyboardType.Text,
            isError = false,
            testTag = "sms_item_date_$index",
          )
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(ExpenseCategory.entries) { cat ->
          val selected = cat == item.category
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (selected) NeonLime.copy(alpha = 0.16f) else CardSurface,
            border = BorderStroke(1.dp, if (selected) NeonLime else BorderStrokeColor),
            modifier =
              Modifier.clip(RoundedCornerShape(10.dp))
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = ripple(color = NeonLime),
                ) {
                  onCategoryChange(cat)
                }
                .testTag("sms_item_cat_${index}_${cat.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = cat.icon,
                contentDescription = null,
                tint = if (selected) NeonLime else MutedText,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = stringResource(cat.labelRes),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  ),
                color = if (selected) NeonLime else OnDarkText,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactSmsField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  keyboardType: KeyboardType,
  isError: Boolean,
  testTag: String,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val colors =
    OutlinedTextFieldDefaults.colors(
      focusedContainerColor = CardSurface,
      unfocusedContainerColor = CardSurface,
      errorContainerColor = CardSurface,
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
    )

  BasicTextField(
    value = value,
    onValueChange = onValueChange,
    singleLine = true,
    textStyle = MaterialTheme.typography.bodyMedium.copy(color = OnDarkText, fontSize = 13.sp),
    cursorBrush = SolidColor(if (isError) RoastError else NeonLime),
    keyboardOptions =
      KeyboardOptions(
        capitalization = KeyboardCapitalization.Words,
        keyboardType = keyboardType,
        imeAction = ImeAction.Done,
      ),
    interactionSource = interactionSource,
    modifier = Modifier.fillMaxWidth().height(46.dp).testTag(testTag),
  ) { innerTextField ->
    OutlinedTextFieldDefaults.DecorationBox(
      value = value,
      innerTextField = innerTextField,
      enabled = true,
      singleLine = true,
      visualTransformation = VisualTransformation.None,
      interactionSource = interactionSource,
      isError = isError,
      label = { Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp)) },
      colors = colors,
      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
      container = {
        OutlinedTextFieldDefaults.Container(
          enabled = true,
          isError = isError,
          interactionSource = interactionSource,
          colors = colors,
          shape = RoundedCornerShape(10.dp),
          focusedBorderThickness = 1.5.dp,
          unfocusedBorderThickness = 1.dp,
        )
      },
    )
  }
}
