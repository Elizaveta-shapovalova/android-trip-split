package com.example.tripsplit.data

import androidx.room.withTransaction
import com.example.tripsplit.data.local.ExpenseEntity
import com.example.tripsplit.data.local.ExpenseSplitEntity
import com.example.tripsplit.data.local.ParticipantEntity
import com.example.tripsplit.data.local.TripSessionEntity
import com.example.tripsplit.data.local.TripDatabase
import com.example.tripsplit.model.Currency
import com.example.tripsplit.model.Expense
import com.example.tripsplit.model.Participant
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TripRepository(private val database: TripDatabase) {
    private val dao = database.tripDao()
    private val participants = dao.observeParticipants().map { rows ->
        rows.map { Participant(id = it.id, name = it.name) }
    }
    private val expenses = dao.observeExpensesWithSplits().map { rows ->
        rows.groupBy { it.expense.id }.values.map { expenseRows ->
            val expense = expenseRows.first().expense
            Expense(
                id = expense.id,
                title = expense.title,
                amountCents = expense.amountCents,
                paidById = expense.paidById,
                splitParticipantIds = expenseRows.mapNotNull { row ->
                    val participantId = row.participantId ?: return@mapNotNull null
                    val position = row.splitPosition ?: return@mapNotNull null
                    position to participantId
                }.sortedBy { it.first }.map { it.second }
            )
        }
    }
    private val currency = dao.observeCurrentSession().map { session ->
        Currency.entries.firstOrNull { it.name == session?.currencyCode } ?: Currency.defaultForLocale()
    }
    private val sessionId = dao.observeCurrentSession().map { it?.id }

    fun observeParticipants(): Flow<List<Participant>> = participants

    fun observeExpenses(): Flow<List<Expense>> = expenses

    fun observeCurrency(): Flow<Currency> = currency

    fun observeSessionId(): Flow<String?> = sessionId

    suspend fun addParticipant(name: String): Boolean = database.withTransaction {
        val session = ensureCurrentSession()
        if (dao.participantNameExists(session.id, name)) return@withTransaction false

        dao.insertParticipant(
            ParticipantEntity(
                id = UUID.randomUUID().toString(),
                name = name,
                sessionId = session.id,
                position = dao.nextParticipantPosition(session.id)
            )
        )
        true
    }

    suspend fun removeParticipant(participant: Participant) {
        dao.deleteParticipant(participant.id)
    }

    suspend fun addExpense(
        title: String,
        amountCents: Long,
        paidById: String,
        splitParticipantIds: List<String>
    ) = database.withTransaction {
        val session = ensureCurrentSession()
        val expenseId = UUID.randomUUID().toString()
        dao.insertExpense(
            ExpenseEntity(
                id = expenseId,
                title = title,
                amountCents = amountCents,
                paidById = paidById,
                sessionId = session.id,
                position = dao.nextExpensePosition(session.id)
            )
        )
        dao.insertExpenseSplits(
            splitParticipantIds.mapIndexed { index, participantId ->
                ExpenseSplitEntity(
                    sessionId = session.id,
                    expenseId = expenseId,
                    participantId = participantId,
                    position = index
                )
            }
        )
    }

    suspend fun removeExpense(expense: Expense) {
        dao.deleteExpense(expense.id)
    }

    suspend fun setCurrency(currency: Currency) {
        database.withTransaction {
            val session = ensureCurrentSession()
            dao.updateSessionCurrency(session.id, currency.name)
        }
    }

    suspend fun updateCurrencyAndExpenses(currency: Currency, expenses: List<Expense>) {
        database.withTransaction {
            val session = ensureCurrentSession()
            expenses.forEach { expense ->
                dao.updateExpenseAmount(expense.id, expense.amountCents)
            }
            dao.updateSessionCurrency(session.id, currency.name)
        }
    }

    private suspend fun ensureCurrentSession(): TripSessionEntity {
        dao.getCurrentSession()?.let { return it }

        val session = TripSessionEntity(
            id = UUID.randomUUID().toString(),
            currencyCode = Currency.defaultForLocale().name
        )
        dao.insertSession(session)
        return session
    }
}
