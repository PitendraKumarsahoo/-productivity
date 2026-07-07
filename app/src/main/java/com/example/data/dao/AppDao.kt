package com.example.data.dao

import androidx.room.*
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- SCAN DOCUMENTS ---
    @Query("SELECT * FROM scan_documents ORDER BY createdAt DESC")
    fun getAllDocuments(): Flow<List<ScanDocument>>

    @Query("SELECT * FROM scan_documents WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteDocuments(): Flow<List<ScanDocument>>

    @Query("SELECT * FROM scan_documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: Long): ScanDocument?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: ScanDocument): Long

    @Update
    suspend fun updateDocument(document: ScanDocument)

    @Delete
    suspend fun deleteDocument(document: ScanDocument)

    @Query("SELECT * FROM scan_pages WHERE documentId = :documentId ORDER BY pageNumber ASC")
    fun getPagesForDocument(documentId: Long): Flow<List<ScanPage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPage(page: ScanPage): Long

    @Query("DELETE FROM scan_pages WHERE documentId = :documentId")
    suspend fun deletePagesForDocument(documentId: Long)


    // --- EXPENSES & BUDGETS ---
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("SELECT * FROM budgets")
    fun getAllBudgets(): Flow<List<Budget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget)


    // --- DAILY PLANNER & TASKS ---
    @Query("SELECT * FROM planner_tasks WHERE isArchived = 0 ORDER BY dueDate ASC")
    fun getActiveTasks(): Flow<List<PlannerTask>>

    @Query("SELECT * FROM planner_tasks WHERE dueDate >= :startOfDay AND dueDate <= :endOfDay AND isArchived = 0 ORDER BY priority DESC")
    fun getTasksForDay(startOfDay: Long, endOfDay: Long): Flow<List<PlannerTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: PlannerTask): Long

    @Update
    suspend fun updateTask(task: PlannerTask)

    @Delete
    suspend fun deleteTask(task: PlannerTask)


    // --- HABITS & LOGS ---
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabits(): Flow<List<Habit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId")
    fun getLogsForHabit(habitId: Long): Flow<List<HabitLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLog): Long

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND dateString = :dateString")
    suspend fun deleteHabitLog(habitId: Long, dateString: String)


    // --- RECENT ACTIVITIES ---
    @Query("SELECT * FROM recent_activities ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentActivities(limit: Int = 10): Flow<List<RecentActivity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentActivity(activity: RecentActivity): Long

    @Query("DELETE FROM recent_activities WHERE id = :id")
    suspend fun deleteRecentActivity(id: Long)
}
