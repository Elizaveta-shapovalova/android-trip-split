package com.example.tripsplit.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Query(
        """
        SELECT * FROM participants
        WHERE sessionId = (SELECT id FROM trip_sessions ORDER BY rowid LIMIT 1)
        ORDER BY position
        """
    )
    fun observeParticipants(): Flow<List<ParticipantEntity>>

    @Query(
        """
        SELECT expenses.id AS expense_id,
            expenses.title AS expense_title,
            expenses.amountCents AS expense_amountCents,
            expenses.paidById AS expense_paidById,
            expenses.sessionId AS expense_sessionId,
            expenses.position AS expense_position,
            expense_splits.participantId AS participantId,
            expense_splits.position AS splitPosition
        FROM expenses
        LEFT JOIN expense_splits
            ON expense_splits.sessionId = expenses.sessionId
            AND expense_splits.expenseId = expenses.id
        WHERE expenses.sessionId = (SELECT id FROM trip_sessions ORDER BY rowid LIMIT 1)
        ORDER BY expenses.position, expense_splits.position
        """
    )
    fun observeExpensesWithSplits(): Flow<List<ExpenseSplitRow>>

    @Query("SELECT * FROM trip_sessions ORDER BY rowid LIMIT 1")
    fun observeCurrentSession(): Flow<TripSessionEntity?>

    @Query("SELECT * FROM trip_sessions ORDER BY rowid LIMIT 1")
    suspend fun getCurrentSession(): TripSessionEntity?

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM participants
            WHERE sessionId = :sessionId AND name = :name COLLATE NOCASE
        )
        """
    )
    suspend fun participantNameExists(sessionId: String, name: String): Boolean

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM participants WHERE sessionId = :sessionId")
    suspend fun nextParticipantPosition(sessionId: String): Int

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM expenses WHERE sessionId = :sessionId")
    suspend fun nextExpensePosition(sessionId: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(session: TripSessionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertParticipant(participant: ParticipantEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpenseSplits(splits: List<ExpenseSplitEntity>)

    @Query("UPDATE trip_sessions SET currencyCode = :currencyCode WHERE id = :sessionId")
    suspend fun updateSessionCurrency(sessionId: String, currencyCode: String)

    @Query("UPDATE expenses SET amountCents = :amountCents WHERE id = :expenseId")
    suspend fun updateExpenseAmount(expenseId: String, amountCents: Long)

    @Query("DELETE FROM participants WHERE id = :participantId")
    suspend fun deleteParticipant(participantId: String)

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteExpense(expenseId: String)
}
