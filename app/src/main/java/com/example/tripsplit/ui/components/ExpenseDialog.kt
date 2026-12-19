package com.example.tripsplit.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tripsplit.R
import com.example.tripsplit.domain.parseAmountCents
import com.example.tripsplit.model.Participant
import com.example.tripsplit.model.Currency
import com.example.tripsplit.ui.theme.Ink
import com.example.tripsplit.ui.theme.MutedInk

@Composable
fun ExpenseDialog(
    participants: List<Participant>,
    currency: Currency,
    onDismiss: () -> Unit,
    onSave: (String, Long, String, List<String>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var payerId by remember { mutableStateOf(participants.firstOrNull()?.id) }
    var selectedIds by remember { mutableStateOf(participants.map { it.id }.toSet()) }
    var payerMenuExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val amountCents = parseAmountCents(amountInput)
    val titleRequiredMessage = stringResource(R.string.expense_title_required)
    val amountRequiredMessage = stringResource(R.string.valid_amount_required)
    val payerRequiredMessage = stringResource(R.string.payer_required)
    val splitParticipantRequiredMessage = stringResource(R.string.split_participant_required)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.expense_dialog_title), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMessage = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.expense_title_label)) },
                    placeholder = { Text(stringResource(R.string.expense_title_placeholder)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = {
                        amountInput =
                            it.filter { char -> char.isDigit() || char == '.' || char == ',' }
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.amount_label)) },
                    placeholder = { Text(stringResource(R.string.amount_placeholder)) },
                    suffix = { Text(currency.symbol) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp)
                )
                Text(
                    stringResource(R.string.paid_by),
                    color = MutedInk,
                    style = MaterialTheme.typography.labelLarge
                )
                Box {
                    OutlinedButton(
                        onClick = { payerMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
                    ) {
                        Text(
                            participants.firstOrNull { it.id == payerId }?.name
                                ?: stringResource(R.string.choose_participant),
                            modifier = Modifier.weight(1f)
                        )
                        Text("⌄")
                    }
                    DropdownMenu(
                        expanded = payerMenuExpanded,
                        onDismissRequest = { payerMenuExpanded = false }
                    ) {
                        participants.forEach { participant ->
                            DropdownMenuItem(
                                text = { Text(participant.name) },
                                onClick = {
                                    payerId = participant.id
                                    payerMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Text(
                    stringResource(R.string.split_between),
                    color = MutedInk,
                    style = MaterialTheme.typography.labelLarge
                )
                participants.forEach { participant ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedIds = if (participant.id in selectedIds) {
                                    selectedIds - participant.id
                                } else {
                                    selectedIds + participant.id
                                }
                                errorMessage = null
                            }
                            .padding(vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = participant.id in selectedIds,
                            onCheckedChange = { checked ->
                                selectedIds = if (checked) selectedIds + participant.id
                                else selectedIds - participant.id
                                errorMessage = null
                            }
                        )
                        Text(participant.name, color = Ink)
                    }
                }
                if (errorMessage != null) {
                    Text(
                        errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        title.isBlank() -> errorMessage = titleRequiredMessage
                        amountCents == null || amountCents <= 0L ->
                            errorMessage = amountRequiredMessage

                        payerId == null -> errorMessage = payerRequiredMessage
                        selectedIds.isEmpty() -> errorMessage = splitParticipantRequiredMessage
                        else -> onSave(
                            title.trim(), amountCents, payerId!!, participants
                                .filter { it.id in selectedIds }
                                .map { it.id }
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = MutedInk)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}
