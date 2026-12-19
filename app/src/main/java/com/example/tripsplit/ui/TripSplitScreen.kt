package com.example.tripsplit.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.verticalScroll
import android.database.sqlite.SQLiteException
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.tripsplit.R
import com.example.tripsplit.data.TripRepository
import com.example.tripsplit.domain.calculateTransfers
import com.example.tripsplit.domain.convertExpenses
import com.example.tripsplit.domain.formatMoney
import com.example.tripsplit.model.Currency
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
import java.util.Locale

@Composable
fun TripSplitScreen(repository: TripRepository) {
    val context = LocalContext.current
    val participants by repository.observeParticipants().collectAsState(initial = emptyList())
    val expenses by repository.observeExpenses().collectAsState(initial = emptyList())
    val currency by repository.observeCurrency().collectAsState(initial = Currency.RUB)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )
                    Text(
                        text = stringResource(R.string.screen_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedInk
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    LanguageSelector()
                    CurrencySelector(currency = currency) { selectedCurrency ->
                        if (selectedCurrency != currency) {
                            if (expenses.isEmpty()) {
                                scope.launch {
                                    try {
                                        repository.setCurrency(selectedCurrency)
                                    } catch (_: SQLiteException) {
                                        snackbarHostState.showSnackbar(
                                            context.getString(R.string.currency_save_failed)
                                        )
                                    }
                                }
                            } else {
                                pendingCurrency = selectedCurrency
                                exchangeRateInput = ""
                            }
                        }
                    }
                }
            }

            TotalSpentCard(totalSpent = totalSpent, expenseCount = expenses.size, currency = currency)

            ParticipantSection(
                participants = participants,
                onAddParticipant = { name ->
                    if (participants.any { it.name.equals(name, ignoreCase = true) }) {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                context.getString(R.string.duplicate_participant)
                            )
                        }
                        false
                    } else {
                        scope.launch {
                            try {
                                if (!repository.addParticipant(name)) {
                                    snackbarHostState.showSnackbar(
                                        context.getString(R.string.duplicate_participant)
                                    )
                                }
                            } catch (_: SQLiteException) {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.participant_save_failed)
                                )
                            }
                        }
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
                                context.getString(
                                    R.string.participant_expenses_delete_first,
                                    participant.name
                                )
                            )
                        }
                    } else {
                        scope.launch {
                            try {
                                repository.removeParticipant(participant)
                            } catch (_: SQLiteException) {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.participant_delete_failed)
                                )
                            }
                        }
                    }
                }
            )

            ExpenseSection(
                participants = participants,
                expenses = expenses,
                participantNames = participantNames,
                currency = currency,
                onAddExpense = { title, amountCents, payerId, splitIds ->
                    scope.launch {
                        try {
                            repository.addExpense(title, amountCents, payerId, splitIds)
                        } catch (_: SQLiteException) {
                            snackbarHostState.showSnackbar(
                                context.getString(R.string.expense_save_failed)
                            )
                        }
                    }
                },
                onDeleteExpense = { expense ->
                    scope.launch {
                        try {
                            repository.removeExpense(expense)
                        } catch (_: SQLiteException) {
                            snackbarHostState.showSnackbar(
                                context.getString(R.string.expense_delete_failed)
                            )
                        }
                    }
                }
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
                scope.launch {
                    try {
                        repository.setCurrency(newCurrency)
                        pendingCurrency = null
                    } catch (_: SQLiteException) {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.currency_save_failed)
                        )
                    }
                }
            },
            onConvertAmounts = { exchangeRate ->
                val convertedExpenses = convertExpenses(expenses, exchangeRate)
                    ?: return@CurrencyChangeDialog false
                scope.launch {
                    try {
                        repository.updateCurrencyAndExpenses(newCurrency, convertedExpenses)
                        pendingCurrency = null
                    } catch (_: SQLiteException) {
                        snackbarHostState.showSnackbar(
                            context.getString(R.string.converted_amounts_save_failed)
                        )
                    }
                }
                true
            }
        )
    }
}

@Composable
private fun LanguageSelector() {
    var expanded by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val applicationLocaleTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
    val activeLanguageTag = applicationLocaleTags
        .takeIf { it.isNotBlank() }
        ?.substringBefore(',')
        ?.let(Locale::forLanguageTag)
        ?.language
        ?: configuration.locales[0].language
    val activeLanguage = AppLanguage.entries.firstOrNull { it.tag == activeLanguageTag }
        ?: AppLanguage.ENGLISH

    Column(horizontalAlignment = Alignment.End) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.widthIn(min = 132.dp)
        ) {
            Text(
                stringResource(
                    R.string.language_selector_label,
                    stringResource(activeLanguage.labelRes)
                )
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AppLanguage.entries.forEach { language ->
                DropdownMenuItem(
                    text = { Text(stringResource(language.labelRes)) },
                    onClick = {
                        expanded = false
                        AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(language.tag)
                        )
                    }
                )
            }
        }
    }
}

private enum class AppLanguage(val tag: String, val labelRes: Int) {
    ENGLISH("en", R.string.language_english),
    SPANISH("es", R.string.language_spanish),
    RUSSIAN("ru", R.string.language_russian)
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
                Text(stringResource(R.string.total_spent), color = Color.White.copy(alpha = 0.78f))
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
                    pluralStringResource(R.plurals.expense_count, expenseCount, expenseCount),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
