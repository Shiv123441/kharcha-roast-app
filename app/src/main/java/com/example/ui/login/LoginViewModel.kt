package com.example.ui.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode {
  LOG_IN,
  CREATE_ACCOUNT,
}

enum class ErrorField {
  EMAIL,
  PASSWORD,
  GENERAL,
}

data class LoginUiState(
  val email: String = "",
  val password: String = "",
  val isPasswordVisible: Boolean = false,
  val authMode: AuthMode = AuthMode.LOG_IN,
  val isLoading: Boolean = false,
  val isGoogleLoading: Boolean = false,
  @StringRes val errorResId: Int? = null,
  val errorField: ErrorField? = null,
  val errorTrigger: Int = 0,
  val authenticatedEmail: String? = null,
)

class LoginViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(LoginUiState())
  val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

  private val registeredAccounts = mutableMapOf<String, String>()

  fun onEmailChange(newEmail: String) {
    _uiState.update { state ->
      if (state.errorField == ErrorField.EMAIL || state.errorField == ErrorField.GENERAL) {
        state.copy(email = newEmail, errorResId = null, errorField = null)
      } else {
        state.copy(email = newEmail)
      }
    }
  }

  fun onPasswordChange(newPassword: String) {
    _uiState.update { state ->
      if (state.errorField == ErrorField.PASSWORD || state.errorField == ErrorField.GENERAL) {
        state.copy(password = newPassword, errorResId = null, errorField = null)
      } else {
        state.copy(password = newPassword)
      }
    }
  }

  fun togglePasswordVisibility() {
    _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
  }

  fun toggleAuthMode() {
    _uiState.update { state ->
      val nextMode =
        if (state.authMode == AuthMode.LOG_IN) AuthMode.CREATE_ACCOUNT else AuthMode.LOG_IN
      state.copy(authMode = nextMode, errorResId = null, errorField = null)
    }
  }

  fun submit() {
    val current = _uiState.value
    if (current.isLoading || current.isGoogleLoading) return

    val trimmedEmail = current.email.trim()
    val password = current.password

    val validationError: Pair<Int, ErrorField>? =
      when {
        trimmedEmail.isEmpty() -> R.string.error_email_required to ErrorField.EMAIL
        !EMAIL_REGEX.matches(trimmedEmail) -> R.string.error_email_invalid to ErrorField.EMAIL
        password.isEmpty() -> R.string.error_password_required to ErrorField.PASSWORD
        current.authMode == AuthMode.CREATE_ACCOUNT && password.length < MIN_PASSWORD_LENGTH ->
          R.string.error_password_short to ErrorField.PASSWORD
        else -> null
      }

    if (validationError != null) {
      _uiState.update { state ->
        state.copy(
          errorResId = validationError.first,
          errorField = validationError.second,
          errorTrigger = state.errorTrigger + 1,
        )
      }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorResId = null, errorField = null) }
      delay(350)

      val normalizedEmail = trimmedEmail.lowercase()
      val authError: Pair<Int, ErrorField>? =
        when (current.authMode) {
          AuthMode.CREATE_ACCOUNT -> {
            if (registeredAccounts.containsKey(normalizedEmail)) {
              R.string.error_account_exists to ErrorField.EMAIL
            } else {
              registeredAccounts[normalizedEmail] = password
              null
            }
          }
          AuthMode.LOG_IN -> {
            val savedPassword = registeredAccounts[normalizedEmail]
            if (savedPassword != null && savedPassword != password) {
              R.string.error_wrong_password to ErrorField.PASSWORD
            } else {
              registeredAccounts.putIfAbsent(normalizedEmail, password)
              null
            }
          }
        }

      if (authError != null) {
        _uiState.update { state ->
          state.copy(
            isLoading = false,
            errorResId = authError.first,
            errorField = authError.second,
            errorTrigger = state.errorTrigger + 1,
          )
        }
      } else {
        _uiState.update {
          it.copy(
            isLoading = false,
            errorResId = null,
            errorField = null,
            authenticatedEmail = trimmedEmail,
            password = "",
          )
        }
      }
    }
  }

  fun onGoogleSignInStarted() {
    _uiState.update { it.copy(isGoogleLoading = true, errorResId = null, errorField = null) }
  }

  fun onGoogleAccountSelected(email: String) {
    val trimmed = email.trim()
    if (trimmed.isEmpty()) {
      onGoogleSignInCancelled()
      return
    }
    _uiState.update {
      it.copy(
        isGoogleLoading = false,
        errorResId = null,
        errorField = null,
        authenticatedEmail = trimmed,
        password = "",
      )
    }
  }

  fun onGoogleSignInCancelled() {
    _uiState.update { it.copy(isGoogleLoading = false) }
  }

  fun onGoogleSignInFailed() {
    _uiState.update { state ->
      state.copy(
        isGoogleLoading = false,
        errorResId = R.string.error_google_unavailable,
        errorField = ErrorField.GENERAL,
        errorTrigger = state.errorTrigger + 1,
      )
    }
  }

  fun signOut() {
    _uiState.update {
      it.copy(
        authenticatedEmail = null,
        password = "",
        errorResId = null,
        errorField = null,
        isLoading = false,
        isGoogleLoading = false,
      )
    }
  }

  private companion object {
    const val MIN_PASSWORD_LENGTH = 6
    val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
  }
}
