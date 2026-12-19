package com.example.tripsplit.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.tripsplit.R
import com.example.tripsplit.model.Currency

@Composable
fun CurrencySelector(
    currency: Currency,
    onCurrencySelected: (Currency) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(stringResource(R.string.currency_selector_label, currency.code, currency.symbol))
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            Currency.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(stringResource(R.string.currency_option_label, option.code, option.symbol))
                    },
                    onClick = {
                        expanded = false
                        onCurrencySelected(option)
                    }
                )
            }
        }
    }
}
