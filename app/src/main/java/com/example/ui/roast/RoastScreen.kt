package com.example.ui.roast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.R
import com.example.data.RoastTone
import com.example.data.RoastVerdict
import com.example.data.TodayExpense
import com.example.ui.intro.IntroConfig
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
import com.example.ui.theme.AmberWarning
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RoastScreen(
  introConfig: IntroConfig,
  expenses: List<TodayExpense>,
  selectedTone: RoastTone,
  verdicts: List<RoastVerdict>,
  roastUiState: RoastUiState,
  onSelectTone: (RoastTone) -> Unit,
  onEndMyDay: () -> Unit,
  onRoastAgain: () -> Unit = onEndMyDay,
  onClearZeroSpendPrompt: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val activeVerdict = roastUiState.activeVerdict

  LaunchedEffect(expenses.isNotEmpty()) {
    if (expenses.isNotEmpty()) {
      onClearZeroSpendPrompt()
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item(key = "roast_header") {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.roast_title),
          style = MaterialTheme.typography.headlineMedium,
          color = OnDarkText,
          modifier = Modifier.testTag("roast_screen_title"),
        )
        Text(
          text = stringResource(R.string.roast_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MutedText,
        )
      }
    }

    // Frosted-glass verdict card when today already has a verdict (or after generation completes)
    item(key = "roast_verdict_card") {
      val context = LocalContext.current
      val scope = rememberCoroutineScope()
      var isSharingCard by remember { mutableStateOf(false) }

      AnimatedVisibility(
        visible = activeVerdict != null && !roastUiState.isLoading,
        enter =
          slideInVertically(
            initialOffsetY = { -it },
            animationSpec =
              spring(
                dampingRatio = 0.78f,
                stiffness = Spring.StiffnessMediumLow,
              ),
          ) + expandVertically() + fadeIn(tween(260)),
        exit = slideOutVertically(targetOffsetY = { -it }) + shrinkVertically() + fadeOut(tween(180)),
      ) {
        activeVerdict?.let { verdict ->
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FrostedRoastVerdictCard(
              verdict = verdict,
              indianFormatter = indianFormatter,
              isSharing = isSharingCard,
              onShareClick = {
                if (!isSharingCard) {
                  isSharingCard = true
                  scope.launch {
                    val outcome = RoastShareHelper.shareOrDownloadRoastCard(context, verdict)
                    isSharingCard = false
                    when (outcome) {
                      ShareRoastOutcome.Shared -> Unit
                      ShareRoastOutcome.DownloadedFallback ->
                        Toast.makeText(
                          context,
                          context.getString(R.string.roast_downloaded_fallback),
                          Toast.LENGTH_LONG,
                        ).show()
                      ShareRoastOutcome.Failed ->
                        Toast.makeText(
                          context,
                          context.getString(R.string.roast_share_error),
                          Toast.LENGTH_SHORT,
                        ).show()
                    }
                  }
                }
              },
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
            ) {
              OutlinedButton(
                onClick = onRoastAgain,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.55f)),
                colors =
                  ButtonDefaults.outlinedButtonColors(
                    containerColor = CardSurface,
                    contentColor = NeonLime,
                  ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.height(48.dp).testTag("roast_me_again_button"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.LocalFireDepartment,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = stringResource(R.string.roast_refresh_button),
                    style =
                      MaterialTheme.typography.labelLarge.copy(
                        fontFamily = FigtreeFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                      ),
                  )
                }
              }
            }
          }
        }
      }
    }

    // Loading animation ONLY after user taps End my day / Roast me again
    item(key = "roast_loading") {
      AnimatedVisibility(
        visible = roastUiState.isLoading,
        enter = fadeIn(tween(200)) + expandVertically(),
        exit = fadeOut(tween(180)) + shrinkVertically(),
      ) {
        RoastLoadingCard()
      }
    }

    // Tone selector: Gentle | Savage | Hinglish
    item(key = "roast_tone_selector") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.roast_tone_label),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 1.8.sp,
            ),
          color = MutedText,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          RoastTone.entries.forEach { tone ->
            val isSelected = tone == selectedTone
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isSelected) NeonLime.copy(alpha = 0.16f) else FieldSurface,
              border =
                BorderStroke(
                  width = 1.dp,
                  color = if (isSelected) NeonLime else BorderStrokeColor,
                ),
              modifier =
                Modifier.weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = NeonLime),
                  ) {
                    onSelectTone(tone)
                  }
                  .testTag("roast_tone_${tone.name.lowercase()}"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = stringResource(tone.labelRes),
                  style =
                    MaterialTheme.typography.labelLarge.copy(
                      fontFamily = FigtreeFontFamily,
                      fontSize = 13.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                  color = if (isSelected) NeonLime else OnDarkText,
                )
              }
            }
          }
        }
      }
    }

    // Idle state + fully lime clickable "End my day" CTA (shown only when there is no verdict yet and not loading)
    if (activeVerdict == null && !roastUiState.isLoading) {
      item(key = "roast_end_day_button") {
        val todaySpent = expenses.sumOf { it.amount }
        val showZeroPrompt = expenses.isEmpty() && roastUiState.zeroSpendPromptShown

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Surface(
            modifier = Modifier.fillMaxWidth().testTag("roast_idle_card"),
            shape = RoundedCornerShape(16.dp),
            color = CardSurface,
            border =
              BorderStroke(
                width = 1.dp,
                color = if (showZeroPrompt) AmberWarning.copy(alpha = 0.6f) else BorderStrokeColor,
              ),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text =
                  if (showZeroPrompt) {
                    stringResource(R.string.roast_zero_spend_prompt)
                  } else {
                    stringResource(R.string.roast_idle_message)
                  },
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
                color = if (showZeroPrompt) AmberWarning else OnDarkText,
                modifier = Modifier.testTag("roast_idle_message"),
              )
              Text(
                text =
                  stringResource(
                    R.string.roast_banner_stats,
                    indianFormatter.format(introConfig.dailyBudget),
                    indianFormatter.format(todaySpent),
                  ),
                style =
                  MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum",
                  ),
                color = MutedText,
              )
            }
          }

          Button(
            onClick = onEndMyDay,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = NeonLime,
                contentColor = OnNeonLime,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .height(54.dp)
                .testTag("end_my_day_button"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.NightsStay,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.roast_end_day_button),
                style =
                  MaterialTheme.typography.labelLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                  ),
              )
            }
          }
        }
      }
    }

    // Last 7 verdicts list
    item(key = "roast_history_header") {
      Text(
        text = stringResource(R.string.roast_history_title),
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.8.sp,
          ),
        color = MutedText,
        modifier = Modifier.padding(top = 6.dp, start = 2.dp),
      )
    }

    if (verdicts.isEmpty()) {
      item(key = "roast_history_empty") {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("roast_history_empty"),
          shape = RoundedCornerShape(16.dp),
          color = CardSurface,
          border = BorderStroke(1.dp, BorderStrokeColor),
        ) {
          Text(
            text = stringResource(R.string.roast_history_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MutedText,
            modifier = Modifier.padding(18.dp),
          )
        }
      }
    } else {
      items(items = verdicts, key = { it.id }) { verdict ->
        RoastHistoryRow(
          verdict = verdict,
          indianFormatter = indianFormatter,
        )
      }
    }
  }
}

