package com.example.tripsplit.domain

import com.example.tripsplit.model.Expense
import com.example.tripsplit.model.Participant
import com.example.tripsplit.model.Transfer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TransferCalculatorTest {
    @Test
    fun splitsExpenseToTheCentAndSettlesBalances() {
        val participants = listOf(
            Participant("a", "A"),
            Participant("b", "B"),
            Participant("c", "C")
        )
        val expenses = listOf(
            Expense("dinner", "Dinner", 100L, "a", listOf("a", "b", "c"))
        )

        assertEquals(
            listOf(
                Transfer(fromId = "b", toId = "a", amountCents = 33L),
                Transfer(fromId = "c", toId = "a", amountCents = 33L)
            ),
            calculateTransfers(participants, expenses)
        )
    }

    @Test
    fun returnsNoTransfersWhenThereAreNoExpenses() {
        assertEquals(
            emptyList<Transfer>(),
            calculateTransfers(listOf(Participant("a", "A")), emptyList())
        )
    }

    @Test
    fun ignoresExpensesPaidByUnknownParticipants() {
        val participants = listOf(Participant("a", "A"), Participant("b", "B"))
        val expenses = listOf(Expense("dinner", "Dinner", 100L, "unknown", listOf("a", "b")))

        assertEquals(emptyList<Transfer>(), calculateTransfers(participants, expenses))
    }

    @Test
    fun usesGreedyTransfersWhenMoreThanTwelveBalancesAreNonzero() {
        val participants = (0..12).map { Participant(it.toString(), "Участник $it") }
        val expense = Expense(
            id = "shared",
            title = "Общий расход",
            amountCents = 12L,
            paidById = "0",
            splitParticipantIds = (1..12).map(Int::toString)
        )

        assertEquals(
            (1..12).map { Transfer(fromId = it.toString(), toId = "0", amountCents = 1L) },
            calculateTransfers(participants, listOf(expense))
        )
    }

    @Test
    fun settlesDeterministicRandomTripsWithWholeRubleExpenses() {
        val random = Random(20261217)

        repeat(12) { scenario ->
            val participants = (1..random.nextInt(from = 2, until = 6)).map { id ->
                Participant(id.toString(), "Участник $id")
            }
            val expenses = (1..random.nextInt(from = 2, until = 8)).map { expenseId ->
                val splitCount = random.nextInt(from = 1, until = participants.size + 1)
                val splitParticipants = participants.shuffled(random).take(splitCount)
                val rublesPerPerson = random.nextInt(from = 10, until = 101)
                Expense(
                    id = expenseId.toString(),
                    title = "Трата $expenseId",
                    amountCents = rublesPerPerson * splitCount * 100L,
                    paidById = participants.random(random).id,
                    splitParticipantIds = splitParticipants.map { it.id }
                )
            }
            val expectedBalances = participants.associate { it.id to 0L }.toMutableMap()
            expenses.forEach { expense ->
                val shareCents = expense.amountCents / expense.splitParticipantIds.size
                expectedBalances[expense.paidById] =
                    expectedBalances.getValue(expense.paidById) + expense.amountCents
                expense.splitParticipantIds.forEach { participantId ->
                    expectedBalances[participantId] =
                        expectedBalances.getValue(participantId) - shareCents
                }
            }

            val transfers = calculateTransfers(participants, expenses)
            val actualBalances = participants.associate { it.id to 0L }.toMutableMap()
            transfers.forEach { transfer ->
                assertTrue(
                    "Scenario ${scenario + 1}: transfer amount should be positive: $transfer",
                    transfer.amountCents > 0L
                )
                assertEquals(
                    "Scenario ${scenario + 1}: transfer should use whole rubles: $transfer",
                    0L,
                    transfer.amountCents % 100L
                )
                actualBalances[transfer.fromId] =
                    actualBalances.getValue(transfer.fromId) - transfer.amountCents
                actualBalances[transfer.toId] =
                    actualBalances.getValue(transfer.toId) + transfer.amountCents
            }
            val scenarioDescription = buildString {
                appendLine("Scenario ${scenario + 1}")
                appendLine("Participants: ${participants.joinToString { it.name }}")
                appendLine(
                    "Expenses: ${
                        expenses.joinToString {
                            "${it.title}=${it.amountCents / 100} ₽, " +
                                    "paid by ${participants.first { p -> p.id == it.paidById }.name}, " +
                                    "split ${it.splitParticipantIds.joinToString()}"
                        }
                    }"
                )
                appendLine("Transfers: ${transfers.joinToString()}")
            }

            assertEquals(scenarioDescription, expectedBalances, actualBalances)
            assertEquals(
                "$scenarioDescription transfer total should match creditors' balances",
                expectedBalances.values.filter { it > 0L }.sum(),
                transfers.sumOf { it.amountCents }
            )
            assertEquals(
                "$scenarioDescription all balances should net to zero",
                0L,
                actualBalances.values.sum()
            )
        }
    }
}
