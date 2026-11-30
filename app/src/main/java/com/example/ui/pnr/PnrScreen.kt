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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ui.components.VoiceInputIconButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonUnpaid
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceLight
import kotlin.math.ceil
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

    var currentPage by remember { mutableIntStateOf(1) }
    val pageSize = 10
    val totalRecords = pnrList.size
    val totalPages = maxOf(1, ceil(totalRecords.toDouble() / pageSize).toInt())

    LaunchedEffect(totalRecords) {
        if (currentPage > totalPages) {
            currentPage = totalPages
        }
        if (currentPage < 1) {
            currentPage = 1
        }
    }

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
                                text = "PNR Status",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Live Railway Verification & Table",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGoldLight
                            )
                        }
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    VoiceInputIconButton(
                                        prompt = "Speak 10-digit PNR number",
                                        onResult = { digits ->
                                            inputPnr = digits.filter { it.isDigit() }.take(10)
                                        },
                                        numericOnly = true,
                                        testTagName = "pnr_number_voice_button"
                                    )
                                    if (inputPnr.isNotBlank()) {
                                        IconButton(onClick = { inputPnr = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                                        }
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

            // Table Header Bar (Renamed to PNR Status, manual date button removed)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "PNR Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Total PNR Records: ${pnrList.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGoldLight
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VoiceInputIconButton(
                                    prompt = "Speak PNR, train, or station to filter",
                                    onResult = { viewModel.setSearchFilter(it) },
                                    testTagName = "pnr_search_voice_button"
                                )
                                if (searchFilter.isNotBlank()) {
                                    IconButton(onClick = { viewModel.setSearchFilter("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                                    }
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

            // PNR Table View with Pagination (10 per page)
            item {
                if (pnrList.isEmpty()) {
                    EmptyPnrStateCard()
                } else {
                    PnrTableView(
                        pnrList = pnrList,
                        currentPage = currentPage,
                        totalPages = totalPages,
                        totalRecords = totalRecords,
                        pageSize = pageSize,
                        onPrevPage = { if (currentPage > 1) currentPage-- },
                        onNextPage = { if (currentPage < totalPages) currentPage++ },
                        isDateSortAscending = isDateSortAscending,
                        onToggleSort = { viewModel.cycleDateSort() },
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
private fun PnrTableView(
    pnrList: List<PnrRecord>,
    currentPage: Int,
    totalPages: Int,
    totalRecords: Int,
    pageSize: Int,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    isDateSortAscending: Boolean,
    onToggleSort: () -> Unit,
    onSelectRecord: (PnrRecord) -> Unit,
    onRefreshRecord: (PnrRecord) -> Unit,
    onDeleteRecord: (PnrRecord) -> Unit
) {
    val pageRecords = remember(pnrList, currentPage, pageSize) {
        pnrList.drop((currentPage - 1) * pageSize).take(pageSize)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface)
    ) {
        val scrollState = rememberScrollState()

        Column(modifier = Modifier.fillMaxWidth()) {
            // Horizontal scroll container for the 6 exact columns
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
            ) {
                // Table Header Row: PNR, Date of Journey, Train, Boarding From - To, Status, Action
                Row(
                    modifier = Modifier
                        .background(NavyDark)
                        .padding(vertical = 12.dp, horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Column 1: PNR
                    TableHeaderCell(text = "PNR", width = 115.dp)

                    // Column 2: Date of Journey (with 3-state sorting indicator)
                    Row(
                        modifier = Modifier
                            .width(140.dp)
                            .clickable(onClick = onToggleSort)
                            .testTag("sort_date_header"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Date of Journey",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (isDateSortAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = if (isDateSortAscending) "Sorted Oldest to Latest" else "Sorted Latest to Oldest",
                            tint = ChampagneGold,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // Column 3: Train
                    TableHeaderCell(text = "Train", width = 160.dp)

                    // Column 4: Boarding From - To
                    TableHeaderCell(text = "Boarding From - To", width = 175.dp)

                    // Column 5: Status
                    TableHeaderCell(text = "Status", width = 100.dp)

                    // Column 6: Action
                    TableHeaderCell(text = "Action", width = 90.dp)
                }

                HorizontalDivider(color = ChampagneGold.copy(alpha = 0.3f), thickness = 1.dp)

                // Table Data Rows
                pageRecords.forEachIndexed { index, record ->
                    val rowBackground = if (index % 2 == 0) NavySurface else NavySurfaceLight.copy(alpha = 0.55f)

                    Row(
                        modifier = Modifier
                            .background(rowBackground)
                            .clickable { onSelectRecord(record) }
                            .padding(vertical = 12.dp, horizontal = 14.dp)
                            .testTag("pnr_row_${record.pnrNumber}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. PNR
                        Text(
                            text = record.pnrNumber,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ChampagneGoldLight,
                            modifier = Modifier.width(115.dp)
                        )

                        // 2. Date of Journey
                        Text(
                            text = record.journeyDate,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.width(140.dp)
                        )

                        // 3. Train
                        Column(modifier = Modifier.width(160.dp)) {
                            Text(
                                text = record.trainNumber,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGold
                            )
                            Text(
                                text = record.trainName,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }

                        // 4. Boarding From - To
                        Column(modifier = Modifier.width(175.dp)) {
                            Text(
                                text = "${record.fromStation} →",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.95f)
                            )
                            Text(
                                text = record.toStation,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }

                        // 5. Status
                        Box(modifier = Modifier.width(100.dp)) {
                            PnrStatusBadge(status = record.currentStatus)
                        }

                        // 6. Action
                        Row(
                            modifier = Modifier.width(90.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = { onRefreshRecord(record) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("refresh_pnr_${record.pnrNumber}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh PNR",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = { onDeleteRecord(record) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("delete_pnr_${record.pnrNumber}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete PNR",
                                    tint = CrimsonUnpaid,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                }
            }

            // Pagination Controls: 10 PNR Records Per Page
            HorizontalDivider(color = ChampagneGold.copy(alpha = 0.25f), thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total PNR Records: $totalRecords",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChampagneGoldLight,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onPrevPage,
                        enabled = currentPage > 1,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ChampagneGoldLight,
                            disabledContentColor = Color.White.copy(alpha = 0.3f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (currentPage > 1) ChampagneGold.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("pnr_prev_page")
                    ) {
                        Text("Previous", style = MaterialTheme.typography.labelSmall)
                    }

                    Text(
                        text = "Page $currentPage of $totalPages",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    OutlinedButton(
                        onClick = onNextPage,
                        enabled = currentPage < totalPages,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ChampagneGoldLight,
                            disabledContentColor = Color.White.copy(alpha = 0.3f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (currentPage < totalPages) ChampagneGold.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("pnr_next_page")
                    ) {
                        Text("Next", style = MaterialTheme.typography.labelSmall)
                    }
                }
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
private fun EmptyPnrStateCard() {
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
                text = "Enter any 10-digit Indian Railway PNR number in the field above to fetch live status and display it in this table.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp)
            )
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