@Composable
fun FrostedRoastNotificationBanner(
  verdict: RoastVerdict,
  onClick: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val indianFormatter = remember { NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN")) }
  val emoji = if (verdict.isOverBudget) "\uD83E\uDD26" else "\uD83C\uDF89"
  val accentColor = if (verdict.isOverBudget) RoastError else NeonLime

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(
          Brush.linearGradient(
            colors =
              listOf(
                Color(0xE81C1D33),
                Color(0xE6151526),
              )
          )
        )
        .border(
          width = 1.dp,
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = 0.28f),
                  accentColor.copy(alpha = 0.5f),
                  PurpleGlow.copy(alpha = 0.45f),
                )
            ),
          shape = RoundedCornerShape(18.dp),
        )
        .clickable(onClick = onClick)
        .testTag("roast_auto_notification_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(text = emoji, fontSize = 24.sp)

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text =
            stringResource(
              R.string.roast_banner_stats,
              indianFormatter.format(verdict.dailyBudget),
              indianFormatter.format(verdict.spent),
            ),
          style =
            MaterialTheme.typography.labelLarge.copy(
              fontFamily = FigtreeFontFamily,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = OnDarkText,
        )
        Text(
          text = verdict.message,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
          color = MutedText,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(onClick = onDismiss) {
        Icon(
          imageVector = Icons.Outlined.Close,
          contentDescription = null,
          tint = MutedText,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun FrostedRoastVerdictCard(
  verdict: RoastVerdict,
  indianFormatter: NumberFormat,
  isSharing: Boolean,
  onShareClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val emoji = if (verdict.isOverBudget) "\uD83E\uDD26" else "\uD83C\uDF89"
  val accentColor = if (verdict.isOverBudget) RoastError else NeonLime

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(
          Brush.linearGradient(
            colors =
              listOf(
                Color(0xEB20213A),
                Color(0xE8141424),
              )
          )
        )
        .border(
          width = 1.dp,
          brush =
            Brush.linearGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = 0.28f),
                  accentColor.copy(alpha = 0.52f),
                  PurpleGlow.copy(alpha = 0.5f),
                )
            ),
          shape = RoundedCornerShape(22.dp),
        )
        .testTag("roast_frosted_verdict_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(42.dp)
              .clip(CircleShape)
              .background(accentColor.copy(alpha = 0.14f))
              .border(1.dp, accentColor.copy(alpha = 0.45f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = emoji,
            fontSize = 22.sp,
            modifier = Modifier.testTag("roast_verdict_emoji"),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text =
              stringResource(
                R.string.roast_banner_stats,
                indianFormatter.format(verdict.dailyBudget),
                indianFormatter.format(verdict.spent),
              ),
            style =
              MaterialTheme.typography.titleMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
            color = accentColor,
            modifier = Modifier.testTag("roast_verdict_stats"),
          )

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = Color(0xFF281E5C),
              border = BorderStroke(1.dp, PurpleGlow),
            ) {
              Text(
                text = stringResource(verdict.tone.labelRes),
                style =
                  MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FigtreeFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                  ),
                color = Color(0xFFC3B5FF),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }

            if (verdict.usedFallback) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = FieldSurface,
                border = BorderStroke(1.dp, BorderStrokeColor),
              ) {
                Text(
                  text = stringResource(R.string.roast_fallback_badge),
                  style =
                    MaterialTheme.typography.labelMedium.copy(
                      fontFamily = FigtreeFontFamily,
                      fontSize = 10.sp,
                    ),
                  color = MutedText,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
          }
        }
      }

      if (verdict.usedFallback) {
        Text(
          text = stringResource(R.string.gemini_fallback_notice),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
          color = AmberWarning,
          modifier = Modifier.testTag("roast_fallback_notice"),
        )
      }

      Text(
        text = verdict.message,
        style =
          MaterialTheme.typography.bodyLarge.copy(
            fontFamily = FigtreeFontFamily,
            fontSize = 15.sp,
            lineHeight = 22.sp,
          ),
        color = OnDarkText,
        modifier = Modifier.testTag("roast_verdict_message"),
      )

      OutlinedButton(
        onClick = onShareClick,
        enabled = !isSharing,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.65f)),
        colors =
          ButtonDefaults.outlinedButtonColors(
            containerColor = NeonLime.copy(alpha = 0.1f),
            contentColor = NeonLime,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .height(48.dp)
            .testTag("share_roast_button"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (isSharing) {
            CircularProgressIndicator(
              color = NeonLime,
              strokeWidth = 2.dp,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.roast_sharing_progress),
              style = MaterialTheme.typography.labelLarge,
              color = NeonLime,
            )
          } else {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.roast_share_button),
              style =
                MaterialTheme.typography.labelLarge.copy(
                  fontWeight = FontWeight.Bold,
                ),
              color = NeonLime,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RoastLoadingCard(modifier: Modifier = Modifier) {
  val infiniteTransition = rememberInfiniteTransition(label = "roast_loading_pulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.35f,
      targetValue = 0.95f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 0.94f,
      targetValue = 1.08f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_scale",
    )

  Surface(
    modifier = modifier.fillMaxWidth().testTag("roast_loading_card"),
    shape = RoundedCornerShape(20.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
              }
              .clip(CircleShape)
              .background(NeonLime.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.LocalFireDepartment,
            contentDescription = null,
            tint = NeonLime,
            modifier = Modifier.size(22.dp),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.roast_loading_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = OnDarkText,
          )
          Text(
            text = stringResource(R.string.roast_loading_subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
            color = MutedText,
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(10.dp)
              .graphicsLayer { alpha = pulseAlpha }
              .clip(RoundedCornerShape(5.dp))
              .background(BorderStrokeColor),
        )
        Box(
          modifier =
            Modifier.fillMaxWidth(0.78f)
              .height(10.dp)
              .graphicsLayer { alpha = pulseAlpha * 0.85f }
              .clip(RoundedCornerShape(5.dp))
              .background(BorderStrokeColor),
        )
      }
    }
  }
}

