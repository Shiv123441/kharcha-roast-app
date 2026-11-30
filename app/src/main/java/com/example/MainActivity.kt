package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppPreferencesRepository
import com.example.firebase.configureAppCheck
import com.example.ui.home.MainAppScreen
import com.example.ui.intro.IntroConfig
import com.example.ui.intro.IntroScreen
import com.example.ui.login.LoginRoute
import com.example.ui.login.LoginViewModel
import com.example.ui.theme.RupeeRoastTheme

private enum class AppStage {
  LOGIN,
  INTRO,
  MAIN,
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      RupeeRoastTheme {
        val context = LocalContext.current
        val prefsRepository = remember(context) { AppPreferencesRepository(context) }
        val prefsState by prefsRepository.state.collectAsStateWithLifecycle()
        val loginViewModel: LoginViewModel = viewModel()

        var stage by rememberSaveable {
          mutableStateOf(
            when {
              prefsState.loggedInEmail.isNullOrBlank() -> AppStage.LOGIN
              prefsState.introSeen -> AppStage.MAIN
              else -> AppStage.INTRO
            }
          )
        }
        var activeEmail by rememberSaveable {
          mutableStateOf(prefsState.loggedInEmail.orEmpty())
        }

        BackHandler(enabled = stage == AppStage.INTRO && prefsState.introSeen) {
          stage = AppStage.MAIN
        }

        AnimatedContent(
          targetState = stage,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "app_stage_transition",
          modifier = Modifier.fillMaxSize(),
        ) { currentStage ->
          when (currentStage) {
            AppStage.LOGIN -> {
              LoginRoute(
                viewModel = loginViewModel,
                onAuthenticated = { email ->
                  val cleanEmail = email.trim()
                  prefsRepository.saveLoggedInEmail(cleanEmail)
                  activeEmail = cleanEmail
                  stage = if (prefsState.introSeen) AppStage.MAIN else AppStage.INTRO
                },
                modifier = Modifier.fillMaxSize(),
              )
            }

            AppStage.INTRO -> {
              IntroScreen(
                introConfig = IntroConfig.fromSavedIncome(prefsState.savedMonthlyIncome),
                onFinished = {
                  prefsRepository.markIntroSeen()
                  stage = AppStage.MAIN
                },
                modifier = Modifier.fillMaxSize(),
              )
            }

            AppStage.MAIN -> {
              MainAppScreen(
                userEmail = activeEmail,
                prefsRepository = prefsRepository,
                savedMonthlyIncome = prefsState.savedMonthlyIncome,
                todayExpenses = prefsState.todayExpenses,
                owedToMe = prefsState.owedToMe,
                recentRecipients = prefsState.recentRecipients,
                recoveredToday = prefsState.recoveredToday,
                onAddExpense = prefsRepository::addExpense,
                onAddSentMoney = prefsRepository::addSentMoney,
                onRateExpense = prefsRepository::rateExpense,
                onMarkOwedPaidBack = prefsRepository::markOwedPaidBack,
                onDeleteExpense = prefsRepository::deleteExpense,
                onSaveIncome = prefsRepository::saveMonthlyIncome,
                onClearIncome = prefsRepository::clearMonthlyIncome,
                onReplayIntro = { stage = AppStage.INTRO },
                onLogout = {
                  prefsRepository.clearLoggedInEmail()
                  loginViewModel.signOut()
                  activeEmail = ""
                  stage = AppStage.LOGIN
                },
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        }
      }
    }
  }
}
