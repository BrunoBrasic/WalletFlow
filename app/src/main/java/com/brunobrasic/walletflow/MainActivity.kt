package com.brunobrasic.walletflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.brunobrasic.walletflow.data.AppDatabase
import com.brunobrasic.walletflow.data.WalletRepository
import com.brunobrasic.walletflow.ui.AddTransactionScreen
import com.brunobrasic.walletflow.ui.TransactionHistoryScreen
import com.brunobrasic.walletflow.ui.theme.WalletFlowTheme
import com.brunobrasic.walletflow.viewmodel.WalletViewModel
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.brunobrasic.walletflow.ui.theme.StatisticsScreen
import androidx.compose.runtime.getValue
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.padding

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Add : BottomNavItem("add_transaction", Icons.Default.Add, "Unos")
    object Stats : BottomNavItem("statistics", Icons.Default.BarChart, "Statistika")

}
@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicijalizacija baze i repositoryja (za potrebe testa)
        val db = AppDatabase.getDatabase(applicationContext)
        val repository = WalletRepository(db.transactionDao())
        val viewModel = WalletViewModel(repository)

        setContent {
            val navController = rememberNavController()

            // Scaffold drži NavBar na dnu cijelo vrijeme
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = navBackStackEntry?.destination?.route

                        val items = listOf(BottomNavItem.Add, BottomNavItem.Stats)

                        items.forEach { item ->
                            NavigationBarItem(
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                selected = currentRoute == item.route,
                                onClick = {
                                    navController.navigate(item.route) {
                                        // Ovo sprječava gomilanje ekrana u memoriji
                                        popUpTo(navController.graph.startDestinationId)
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->

                NavHost(
                    navController = navController,
                    startDestination = BottomNavItem.Add.route,
                    modifier = Modifier.padding(innerPadding) // Važno da navbar ne prekrije sadržaj
                ) {
                    composable(BottomNavItem.Add.route) {
                        AddTransactionScreen(
                            viewModel = viewModel,
                            onNavigateToHistory = { navController.navigate("history") },
                            onNavigateToStats = { navController.navigate(BottomNavItem.Stats.route) }
                        )
                    }
                    composable(BottomNavItem.Stats.route) {
                        StatisticsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    // Povijest
                    composable("history") {
                        TransactionHistoryScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WalletFlowTheme {
        Greeting("Android")
    }
}