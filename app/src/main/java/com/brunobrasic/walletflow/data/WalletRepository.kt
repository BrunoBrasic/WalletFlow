package com.brunobrasic.walletflow.data

import kotlinx.coroutines.flow.Flow

class WalletRepository(private val transactionDao: TransactionDao) {

    // Dohvaća sve transakcije iz DAO-a (knjižničara)
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()

    // Funkcija za umetanje transakcije
    suspend fun insert(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    // Funkcija za ažuriranje transakcije
    suspend fun update(transaction: Transaction) {
        transactionDao.update(transaction)
    }

    // Funkcija za brisanje transakcije
    suspend fun delete(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
    }
}