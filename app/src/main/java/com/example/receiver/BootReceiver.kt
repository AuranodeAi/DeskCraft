package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.BudgetWiseApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            val app = context.applicationContext as? BudgetWiseApplication ?: return
            val repository = app.repository

            CoroutineScope(Dispatchers.IO).launch {
                val now = System.currentTimeMillis()
                val pendingTasks = repository.getPendingTasksForAlarm(now)
                pendingTasks.forEach { task ->
                    AlarmScheduler.scheduleTaskAlarm(context, task)
                }
            }
        }
    }
}