@Composable
private fun RoastHistoryRow(
  verdict: RoastVerdict,
  indianFormatter: NumberFormat,
  modifier: Modifier = Modifier,
) {
  val emoji = if (verdict.isOverBudget) "\uD83E\uDD26" else "\uD83C\uDF89"
  val statusColor = if (verdict.isOverBudget) RoastError else NeonLime

  Surface(
    modifier = modifier.fillMaxWidth().testTag("roast_history_row_${verdict.dateKey}"),
    shape = RoundedCornerShape(16.dp),
    color = CardSurface,
    border = BorderStroke(1.dp, BorderStrokeColor),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(text = emoji, fontSize = 20.sp)

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = verdict.displayDate,
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
              ),
            color = OnDarkText,
          )
          Text(
            text =
              stringResource(
                R.string.roast_history_spent_vs_budget,
                indianFormatter.format(verdict.spent),
                indianFormatter.format(verdict.dailyBudget),
              ),
            style =
              MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 12.sp,
                fontFeatureSettings = "tnum",
              ),
            color = statusColor,
          )
        }

        Surface(
          shape = RoundedCornerShape(6.dp),
          color = FieldSurface,
          border = BorderStroke(1.dp, BorderStrokeColor),
        ) {
          Text(
            text = stringResource(verdict.tone.labelRes),
            style =
              MaterialTheme.typography.labelMedium.copy(
                fontFamily = FigtreeFontFamily,
                fontSize = 10.sp,
              ),
            color = MutedText,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
          )
        }
      }

      Text(
        text = verdict.message,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp),
        color = MutedText,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
