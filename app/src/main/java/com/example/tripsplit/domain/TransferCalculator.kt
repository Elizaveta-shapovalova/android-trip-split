package com.example.tripsplit.domain

import com.example.tripsplit.model.Expense
import com.example.tripsplit.model.Participant
import com.example.tripsplit.model.Transfer

/**
 * Calculates the minimum number of transfers required to settle all trip debts.
 * Uses a greedy baseline followed by branch-and-bound backtracking (for up to 12 active balances).
 */
fun calculateTransfers(
    participants: List<Participant>,
    expenses: List<Expense>
): List<Transfer> {
    val balances = participants.associate { it.id to 0L }.toMutableMap()
    expenses.forEach { expense ->
        if (expense.paidById !in balances) return@forEach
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
    // Fallback to greedy result for > 12 active participants to prevent exponential backtracking time
    if (startingBalances.count { it != 0L } > 12) return best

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
