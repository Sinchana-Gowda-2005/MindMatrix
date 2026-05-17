package com.nammasanthe.ledger.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nammasanthe.ledger.ui.screens.DashboardScreen
import com.nammasanthe.ledger.ui.screens.QuickEntryScreen
import com.nammasanthe.ledger.ui.screens.CustomerLedgerScreen
import com.nammasanthe.ledger.ui.screens.AiAssistantScreen
import com.nammasanthe.ledger.ui.viewmodel.LedgerViewModel

@Composable
fun LedgerApp(viewModel: LedgerViewModel) {
    val navController = rememberNavController()

    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToQuickEntry = { navController.navigate("quick_entry") },
                    onNavigateToLedger = { navController.navigate("ledger") },
                    onNavigateToAi = { navController.navigate("ai_assistant") }
                )
            }
            composable("quick_entry") {
                QuickEntryScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("ledger") {
                CustomerLedgerScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("ai_assistant") {
                AiAssistantScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
