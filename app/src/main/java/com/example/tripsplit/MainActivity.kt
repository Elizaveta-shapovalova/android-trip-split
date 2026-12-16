package com.example.tripsplit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode

private val Ink = Color(0xFF20342F)
private val MutedInk = Color(0xFF71827C)
private val Canvas = Color(0xFFF4F7F5)
private val Green = Color(0xFF28745D)
private val PaleGreen = Color(0xFFE7F2EC)
private val SoftBorder = Color(0xFFE4EBE7)

private data class Participant(val id: Long, val name: String)

private data class Expense(
    val id: Long,
    val title: String,
    val amountCents: Long,
    val paidById: Long,
    val splitParticipantIds: List<Long>
)

private data class Transfer(
    val fromId: Long,
    val toId: Long,
    val amountCents: Long
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Green,
                    onPrimary = Color.White,
                    secondary = Color(0xFF537D6B),
                    background = Canvas,
                    surface = Color.White,
                    onSurface = Ink,
                    onBackground = Ink
                )
            ) {
                TripSplitApp()
            }
        }
    }
}

@Composable
private fun TripSplitApp() {
    val participants = remember { mutableStateListOf<Participant>() }
    val expenses = remember { mutableStateListOf<Expense>() }
    var nextId by remember { mutableStateOf(1L) }
    var newParticipantName by remember { mutableStateOf("") }
    var showExpenseDialog by remember { mutableStateOf(false) }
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
                Surface(
                    shape = CircleShape,
                    color = PaleGreen,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "↗",
                            color = Green,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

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
                            formatMoney(totalSpent),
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
                            "${expenses.size} трат",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeading(title = "Участники", detail = "${participants.size}")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    OutlinedTextField(
                        value = newParticipantName,
                        onValueChange = { newParticipantName = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Имя друга") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                    Button(
                        onClick = {
                            val name = newParticipantName.trim()
                            when {
                                name.isEmpty() -> Unit
                                participants.any { it.name.equals(name, ignoreCase = true) } -> {
                                    scope.launch { snackbarHostState.showSnackbar("Это имя уже добавлено") }
                                }

                                else -> {
                                    participants.add(Participant(nextId++, name))
                                    newParticipantName = ""
                                }
                            }
                        },
                        enabled = newParticipantName.isNotBlank(),
                        modifier = Modifier.size(54.dp),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("+", fontSize = 27.sp, lineHeight = 27.sp)
                    }
                }

                if (participants.isEmpty()) {
                    EmptyHint("Добавьте друзей, чтобы начать делить расходы.")
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        participants.forEach { participant ->
                            val isInUse = expenses.any { expense ->
                                expense.paidById == participant.id ||
                                        participant.id in expense.splitParticipantIds
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        start = 13.dp,
                                        end = 5.dp,
                                        top = 5.dp,
                                        bottom = 5.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        participant.name,
                                        color = Ink,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "×",
                                        color = MutedInk,
                                        modifier = Modifier
                                            .clickable {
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
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        fontSize = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeading(title = "Расходы", detail = "${expenses.size}")
                Button(
                    onClick = { showExpenseDialog = true },
                    enabled = participants.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(17.dp)
                ) {
                    Text("+   Добавить трату", fontWeight = FontWeight.SemiBold)
                }

                if (expenses.isEmpty()) {
                    EmptyHint(
                        if (participants.isEmpty()) "Сначала добавьте участников поездки."
                        else "Пока нет трат. Добавьте первую — расчёт обновится автоматически."
                    )
                } else {
                    expenses.asReversed().forEach { expense ->
                        ExpenseCard(
                            expense = expense,
                            payerName = participantNames[expense.paidById]
                                ?: "Неизвестный участник",
                            splitNames = expense.splitParticipantIds.mapNotNull { participantNames[it] },
                            onDelete = { expenses.remove(expense) }
                        )
                    }
                }
            }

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
                                text = if (expenses.isEmpty()) "Добавьте траты, и здесь появится расчёт."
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
                                        formatMoney(transfer.amountCents),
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
    }

    if (showExpenseDialog) {
        ExpenseDialog(
            participants = participants.toList(),
            onDismiss = { showExpenseDialog = false },
            onSave = { title, amountCents, payerId, splitIds ->
                expenses.add(
                    Expense(
                        id = nextId++,
                        title = title,
                        amountCents = amountCents,
                        paidById = payerId,
                        splitParticipantIds = splitIds
                    )
                )
                showExpenseDialog = false
            }
        )
    }
}

@Composable
private fun SectionHeading(title: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(detail, style = MaterialTheme.typography.labelLarge, color = MutedInk)
    }
}

@Composable
private fun EmptyHint(text: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
            color = MutedInk,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ExpenseCard(
    expense: Expense,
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
                    "Оплатил(а) $payerName · ${splitNames.joinToString()}",
                    color = MutedInk,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(formatMoney(expense.amountCents), color = Ink, fontWeight = FontWeight.Bold)
                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text("Удалить", color = MutedInk, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun ExpenseDialog(
    participants: List<Participant>,
    onDismiss: () -> Unit,
    onSave: (String, Long, Long, List<Long>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var payerId by remember { mutableStateOf(participants.firstOrNull()?.id) }
    var selectedIds by remember { mutableStateOf(participants.map { it.id }.toSet()) }
    var payerMenuExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val amountCents = parseAmountCents(amountInput)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Новая трата", fontWeight = FontWeight.Bold)
        },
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
                    label = { Text("Название") },
                    placeholder = { Text("Например, ужин") },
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
                    label = { Text("Сумма") },
                    placeholder = { Text("0.00") },
                    suffix = { Text("₽") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp)
                )
                Text("Кто заплатил", color = MutedInk, style = MaterialTheme.typography.labelLarge)
                Box {
                    OutlinedButton(
                        onClick = { payerMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
                    ) {
                        Text(
                            participants.firstOrNull { it.id == payerId }?.name
                                ?: "Выберите участника",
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
                    "Разделить между",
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
                        title.isBlank() -> errorMessage = "Введите название траты"
                        amountCents == null || amountCents <= 0L ->
                            errorMessage = "Укажите корректную сумму с точностью до копеек"

                        payerId == null -> errorMessage = "Выберите, кто заплатил"
                        selectedIds.isEmpty() -> errorMessage = "Выберите хотя бы одного участника"
                        else -> onSave(
                            title.trim(), amountCents, payerId!!, participants
                                .filter { it.id in selectedIds }
                                .map { it.id })
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = MutedInk)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}

private fun parseAmountCents(input: String): Long? {
    val normalized = input.trim().replace(',', '.')
    if (normalized.isEmpty()) return null
    return try {
        BigDecimal(normalized)
            .setScale(2, RoundingMode.UNNECESSARY)
            .movePointRight(2)
            .longValueExact()
    } catch (_: NumberFormatException) {
        null
    } catch (_: ArithmeticException) {
        null
    }
}

private fun formatMoney(amountCents: Long): String =
    BigDecimal.valueOf(amountCents, 2).toPlainString() + " ₽"

private fun calculateTransfers(
    participants: List<Participant>,
    expenses: List<Expense>
): List<Transfer> {
    val balances = participants.associate { it.id to 0L }.toMutableMap()
    expenses.forEach { expense ->
        val splitIds = expense.splitParticipantIds.distinct().filter { it in balances }
        if (splitIds.isEmpty()) return@forEach
        balances[expense.paidById] = (balances[expense.paidById] ?: 0L) + expense.amountCents
        val baseShare = expense.amountCents / splitIds.size
        val remainder = expense.amountCents % splitIds.size
        splitIds.forEachIndexed { index, id ->
            val share = baseShare + if (index < remainder) 1L else 0L
            balances[id] = (balances[id] ?: 0L) - share
        }
    }

    val ids = participants.map { it.id }
    val startingBalances = ids.map { balances[it] ?: 0L }.toLongArray()
    if (startingBalances.all { it == 0L }) return emptyList()

    val best = mutableListOf<Transfer>()
    val greedyBalances = startingBalances.copyOf()
    val greedyTransfers = mutableListOf<Transfer>()
    while (true) {
        val debtor = greedyBalances.indexOfFirst { it < 0L }
        if (debtor < 0) break
        val creditor = greedyBalances.indexOfFirst { it > 0L }
        if (creditor < 0) break
        val amount = minOf(-greedyBalances[debtor], greedyBalances[creditor])
        greedyTransfers.add(Transfer(ids[debtor], ids[creditor], amount))
        greedyBalances[debtor] += amount
        greedyBalances[creditor] -= amount
    }
    best.addAll(greedyTransfers)

    val working = startingBalances.copyOf()
    val path = mutableListOf<Transfer>()

    fun search() {
        val first = working.indexOfFirst { it != 0L }
        if (first < 0) {
            if (path.size < best.size) {
                best.clear()
                best.addAll(path)
            }
            return
        }
        if (path.size >= best.size) return

        val triedBalances = mutableSetOf<Long>()
        for (other in first + 1 until working.size) {
            if ((working[first] > 0L) == (working[other] > 0L) ||
                working[other] == 0L ||
                !triedBalances.add(working[other])
            ) continue
            val amount = minOf(kotlin.math.abs(working[first]), kotlin.math.abs(working[other]))
            val debtorIndex: Int
            val creditorIndex: Int
            if (working[first] < 0L) {
                debtorIndex = first
                creditorIndex = other
            } else {
                debtorIndex = other
                creditorIndex = first
            }
            path.add(Transfer(ids[debtorIndex], ids[creditorIndex], amount))
            working[debtorIndex] += amount
            working[creditorIndex] -= amount
            search()
            working[debtorIndex] -= amount
            working[creditorIndex] += amount
            path.removeAt(path.lastIndex)
        }
    }

    search()
    return best
}
