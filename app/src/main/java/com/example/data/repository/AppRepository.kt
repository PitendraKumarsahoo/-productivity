package com.example.data.repository

import com.example.data.dao.AppDao
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {

    // --- SCAN DOCUMENTS ---
    val allDocuments: Flow<List<ScanDocument>> = appDao.getAllDocuments()
    val favoriteDocuments: Flow<List<ScanDocument>> = appDao.getFavoriteDocuments()

    suspend fun getDocumentById(id: Long): ScanDocument? {
        return appDao.getDocumentById(id)
    }

    suspend fun insertDocument(document: ScanDocument): Long {
        return appDao.insertDocument(document)
    }

    suspend fun updateDocument(document: ScanDocument) {
        appDao.updateDocument(document)
    }

    suspend fun deleteDocument(document: ScanDocument) {
        appDao.deleteDocument(document)
    }

    fun getPagesForDocument(documentId: Long): Flow<List<ScanPage>> {
        return appDao.getPagesForDocument(documentId)
    }

    suspend fun insertPage(page: ScanPage): Long {
        return appDao.insertPage(page)
    }

    suspend fun deletePagesForDocument(documentId: Long) {
        appDao.deletePagesForDocument(documentId)
    }


    // --- EXPENSES & BUDGETS ---
    val allExpenses: Flow<List<Expense>> = appDao.getAllExpenses()
    val allBudgets: Flow<List<Budget>> = appDao.getAllBudgets()

    suspend fun insertExpense(expense: Expense): Long {
        return appDao.insertExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        appDao.deleteExpense(expense)
    }

    suspend fun insertBudget(budget: Budget) {
        appDao.insertBudget(budget)
    }


    // --- DAILY PLANNER & TASKS ---
    val activeTasks: Flow<List<PlannerTask>> = appDao.getActiveTasks()

    fun getTasksForDay(startOfDay: Long, endOfDay: Long): Flow<List<PlannerTask>> {
        return appDao.getTasksForDay(startOfDay, endOfDay)
    }

    suspend fun insertTask(task: PlannerTask): Long {
        return appDao.insertTask(task)
    }

    suspend fun updateTask(task: PlannerTask) {
        appDao.updateTask(task)
    }

    suspend fun deleteTask(task: PlannerTask) {
        appDao.deleteTask(task)
    }


    // --- HABITS & LOGS ---
    val allHabits: Flow<List<Habit>> = appDao.getAllHabits()

    fun getLogsForHabit(habitId: Long): Flow<List<HabitLog>> {
        return appDao.getLogsForHabit(habitId)
    }

    suspend fun insertHabit(habit: Habit): Long {
        return appDao.insertHabit(habit)
    }

    suspend fun insertHabitLog(log: HabitLog): Long {
        return appDao.insertHabitLog(log)
    }

    suspend fun deleteHabitLog(habitId: Long, dateString: String) {
        appDao.deleteHabitLog(habitId, dateString)
    }


    // --- RECENT ACTIVITIES ---
    fun getRecentActivities(limit: Int): Flow<List<RecentActivity>> {
        return appDao.getRecentActivities(limit)
    }

    suspend fun insertRecentActivity(activity: RecentActivity): Long {
        return appDao.insertRecentActivity(activity)
    }

    suspend fun deleteRecentActivity(id: Long) {
        appDao.deleteRecentActivity(id)
    }
}
