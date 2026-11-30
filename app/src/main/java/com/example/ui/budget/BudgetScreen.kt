package com.example.ui.budget

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ExpenseItem
import com.example.ui.components.AnimatedDeskCraftIcon
import com.example.ui.components.CurrencyFormatter
import com.example.ui.components.ExecutiveSummaryCard
import com.example.ui.components.SettingsSheet
import com.example.ui.components.SpendingTrendsChart
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDark
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonUnpaid
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    viewModel: BudgetViewModel,
    modifier: Modifier = Modifier,
    onSignOut: (() -> Unit)? = null
) {
    val currencySymbol by viewModel.currencySymbol.collectAsStateWithLifecycle()
    val allSheets by viewModel.allSheets.collectAsStateWithLifecycle()
    val currentSheet by viewModel.currentSheet.collectAsStateWithLifecycle()
    val currentExpenses by viewModel.currentExpenses.collectAsStateWithLifecycle()
    val masterTemplates by viewModel.masterTemplates.collectAsStateWithLifecycle()
    val spendingTrends by viewModel.spendingTrends.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val storedUsername by viewModel.storedUsername.collectAsStateWithLifecycle()
    val budgetNotificationsEnabled by viewModel.budgetNotificationsEnabled.collectAsStateWithLifecycle()
    val isCurrentSheetDefaultTemplate by viewModel.isCurrentSheetDefaultTemplate.collectAsStateWithLifecycle()
    val defaultTemplateTargetBudget by viewModel.defaultTemplateTargetBudget.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showNewSheetDialog by remember { mutableStateOf(false) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseItem?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showTemplateEditor by remember { mutableStateOf(false) }
    var showSheetMenu by remember { mutableStateOf(false) }
    var showSetDefaultTemplateConfirm by remember { mutableStateOf(false) }
    var showDeleteSheetConfirm by remember { mutableStateOf(false) }

    // Instant calculations
    val totalExpenses = currentExpenses.sumOf { it.amount }
    val paidAmount = currentExpenses.filter { it.isPaid }.sumOf { it.amount }
    val unpaidAmount = currentExpenses.filter { !it.isPaid }.sumOf { it.amount }
    val savingsAmount = currentExpenses
        .filter { it.category.equals("Savings", ignoreCase = true) }
        .sumOf { it.amount }
    val paidCount = currentExpenses.count { it.isPaid }
    val totalCount = currentExpenses.size

    val unpaidExpenses = remember(currentExpenses) {
        currentExpenses.filter { !it.isPaid }.sortedByDescending { it.amount }
    }
    val paidExpenses = remember(currentExpenses) {
        currentExpenses.filter { it.isPaid }.sortedByDescending { it.amount }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedDeskCraftIcon(
                            size = 38.dp,
                            showAura = false,
                            interactive = true,
                            modifier = Modifier.testTag("budget_animated_logo")
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "DeskCraft Budget",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Personal Expense Ledger",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGoldLight
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showNewSheetDialog = true },
                        modifier = Modifier.testTag("add_month_sheet_button")
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "New Monthly Sheet",
                            tint = ChampagneGold
                        )
                    }

                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("budget_settings_button")
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }

                    if (onSignOut != null) {
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("top_bar_lock_button")
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Lock Vault",
                                tint = ChampagneGold
                            )
                        }
                    }

                    if (currentSheet != null) {
                        Box {
                            IconButton(
                                onClick = { showSheetMenu = true },
                                modifier = Modifier.testTag("budget_sheet_options_button")
                            ) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    contentDescription = "Sheet Options",
                                    tint = Color.White
                                )
                            }
                            DropdownMenu(
                                expanded = showSheetMenu,
                                onDismissRequest = { showSheetMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = "Set as Default Budget Template",
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (isCurrentSheetDefaultTemplate) {
                                                Text(
                                                    text = "Currently active default",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldPaid
                                                )
                                            }
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isCurrentSheetDefaultTemplate) {
                                                Icons.Default.BookmarkAdded
                                            } else {
                                                Icons.Default.BookmarkBorder
                                            },
                                            contentDescription = null,
                                            tint = if (isCurrentSheetDefaultTemplate) EmeraldPaid else ChampagneGold
                                        )
                                    },
                                    onClick = {
                                        showSheetMenu = false
                                        showSetDefaultTemplateConfirm = true
                                    },
                                    modifier = Modifier.testTag("set_default_budget_template_menu_item")
                                )

                                HorizontalDivider()

                                DropdownMenuItem(
                                    text = { Text("Delete This Month Sheet") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showSheetMenu = false
                                        showDeleteSheetConfirm = true
                                    },
                                    modifier = Modifier.testTag("delete_month_sheet_menu_item")
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            if (currentSheet != null) {
                FloatingActionButton(
                    onClick = {
                        editingExpense = null
                        showAddExpenseDialog = true
                    },
                    containerColor = ChampagneGold,
                    contentColor = NavyDark,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_expense_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Expense")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Expense", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Month Selector Tab Row
            if (allSheets.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyDark)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    allSheets.forEach { sheet ->
                        val isSelected = sheet.id == currentSheet?.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectSheet(sheet.id) },
                            label = {
                                Text(
                                    text = sheet.name,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = NavyDark,
                                containerColor = NavyPrimary,
                                labelColor = Color.White.copy(alpha = 0.85f)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) ChampagneGold else NavyPrimary,
                                selectedBorderColor = ChampagneGold
                            ),
                            modifier = Modifier.testTag("sheet_chip_${sheet.id}")
                        )
                    }

                    // Quick Add Month Button at end of scroll
                    Surface(
                        shape = CircleShape,
                        color = ChampagneGold.copy(alpha = 0.2f),
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { showNewSheetDialog = true }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add Month",
                                tint = ChampagneGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (currentSheet == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = ChampagneGold.copy(alpha = 0.15f),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Budget Sheets Yet",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Create your first monthly sheet to automatically load default expenses and track payments.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { showNewSheetDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = NavyDark
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Create Month Sheet", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("expenses_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Top Executive Summary Card
                    item {
                        ExecutiveSummaryCard(
                            sheetTitle = currentSheet?.name ?: "Monthly Expenses",
                            totalExpenses = totalExpenses,
                            paidAmount = paidAmount,
                            unpaidAmount = unpaidAmount,
                            targetBudget = currentSheet?.targetBudget ?: 0.0,
                            currencySymbol = currencySymbol,
                            paidCount = paidCount,
                            totalCount = totalCount,
                            savingsAmount = savingsAmount,
                            isDefaultTemplate = isCurrentSheetDefaultTemplate
                        )
                    }

                    // Monthly Spending Trends & Interactive Category Donut Chart
                    item {
                        SpendingTrendsChart(
                            trendPoints = spendingTrends,
                            currentExpenses = currentExpenses,
                            currencySymbol = currencySymbol,
                            onSelectSheet = { sheetId -> viewModel.selectSheet(sheetId) },
                            selectedYear = selectedYear,
                            onYearChange = { viewModel.setYear(it) },
                            targetBudget = currentSheet?.targetBudget ?: 0.0
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "EXPENSE LEDGER",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGoldDark,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "${currentExpenses.size} items",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 1. Unpaid Expenses (Descending by Amount)
                    if (unpaidExpenses.isNotEmpty()) {
                        item {
                            ExpenseGroupHeader(
                                title = "UNPAID EXPENSES (${unpaidExpenses.size})",
                                subtotalText = "Pending: ${CurrencyFormatter.format(unpaidAmount, currencySymbol)}",
                                accentColor = CrimsonUnpaid
                            )
                        }

                        items(unpaidExpenses, key = { it.id }) { expense ->
                            ExpenseRowCard(
                                expense = expense,
                                currencySymbol = currencySymbol,
                                onTogglePaid = { viewModel.toggleExpensePaid(expense) },
                                onClick = {
                                    editingExpense = expense
                                    showAddExpenseDialog = true
                                }
                            )
                        }
                    }

                    // 2. Paid Expenses (Descending by Amount)
                    if (paidExpenses.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            ExpenseGroupHeader(
                                title = "PAID EXPENSES (${paidExpenses.size})",
                                subtotalText = "Settled: ${CurrencyFormatter.format(paidAmount, currencySymbol)}",
                                accentColor = EmeraldPaid
                            )
                        }

                        items(paidExpenses, key = { it.id }) { expense ->
                            ExpenseRowCard(
                                expense = expense,
                                currencySymbol = currencySymbol,
                                onTogglePaid = { viewModel.toggleExpensePaid(expense) },
                                onClick = {
                                    editingExpense = expense
                                    showAddExpenseDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Confirmation Dialog: Set as Default Budget Template
    if (showSetDefaultTemplateConfirm && currentSheet != null) {
        val activeSheet = currentSheet!!
        AlertDialog(
            onDismissRequest = { showSetDefaultTemplateConfirm = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BookmarkAdded, contentDescription = null, tint = ChampagneGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Set as Default Template?",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = "Save \"${activeSheet.name}\" (target budget ${CurrencyFormatter.format(activeSheet.targetBudget, currencySymbol)} and its ${currentExpenses.size} budget allocations) as the default template for all future monthly sheets?\n\nExisting monthly budgets and historical payment records will not be modified.",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSetDefaultTemplateConfirm = false
                        coroutineScope.launch {
                            val result = viewModel.setCurrentSheetAsDefaultTemplate()
                            result.onSuccess { count ->
                                snackbarHostState.showSnackbar(
                                    "Saved \"${activeSheet.name}\" ($count allocations) as the Default Budget Template."
                                )
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar(
                                    "Unable to save default template: ${err.localizedMessage ?: "Unknown error"}"
                                )
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = NavyDark),
                    modifier = Modifier.testTag("confirm_set_default_template_button")
                ) {
                    Text("Save as Default", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSetDefaultTemplateConfirm = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = NavySurface,
            textContentColor = Color.White,
            titleContentColor = Color.White
        )
    }

    // Confirmation Dialog: Delete Month Sheet
    if (showDeleteSheetConfirm && currentSheet != null) {
        val sheetToDelete = currentSheet!!
        AlertDialog(
            onDismissRequest = { showDeleteSheetConfirm = false },
            title = { Text("Delete \"${sheetToDelete.name}\"?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "This will permanently delete this monthly sheet and its recorded expenses. Other months and your default template remain unaffected.",
                    color = Color.White.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteSheetConfirm = false
                        viewModel.deleteMonthSheet(sheetToDelete)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Sheet", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteSheetConfirm = false }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = NavySurface,
            textContentColor = Color.White,
            titleContentColor = Color.White
        )
    }

    // Dialogs
    if (showNewSheetDialog) {
        MonthSheetDialog(
            currencySymbol = currencySymbol,
            defaultTargetBudget = defaultTemplateTargetBudget,
            onDismiss = { showNewSheetDialog = false },
            onConfirm = { name, year, month, targetBudget ->
                viewModel.createMonthSheet(name, year, month, targetBudget)
                showNewSheetDialog = false
            }
        )
    }

    if (showAddExpenseDialog) {
        AddExpenseDialog(
            initialExpense = editingExpense,
            currencySymbol = currencySymbol,
            onDismiss = {
                showAddExpenseDialog = false
                editingExpense = null
            },
            onConfirm = { name, category, amount, isPaid, notes ->
                if (editingExpense == null) {
                    currentSheet?.let { sheet ->
                        viewModel.addExpense(sheet.id, name, category, amount, isPaid, notes)
                    }
                } else {
                    viewModel.updateExpense(
                        editingExpense!!.copy(
                            name = name,
                            category = category,
                            amount = amount,
                            isPaid = isPaid,
                            notes = notes
                        )
                    )
                }
                showAddExpenseDialog = false
                editingExpense = null
            },
            onDelete = if (editingExpense != null) {
                {
                    viewModel.deleteExpense(editingExpense!!)
                    showAddExpenseDialog = false
                    editingExpense = null
                }
            } else null
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            currentCurrency = currencySymbol,
            onCurrencySelected = { viewModel.setCurrency(it) },
            onOpenTemplateEditor = { showTemplateEditor = true },
            budgetNotificationsEnabled = budgetNotificationsEnabled,
            onBudgetNotificationsToggle = { viewModel.setBudgetNotificationsEnabled(it) },
            onSendBudgetSummaryNow = { viewModel.sendBudgetSummaryNotificationNow() },
            storedUsername = storedUsername,
            onUpdateCredentials = { curr, u, p ->
                viewModel.updateCredentialsWithVerification(curr, u, p)
            },
            onExportAll = { passphrase -> viewModel.exportAllData(passphrase) },
            onImportAll = { json, passphrase -> viewModel.importAllData(json, passphrase) },
            onDismiss = { showSettingsSheet = false },
            onSignOut = onSignOut
        )
    }

    if (showTemplateEditor) {
        TemplateEditorDialog(
            templates = masterTemplates,
            currencySymbol = currencySymbol,
            onDismiss = { showTemplateEditor = false },
            onAddTemplateItem = { name, category, amount ->
                viewModel.addTemplateItem(name, category, amount)
            },
            onUpdateTemplateItem = { viewModel.updateTemplateItem(it) },
            onDeleteTemplateItem = { viewModel.deleteTemplateItem(it) },
            onResetDefaults = { viewModel.resetMasterTemplates() }
        )
    }
}

@Composable
private fun ExpenseGroupHeader(
    title: String,
    subtotalText: String,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(accentColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                letterSpacing = 1.1.sp
            )
        }
        Text(
            text = subtotalText,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ExpenseRowCard(
    expense: ExpenseItem,
    currencySymbol: String,
    onTogglePaid: () -> Unit,
    onClick: () -> Unit
) {
    val cardBackgroundColor by animateColorAsState(
        targetValue = if (expense.isPaid) {
            EmeraldLight.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "expense_card_bg"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("expense_card_${expense.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expense.isPaid) 0.dp else 2.dp),
        border = BorderStroke(
            1.dp,
            if (expense.isPaid) EmeraldPaid.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = expense.isPaid,
                onCheckedChange = { onTogglePaid() },
                colors = CheckboxDefaults.colors(
                    checkedColor = EmeraldPaid,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("checkbox_${expense.id}")
            )

            Spacer(modifier = Modifier.width(6.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (expense.isPaid) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (expense.isPaid) TextDecoration.LineThrough else TextDecoration.None
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Text(
                            text = expense.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    if (expense.notes.isNotBlank()) {
                        Text(
                            text = expense.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.format(expense.amount, currencySymbol),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (expense.isPaid) EmeraldPaid else MaterialTheme.colorScheme.primary,
                    textDecoration = if (expense.isPaid) TextDecoration.LineThrough else TextDecoration.None
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (expense.isPaid) EmeraldLight else CrimsonLight,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = if (expense.isPaid) "PAID" else "UNPAID",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (expense.isPaid) EmeraldPaid else CrimsonUnpaid
                    )
                }
            }
        }
    }
}
