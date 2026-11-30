package com.example.receiver

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.BudgetWiseApplication
import com.example.MainActivity
import com.example.R
import com.example.data.repository.BudgetWiseRepository
import com.example.ui.components.CurrencyFormatter
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Evaluates live saved budget and expense data and posts deduplicated
 * Android notifications for:
 * - Budget consumption milestones (50%, 75%, 90%, 100%)
 * - Overspending alerts (> 100%)
 * - Category-wise budget limit reached
 * - Monthly budget summary & remaining monthly budget
 */
object BudgetNotificationManager {

    private val MILESTONES = listOf(50, 75, 90, 100)

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    suspend fun evaluateAndNotifyForSheet(
        context: Context,
        repository: BudgetWiseRepository,
        sheetId: Long
    ) {
        if (!repository.isBudgetNotificationsEnabledSync()) return
        if (!hasNotificationPermission(context)) return

        val sheet = repository.getSheetByIdSync(sheetId) ?: return
        val expenses = repository.getExpensesForSheetSync(sheetId)
        val currency = repository.getCurrencySymbolSync()
        val templates = repository.getTemplateItemsSync()

        val totalSpent = expenses.sumOf { it.amount }
        val targetBudget = sheet.targetBudget

        // 1. Consumption Milestones (50%, 75%, 90%, 100%) & Overspending Alert
        if (targetBudget > 0.0) {
            val percentUsed = (totalSpent / targetBudget) * 100.0
            val remaining = (targetBudget - totalSpent).coerceAtLeast(0.0)

            // Overspending Alert (> 100%)
            if (totalSpent > targetBudget) {
                val overspendKey = "budget_notif_${sheet.id}_overspend"
                if (!repository.hasNotificationKeyBeenSent(overspendKey)) {
                    val overAmount = totalSpent - targetBudget
                    postNotification(
                        context = context,
                        notificationId = (sheet.id * 100 + 99).toInt(),
                        title = "DeskCraft Overspending Alert • ${sheet.name}",
                        shortText = "Exceeded budget by ${CurrencyFormatter.format(overAmount, currency)}",
                        bigText = "Your ${sheet.name} spending (${CurrencyFormatter.format(totalSpent, currency)}) has exceeded your monthly limit (${CurrencyFormatter.format(targetBudget, currency)}) by ${CurrencyFormatter.format(overAmount, currency)} (${percentUsed.toInt()}% used)."
                    )
                    repository.markNotificationKeySent(overspendKey)
                    // Also mark 50/75/90/100 milestones as passed to prevent redundant follow-ups
                    MILESTONES.forEach { m ->
                        repository.markNotificationKeySent("budget_notif_${sheet.id}_m_$m")
                    }
                }
            } else {
                // Find highest crossed milestone that has not yet been notified
                val crossed = MILESTONES.filter { percentUsed >= it.toDouble() }
                val highestUnsent = crossed.lastOrNull { m ->
                    !repository.hasNotificationKeyBeenSent("budget_notif_${sheet.id}_m_$m")
                }
                if (highestUnsent != null) {
                    val remainingText = CurrencyFormatter.format(remaining, currency)
                    postNotification(
                        context = context,
                        notificationId = (sheet.id * 100 + highestUnsent).toInt(),
                        title = "DeskCraft Budget Milestone ($highestUnsent%) • ${sheet.name}",
                        shortText = "$highestUnsent% used • Remaining: $remainingText",
                        bigText = "You have consumed ${percentUsed.toInt()}% (${CurrencyFormatter.format(totalSpent, currency)}) of your ${CurrencyFormatter.format(targetBudget, currency)} budget for ${sheet.name}. Remaining monthly budget: $remainingText."
                    )
                    // Mark this and all lower crossed milestones sent to avoid duplicate alerts
                    crossed.forEach { m ->
                        repository.markNotificationKeySent("budget_notif_${sheet.id}_m_$m")
                    }
                }
            }
        }

        // 2. Category-wise Budget Limit Reached (compared against template category allocation)
        val templateLimitsByCategory = templates
            .groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.defaultAmount } }

        val actualByCategory = expenses
            .groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.amount } }

        actualByCategory.forEach { (category, spent) ->
            val categoryLimit = templateLimitsByCategory[category] ?: 0.0
            if (categoryLimit > 0.0 && spent >= categoryLimit) {
                val safeCatKey = category.lowercase().replace(Regex("[^a-z0-9]"), "_")
                val catKey = "budget_notif_${sheet.id}_cat_$safeCatKey"
                if (!repository.hasNotificationKeyBeenSent(catKey)) {
                    val ratioPct = ((spent / categoryLimit) * 100).toInt()
                    postNotification(
                        context = context,
                        notificationId = (sheet.id * 1000 + category.hashCode().and(0xFF)).toInt(),
                        title = "DeskCraft Category Limit Reached • $category",
                        shortText = "$category reached $ratioPct% (${CurrencyFormatter.format(spent, currency)})",
                        bigText = "Your $category expenses in ${sheet.name} reached ${CurrencyFormatter.format(spent, currency)}, meeting or exceeding its planned allocation of ${CurrencyFormatter.format(categoryLimit, currency)}."
                    )
                    repository.markNotificationKeySent(catKey)
                }
            }
        }
    }

    /**
     * Posts a live monthly budget summary and remaining balance notification.
     * When [forceSend] is false, deduplicates to at most once per day per sheet.
     */
    suspend fun sendMonthlyBudgetSummary(
        context: Context,
        repository: BudgetWiseRepository,
        sheetId: Long,
        forceSend: Boolean = false
    ): Boolean {
        if (!forceSend && !repository.isBudgetNotificationsEnabledSync()) return false
        if (!hasNotificationPermission(context)) return false

        val sheet = repository.getSheetByIdSync(sheetId) ?: return false
        val expenses = repository.getExpensesForSheetSync(sheetId)
        val currency = repository.getCurrencySymbolSync()

        val todayKey = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val dedupKey = "budget_notif_${sheet.id}_summary_$todayKey"
        if (!forceSend && repository.hasNotificationKeyBeenSent(dedupKey)) {
            return false
        }

        val totalSpent = expenses.sumOf { it.amount }
        val paidTotal = expenses.filter { it.isPaid }.sumOf { it.amount }
        val unpaidTotal = expenses.filter { !it.isPaid }.sumOf { it.amount }
        val remaining = sheet.targetBudget - totalSpent
        val topCategory = expenses.groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .maxByOrNull { it.value }

        val remainingLine = if (sheet.targetBudget > 0.0) {
            if (remaining >= 0.0) {
                "Remaining Monthly Budget: ${CurrencyFormatter.format(remaining, currency)}"
            } else {
                "Over Budget by: ${CurrencyFormatter.format(-remaining, currency)}"
            }
        } else {
            "No monthly limit set"
        }

        val topCatLine = if (topCategory != null) {
            "\nTop Category: ${topCategory.key} (${CurrencyFormatter.format(topCategory.value, currency)})"
        } else ""

        val summaryBody = "Total Spent: ${CurrencyFormatter.format(totalSpent, currency)} | Paid: ${CurrencyFormatter.format(paidTotal, currency)} | Pending: ${CurrencyFormatter.format(unpaidTotal, currency)}\n$remainingLine$topCatLine"

        postNotification(
            context = context,
            notificationId = (sheet.id * 100 + 77).toInt(),
            title = "DeskCraft Monthly Summary • ${sheet.name}",
            shortText = remainingLine,
            bigText = summaryBody
        )
        repository.markNotificationKeySent(dedupKey)
        return true
    }

    private fun postNotification(
        context: Context,
        notificationId: Int,
        title: String,
        shortText: String,
        bigText: String
    ) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "budget")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val notification = NotificationCompat.Builder(context, BudgetWiseApplication.CHANNEL_BUDGET)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(notificationId, notification)
    }
}
