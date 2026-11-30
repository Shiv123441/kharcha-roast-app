package com.example.ui.login

import android.accounts.AccountManager
import android.app.Activity
import android.graphics.BlurMaskFilter
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.theme.BorderStrokeColor
import com.example.ui.theme.CardSurface
import com.example.ui.theme.FieldSurface
import com.example.ui.theme.MutedText
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnDarkText
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.RoastError
import com.example.ui.theme.RupeeRoastTheme
import com.example.ui.theme.VoidBackground
import com.example.ui.theme.WalletBody
import com.example.ui.theme.WalletClasp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
private fun rememberReducedMotion(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    runCatching {
      Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
      ) == 0f
    }.getOrDefault(false)
  }
}

private fun Modifier.staggeredEntrance(
  index: Int,
  reducedMotion: Boolean,
): Modifier = composed {
  val progress = remember(reducedMotion) { Animatable(if (reducedMotion) 1f else 0f) }

  LaunchedEffect(reducedMotion) {
    if (reducedMotion) {
      progress.snapTo(1f)
    } else {
      delay(index * 80L)
      progress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      )
    }
  }

  graphicsLayer {
    alpha = progress.value
    translationY = if (reducedMotion) 0f else (1f - progress.value) * 12.dp.toPx()
  }
}

@Composable
fun LoginRoute(
  modifier: Modifier = Modifier,
  viewModel: LoginViewModel = viewModel(),
  onAuthenticated: ((String) -> Unit)? = null,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val reducedMotion = rememberReducedMotion()

  LaunchedEffect(uiState.authenticatedEmail, onAuthenticated) {
    val email = uiState.authenticatedEmail
    if (email != null && onAuthenticated != null) {
      onAuthenticated(email)
    }
  }

  val googleAccountLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      if (result.resultCode == Activity.RESULT_OK) {
        val accountEmail = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
        if (!accountEmail.isNullOrBlank()) {
          viewModel.onGoogleAccountSelected(accountEmail)
        } else {
          viewModel.onGoogleSignInCancelled()
        }
      } else {
        viewModel.onGoogleSignInCancelled()
      }
    }

  AnimatedContent(
    targetState = if (onAuthenticated != null) null else uiState.authenticatedEmail,
    transitionSpec = {
      if (reducedMotion) {
        EnterTransition.None togetherWith ExitTransition.None
      } else {
        fadeIn() togetherWith fadeOut()
      }
    },
    label = "auth_screen_transition",
    modifier = modifier,
  ) { signedInEmail ->
    if (signedInEmail == null) {
      LoginScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
        onToggleAuthMode = viewModel::toggleAuthMode,
        onContinueClick = viewModel::submit,
        onGoogleContinueClick = {
          viewModel.onGoogleSignInStarted()
          runCatching {
            val intent =
              AccountManager.newChooseAccountIntent(
                null,
                null,
                arrayOf("com.google"),
                null,
                null,
                null,
                null,
              )
            googleAccountLauncher.launch(intent)
          }.onFailure {
            viewModel.onGoogleSignInFailed()
          }
        },
        reducedMotion = reducedMotion,
      )
    } else {
      SignedInScreen(
        email = signedInEmail,
        onLogoutClick = viewModel::signOut,
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LoginScreen(
  uiState: LoginUiState,
  onEmailChange: (String) -> Unit,
  onPasswordChange: (String) -> Unit,
  onTogglePasswordVisibility: () -> Unit,
  onToggleAuthMode: () -> Unit,
  onContinueClick: () -> Unit,
  onGoogleContinueClick: () -> Unit,
  modifier: Modifier = Modifier,
  reducedMotion: Boolean = rememberReducedMotion(),
) {
  val focusManager = LocalFocusManager.current
  val scrollState = rememberScrollState()
  val density = LocalDensity.current
  val isImeVisible = WindowInsets.ime.getBottom(density) > 0
  val continueBringIntoView = remember { BringIntoViewRequester() }
  val coroutineScope = rememberCoroutineScope()

  LaunchedEffect(isImeVisible) {
    if (isImeVisible) {
      delay(120)
      continueBringIntoView.bringIntoView()
    }
  }

  val headingText = buildAnnotatedString {
    append(stringResource(R.string.login_heading_prefix))
    append(" ")
    withStyle(style = SpanStyle(color = NeonLime)) {
      append(stringResource(R.string.login_heading_highlight))
    }
  }

  val emailErrorResId =
    if (uiState.errorField == ErrorField.EMAIL) uiState.errorResId else null
  val passwordErrorResId =
    if (uiState.errorField == ErrorField.PASSWORD) uiState.errorResId else null
  val generalErrorResId =
    if (uiState.errorField == ErrorField.GENERAL) uiState.errorResId else null

  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxSize()
        .background(VoidBackground)
        .drawBehind {
          val topCenter = Offset(size.width * 0.5f, size.height * 0.12f)
          val topRadius = size.maxDimension * 0.48f
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(PurpleGlow.copy(alpha = 0.25f), Color.Transparent),
                center = topCenter,
                radius = topRadius,
              ),
            center = topCenter,
            radius = topRadius,
          )

          val bottomCenter = Offset(size.width * 0.5f, size.height * 0.96f)
          val bottomRadius = size.maxDimension * 0.42f
          drawCircle(
            brush =
              Brush.radialGradient(
                colors = listOf(NeonLime.copy(alpha = 0.08f), Color.Transparent),
                center = bottomCenter,
                radius = bottomRadius,
              ),
            center = bottomCenter,
            radius = bottomRadius,
          )
        }
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    val isCompactHeight = maxHeight < 640.dp
    val headingStyle =
      if (isCompactHeight) {
        MaterialTheme.typography.headlineMedium.copy(
          fontSize = 24.sp,
          lineHeight = 29.sp,
          fontWeight = FontWeight.Bold,
        )
      } else {
        MaterialTheme.typography.headlineLarge
      }

    Column(
      modifier =
        Modifier.widthIn(max = 420.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(
            horizontal = 20.dp,
            vertical = if (isCompactHeight) 10.dp else 20.dp,
          ),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      BobbingWalletIcon(
        reducedMotion = reducedMotion,
        modifier =
          Modifier.staggeredEntrance(index = 0, reducedMotion = reducedMotion)
            .testTag("wallet_icon"),
      )

      Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 14.dp))

      Text(
        text = headingText,
        style = headingStyle,
        color = OnDarkText,
        textAlign = TextAlign.Center,
        modifier =
          Modifier.fillMaxWidth()
            .staggeredEntrance(index = 1, reducedMotion = reducedMotion)
            .testTag("login_heading"),
      )

      Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

      Text(
        text = stringResource(R.string.login_subtitle),
        style =
          MaterialTheme.typography.bodyMedium.copy(
            fontSize = if (isCompactHeight) 13.sp else 14.sp,
            lineHeight = if (isCompactHeight) 18.sp else 20.sp,
          ),
        color = MutedText,
        textAlign = TextAlign.Center,
        modifier =
          Modifier.fillMaxWidth()
            .staggeredEntrance(index = 2, reducedMotion = reducedMotion)
            .testTag("login_subtitle"),
      )

      Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 22.dp))

      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .staggeredEntrance(index = 3, reducedMotion = reducedMotion)
            .animateContentSize(
              animationSpec =
                if (reducedMotion) {
                  snap()
                } else {
                  spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                  )
                }
            )
            .testTag("login_card"),
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, BorderStrokeColor),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .padding(
                horizontal = 20.dp,
                vertical = if (isCompactHeight) 14.dp else 22.dp,
              ),
          verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp),
        ) {
          AnimatedContent(
            targetState = uiState.authMode,
            transitionSpec = {
              if (reducedMotion) {
                EnterTransition.None togetherWith ExitTransition.None
              } else {
                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
              }
            },
            label = "auth_mode_title_transition",
          ) { mode ->
            Text(
              text =
                stringResource(
                  if (mode == AuthMode.LOG_IN) {
                    R.string.login_mode_title
                  } else {
                    R.string.create_account_mode_title
                  }
                ),
              style = MaterialTheme.typography.titleLarge,
              color = OnDarkText,
              modifier = Modifier.testTag("auth_mode_title"),
            )
          }

          RoastTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            label = stringResource(R.string.email_label),
            placeholder = stringResource(R.string.email_placeholder),
            errorResId = emailErrorResId,
            errorTrigger = uiState.errorTrigger,
            reducedMotion = reducedMotion,
            leadingIcon = {
              Icon(imageVector = Icons.Outlined.Email, contentDescription = null)
            },
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            onFocused = {
              coroutineScope.launch {
                delay(150)
                continueBringIntoView.bringIntoView()
              }
            },
            fieldTag = "email_input",
            errorTag = "email_error_message",
          )

          RoastTextField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.password_label),
            placeholder = stringResource(R.string.password_placeholder),
            errorResId = passwordErrorResId,
            errorTrigger = uiState.errorTrigger,
            reducedMotion = reducedMotion,
            leadingIcon = {
              Icon(imageVector = Icons.Outlined.Lock, contentDescription = null)
            },
            trailingIcon = {
              IconButton(
                onClick = onTogglePasswordVisibility,
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .testTag("toggle_password_visibility"),
              ) {
                Icon(
                  imageVector =
                    if (uiState.isPasswordVisible) {
                      Icons.Outlined.VisibilityOff
                    } else {
                      Icons.Outlined.Visibility
                    },
                  contentDescription =
                    stringResource(
                      if (uiState.isPasswordVisible) {
                        R.string.hide_password
                      } else {
                        R.string.show_password
                      }
                    ),
                )
              }
            },
            visualTransformation =
              if (uiState.isPasswordVisible) {
                VisualTransformation.None
              } else {
                PasswordVisualTransformation()
              },
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions =
              KeyboardActions(
                onDone = {
                  focusManager.clearFocus()
                  onContinueClick()
                }
              ),
            onFocused = {
              coroutineScope.launch {
                delay(150)
                continueBringIntoView.bringIntoView()
              }
            },
            fieldTag = "password_input",
            errorTag = "password_error_message",
          )

          AnimatedVisibility(
            visible = uiState.authMode == AuthMode.CREATE_ACCOUNT && passwordErrorResId == null,
            enter =
              if (reducedMotion) {
                EnterTransition.None
              } else {
                fadeIn(tween(200)) + expandVertically(tween(200))
              },
            exit =
              if (reducedMotion) {
                ExitTransition.None
              } else {
                fadeOut(tween(150)) + shrinkVertically(tween(150))
              },
          ) {
            Text(
              text = stringResource(R.string.create_account_password_hint),
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontSize = 12.sp,
                  lineHeight = 16.sp,
                ),
              color = MutedText,
              modifier = Modifier.padding(start = 4.dp).testTag("create_account_hint"),
            )
          }

          AnimatedVisibility(
            visible = generalErrorResId != null,
            enter = if (reducedMotion) EnterTransition.None else fadeIn(),
            exit = if (reducedMotion) ExitTransition.None else fadeOut(),
          ) {
            generalErrorResId?.let { resId ->
              InlineErrorRow(
                text = stringResource(resId),
                modifier = Modifier.testTag("general_error_message"),
              )
            }
          }

          val continueInteractionSource = remember { MutableInteractionSource() }
          val isContinuePressed by continueInteractionSource.collectIsPressedAsState()
          val continueScale by
            animateFloatAsState(
              targetValue =
                if (!reducedMotion && isContinuePressed && !uiState.isLoading) 0.97f else 1f,
              animationSpec =
                if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
              label = "continue_press_scale",
            )

          Button(
            onClick = {
              focusManager.clearFocus()
              onContinueClick()
            },
            enabled = !uiState.isLoading && !uiState.isGoogleLoading,
            interactionSource = continueInteractionSource,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = NeonLime,
                contentColor = OnNeonLime,
                disabledContainerColor = NeonLime.copy(alpha = 0.78f),
                disabledContentColor = OnNeonLime,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .height(56.dp)
                .bringIntoViewRequester(continueBringIntoView)
                .graphicsLayer {
                  scaleX = continueScale
                  scaleY = continueScale
                }
                .drawBehind {
                  val glowRadius = 14.dp.toPx()
                  val cornerRadius = 14.dp.toPx()
                  drawIntoCanvas { canvas ->
                    val paint = Paint().apply {
                      color = NeonLime.copy(alpha = 0.34f)
                    }
                    val frameworkPaint = paint.asFrameworkPaint()
                    frameworkPaint.maskFilter =
                      BlurMaskFilter(glowRadius, BlurMaskFilter.Blur.NORMAL)
                    canvas.drawRoundRect(
                      left = 2.dp.toPx(),
                      top = 4.dp.toPx(),
                      right = size.width - 2.dp.toPx(),
                      bottom = size.height + 2.dp.toPx(),
                      radiusX = cornerRadius,
                      radiusY = cornerRadius,
                      paint = paint,
                    )
                  }
                }
                .testTag("continue_button"),
          ) {
            if (uiState.isLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = OnNeonLime,
                strokeWidth = 2.5.dp,
              )
            } else {
              Text(
                text = stringResource(R.string.continue_button),
                style =
                  MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                  ),
                color = OnNeonLime,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            HorizontalDivider(
              modifier = Modifier.weight(1f),
              thickness = 1.dp,
              color = BorderStrokeColor,
            )
            Text(
              text = stringResource(R.string.or_divider),
              style = MaterialTheme.typography.bodyMedium,
              color = MutedText,
            )
            HorizontalDivider(
              modifier = Modifier.weight(1f),
              thickness = 1.dp,
              color = BorderStrokeColor,
            )
          }

          val googleInteractionSource = remember { MutableInteractionSource() }
          val isGooglePressed by googleInteractionSource.collectIsPressedAsState()
          val googleScale by
            animateFloatAsState(
              targetValue =
                if (!reducedMotion && isGooglePressed && !uiState.isGoogleLoading) 0.97f else 1f,
              animationSpec =
                if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
              label = "google_press_scale",
            )

          OutlinedButton(
            onClick = {
              focusManager.clearFocus()
              onGoogleContinueClick()
            },
            enabled = !uiState.isLoading && !uiState.isGoogleLoading,
            interactionSource = googleInteractionSource,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderStrokeColor),
            colors =
              ButtonDefaults.outlinedButtonColors(
                containerColor = FieldSurface,
                contentColor = OnDarkText,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .graphicsLayer {
                  scaleX = googleScale
                  scaleY = googleScale
                }
                .testTag("google_continue_button"),
          ) {
            if (uiState.isGoogleLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = NeonLime,
                strokeWidth = 2.dp,
              )
            } else {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                GoogleGIcon(modifier = Modifier.size(18.dp))
                Text(
                  text = stringResource(R.string.continue_with_google),
                  style =
                    MaterialTheme.typography.labelLarge.copy(
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 15.sp,
                    ),
                  color = OnDarkText,
                )
              }
            }
          }

          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            TextButton(
              onClick = onToggleAuthMode,
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("switch_auth_mode_button"),
            ) {
              val promptRes =
                if (uiState.authMode == AuthMode.LOG_IN) {
                  R.string.switch_to_create_prompt
                } else {
                  R.string.switch_to_login_prompt
                }
              val actionRes =
                if (uiState.authMode == AuthMode.LOG_IN) {
                  R.string.switch_to_create_action
                } else {
                  R.string.switch_to_login_action
                }
              Text(
                text =
                  buildAnnotatedString {
                    withStyle(SpanStyle(color = MutedText, fontWeight = FontWeight.Normal)) {
                      append(stringResource(promptRes))
                    }
                    append(" ")
                    withStyle(SpanStyle(color = NeonLime, fontWeight = FontWeight.SemiBold)) {
                      append(stringResource(actionRes))
                    }
                  },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 16.dp))

      Text(
        text = stringResource(R.string.footer_local_privacy),
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
        color = MutedText,
        textAlign = TextAlign.Center,
        modifier =
          Modifier.fillMaxWidth()
            .staggeredEntrance(index = 4, reducedMotion = reducedMotion)
            .testTag("footer_privacy_text"),
      )
    }
  }
}

