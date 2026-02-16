package com.brunobrasic.walletflow.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.brunobrasic.walletflow.R
import com.brunobrasic.walletflow.viewmodel.WalletViewModel

@Composable
fun StatisticsScreen(viewModel: WalletViewModel, onBack: () -> Unit) {
    // Dohvaćamo sve transakcije iz ViewModela
    val allTransactions by viewModel.allTransactions.collectAsState(initial = emptyList())

    // Izračunavamo statistiku pomoću naše nove funkcije
    val stats = viewModel.getStatsByCategory(allTransactions)
    val totalExpense = stats.values.sum()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // GUMB ZA POVRATAK
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = stringResource(id = R.string.backLabel))
            }
            Text(text = stringResource(id = R.string.statExpensesLabel), style = MaterialTheme.typography.titleLarge)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // UKUPNI TROŠAK CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = stringResource(id = R.string.totalSpentLabel), style = MaterialTheme.typography.labelMedium)
                Text(
                    text = String.format("%.2f €", totalExpense),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.Red
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // LISTA PO KATEGORIJAMA
        LazyColumn {
            items(stats.toList()) { (category, amount) ->
                val percentage = if (totalExpense > 0) (amount / totalExpense) * 100 else 0.0

                CategoryStatItem(category, amount, percentage)
            }
        }
    }
}

@Composable
fun CategoryStatItem(category: String, amount: Double, percentage: Double) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = category, style = MaterialTheme.typography.bodyLarge)
            Text(text = String.format("%.2f €", amount), fontWeight = FontWeight.Bold)
        }
        // Jednostavna traka napretka (Linear Progress Indicator)
        LinearProgressIndicator(
            progress = (percentage / 100).toFloat(),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Color(0xFF2196F3),
            trackColor = Color.LightGray.copy(alpha = 0.3f)
        )
        Text(
            text = String.format("%.1f%%", percentage),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.align(Alignment.End)
        )
    }
}