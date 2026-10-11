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
import com.example.ui.budget.BudgetScreen
import com.example.ui.budget.BudgetViewModel
import com.example.ui.investment.InvestmentScreen
import com.example.ui.investment.InvestmentViewModel
import com.example.ui.navigation.AppDestination
import com.example.ui.navigation.BudgetWiseBottomBar
import com.example.ui.task.TaskScreen
import com.example.ui.task.TaskViewModel
import com.example.ui.theme.BudgetWiseTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as BudgetWiseApplication
        val repository = app.repository
        val initialNav = intent?.getStringExtra("navigate_to")

        setContent {
            BudgetWiseTheme {
                BudgetWiseApp(
                    application = app,
                    initialDestination = if (initialNav == "tasks") AppDestination.TASKS else AppDestination.BUDGET
                )
            }
        }
    }
}

@Composable
fun BudgetWiseApp(
    application: BudgetWiseApplication,
    initialDestination: AppDestination = AppDestination.BUDGET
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

    // Predictive / system back handling
    BackHandler(enabled = currentDestination != AppDestination.BUDGET) {
        currentDestination = AppDestination.BUDGET
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BudgetWiseBottomBar(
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
                    AppDestination.BUDGET -> BudgetScreen(viewModel = budgetViewModel)
                    AppDestination.TASKS -> TaskScreen(viewModel = taskViewModel)
                    AppDestination.INVESTMENTS -> InvestmentScreen(viewModel = investmentViewModel)
                }
            }
        }
    }
}
