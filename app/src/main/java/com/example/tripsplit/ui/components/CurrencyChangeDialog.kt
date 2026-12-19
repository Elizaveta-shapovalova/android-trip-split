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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tripsplit.R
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
    val positiveRateRequiredMessage = stringResource(R.string.positive_exchange_rate_required)
    val conversionFailedMessage = stringResource(R.string.conversion_failed)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.currency_dialog_title)) },
        text = {
            Column {
                Text(
                    stringResource(R.string.currency_dialog_description, currentCurrency.code),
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
                    label = { Text(stringResource(R.string.exchange_rate)) },
                    placeholder = { Text(stringResource(R.string.exchange_rate_placeholder)) },
                    supportingText = {
                        Text(
                            stringResource(
                                R.string.exchange_rate_equation,
                                currentCurrency.code,
                                newCurrency.code
                            )
                        )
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
                        errorMessage = positiveRateRequiredMessage
                    } else if (!onConvertAmounts(rate)) {
                        errorMessage = conversionFailedMessage
                    }
                }
            ) {
                Text(stringResource(R.string.convert_amounts))
            }
        },
        dismissButton = {
            androidx.compose.foundation.layout.Row {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel), color = MutedInk)
                }
                TextButton(onClick = onChangeSymbolOnly) {
                    Text(stringResource(R.string.symbol_only))
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}
