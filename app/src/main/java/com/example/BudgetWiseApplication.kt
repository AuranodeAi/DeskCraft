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
            val channel = NotificationChannel(
                CHANNEL_TASKS,
                "BudgetWise Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Timely reminders for bills, tasks, and financial deadlines"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 200, 300)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_TASKS = "budgetwise_tasks_channel"
    }
}
