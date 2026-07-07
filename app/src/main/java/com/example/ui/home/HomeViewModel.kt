package com.example.ui.home

import android.app.Application
import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.entity.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class HomeViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    // --- Search Query State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // --- Storage State ---
    private val _storageInfo = MutableStateFlow(StorageStats(0L, 0L))
    val storageInfo: StateFlow<StorageStats> = _storageInfo.asStateFlow()

    // --- Active Data Streams ---
    val recentScans: StateFlow<List<ScanDocument>> = repository.allDocuments
        .map { list -> list.take(5) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentExpenses: StateFlow<List<Expense>> = repository.allExpenses
        .map { list -> list.take(5) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayTasks: StateFlow<List<PlannerTask>> = repository.activeTasks
        .map { tasks ->
            val calendar = Calendar.getInstance()
            val startOfDay = calendar.apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val endOfDay = calendar.apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }.timeInMillis

            tasks.filter { it.dueDate in startOfDay..endOfDay }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Recent Activity List ---
    val recentActivities: StateFlow<List<RecentActivity>> = repository.getRecentActivities(10)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Universal Search Results ---
    val universalSearchResults = combine(
        _searchQuery,
        repository.allDocuments,
        repository.allExpenses,
        repository.activeTasks
    ) { query, docs, expenses, tasks ->
        if (query.isBlank()) {
            UniversalSearchResults()
        } else {
            val d = docs.filter { it.title.contains(query, ignoreCase = true) || it.folderName.contains(query, ignoreCase = true) }
            val e = expenses.filter { it.category.contains(query, ignoreCase = true) || it.note.contains(query, ignoreCase = true) }
            val t = tasks.filter { it.title.contains(query, ignoreCase = true) || it.note.contains(query, ignoreCase = true) }
            UniversalSearchResults(d, e, t)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UniversalSearchResults())

    init {
        updateStorageStats()
        insertSampleDataIfDbEmpty()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun updateStorageStats() {
        try {
            val iPath: File = Environment.getDataDirectory()
            val stat = StatFs(iPath.path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availableBlocks = stat.availableBlocksLong

            val total = totalBlocks * blockSize
            val free = availableBlocks * blockSize
            val used = total - free

            _storageInfo.value = StorageStats(total, used)
        } catch (e: Exception) {
            _storageInfo.value = StorageStats(64_000_000_000L, 20_000_000_000L) // Safe fallback
        }
    }

    fun toggleTaskCompletion(task: PlannerTask) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
            repository.insertRecentActivity(
                RecentActivity(
                    title = "Task: ${task.title}",
                    type = "TASK",
                    extraInfo = if (!task.isCompleted) "Completed" else "Marked incomplete"
                )
            )
        }
    }

    private fun insertSampleDataIfDbEmpty() {
        viewModelScope.launch {
            // Check if we already have data
            repository.allExpenses.first().let { expenses ->
                if (expenses.isEmpty()) {
                    // Populate some realistic offline sample data to show on first start!
                    repository.insertExpense(Expense(amount = 4500.0, isIncome = true, category = "Salary", note = "Monthly stipend"))
                    repository.insertExpense(Expense(amount = 120.0, isIncome = false, category = "Food", note = "Office lunch"))
                    repository.insertExpense(Expense(amount = 15.0, isIncome = false, category = "Transit", note = "Metro fare"))

                    repository.insertBudget(Budget("Food", 500.0))
                    repository.insertBudget(Budget("Transit", 100.0))
                }
            }

            repository.activeTasks.first().let { tasks ->
                if (tasks.isEmpty()) {
                    val today = System.currentTimeMillis()
                    repository.insertTask(PlannerTask(title = "Review scans and files", category = "Work", priority = "High", dueDate = today))
                    repository.insertTask(PlannerTask(title = "Log daily expenses", category = "Finance", priority = "Medium", dueDate = today))
                    repository.insertTask(PlannerTask(title = "Organize tax documents", category = "Personal", priority = "Low", dueDate = today + 86400000))
                }
            }

            repository.allDocuments.first().let { docs ->
                if (docs.isEmpty()) {
                    repository.insertDocument(ScanDocument(title = "Receipt - Groceries", folderName = "Finance", pageCount = 1))
                    repository.insertDocument(ScanDocument(title = "Work Agreement", folderName = "Contracts", pageCount = 3, isFavorite = true))
                    repository.insertDocument(ScanDocument(title = "ID Card Scan", folderName = "Identity", pageCount = 2))
                }
            }
        }
    }
}

data class StorageStats(
    val totalBytes: Long,
    val usedBytes: Long
) {
    val freeBytes: Long get() = totalBytes - usedBytes
    val usedPercentage: Float get() = if (totalBytes > 0) (usedBytes.toFloat() / totalBytes) else 0f
    
    fun formatSize(bytes: Long): String {
        val gb = bytes.toDouble() / (1024 * 1024 * 1024)
        return String.format(Locale.getDefault(), "%.1f GB", gb)
    }
}

data class UniversalSearchResults(
    val documents: List<ScanDocument> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val tasks: List<PlannerTask> = emptyList()
) {
    val isEmpty: Boolean get() = documents.isEmpty() && expenses.isEmpty() && tasks.isEmpty()
}
