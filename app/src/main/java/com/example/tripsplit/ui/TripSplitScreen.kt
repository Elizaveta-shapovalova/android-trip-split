package com.example.tripsplit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.verticalScroll
import com.example.tripsplit.domain.calculateTransfers
import com.example.tripsplit.domain.convertExpenses
import com.example.tripsplit.domain.formatMoney
import com.example.tripsplit.model.Currency
import com.example.tripsplit.model.Expense
import com.example.tripsplit.model.Participant
import com.example.tripsplit.ui.components.CurrencyChangeDialog
import com.example.tripsplit.ui.components.CurrencySelector
import com.example.tripsplit.ui.components.ExpenseSection
import com.example.tripsplit.ui.components.ParticipantSection
import com.example.tripsplit.ui.components.TransferSection
import com.example.tripsplit.ui.theme.Canvas
import com.example.tripsplit.ui.theme.Green
import com.example.tripsplit.ui.theme.Ink
import com.example.tripsplit.ui.theme.MutedInk
import kotlinx.coroutines.launch

@Composable
fun TripSplitScreen() {
    val participants = remember { mutableStateListOf<Participant>() }
    val expenses = remember { mutableStateListOf<Expense>() }
    var nextId by remember { mutableStateOf(1L) }
    var currency by remember { mutableStateOf(Currency.RUB) }
    var pendingCurrency by remember { mutableStateOf<Currency?>(null) }
    var exchangeRateInput by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val transfers = remember(participants.toList(), expenses.toList()) {
        calculateTransfers(participants.toList(), expenses.toList())
    }
    val totalSpent = expenses.sumOf { it.amountCents }
    val participantNames = participants.associate { it.id to it.name }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "TripSplit",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )
                    Text(
                        text = "Расходы поездки — под контролем",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk
                    )
                }
                CurrencySelector(currency = currency) { selectedCurrency ->
                    if (selectedCurrency != currency) {
                        if (expenses.isEmpty()) {
                            currency = selectedCurrency
                        } else {
                            pendingCurrency = selectedCurrency
                            exchangeRateInput = ""
                        }
                    }
                }
            }

            TotalSpentCard(totalSpent = totalSpent, expenseCount = expenses.size, currency = currency)

            ParticipantSection(
                participants = participants,
                onAddParticipant = { name ->
                    if (participants.any { it.name.equals(name, ignoreCase = true) }) {
                        scope.launch { snackbarHostState.showSnackbar("Это имя уже добавлено") }
                        false
                    } else {
                        participants.add(Participant(nextId++, name))
                        true
                    }
                },
                onRemoveParticipant = { participant ->
                    val isInUse = expenses.any { expense ->
                        expense.paidById == participant.id ||
                                participant.id in expense.splitParticipantIds
                    }
                    if (isInUse) {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Сначала удалите траты с участием ${participant.name}"
                            )
                        }
                    } else {
                        participants.remove(participant)
                    }
                }
            )

            ExpenseSection(
                participants = participants,
                expenses = expenses,
                participantNames = participantNames,
                currency = currency,
                onAddExpense = { title, amountCents, payerId, splitIds ->
                    expenses.add(
                        Expense(
                            id = nextId++,
                            title = title,
                            amountCents = amountCents,
                            paidById = payerId,
                            splitParticipantIds = splitIds
                        )
                    )
                },
                onDeleteExpense = { expense -> expenses.remove(expense) }
            )

            TransferSection(
                transfers = transfers,
                participantNames = participantNames,
                hasExpenses = expenses.isNotEmpty(),
                currency = currency
            )
            Spacer(Modifier.height(2.dp))
        }
    }

    pendingCurrency?.let { newCurrency ->
        CurrencyChangeDialog(
            currentCurrency = currency,
            newCurrency = newCurrency,
            exchangeRateInput = exchangeRateInput,
            onExchangeRateChange = { exchangeRateInput = it },
            onDismiss = { pendingCurrency = null },
            onChangeSymbolOnly = {
                currency = newCurrency
                pendingCurrency = null
            },
            onConvertAmounts = { exchangeRate ->
                val convertedExpenses = convertExpenses(expenses.toList(), exchangeRate)
                    ?: return@CurrencyChangeDialog false
                expenses.clear()
                expenses.addAll(convertedExpenses)
                currency = newCurrency
                pendingCurrency = null
                true
            }
        )
    }
}

@Composable
private fun TotalSpentCard(totalSpent: Long, expenseCount: Int, currency: Currency) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Green),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Всего потрачено", color = Color.White.copy(alpha = 0.78f))
                Spacer(Modifier.height(6.dp))
                Text(
                    formatMoney(totalSpent, currency),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "$expenseCount трат",
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
