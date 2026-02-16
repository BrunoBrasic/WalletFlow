package com.brunobrasic.walletflow.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.brunobrasic.walletflow.R
import com.brunobrasic.walletflow.viewmodel.WalletViewModel
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.filled.PieChart

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun AddTransactionScreen(viewModel: WalletViewModel, onNavigateToHistory: () -> Unit,onNavigateToStats: () -> Unit) {
    //popis kategorija
    val categories = listOf(
        stringResource(id = R.string.catFood),
        stringResource(id = R.string.catTransport),
        stringResource(id = R.string.catBills),
        stringResource(id = R.string.catSport),
        stringResource(id = R.string.catEntertainment),
        stringResource(id = R.string.catSalary),
        stringResource(id = R.string.catOther)
    )


    // Ovo su stanja koja pamte što korisnik tipka
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isRevenue by remember { mutableStateOf(false) } // Prekidač za Prihod/Rashod

    // Kontrolira je li izbornik otvoren ili zatvoren
    var expanded by remember { mutableStateOf(false) }
    // Pamti koju je kategoriju korisnik kliknuo
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    // Pamti ID transakcije koju uređujemo. Ako je null, znači da radimo NOVI unos.
    var editingTransactionId by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = stringResource(id = R.string.addNewTransactionLabel), style = MaterialTheme.typography.headlineMedium)

        // 1. Izračun stanja
        val transactions by viewModel.allTransactions.collectAsState()
        val totalBalance = transactions.sumOf { if (it.isRevenue) it.amount else -it.amount }
        val recentTransactions = transactions.take(2)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(id = R.string.totalBalanceLabel),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = "${String.format("%.2f", totalBalance)} €",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (totalBalance >= 0) Color(0xFF2E7D32) else Color.Red
                )
            }
        }

        // Polje za Naziv
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(text = stringResource(id = R.string.headerLabel)) },
            modifier = Modifier.fillMaxWidth()
        )

        // Polje za Iznos
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text(text = stringResource(id = R.string.amountLabel)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )


        @OptIn(ExperimentalMaterial3Api::class)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            // Polje koje prikazuje trenutno odabranu kategoriju
            OutlinedTextField(
                value = selectedCategory,
                onValueChange = {},
                readOnly = true, // Onemogucuje tipkanje, dozvoljava samo odabir
                label = { Text(text = stringResource(id = R.string.categoryLabel)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            // Lista koja se otvara
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(text = category) },
                        onClick = {
                            selectedCategory = category
                            expanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        // Prekidač (Switch) za Prihod ili Rashod
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            // Odabiremo ID stringa ovisno o stanju prekidača
            val labelRes = if (isRevenue) R.string.incomeLabel else R.string.expenseLabel

            Text(text = stringResource(id = labelRes))

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = isRevenue,
                onCheckedChange = { isRevenue = it }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Gumb za spremanje
        Button(
            onClick = {
                if (title.isNotBlank() && amount.isNotBlank()) {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    val cat = if (isRevenue) "" else selectedCategory

                    if (editingTransactionId == null) {
                        // 1. SLUČAJ: Novi unos
                        viewModel.addTransaction(
                            title = title,
                            amount = amt,
                            category = cat,
                            isRevenue = isRevenue
                        )
                    } else {
                        // 2. SLUČAJ: Uređivanje postojeće
                        viewModel.updateTransaction(
                            id = editingTransactionId!!, // Koristimo spremljeni ID
                            title = title,
                            amount = amt,
                            category = cat,
                            isRevenue = isRevenue
                        )
                        // Nakon ažuriranja, resetiramo ID da izađemo iz "Edit moda"
                        editingTransactionId = null
                    }

                    // 3. Resetiramo polja za idući unos
                    title = ""
                    amount = ""
                    if (!isRevenue) selectedCategory = categories[0]
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            // Dinamički mijenjamo tekst na gumbu da korisnik zna što radi
            Text(
                text = if (editingTransactionId == null)
                    stringResource(id = R.string.saveButton)
                else stringResource(id = R.string.updateButton)
            )
        }
        if (editingTransactionId != null) {
            OutlinedButton(
                onClick = {
                    // Čistimo sve kako bismo izašli iz "Edit moda"
                    editingTransactionId = null
                    title = ""
                    amount = ""
                    // Opcionalno resetiraj i kategoriju
                    selectedCategory = categories[0]
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp) // Razmak između dva gumba
            ) {
                Text(text = stringResource(id = R.string.cancel))
            }
        }
        Spacer(modifier = Modifier.height(20.dp))


        // Vidi sve
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween, // Gura naslov lijevo, a gumb desno
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.historyTransactionLabel),
                style = MaterialTheme.typography.titleLarge
            )


            TextButton(onClick = onNavigateToHistory) {
                Text(text = stringResource(id = R.string.viewAllLabel))
            }
        }

        // Dohvaćamo listu iz baze podataka
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
        ) {
            items(recentTransactions) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .weight(1f)
                        .clickable {
                            // logika za editiranje
                            title = item.title
                            amount = item.amount.toString()
                            isRevenue = item.isRevenue
                            if (!item.isRevenue) selectedCategory = item.category
                            editingTransactionId = item.id
                        },
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically // Centriranje sve okomito
                    ) {
                        // LIJEVA STRANA: Naziv i kategorija
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.title, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = if (item.isRevenue) {
                                    stringResource(id = R.string.incomeLabel)
                                } else {
                                    // Ovdje spajamo prijevod za "Trošak" i kategoriju u zagradi
                                    "${stringResource(id = R.string.expenseLabel)} (${item.category})"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }

                        // DESNA STRANA: Iznos i smece
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${if (item.isRevenue) "+" else "-"} ${item.amount} €",
                                color = if (item.isRevenue) Color(0xFF4CAF50) else Color.Red,
                                style = MaterialTheme.typography.titleMedium
                            )

                            // GUMB ZA BRISANJE
                            IconButton(onClick = { viewModel.deleteTransaction(item) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(id = R.string.deleteLabel),
                                    tint = Color.Gray // Diskretna siva boja
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}