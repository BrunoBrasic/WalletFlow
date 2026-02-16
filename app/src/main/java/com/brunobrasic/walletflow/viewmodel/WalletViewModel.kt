package com.brunobrasic.walletflow.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brunobrasic.walletflow.data.Transaction
import com.brunobrasic.walletflow.data.WalletRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WalletViewModel(private val repository: WalletRepository) : ViewModel() {


    val allTransactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Funkcija koju poziva gumb "Save"
    fun addTransaction(title: String, amount: Double, category: String, isRevenue: Boolean) {
        viewModelScope.launch {
            val newTransaction = Transaction(
                title = title,
                amount = amount,
                category = category,
                isRevenue = isRevenue,
                date = System.currentTimeMillis()
            )
            repository.insert(newTransaction)
        }
    }

    fun updateTransaction(id: Int, title: String, amount: Double, category: String, isRevenue: Boolean) {
        viewModelScope.launch {
            val updatedTransaction = Transaction(
                id = id,
                title = title,
                amount = amount,
                category = category,
                isRevenue = isRevenue,
                date = System.currentTimeMillis()
            )
            repository.update(updatedTransaction)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    // Funkcija koja vraća: Kategorija ===> Ukupni iznos
    fun getStatsByCategory(transactions: List<Transaction>): Map<String, Double> {
        return transactions
            .filter { !it.isRevenue } // Uzmi samo troškove
            .groupBy { it.category }  // Grupiraj po nazivu kategorije
            .mapValues { entry ->
                entry.value.sumOf { it.amount } // Zbroji sve iznose u toj kategoriji
            }
    }
}