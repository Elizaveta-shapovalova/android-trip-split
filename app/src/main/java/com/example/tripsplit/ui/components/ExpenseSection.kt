package com.example.tripsplit.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tripsplit.R
import com.example.tripsplit.model.Expense
import com.example.tripsplit.model.Currency
import com.example.tripsplit.model.Participant

@Composable
fun ExpenseSection(
    participants: List<Participant>,
    expenses: List<Expense>,
    participantNames: Map<String, String>,
    currency: Currency,
    onAddExpense: (String, Long, String, List<String>) -> Unit,
    onDeleteExpense: (Expense) -> Unit
) {
    var showExpenseDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(title = stringResource(R.string.expenses), detail = expenses.size.toString())
        Button(
            onClick = { showExpenseDialog = true },
            enabled = participants.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(17.dp)
        ) {
            Text(stringResource(R.string.add_expense), fontWeight = FontWeight.SemiBold)
        }

        if (expenses.isEmpty()) {
            EmptyHint(
                if (participants.isEmpty()) stringResource(R.string.add_participants_first)
                else stringResource(R.string.empty_expenses_hint)
            )
        } else {
            expenses.asReversed().forEach { expense ->
                ExpenseCard(
                    expense = expense,
                    currency = currency,
                    payerName = participantNames[expense.paidById]
                        ?: stringResource(R.string.unknown_participant),
                    splitNames = expense.splitParticipantIds.mapNotNull { participantNames[it] },
                    onDelete = { onDeleteExpense(expense) }
                )
            }
        }
    }

    if (showExpenseDialog) {
        ExpenseDialog(
            participants = participants,
            currency = currency,
            onDismiss = { showExpenseDialog = false },
            onSave = { title, amountCents, payerId, splitIds ->
                onAddExpense(title, amountCents, payerId, splitIds)
                showExpenseDialog = false
            }
        )
    }
}