@Composable
private fun BobbingWalletIcon(
  reducedMotion: Boolean,
  modifier: Modifier = Modifier,
) {
  val bobOffsetDp =
    if (reducedMotion) {
      0f
    } else {
      val infiniteTransition = rememberInfiniteTransition(label = "wallet_bob_transition")
      val animatedOffset by
        infiniteTransition.animateFloat(
          initialValue = -3f,
          targetValue = 3f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "wallet_bob_offset",
        )
      animatedOffset
    }

  Box(
    modifier = modifier.height(48.dp),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(
      modifier =
        Modifier.size(width = 52.dp, height = 40.dp).graphicsLayer {
          translationY = bobOffsetDp.dp.toPx()
        }
    ) {
      val w = size.width
      val h = size.height

      // Lime banknote peeking out from the top-right
      val noteWidth = w * 0.54f
      val noteHeight = h * 0.48f
      val noteTopLeft = Offset(w * 0.30f, h * 0.04f)
      rotate(
        degrees = -12f,
        pivot = Offset(noteTopLeft.x + noteWidth * 0.5f, noteTopLeft.y + noteHeight * 0.5f),
      ) {
        drawRoundRect(
          color = NeonLime,
          topLeft = noteTopLeft,
          size = Size(noteWidth, noteHeight),
          cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
        drawCircle(
          color = OnNeonLime.copy(alpha = 0.45f),
          radius = 2.6.dp.toPx(),
          center = Offset(noteTopLeft.x + noteWidth * 0.52f, noteTopLeft.y + noteHeight * 0.42f),
        )
      }

      // Dark rounded rectangle wallet body
      val bodyTop = h * 0.24f
      val bodyWidth = w * 0.88f
      val bodyHeight = h * 0.74f
      val bodyRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
      drawRoundRect(
        color = WalletBody,
        topLeft = Offset(0f, bodyTop),
        size = Size(bodyWidth, bodyHeight),
        cornerRadius = bodyRadius,
      )
      drawRoundRect(
        color = BorderStrokeColor,
        topLeft = Offset(0f, bodyTop),
        size = Size(bodyWidth, bodyHeight),
        cornerRadius = bodyRadius,
        style = Stroke(width = 1.4.dp.toPx()),
      )

      // Subtle wallet pocket line
      drawLine(
        color = BorderStrokeColor.copy(alpha = 0.75f),
        start = Offset(6.dp.toPx(), bodyTop + bodyHeight * 0.32f),
        end = Offset(bodyWidth - 10.dp.toPx(), bodyTop + bodyHeight * 0.32f),
        strokeWidth = 1.dp.toPx(),
        cap = StrokeCap.Round,
      )

      // Purple clasp on right edge
      val claspWidth = w * 0.30f
      val claspHeight = h * 0.32f
      val claspLeft = bodyWidth - claspWidth * 0.45f
      val claspTop = bodyTop + (bodyHeight - claspHeight) * 0.5f
      drawRoundRect(
        color = WalletClasp,
        topLeft = Offset(claspLeft, claspTop),
        size = Size(claspWidth, claspHeight),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
      )
      drawRoundRect(
        color = PurpleGlow,
        topLeft = Offset(claspLeft, claspTop),
        size = Size(claspWidth, claspHeight),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = 1.dp.toPx()),
      )
      drawCircle(
        color = NeonLime,
        radius = 2.2.dp.toPx(),
        center = Offset(claspLeft + claspWidth * 0.42f, claspTop + claspHeight * 0.5f),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoastTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  errorResId: Int?,
  errorTrigger: Int,
  reducedMotion: Boolean,
  leadingIcon: @Composable () -> Unit,
  keyboardOptions: KeyboardOptions,
  fieldTag: String,
  errorTag: String,
  modifier: Modifier = Modifier,
  trailingIcon: (@Composable () -> Unit)? = null,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  onFocused: () -> Unit = {},
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isError = errorResId != null
  val shakeOffsetDp = remember { Animatable(0f) }

  LaunchedEffect(errorTrigger, isError, reducedMotion) {
    if (isError && errorTrigger > 0 && !reducedMotion) {
      shakeOffsetDp.snapTo(0f)
      val steps = listOf(-8f, 8f, -6f, 6f, -3f, 3f, 0f)
      for (step in steps) {
        shakeOffsetDp.animateTo(step, animationSpec = tween(durationMillis = 38))
      }
    } else if (reducedMotion) {
      shakeOffsetDp.snapTo(0f)
    }
  }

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
      errorCursorColor = RoastError,
      focusedLabelColor = NeonLime,
      unfocusedLabelColor = MutedText,
      errorLabelColor = RoastError,
      focusedLeadingIconColor = NeonLime,
      unfocusedLeadingIconColor = MutedText,
      errorLeadingIconColor = RoastError,
      focusedTrailingIconColor = OnDarkText,
      unfocusedTrailingIconColor = MutedText,
      errorTrailingIconColor = RoastError,
      focusedPlaceholderColor = MutedText.copy(alpha = 0.55f),
      unfocusedPlaceholderColor = MutedText.copy(alpha = 0.55f),
    )

  Column(
    modifier =
      modifier.fillMaxWidth().graphicsLayer {
        translationX = if (reducedMotion) 0f else shakeOffsetDp.value.dp.toPx()
      }
  ) {
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      textStyle = MaterialTheme.typography.bodyLarge.copy(color = OnDarkText),
      cursorBrush = SolidColor(if (isError) RoastError else NeonLime),
      visualTransformation = visualTransformation,
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      interactionSource = interactionSource,
      modifier =
        Modifier.padding(top = 6.dp)
          .fillMaxWidth()
          .height(52.dp)
          .onFocusChanged { focusState ->
            if (focusState.isFocused) onFocused()
          }
          .testTag(fieldTag),
    ) { innerTextField ->
      OutlinedTextFieldDefaults.DecorationBox(
        value = value,
        innerTextField = innerTextField,
        enabled = true,
        singleLine = true,
        visualTransformation = visualTransformation,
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
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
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

    AnimatedVisibility(
      visible = errorResId != null,
      enter = if (reducedMotion) EnterTransition.None else fadeIn() + expandVertically(),
      exit = if (reducedMotion) ExitTransition.None else fadeOut() + shrinkVertically(),
    ) {
      errorResId?.let { resId ->
        InlineErrorRow(
          text = stringResource(resId),
          modifier = Modifier.padding(top = 6.dp, start = 4.dp).testTag(errorTag),
        )
      }
    }
  }
}

@Composable
private fun InlineErrorRow(
  text: String,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Icon(
      imageVector = Icons.Outlined.ErrorOutline,
      contentDescription = null,
      tint = RoastError,
      modifier = Modifier.size(15.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
      color = RoastError,
    )
  }
}

@Composable
private fun GoogleGIcon(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val strokeWidth = size.minDimension * 0.2f
    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

    drawArc(
      color = Color(0xFF4285F4),
      startAngle = -10f,
      sweepAngle = 72f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
    )
    drawArc(
      color = Color(0xFF34A853),
      startAngle = 62f,
      sweepAngle = 82f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
    )
    drawArc(
      color = Color(0xFFFBBC05),
      startAngle = 144f,
      sweepAngle = 66f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
    )
    drawArc(
      color = Color(0xFFEA4335),
      startAngle = 210f,
      sweepAngle = 105f,
      useCenter = false,
      topLeft = topLeft,
      size = arcSize,
      style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
    )
    drawLine(
      color = Color(0xFF4285F4),
      start = Offset(size.width * 0.52f, size.height * 0.5f),
      end = Offset(size.width * 0.94f, size.height * 0.5f),
      strokeWidth = strokeWidth,
      cap = StrokeCap.Butt,
    )
  }
}

@Composable
private fun SignedInScreen(
  email: String,
  onLogoutClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(VoidBackground)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().padding(24.dp),
      shape = RoundedCornerShape(20.dp),
      color = CardSurface,
      border = BorderStroke(1.dp, BorderStrokeColor),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.CheckCircle,
          contentDescription = null,
          tint = NeonLime,
          modifier = Modifier.size(40.dp),
        )
        Text(
          text = stringResource(R.string.signed_in_badge),
          style = MaterialTheme.typography.labelMedium,
          color = NeonLime,
        )
        Text(
          text = stringResource(R.string.signed_in_title),
          style = MaterialTheme.typography.headlineMedium,
          color = OnDarkText,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(R.string.signed_in_subtitle, email),
          style = MaterialTheme.typography.bodyMedium,
          color = MutedText,
          textAlign = TextAlign.Center,
        )
        OutlinedButton(
          onClick = onLogoutClick,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, BorderStrokeColor),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("logout_button"),
        ) {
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

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun LoginScreenCompactPreview() {
  RupeeRoastTheme {
    LoginScreen(
      uiState = LoginUiState(),
      onEmailChange = {},
      onPasswordChange = {},
      onTogglePasswordVisibility = {},
      onToggleAuthMode = {},
      onContinueClick = {},
      onGoogleContinueClick = {},
      reducedMotion = false,
    )
  }
}
