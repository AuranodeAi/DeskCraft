package com.example.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TaskItem
import com.example.ui.budget.BudgetViewModel
import com.example.ui.budget.TemplateEditorDialog
import com.example.ui.components.AnimatedNexDayIcon
import com.example.ui.components.SettingsSheet
import com.example.ui.investment.InvestmentViewModel
import com.example.ui.navigation.AppDestination
import com.example.ui.task.TaskViewModel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDark
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceLight
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    budgetViewModel: BudgetViewModel,
    taskViewModel: TaskViewModel,
    investmentViewModel: InvestmentViewModel,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
    onSignOut: (() -> Unit)? = null
) {
    val today = remember { LocalDate.now() }
    var currentYearMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(today) }

    val allTasks by taskViewModel.allTasks.collectAsState()
    val currencySymbol by budgetViewModel.currencySymbol.collectAsState()
    val totalInvested by investmentViewModel.totalInvested.collectAsState()
    val currentSheet by budgetViewModel.currentSheet.collectAsState()
    val currentExpenses by budgetViewModel.currentExpenses.collectAsState()
    val storedUsername by budgetViewModel.storedUsername.collectAsState()

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showTemplateEditor by remember { mutableStateOf(false) }

    val selectedDateString = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val tasksForSelectedDate = allTasks.filter { it.dueDate == selectedDateString }

    val totalSpent = currentExpenses.sumOf { it.amount }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AnimatedNexDayIcon(
                            size = 36.dp,
                            showAura = false,
                            interactive = true
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "DeskCraft",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                },
                actions = {
                    if (onSignOut != null) {
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("dashboard_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock Vault / Sign Out",
                                tint = ChampagneGold
                            )
                        }
                    }
                    IconButton(
                        onClick = { showSettingsSheet = true },
                        modifier = Modifier.testTag("dashboard_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = NavyDark
                )
            )
        },
        containerColor = NavyPrimary
    ) { innerPadding ->
        val todayIso = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val tasksToday = allTasks.filter { it.dueDate == todayIso }
        val completedToday = tasksToday.count { it.isCompleted }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. TODAY'S DASHBOARD (at the very top of Dashboard screen)
            item {
                TodaysDashboardSection(
                    today = today,
                    selectedDate = selectedDate,
                    tasksTodayCount = tasksToday.size,
                    completedTasksTodayCount = completedToday,
                    monthlySpent = totalSpent,
                    totalInvested = totalInvested,
                    currencySymbol = currencySymbol,
                    onJumpToToday = {
                        currentYearMonth = YearMonth.now()
                        selectedDate = today
                    }
                )
            }

            // 2. Blank Dashboard Canvas for Selected Date
            item {
                BlankDashboardCanvas(
                    selectedDate = selectedDate,
                    isToday = selectedDate == today,
                    tasksForDate = tasksForSelectedDate,
                    currencySymbol = currencySymbol,
                    monthlySpent = totalSpent,
                    totalInvested = totalInvested,
                    onNavigate = onNavigate,
                    onToggleTask = { taskViewModel.toggleTaskCompleted(it) }
                )
            }

            // 3. Quick Platform Shortcuts Card (DeskCraft Hub)
            item {
                QuickShortcutsCard(onNavigate = onNavigate)
            }

            // 4. CALENDAR (at the bottom of page)
            item {
                GraphicalMonthCalendar(
                    yearMonth = currentYearMonth,
                    selectedDate = selectedDate,
                    today = today,
                    tasks = allTasks,
                    onDateSelected = { date ->
                        selectedDate = date
                    },
                    onPreviousMonth = {
                        currentYearMonth = currentYearMonth.minusMonths(1)
                    },
                    onNextMonth = {
                        currentYearMonth = currentYearMonth.plusMonths(1)
                    },
                    onResetToCurrentMonth = {
                        currentYearMonth = YearMonth.now()
                        selectedDate = today
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showSettingsSheet) {
        SettingsSheet(
            currentCurrency = currencySymbol,
            onCurrencySelected = { budgetViewModel.setCurrency(it) },
            onOpenTemplateEditor = { showTemplateEditor = true },
            storedUsername = storedUsername,
            onUpdateCredentials = { u, p -> budgetViewModel.updateCredentials(u, p) },
            onExportAll = { budgetViewModel.exportAllData() },
            onImportAll = { json -> budgetViewModel.importAllData(json) },
            onDismiss = { showSettingsSheet = false },
            onSignOut = onSignOut
        )
    }

    if (showTemplateEditor) {
        val masterTemplates by budgetViewModel.masterTemplates.collectAsState()
        TemplateEditorDialog(
            templates = masterTemplates,
            currencySymbol = currencySymbol,
            onDismiss = { showTemplateEditor = false },
            onAddTemplateItem = { name, category, amount ->
                budgetViewModel.addTemplateItem(name, category, amount)
            },
            onUpdateTemplateItem = { budgetViewModel.updateTemplateItem(it) },
            onDeleteTemplateItem = { budgetViewModel.deleteTemplateItem(it) },
            onResetDefaults = { budgetViewModel.resetMasterTemplates() }
        )
    }
}

@Composable
private fun TodaysDashboardSection(
    today: LocalDate,
    selectedDate: LocalDate,
    tasksTodayCount: Int,
    completedTasksTodayCount: Int,
    monthlySpent: Double,
    totalInvested: Double,
    currencySymbol: String,
    onJumpToToday: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(
                1.5.dp,
                Brush.linearGradient(
                    listOf(
                        ChampagneGold.copy(alpha = 0.6f),
                        Color.Transparent,
                        ChampagneGold.copy(alpha = 0.3f)
                    )
                ),
                RoundedCornerShape(22.dp)
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header row with Badge and Today button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(EmeraldPaid, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TODAY'S DASHBOARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGoldLight,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    )
                }

                if (selectedDate != today) {
                    OutlinedButton(
                        onClick = onJumpToToday,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                        border = BorderStroke(1.dp, ChampagneGold),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("jump_to_today_button")
                    ) {
                        Icon(Icons.Default.Today, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Jump to Today", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Live executive summary & operational statistics for today.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Statistics Row: 3 metrics cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Today's Tasks
                TodayStatCard(
                    title = "Today's Tasks",
                    value = if (tasksTodayCount > 0) "$completedTasksTodayCount/$tasksTodayCount done" else "No tasks today",
                    subtitle = if (tasksTodayCount > completedTasksTodayCount) "${tasksTodayCount - completedTasksTodayCount} pending" else "All caught up",
                    icon = Icons.Default.CheckCircle,
                    accentColor = EmeraldPaid,
                    modifier = Modifier.weight(1f)
                )

                // Monthly Expenses
                TodayStatCard(
                    title = "Monthly Spent",
                    value = String.format(Locale.getDefault(), "%s%.0f", currencySymbol, monthlySpent),
                    subtitle = "This Month",
                    icon = Icons.Default.AccountBalanceWallet,
                    accentColor = ChampagneGold,
                    modifier = Modifier.weight(1f)
                )

                // Total Investments
                TodayStatCard(
                    title = "Investments",
                    value = String.format(Locale.getDefault(), "%s%.0f", currencySymbol, totalInvested),
                    subtitle = "Active Portfolio",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    accentColor = ChampagneGoldLight,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TodayStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NavySurfaceLight.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GraphicalMonthCalendar(
    yearMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    tasks: List<TaskItem>,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetToCurrentMonth: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .border(
                1.5.dp,
                Brush.verticalGradient(
                    listOf(
                        ChampagneGold.copy(alpha = 0.6f),
                        ChampagneGold.copy(alpha = 0.15f),
                        NavySurfaceLight
                    )
                ),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Calendar Header with Navigation Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onResetToCurrentMonth() }
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NavySurfaceLight,
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = if (yearMonth == YearMonth.from(today)) "Current Month Selected" else "Viewing Month",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGoldLight,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier
                            .size(36.dp)
                            .background(NavySurfaceLight, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous Month",
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier
                            .size(36.dp)
                            .background(NavySurfaceLight, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next Month",
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekday Headers (Sun to Sat)
            val daysOfWeek = listOf(
                DayOfWeek.SUNDAY,
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                daysOfWeek.forEach { dayOfWeek ->
                    Text(
                        text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Days of the Month Grid
            val firstDayOfMonth = yearMonth.atDay(1)
            val daysInMonth = yearMonth.lengthOfMonth()
            // Offset for Sunday start: Sunday=7 in ISO, so modulo 7 makes Sunday=0
            val leadingEmptyDays = firstDayOfMonth.dayOfWeek.value % 7

            val totalGridSlots = leadingEmptyDays + daysInMonth
            val rows = (totalGridSlots + 6) / 7

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (rowIndex in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        for (colIndex in 0 until 7) {
                            val slotIndex = rowIndex * 7 + colIndex
                            val dayNumber = slotIndex - leadingEmptyDays + 1

                            if (dayNumber in 1..daysInMonth) {
                                val date = yearMonth.atDay(dayNumber)
                                val isSelected = date == selectedDate
                                val isToday = date == today
                                val isoDate = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                val hasTask = tasks.any { it.dueDate == isoDate && !it.isCompleted }

                                CalendarDayCell(
                                    dayNumber = dayNumber,
                                    isSelected = isSelected,
                                    isToday = isToday,
                                    hasEvent = hasTask,
                                    onClick = { onDateSelected(date) },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    isSelected: Boolean,
    isToday: Boolean,
    hasEvent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isSelected -> ChampagneGold
            isToday -> NavySurfaceLight
            else -> Color.Transparent
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cell_bg"
    )

    val textColor by animateColorAsState(
        targetValue = when {
            isSelected -> NavyDark
            isToday -> ChampagneGoldLight
            else -> Color.White.copy(alpha = 0.9f)
        },
        label = "cell_text"
    )

    Box(
        modifier = modifier
            .padding(2.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .then(
                if (isToday && !isSelected) {
                    Modifier.border(1.5.dp, ChampagneGold, RoundedCornerShape(12.dp))
                } else if (isSelected) {
                    Modifier.shadow(4.dp, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
                fontSize = if (isSelected) 15.sp else 14.sp
            )

            // Event dot indicator
            if (hasEvent) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(4.dp)
                        .background(
                            color = if (isSelected) NavyDark else ChampagneGold,
                            shape = CircleShape
                        )
                )
            }
        }
    }
}

@Composable
fun BlankDashboardCanvas(
    selectedDate: LocalDate,
    isToday: Boolean,
    tasksForDate: List<TaskItem>,
    currencySymbol: String,
    monthlySpent: Double,
    totalInvested: Double,
    onNavigate: (AppDestination) -> Unit,
    onToggleTask: (TaskItem) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        ChampagneGold.copy(alpha = 0.35f),
                        Color.Transparent,
                        ChampagneGold.copy(alpha = 0.2f)
                    )
                ),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Selected Date Ribbon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isToday) "TODAY'S DASHBOARD" else "SELECTED DAY DASHBOARD",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGoldLight,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp
                    )
                    Text(
                        text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isToday) EmeraldPaid.copy(alpha = 0.15f) else NavySurfaceLight,
                    border = BorderStroke(1.dp, if (isToday) EmeraldPaid.copy(alpha = 0.5f) else ChampagneGold.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = if (isToday) "Active Today" else "Day Selected",
                        color = if (isToday) EmeraldPaid else ChampagneGoldLight,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Blank Canvas Minimalist Art & State
            if (tasksForDate.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NavySurfaceLight.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Animated NexDay Hero Emblem
                        AnimatedNexDayIcon(
                            size = 84.dp,
                            showAura = true,
                            interactive = true
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Blank Dashboard Canvas",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = "No pending tasks or expenses logged for ${selectedDate.format(DateTimeFormatter.ofPattern("MMM d"))}. Your schedule is completely clear and open.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.65f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onNavigate(AppDestination.TASKS) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = NavyDark
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Task", fontWeight = FontWeight.Bold)
                            }

                            FilledTonalButton(
                                onClick = { onNavigate(AppDestination.BUDGET) },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = NavySurfaceLight,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f))
                            ) {
                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Budget Sheet")
                            }
                        }
                    }
                }
            } else {
                // If tasks exist for the date, show them in a crisp executive list
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tasks for this Day (${tasksForDate.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    tasksForDate.forEach { task ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NavySurfaceLight,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { onToggleTask(task) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = "Toggle Complete",
                                        tint = if (task.isCompleted) EmeraldPaid else ChampagneGoldLight
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (task.isCompleted) Color.White.copy(alpha = 0.5f) else Color.White
                                    )
                                    if (task.dueTime.isNotBlank()) {
                                        Text(
                                            text = "Time: ${task.dueTime}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ChampagneGoldLight
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Quick Snapshot Metric Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricSnapshotItem(
                    label = "Monthly Spent",
                    value = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", monthlySpent)}",
                    icon = Icons.Default.AccountBalanceWallet,
                    onClick = { onNavigate(AppDestination.BUDGET) },
                    modifier = Modifier.weight(1f)
                )

                MetricSnapshotItem(
                    label = "Investments",
                    value = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalInvested)}",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    onClick = { onNavigate(AppDestination.INVESTMENTS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricSnapshotItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NavySurfaceLight,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = ChampagneGold.copy(alpha = 0.15f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.65f)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun QuickShortcutsCard(
    onNavigate: (AppDestination) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "DeskCraft Hub",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickHubAction(
                    title = "Monthly Budget",
                    icon = Icons.Default.AccountBalanceWallet,
                    onClick = { onNavigate(AppDestination.BUDGET) },
                    modifier = Modifier.weight(1f)
                )
                QuickHubAction(
                    title = "Reminders & Tasks",
                    icon = Icons.Default.Assignment,
                    onClick = { onNavigate(AppDestination.TASKS) },
                    modifier = Modifier.weight(1f)
                )
                QuickHubAction(
                    title = "Wealth Vault",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    onClick = { onNavigate(AppDestination.INVESTMENTS) },
                    modifier = Modifier.weight(1f)
                )
                QuickHubAction(
                    title = "Railway PNR",
                    icon = Icons.Default.Train,
                    onClick = { onNavigate(AppDestination.PNR) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickHubAction(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NavySurfaceLight,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}
