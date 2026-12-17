package com.example.tripsplit.domain

import com.example.tripsplit.model.Expense
import com.example.tripsplit.model.Participant
import com.example.tripsplit.model.Transfer
import org.junit.Assert.assertEquals
import org.junit.Test

class TransferCalculatorTest {
    @Test
    fun splitsExpenseToTheCentAndSettlesBalances() {
        val participants = listOf(
            Participant(1L, "A"),
            Participant(2L, "B"),
            Participant(3L, "C")
        )
        val expenses = listOf(
            Expense(1L, "Dinner", 100L, 1L, listOf(1L, 2L, 3L))
        )

        assertEquals(
            listOf(
                Transfer(fromId = 2L, toId = 1L, amountCents = 33L),
                Transfer(fromId = 3L, toId = 1L, amountCents = 33L)
            ),
            calculateTransfers(participants, expenses)
        )
    }

    @Test
    fun returnsNoTransfersWhenThereAreNoExpenses() {
        assertEquals(
            emptyList<Transfer>(),
            calculateTransfers(listOf(Participant(1L, "A")), emptyList())
        )
    }
}
