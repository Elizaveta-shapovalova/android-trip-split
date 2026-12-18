package com.example.tripsplit.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tripsplit.domain.formatMoney
import com.example.tripsplit.model.Transfer
import com.example.tripsplit.model.Currency
import com.example.tripsplit.ui.theme.Green
import com.example.tripsplit.ui.theme.Ink
import com.example.tripsplit.ui.theme.MutedInk
import com.example.tripsplit.ui.theme.SoftBorder

@Composable
fun TransferSection(
    transfers: List<Transfer>,
    participantNames: Map<String, String>,
    hasExpenses: Boolean,
    currency: Currency
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeading(title = "Кто кому должен", detail = "Итог")
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                if (transfers.isEmpty()) {
                    Text(
                        text = if (!hasExpenses) "Добавьте траты, и здесь появится расчёт."
                        else "Все в расчёте! Долгов нет.",
                        color = MutedInk,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    transfers.forEachIndexed { index, transfer ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${participantNames[transfer.fromId]} → ${participantNames[transfer.toId]}",
                                    color = Ink,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "перевод",
                                    color = MutedInk,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                formatMoney(transfer.amountCents, currency),
                                color = Green,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (index != transfers.lastIndex) {
                            HorizontalDivider(color = SoftBorder)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(2.dp))
    }
}
