package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.security.CryptoManager
import com.example.security.InputSanitizer
import com.example.security.SecurityAuditor
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonUnpaid
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceLight
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    currentCurrency: String,
    onCurrencySelected: (String) -> Unit,
    onOpenTemplateEditor: () -> Unit,
    onDismiss: () -> Unit,
    budgetNotificationsEnabled: Boolean = false,
    onBudgetNotificationsToggle: ((Boolean) -> Unit)? = null,
    onSendBudgetSummaryNow: (suspend () -> Boolean)? = null,
    storedUsername: String = "111",
    onUpdateCredentials: (suspend (currentPass: String, newUser: String, newPass: String) -> Result<Unit>)? = null,
    onExportAll: (suspend (passphrase: String?) -> String)? = null,
    onImportAll: (suspend (payload: String, passphrase: String?) -> Result<Int>)? = null,
    onSignOut: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val securityReport = remember { SecurityAuditor.evaluate(context) }
    var expandSecurityDetails by remember { mutableStateOf(false) }

    val currencies = listOf(
        "₹" to "INR (₹)",
        "$" to "USD ($)",
        "€" to "EUR (€)",
        "£" to "GBP (£)"
    )

    var isExporting by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }

    var showExportPassphraseDialog by remember { mutableStateOf(false) }
    var pendingImportPayload by remember { mutableStateOf<String?>(null) }
    var pendingImportIsEncrypted by remember { mutableStateOf(false) }
    var pendingImportRecordSummary by remember { mutableStateOf<String?>(null) }
    var showImportConfirmDialog by remember { mutableStateOf(false) }
    var showChangeCredsDialog by remember { mutableStateOf(false) }

    // Android 13+ notification permission launcher
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onBudgetNotificationsToggle?.invoke(true)
            feedbackMessage = "Budget notifications enabled! Alerts will track milestones and category limits."
            feedbackIsError = false
        } else {
            onBudgetNotificationsToggle?.invoke(false)
            feedbackMessage = "Notification permission was denied. Enable notifications in Android settings to receive budget alerts."
            feedbackIsError = true
        }
    }

    // File picker launcher for Import All JSON / Encrypted Backup
    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                // Enforce 5 MB safety limit while reading stream
                val payload = context.contentResolver.openInputStream(uri)?.use { input ->
                    val buffer = ByteArray(8192)
                    val out = ByteArrayOutputStream()
                    var totalBytes = 0
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        totalBytes += bytesRead
                        if (totalBytes > InputSanitizer.MAX_BACKUP_FILE_BYTES) {
                            throw IllegalArgumentException("Backup file exceeds the 5 MB security limit.")
                        }
                        out.write(buffer, 0, bytesRead)
                    }
                    out.toString(Charsets.UTF_8.name())
                }

                if (payload.isNullOrBlank()) {
                    feedbackMessage = "The selected backup file is empty."
                    feedbackIsError = true
                    return@rememberLauncherForActivityResult
                }

                if (CryptoManager.isEncryptedBackup(payload)) {
                    pendingImportPayload = payload
                    pendingImportIsEncrypted = true
                    pendingImportRecordSummary = "AES-256-GCM encrypted DeskCraft backup vault. Enter the backup passphrase to decrypt and restore."
                    showImportConfirmDialog = true
                } else {
                    val obj = JSONObject(payload)
                    val exportedAt = obj.optString("exportedAt", "Unknown Date")
                    val budgetCount = obj.optJSONArray("budgetSheets")?.length() ?: 0
                    val expenseCount = obj.optJSONArray("expenses")?.length() ?: 0
                    val taskCount = obj.optJSONArray("tasks")?.length() ?: 0
                    val investCount = obj.optJSONArray("investments")?.length() ?: 0
                    val pnrCount = obj.optJSONArray("pnrRecords")?.length() ?: 0

                    pendingImportPayload = payload
                    pendingImportIsEncrypted = false
                    pendingImportRecordSummary = "$budgetCount sheets, $expenseCount expenses, $taskCount tasks, $investCount investments, and $pnrCount PNR records (Exported: $exportedAt)."
                    showImportConfirmDialog = true
                }
            } catch (e: Exception) {
                feedbackMessage = "Invalid backup file: ${e.localizedMessage ?: "Failed to parse backup"}"
                feedbackIsError = true
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = NavySurface
    ) {
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(scrollState)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "DeskCraft Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Security Shield, Alerts, Templates & Backup Vault",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneGoldLight
                    )
                }

                AnimatedDeskCraftIcon(size = 34.dp, showAura = false, interactive = false)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Feedback banner
            AnimatedVisibility(
                visible = feedbackMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                feedbackMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (feedbackIsError) CrimsonLight else EmeraldPaid.copy(alpha = 0.15f),
                        border = BorderStroke(
                            1.dp,
                            if (feedbackIsError) CrimsonUnpaid else EmeraldPaid.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(
                                imageVector = if (feedbackIsError) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (feedbackIsError) CrimsonUnpaid else EmeraldPaid,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (feedbackIsError) CrimsonUnpaid else Color.White
                            )
                        }
                    }
                }
            }

            // 1. Live Security Shield Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDark),
                border = BorderStroke(
                    1.dp,
                    if (securityReport.rootRiskDetected) CrimsonUnpaid.copy(alpha = 0.6f)
                    else EmeraldPaid.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("security_shield_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandSecurityDetails = !expandSecurityDetails },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Security Shield",
                                tint = if (securityReport.rootRiskDetected) CrimsonUnpaid else EmeraldPaid,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "DeskCraft Security Shield",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (securityReport.rootRiskDetected) {
                                        "Device integrity warning detected • Tap to inspect"
                                    } else {
                                        "AES-256 Keystore Encryption & Threat Guard Active"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (securityReport.rootRiskDetected) CrimsonUnpaid else EmeraldPaid
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (securityReport.rootRiskDetected) CrimsonLight else EmeraldPaid.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "${securityReport.overallScorePercent}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (securityReport.rootRiskDetected) CrimsonUnpaid else EmeraldPaid,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (expandSecurityDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (expandSecurityDetails) "Collapse security details" else "Expand security details",
                                tint = ChampagneGoldLight
                            )
                        }
                    }

                    AnimatedVisibility(visible = expandSecurityDetails) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                            securityReport.checks.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = if (item.isProtected) Icons.Default.CheckCircle else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (item.isProtected) EmeraldPaid else CrimsonUnpaid,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = item.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Budget Notifications Card
            if (onBudgetNotificationsToggle != null) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyDark),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_notifications_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = ChampagneGold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Budget Notifications",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Enable Budget Notifications",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChampagneGoldLight
                                    )
                                }
                            }

                            Switch(
                                checked = budgetNotificationsEnabled,
                                onCheckedChange = { shouldEnable ->
                                    if (shouldEnable) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val hasPerm = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasPerm) {
                                                onBudgetNotificationsToggle(true)
                                                feedbackMessage = "Budget notifications enabled."
                                                feedbackIsError = false
                                            } else {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        } else {
                                            onBudgetNotificationsToggle(true)
                                            feedbackMessage = "Budget notifications enabled."
                                            feedbackIsError = false
                                        }
                                    } else {
                                        onBudgetNotificationsToggle(false)
                                        feedbackMessage = "Budget notifications disabled."
                                        feedbackIsError = false
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = NavyDark,
                                    checkedTrackColor = ChampagneGold
                                ),
                                modifier = Modifier.testTag("budget_notifications_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tracks real monthly consumption milestones (50%, 75%, 90%, 100%), category budget limits, overspending alerts, and remaining budget summaries.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )

                        if (budgetNotificationsEnabled && onSendBudgetSummaryNow != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    coroutineScope.launch {
                                        val sent = onSendBudgetSummaryNow()
                                        if (sent) {
                                            feedbackMessage = "Current monthly budget summary notification sent."
                                            feedbackIsError = false
                                        } else {
                                            feedbackMessage = "Unable to post notification. Ensure an active budget sheet exists and notifications are permitted."
                                            feedbackIsError = true
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGoldLight),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("send_budget_summary_button")
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Send Current Budget Summary", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // 3. Currency Selection
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDark),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Display Currency",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currencies.forEach { (symbol, label) ->
                            val isSelected = currentCurrency == symbol
                            FilterChip(
                                selected = isSelected,
                                onClick = { onCurrencySelected(symbol) },
                                label = {
                                    Text(
                                        label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold,
                                    selectedLabelColor = NavyDark,
                                    containerColor = NavySurfaceLight,
                                    labelColor = Color.White
                                ),
                                modifier = Modifier.testTag("currency_chip_$symbol")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Template Editor Button
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDark),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Master Expense Template",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Customize default categories and baseline amounts that populate whenever you start a new monthly budget sheet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenTemplateEditor()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGoldLight),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("edit_template_settings_button")
                    ) {
                        Text("Customize Master Template", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Account & Security (Store Username & Password with PBKDF2 verification)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDark),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Account & Credentials Vault",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your password is stored as a salted PBKDF2-SHA256 hash and never displayed in plaintext. Signed-in user: $storedUsername",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { showChangeCredsDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGoldLight),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("change_creds_settings_button")
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Update Username & Password", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6. Backup & Restore Vault (AES-256 Encrypted Export & Verified Import)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDark),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Encrypted Backup & Restore Vault",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Export DeskCraft records with optional AES-256-GCM passphrase encryption and SHA-256 tamper verification. Login passwords are never exported.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Export All Button
                    Button(
                        onClick = {
                            if (onExportAll != null) {
                                feedbackMessage = null
                                showExportPassphraseDialog = true
                            }
                        },
                        enabled = !isExporting && onExportAll != null,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = NavyDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("export_all_button")
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = NavyDark, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Encrypting & Exporting...")
                        } else {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export All (Encrypted Backup)", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Import All Button
                    OutlinedButton(
                        onClick = {
                            feedbackMessage = null
                            importFileLauncher.launch(arrayOf("application/json", "text/*", "application/octet-stream"))
                        },
                        enabled = !isImporting && onImportAll != null,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGoldLight),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("import_all_button")
                    ) {
                        if (isImporting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ChampagneGold, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verifying & Restoring...")
                        } else {
                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Import All (Restore Backup)", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (onSignOut != null) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onSignOut()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lock Vault & Sign Out", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Storage Indicator & Branding
            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedDeskCraftIcon(size = 28.dp, showAura = false, interactive = true)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DeskCraft • AES-256 Encrypted Local Vault",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Export Passphrase Dialog
    if (showExportPassphraseDialog && onExportAll != null) {
        var exportPassphrase by remember { mutableStateOf("") }
        var confirmPassphrase by remember { mutableStateOf("") }
        var showPass by remember { mutableStateOf(false) }
        var passError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showExportPassphraseDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = ChampagneGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Protect Exported Backup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter a passphrase (minimum 6 characters) to encrypt this backup with AES-256-GCM before sharing. Leave blank only if you need an unencrypted JSON copy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    OutlinedTextField(
                        value = exportPassphrase,
                        onValueChange = {
                            exportPassphrase = it
                            passError = null
                        },
                        label = { Text("Backup Passphrase (Recommended)") },
                        singleLine = true,
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPass) "Hide passphrase" else "Show passphrase",
                                    tint = ChampagneGoldLight
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_passphrase_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    if (exportPassphrase.isNotEmpty()) {
                        OutlinedTextField(
                            value = confirmPassphrase,
                            onValueChange = {
                                confirmPassphrase = it
                                passError = null
                            },
                            label = { Text("Confirm Passphrase") },
                            singleLine = true,
                            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("export_confirm_passphrase_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampagneGold,
                                focusedLabelColor = ChampagneGold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }
                    if (passError != null) {
                        Text(
                            text = passError ?: "",
                            color = CrimsonUnpaid,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = exportPassphrase.trim()
                        if (trimmed.isNotEmpty()) {
                            if (trimmed.length < 6) {
                                passError = "Passphrase must be at least 6 characters."
                                return@Button
                            }
                            if (trimmed != confirmPassphrase.trim()) {
                                passError = "Passphrases do not match."
                                return@Button
                            }
                        }
                        showExportPassphraseDialog = false
                        coroutineScope.launch {
                            isExporting = true
                            feedbackMessage = null
                            try {
                                val effectivePass = trimmed.takeIf { it.isNotEmpty() }
                                val backupPayload = onExportAll(effectivePass)
                                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                                val ext = if (effectivePass != null) "enc.txt" else "json"
                                val fileName = "DeskCraft_Backup_$timestamp.$ext"

                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = if (effectivePass != null) "text/plain" else "application/json"
                                    putExtra(Intent.EXTRA_SUBJECT, fileName)
                                    putExtra(Intent.EXTRA_TITLE, fileName)
                                    putExtra(Intent.EXTRA_TEXT, backupPayload)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Save or Share DeskCraft Backup"))

                                feedbackMessage = if (effectivePass != null) {
                                    "AES-256 encrypted backup generated! Save it securely."
                                } else {
                                    "Integrity-signed backup generated! Choose a destination to save."
                                }
                                feedbackIsError = false
                            } catch (e: Exception) {
                                feedbackMessage = "Failed to export data: ${e.localizedMessage}"
                                feedbackIsError = true
                            } finally {
                                isExporting = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = NavyDark),
                    modifier = Modifier.testTag("confirm_export_button")
                ) {
                    Text(
                        text = if (exportPassphrase.isNotBlank()) "Encrypt & Export" else "Export JSON",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportPassphraseDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = NavySurface,
            textContentColor = Color.White,
            titleContentColor = Color.White
        )
    }

    // Confirmation Alert Dialog for Import All (supports encrypted & plain JSON)
    if (showImportConfirmDialog && pendingImportPayload != null) {
        var importPassphrase by remember { mutableStateOf("") }
        var showImportPass by remember { mutableStateOf(false) }
        var importPassError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = {
                showImportConfirmDialog = false
                pendingImportPayload = null
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (pendingImportIsEncrypted) Icons.Default.Lock else Icons.Default.Warning,
                        contentDescription = null,
                        tint = ChampagneGold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (pendingImportIsEncrypted) "Decrypt & Restore Vault?" else "Restore DeskCraft Backup?",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Restoring this backup will atomically replace your current budget sheets, expenses, tasks, investments, and PNR records (re-encrypted locally with your device Keystore).",
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    pendingImportRecordSummary?.let { summary ->
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGoldLight,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (pendingImportIsEncrypted) {
                        OutlinedTextField(
                            value = importPassphrase,
                            onValueChange = {
                                importPassphrase = it
                                importPassError = null
                            },
                            label = { Text("Backup Decryption Passphrase") },
                            singleLine = true,
                            visualTransformation = if (showImportPass) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showImportPass = !showImportPass }) {
                                    Icon(
                                        imageVector = if (showImportPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showImportPass) "Hide passphrase" else "Show passphrase",
                                        tint = ChampagneGoldLight
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_passphrase_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampagneGold,
                                focusedLabelColor = ChampagneGold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        if (importPassError != null) {
                            Text(
                                text = importPassError ?: "",
                                color = CrimsonUnpaid,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pendingImportIsEncrypted && importPassphrase.isBlank()) {
                            importPassError = "Please enter the backup passphrase."
                            return@Button
                        }
                        val payloadToImport = pendingImportPayload
                        val passToUse = importPassphrase.trim().takeIf { it.isNotEmpty() }
                        showImportConfirmDialog = false
                        pendingImportPayload = null

                        if (payloadToImport != null && onImportAll != null) {
                            coroutineScope.launch {
                                isImporting = true
                                feedbackMessage = null
                                val result = onImportAll(payloadToImport, passToUse)
                                result.onSuccess { totalRecords ->
                                    feedbackMessage = "Verified and restored $totalRecords encrypted records!"
                                    feedbackIsError = false
                                    Toast.makeText(context, "Restored $totalRecords records into DeskCraft", Toast.LENGTH_LONG).show()
                                }.onFailure { err ->
                                    feedbackMessage = "Import failed: ${err.localizedMessage ?: "Invalid or tampered backup"}"
                                    feedbackIsError = true
                                }
                                isImporting = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = NavyDark),
                    modifier = Modifier.testTag("confirm_import_button")
                ) {
                    Text(
                        text = if (pendingImportIsEncrypted) "Decrypt & Restore" else "Restore All Data",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showImportConfirmDialog = false
                        pendingImportPayload = null
                    }
                ) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = NavySurface,
            textContentColor = Color.White,
            titleContentColor = Color.White
        )
    }

    // Credentials Update Dialog (Requires Current Password Verification + Voice Input on Username)
    if (showChangeCredsDialog) {
        var currentPassword by remember { mutableStateOf("") }
        var newUsername by remember { mutableStateOf(storedUsername) }
        var newPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var credsError by remember { mutableStateOf<String?>(null) }
        var showPasswordText by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showChangeCredsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Key, contentDescription = null, tint = ChampagneGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Update Vault Credentials", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Verify your current password to update credentials. New passwords are stored as salted PBKDF2-SHA256 hashes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = {
                            currentPassword = it
                            credsError = null
                        },
                        label = { Text("Current Password") },
                        singleLine = true,
                        visualTransformation = if (showPasswordText) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_current_password"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = {
                            newUsername = it
                            credsError = null
                        },
                        label = { Text("New Username") },
                        singleLine = true,
                        trailingIcon = {
                            VoiceInputIconButton(
                                prompt = "Speak new username",
                                onResult = { spoken ->
                                    newUsername = spoken.replace(" ", "")
                                    credsError = null
                                },
                                testTagName = "settings_username_voice_button"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_new_username"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            credsError = null
                        },
                        label = { Text("New Password") },
                        singleLine = true,
                        visualTransformation = if (showPasswordText) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showPasswordText = !showPasswordText }) {
                                Icon(
                                    imageVector = if (showPasswordText) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPasswordText) "Hide password" else "Show password",
                                    tint = ChampagneGoldLight
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_new_password"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            credsError = null
                        },
                        label = { Text("Confirm New Password") },
                        singleLine = true,
                        visualTransformation = if (showPasswordText) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_confirm_password"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    if (credsError != null) {
                        Text(
                            text = credsError ?: "",
                            color = CrimsonUnpaid,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanCurr = currentPassword.trim()
                        val cleanU = newUsername.trim()
                        val cleanP = newPassword.trim()
                        if (cleanCurr.isBlank()) {
                            credsError = "Current password is required."
                            return@Button
                        }
                        if (cleanU.isBlank()) {
                            credsError = "Username cannot be empty."
                            return@Button
                        }
                        if (cleanP.length < 3) {
                            credsError = "New password must be at least 3 characters."
                            return@Button
                        }
                        if (cleanP != confirmPassword.trim()) {
                            credsError = "New passwords do not match."
                            return@Button
                        }
                        if (onUpdateCredentials != null) {
                            coroutineScope.launch {
                                val res = onUpdateCredentials(cleanCurr, cleanU, cleanP)
                                res.onSuccess {
                                    showChangeCredsDialog = false
                                    feedbackMessage = "Credentials verified and updated securely!"
                                    feedbackIsError = false
                                    Toast.makeText(context, "Credentials updated", Toast.LENGTH_SHORT).show()
                                }.onFailure { err ->
                                    credsError = err.localizedMessage ?: "Current password is incorrect."
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = NavyDark),
                    modifier = Modifier.testTag("save_settings_credentials_button")
                ) {
                    Text("Save Credentials", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangeCredsDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = NavySurface,
            textContentColor = Color.White,
            titleContentColor = Color.White
        )
    }
}
