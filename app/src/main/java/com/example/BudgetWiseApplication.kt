package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.data.AppDatabase
import com.example.data.repository.BudgetWiseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BudgetWiseApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var repository: BudgetWiseRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getDatabase(this)
        repository = BudgetWiseRepository(database)

        createNotificationChannels()

        // Ensure database is populated with initial templates and demo data
        CoroutineScope(Dispatchers.IO).launch {
            repository.ensureDatabaseSeeded()
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val taskChannel = NotificationChannel(
                CHANNEL_TASKS,
                "DeskCraft Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Timely reminders for bills, tasks, and financial deadlines"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 200, 300)
            }

            val budgetChannel = NotificationChannel(
                CHANNEL_BUDGET,
                "DeskCraft Budget Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Budget milestones (50%, 75%, 90%, 100%), category limits, overspending alerts, and monthly summaries"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 150, 250)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(taskChannel)
            notificationManager?.createNotificationChannel(budgetChannel)
        }
    }

    companion object {
        const val CHANNEL_TASKS = "budgetwise_tasks_channel"
        const val CHANNEL_BUDGET = "deskcraft_budget_channel"
    }
}
