package com.example.tripsplit.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tripsplit.domain.parseExchangeRate
import com.example.tripsplit.model.Currency
import com.example.tripsplit.ui.theme.MutedInk
import java.math.BigDecimal

@Composable
fun CurrencyChangeDialog(
    currentCurrency: Currency,
    newCurrency: Currency,
    exchangeRateInput: String,
    onExchangeRateChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onChangeSymbolOnly: () -> Unit,
    onConvertAmounts: (BigDecimal) -> Boolean
) {
    var errorMessage by remember(newCurrency) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Сменить валюту?") },
        text = {
            Column {
                Text(
                    "У вас уже есть траты в ${currentCurrency.code}. Выберите, что сделать с их суммами.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = exchangeRateInput,
                    onValueChange = { value ->
                        onExchangeRateChange(
                            value.filter { it.isDigit() || it == '.' || it == ',' }
                        )
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    label = { Text("Курс обмена") },
                    placeholder = { Text("Например, 0.92") },
                    supportingText = {
                        Text("1 ${currentCurrency.code} = X ${newCurrency.code}")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                if (errorMessage != null) {
                    Text(
                        errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val rate = parseExchangeRate(exchangeRateInput)
                    if (rate == null) {
                        errorMessage = "Введите положительный курс обмена"
                    } else if (!onConvertAmounts(rate)) {
                        errorMessage = "Не удалось пересчитать суммы. Проверьте курс."
                    }
                }
            ) {
                Text("Конвертировать суммы")
            }
        },
        dismissButton = {
            androidx.compose.foundation.layout.Row {
                TextButton(onClick = onDismiss) {
                    Text("Отмена", color = MutedInk)
                }
                TextButton(onClick = onChangeSymbolOnly) {
                    Text("Только символ")
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}
