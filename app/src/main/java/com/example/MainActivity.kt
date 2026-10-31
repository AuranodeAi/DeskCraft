package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.auth.WelcomeScreen
import com.example.ui.budget.BudgetScreen
import com.example.ui.budget.BudgetViewModel
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.investment.InvestmentScreen
import com.example.ui.investment.InvestmentViewModel
import com.example.ui.navigation.AppDestination
import com.example.ui.pnr.PnrScreen
import com.example.ui.pnr.PnrViewModel
import com.example.ui.task.TaskScreen
import com.example.ui.task.TaskViewModel
import com.example.ui.theme.BudgetWiseTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as BudgetWiseApplication
        val initialNav = intent?.getStringExtra("navigate_to")

        setContent {
            BudgetWiseTheme {
                BudgetWiseRoot(
                    application = app,
                    initialDestination = if (initialNav == "tasks") AppDestination.TASKS else AppDestination.DASHBOARD
                )
            }
        }
    }
}

@Composable
fun BudgetWiseRoot(
    application: BudgetWiseApplication,
    initialDestination: AppDestination = AppDestination.DASHBOARD
) {
    var isAuthenticated by rememberSaveable { mutableStateOf(false) }

    Crossfade(
        targetState = isAuthenticated,
        animationSpec = tween(durationMillis = 300),
        label = "auth_crossfade"
    ) { authenticated ->
        if (!authenticated) {
            WelcomeScreen(
                repository = application.repository,
                onLoginSuccess = { isAuthenticated = true }
            )
        } else {
            BudgetWiseApp(
                application = application,
                initialDestination = initialDestination,
                onSignOut = { isAuthenticated = false }
            )
        }
    }
}

@Composable
fun BudgetWiseApp(
    application: BudgetWiseApplication,
    initialDestination: AppDestination = AppDestination.DASHBOARD,
    onSignOut: () -> Unit = {}
) {
    var currentDestination by rememberSaveable { mutableStateOf(initialDestination) }

    val budgetViewModel: BudgetViewModel = viewModel(
        factory = BudgetViewModel.provideFactory(application.repository)
    )
    val taskViewModel: TaskViewModel = viewModel(
        factory = TaskViewModel.provideFactory(application, application.repository)
    )
    val investmentViewModel: InvestmentViewModel = viewModel(
        factory = InvestmentViewModel.provideFactory(application.repository)
    )
    val pnrViewModel: PnrViewModel = viewModel(
        factory = PnrViewModel.provideFactory(application.repository)
    )

    // Predictive / system back handling
    BackHandler(enabled = currentDestination != AppDestination.DASHBOARD) {
        currentDestination = AppDestination.DASHBOARD
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            com.example.ui.navigation.BudgetWiseBottomBar(
                currentDestination = currentDestination,
                onDestinationSelected = { currentDestination = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Crossfade(
                targetState = currentDestination,
                animationSpec = tween(durationMillis = 250),
                label = "screen_crossfade"
            ) { destination ->
                when (destination) {
                    AppDestination.DASHBOARD -> DashboardScreen(
                        budgetViewModel = budgetViewModel,
                        taskViewModel = taskViewModel,
                        investmentViewModel = investmentViewModel,
                        onNavigate = { currentDestination = it },
                        onSignOut = onSignOut
                    )
                    AppDestination.BUDGET -> BudgetScreen(viewModel = budgetViewModel, onSignOut = onSignOut)
                    AppDestination.TASKS -> TaskScreen(viewModel = taskViewModel)
                    AppDestination.INVESTMENTS -> InvestmentScreen(viewModel = investmentViewModel)
                    AppDestination.PNR -> PnrScreen(viewModel = pnrViewModel)
                }
            }
        }
    }
}
