package com.example.ui.pnr

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Train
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PnrRecord
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonUnpaid
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceLight
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PnrScreen(
    viewModel: PnrViewModel,
    modifier: Modifier = Modifier
) {
    val pnrList by viewModel.pnrList.collectAsState()
    val isDateSortAscending by viewModel.isDateSortAscending.collectAsState()
    val searchFilter by viewModel.searchFilter.collectAsState()
    val isFetching by viewModel.isFetching.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    var inputPnr by remember { mutableStateOf("") }
    var selectedRecordForDetail by remember { mutableStateOf<PnrRecord?>(null) }
    var recordToDelete by remember { mutableStateOf<PnrRecord?>(null) }

    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-clear messages after 4 seconds
    LaunchedEffect(errorMessage, successMessage) {
        if (errorMessage != null || successMessage != null) {
            delay(4000)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = ChampagneGold.copy(alpha = 0.15f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Train,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Railway PNR Status",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Free Railway API Verification & Table",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGoldLight
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleDateSort() },
                        modifier = Modifier.testTag("toggle_date_sort_button")
                    ) {
                        Icon(
                            imageVector = if (isDateSortAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = "Sort by Date",
                            tint = ChampagneGold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = NavyPrimary
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("pnr_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // PNR Input Card (Calls Free Railway API)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    ChampagneGold.copy(alpha = 0.5f),
                                    Color.Transparent,
                                    ChampagneGold.copy(alpha = 0.25f)
                                )
                            ),
                            RoundedCornerShape(20.dp)
                        ),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = NavySurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ConfirmationNumber,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "FETCH PNR STATUS FROM RAILWAY API",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGoldLight,
                                letterSpacing = 1.2.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = inputPnr,
                            onValueChange = {
                                if (it.length <= 10) {
                                    inputPnr = it.filter { ch -> ch.isDigit() }
                                }
                            },
                            label = { Text("10-Digit PNR Number") },
                            placeholder = { Text("e.g., 2456789012") },
                            leadingIcon = {
                                Icon(Icons.Default.Train, contentDescription = null, tint = ChampagneGold)
                            },
                            trailingIcon = {
                                if (inputPnr.isNotBlank()) {
                                    IconButton(onClick = { inputPnr = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = {
                                keyboardController?.hide()
                                if (inputPnr.length == 10) {
                                    viewModel.fetchAndSavePnr(inputPnr)
                                }
                            }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pnr_number_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampagneGold,
                                focusedLabelColor = ChampagneGold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                keyboardController?.hide()
                                viewModel.fetchAndSavePnr(inputPnr)
                            },
                            enabled = inputPnr.length == 10 && !isFetching,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = NavyDark
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("fetch_pnr_button")
                        ) {
                            if (isFetching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = NavyDark,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Connecting to Railway API...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Fetch PNR & Add to Table", fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Quick Sample Buttons
                        Text(
                            text = "Quick Try Sample PNRs:",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SamplePnrPill(
                                label = "Rajdhani (2456789012)",
                                onClick = {
                                    inputPnr = "2456789012"
                                    viewModel.fetchAndSavePnr("2456789012")
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SamplePnrPill(
                                label = "Vande Bharat (8374659102)",
                                onClick = {
                                    inputPnr = "8374659102"
                                    viewModel.fetchAndSavePnr("8374659102")
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Notification banners
            item {
                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CrimsonLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = CrimsonUnpaid,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = successMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldPaid.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, EmeraldPaid.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPaid, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = successMessage ?: "",
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Table Controls & Date Sorting Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "PNR Status Ledger Table",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${pnrList.size} tickets in database",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGoldLight
                        )
                    }

                    // Date Sorting Controls
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(
                            selected = isDateSortAscending,
                            onClick = { viewModel.setDateSort(true) },
                            label = {
                                Text(
                                    text = "Date 🔼 (Earliest)",
                                    fontSize = 11.sp,
                                    fontWeight = if (isDateSortAscending) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = NavyDark,
                                containerColor = NavySurfaceLight,
                                labelColor = Color.White
                            ),
                            modifier = Modifier.testTag("sort_date_asc")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        FilterChip(
                            selected = !isDateSortAscending,
                            onClick = { viewModel.setDateSort(false) },
                            label = {
                                Text(
                                    text = "Date 🔽 (Latest)",
                                    fontSize = 11.sp,
                                    fontWeight = if (!isDateSortAscending) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = NavyDark,
                                containerColor = NavySurfaceLight,
                                labelColor = Color.White
                            ),
                            modifier = Modifier.testTag("sort_date_desc")
                        )
                    }
                }
            }

            // Search filter within table
            if (pnrList.isNotEmpty() || searchFilter.isNotBlank()) {
                item {
                    OutlinedTextField(
                        value = searchFilter,
                        onValueChange = { viewModel.setSearchFilter(it) },
                        placeholder = { Text("Filter table by PNR, Train, Station, Date...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = ChampagneGoldLight)
                        },
                        trailingIcon = {
                            if (searchFilter.isNotBlank()) {
                                IconButton(onClick = { viewModel.setSearchFilter("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pnr_table_search"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }
            }

            // PNR Table View
            item {
                if (pnrList.isEmpty()) {
                    EmptyPnrStateCard(onSampleClick = {
                        viewModel.fetchAndSavePnr("2456789012")
                    })
                } else {
                    PnrTableView(
                        pnrList = pnrList,
                        isDateSortAscending = isDateSortAscending,
                        onToggleSort = { viewModel.toggleDateSort() },
                        onSelectRecord = { selectedRecordForDetail = it },
                        onRefreshRecord = { viewModel.refreshPnr(it) },
                        onDeleteRecord = { recordToDelete = it }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // Detail Modal Dialog
    if (selectedRecordForDetail != null) {
        PnrDetailDialog(
            record = selectedRecordForDetail!!,
            onDismiss = { selectedRecordForDetail = null },
            onRefresh = {
                viewModel.refreshPnr(selectedRecordForDetail!!)
                selectedRecordForDetail = null
            }
        )
    }

    // Delete Confirmation Dialog
    if (recordToDelete != null) {
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = { Text("Delete PNR Record") },
            text = {
                Text("Are you sure you want to remove PNR ${recordToDelete!!.pnrNumber} (${recordToDelete!!.trainName}) from the table?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePnr(recordToDelete!!)
                        recordToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Cancel")
                }
            },
            containerColor = NavySurface,
            textContentColor = Color.White,
            titleContentColor = Color.White
        )
    }
}

@Composable
private fun SamplePnrPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = NavySurfaceLight,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ChampagneGoldLight,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun PnrTableView(
    pnrList: List<PnrRecord>,
    isDateSortAscending: Boolean,
    onToggleSort: () -> Unit,
    onSelectRecord: (PnrRecord) -> Unit,
    onRefreshRecord: (PnrRecord) -> Unit,
    onDeleteRecord: (PnrRecord) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
        ) {
            // Table Header Row
            Row(
                modifier = Modifier
                    .background(NavyDark)
                    .padding(vertical = 12.dp, horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Date Column with Interactive Sort Header
                Row(
                    modifier = Modifier
                        .width(130.dp)
                        .clickable(onClick = onToggleSort),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "JOURNEY DATE",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isDateSortAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = "Sort direction",
                        tint = ChampagneGold,
                        modifier = Modifier.size(14.dp)
                    )
                }

                TableHeaderCell(text = "PNR NUMBER", width = 120.dp)
                TableHeaderCell(text = "TRAIN", width = 160.dp)
                TableHeaderCell(text = "ROUTE (FROM → TO)", width = 180.dp)
                TableHeaderCell(text = "STATUS", width = 110.dp)
                TableHeaderCell(text = "CLASS", width = 70.dp)
                TableHeaderCell(text = "CHARTING", width = 120.dp)
                TableHeaderCell(text = "ACTIONS", width = 100.dp)
            }

            HorizontalDivider(color = ChampagneGold.copy(alpha = 0.3f), thickness = 1.dp)

            // Table Data Rows
            pnrList.forEachIndexed { index, record ->
                val rowBackground = if (index % 2 == 0) NavySurface else NavySurfaceLight.copy(alpha = 0.6f)

                Row(
                    modifier = Modifier
                        .background(rowBackground)
                        .clickable { onSelectRecord(record) }
                        .padding(vertical = 12.dp, horizontal = 14.dp)
                        .testTag("pnr_row_${record.pnrNumber}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Date
                    Text(
                        text = record.journeyDate,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.width(130.dp)
                    )

                    // PNR
                    Text(
                        text = record.pnrNumber,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ChampagneGoldLight,
                        modifier = Modifier.width(120.dp)
                    )

                    // Train
                    Column(modifier = Modifier.width(160.dp)) {
                        Text(
                            text = "${record.trainNumber} - ${record.trainName}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Route
                    Column(modifier = Modifier.width(180.dp)) {
                        Text(
                            text = "${record.fromStation} →",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = record.toStation,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    // Status Badge
                    Box(modifier = Modifier.width(110.dp)) {
                        PnrStatusBadge(status = record.currentStatus)
                    }

                    // Class
                    Text(
                        text = record.travelClass,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.width(70.dp)
                    )

                    // Chart Status
                    Text(
                        text = record.chartStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (record.chartStatus == "Chart Prepared") EmeraldPaid else Color.White.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.width(120.dp)
                    )

                    // Actions
                    Row(
                        modifier = Modifier.width(100.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { onRefreshRecord(record) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = { onDeleteRecord(record) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonUnpaid, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
            }
        }
    }
}

@Composable
private fun TableHeaderCell(
    text: String,
    width: androidx.compose.ui.unit.Dp
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = ChampagneGold,
        modifier = Modifier.width(width)
    )
}

@Composable
fun PnrStatusBadge(status: String) {
    val (bgColor, textColor) = when {
        status.startsWith("CNF", ignoreCase = true) -> Pair(EmeraldPaid.copy(alpha = 0.18f), EmeraldPaid)
        status.startsWith("RAC", ignoreCase = true) -> Pair(ChampagneGold.copy(alpha = 0.2f), ChampagneGoldLight)
        else -> Pair(CrimsonLight, CrimsonUnpaid)
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.4f))
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun EmptyPnrStateCard(onSampleClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NavySurface,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = ChampagneGold.copy(alpha = 0.15f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Train,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "No PNR Records in Table Yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Enter any 10-digit Indian Railway PNR above to fetch live status using the free railway API and list it in this sortable table.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            Button(
                onClick = onSampleClick,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = NavyDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Fetch Sample PNR: 2456789012", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PnrDetailDialog(
    record: PnrRecord,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Train, contentDescription = null, tint = ChampagneGold)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("PNR: ${record.pnrNumber}", fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${record.trainNumber} - ${record.trainName}", style = MaterialTheme.typography.bodySmall, color = ChampagneGoldLight)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalDivider(color = ChampagneGold.copy(alpha = 0.2f))

                DetailItemRow(label = "Date of Journey", value = record.journeyDate)
                DetailItemRow(label = "From Station", value = record.fromStation)
                DetailItemRow(label = "To Station", value = record.toStation)
                DetailItemRow(label = "Class", value = record.travelClass)
                DetailItemRow(label = "Booking Status", value = record.bookingStatus)
                DetailItemRow(label = "Current Status", value = record.currentStatus)
                DetailItemRow(label = "Chart Status", value = record.chartStatus)
                DetailItemRow(label = "Passenger Count", value = "${record.passengerCount} Passenger(s)")

                HorizontalDivider(color = ChampagneGold.copy(alpha = 0.2f))
                Text(
                    text = "Status verified through Free Railway API Gateway.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = NavyDark)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Re-fetch API Status")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.White)
            }
        },
        containerColor = NavySurface,
        textContentColor = Color.White
    )
}

@Composable
private fun DetailItemRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.White)
    }
}
