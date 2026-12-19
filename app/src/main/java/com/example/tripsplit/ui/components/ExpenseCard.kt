package com.example.tripsplit.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tripsplit.domain.formatMoney
import com.example.tripsplit.R
import com.example.tripsplit.model.Expense
import com.example.tripsplit.model.Currency
import com.example.tripsplit.ui.theme.Green
import com.example.tripsplit.ui.theme.Ink
import com.example.tripsplit.ui.theme.MutedInk
import com.example.tripsplit.ui.theme.PaleGreen
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource

@Composable
fun ExpenseCard(
    expense: Expense,
    currency: Currency,
    payerName: String,
    splitNames: List<String>,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, end = 10.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = PaleGreen,
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.size(43.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("•", color = Green, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.title, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(
                    stringResource(
                        R.string.expense_paid_and_split,
                        payerName,
                        splitNames.joinToString()
                    ),
                    color = MutedInk,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(formatMoney(expense.amountCents, currency), color = Ink, fontWeight = FontWeight.Bold)
                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        stringResource(R.string.delete),
                        color = MutedInk,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
