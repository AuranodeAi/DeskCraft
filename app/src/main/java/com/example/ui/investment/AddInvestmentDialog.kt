package com.example.ui.investment

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.InvestmentItem
import com.example.ui.components.DatePickerField
import com.example.ui.components.VoiceInputIconButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.NavyDark
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AddInvestmentDialog(
    initialInvestment: InvestmentItem? = null,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        description: String,
        amount: Double,
        createdDate: String,
        dueDate: String,
        dueTimestamp: Long,
        status: String,
        investmentType: String,
        platform: String,
        accountOrFolioNumber: String,
        nomineeName: String,
        notes: String
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val todayCal = remember { Calendar.getInstance() }

    val investmentTypes = listOf(
        "Mutual Fund",
        "Fixed Deposit",
        "Stocks",
        "Gold / SGB",
        "Bonds",
        "Real Estate",
        "PF / PPF",
        "Other"
    )

    var name by remember { mutableStateOf(initialInvestment?.name ?: "") }
    var selectedType by remember { mutableStateOf(initialInvestment?.investmentType ?: "Mutual Fund") }
    var platform by remember { mutableStateOf(initialInvestment?.platform ?: "") }
    var accountOrFolioNumber by remember { mutableStateOf(initialInvestment?.accountOrFolioNumber ?: "") }
    var nomineeName by remember { mutableStateOf(initialInvestment?.nomineeName ?: "") }
    var amountText by remember {
        mutableStateOf(
            initialInvestment?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: ""
        )
    }
    var createdDate by remember {
        mutableStateOf(initialInvestment?.createdDate ?: dateFormat.format(todayCal.time))
    }
    var dueDate by remember {
        val nextYearCal = Calendar.getInstance().apply { add(Calendar.YEAR, 1) }
        mutableStateOf(initialInvestment?.dueDate ?: dateFormat.format(nextYearCal.time))
    }
    var description by remember { mutableStateOf(initialInvestment?.description ?: "") }
    var notes by remember { mutableStateOf(initialInvestment?.notes ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val quickMaturities = remember {
        val cal1 = Calendar.getInstance().apply { add(Calendar.YEAR, 1) }
        val cal3 = Calendar.getInstance().apply { add(Calendar.YEAR, 3) }
        val cal5 = Calendar.getInstance().apply { add(Calendar.YEAR, 5) }
        listOf("1 Year" to dateFormat.format(cal1.time), "3 Years" to dateFormat.format(cal3.time), "5 Years" to dateFormat.format(cal5.time))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialInvestment == null) "Add Investment" else "Edit Investment",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // 1. Investment Type Selector
                Text(
                    text = "Investment Type",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    investmentTypes.forEach { type ->
                        val isSelected = selectedType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedType = type },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = NavyDark
                            ),
                            modifier = Modifier.testTag("type_chip_$type")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2. Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Asset / Scheme Name (e.g. HDFC Bank FD)") },
                    singleLine = true,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak investment name",
                            onResult = { name = it },
                            testTagName = "investment_name_voice_button"
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("investment_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 3. Platform & Folio/Account Number in a Row
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = platform,
                        onValueChange = { platform = it },
                        label = { Text("Platform / Broker") },
                        placeholder = { Text("e.g. Zerodha, Groww") },
                        singleLine = true,
                        trailingIcon = {
                            VoiceInputIconButton(
                                prompt = "Speak platform or broker",
                                onResult = { platform = it },
                                testTagName = "investment_platform_voice_button"
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("investment_platform_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = accountOrFolioNumber,
                        onValueChange = { accountOrFolioNumber = it },
                        label = { Text("A/c / Folio No.") },
                        placeholder = { Text("e.g. 10492817") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("investment_folio_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4. Invested Amount
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Invested Amount ($currencySymbol)") },
                    singleLine = true,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak invested amount",
                            onResult = { amountText = it },
                            numericOnly = true,
                            testTagName = "investment_amount_voice_button"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("investment_amount_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 5. Nominee Name
                OutlinedTextField(
                    value = nomineeName,
                    onValueChange = { nomineeName = it },
                    label = { Text("Nominee Name") },
                    placeholder = { Text("e.g. Priya Sharma (Spouse)") },
                    singleLine = true,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak nominee name",
                            onResult = { nomineeName = it },
                            testTagName = "investment_nominee_voice_button"
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("investment_nominee_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 6. Created Date (Calendar Picker)
                DatePickerField(
                    label = "Created Date (YYYY-MM-DD)",
                    dateIso = createdDate,
                    onDateSelected = { createdDate = it },
                    testTagName = "investment_created_date_picker"
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 7. Maturity / Due Date (Quick chips + Calendar Picker)
                Text(
                    text = "Maturity / Due Date",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickMaturities.forEach { (label, dateVal) ->
                        val isSelected = dueDate == dateVal
                        FilterChip(
                            selected = isSelected,
                            onClick = { dueDate = dateVal },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = NavyDark
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                DatePickerField(
                    label = "Select Maturity / Due Date (YYYY-MM-DD)",
                    dateIso = dueDate,
                    onDateSelected = { dueDate = it },
                    testTagName = "investment_due_date_picker"
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 8. Description & Notes
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Returns (Optional)") },
                    placeholder = { Text("e.g. 7.5% annual interest compounding") },
                    maxLines = 2,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak investment description",
                            onResult = { spoken ->
                                description = if (description.isBlank()) spoken else "$description $spoken"
                            },
                            testTagName = "investment_description_voice_button"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Special Instructions (Optional)") },
                    placeholder = { Text("e.g. Principal will auto-credit to bank account") },
                    maxLines = 2,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak investment notes",
                            onResult = { spoken ->
                                notes = if (notes.isBlank()) spoken else "$notes $spoken"
                            },
                            testTagName = "investment_notes_voice_button"
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("investment_notes_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    val amtVal = amountText.toDoubleOrNull()
                    if (cleanName.isEmpty()) {
                        errorMessage = "Please enter an investment name."
                        return@Button
                    }
                    if (amtVal == null || amtVal <= 0) {
                        errorMessage = "Please enter a valid amount."
                        return@Button
                    }

                    val dueTimestamp = try {
                        val parsed = dateFormat.parse(dueDate.trim())
                        parsed?.time ?: System.currentTimeMillis()
                    } catch (e: Exception) {
                        System.currentTimeMillis()
                    }

                    val now = System.currentTimeMillis()
                    val thirtyDays = 30L * 24 * 60 * 60 * 1000
                    val computedStatus = when {
                        dueTimestamp in 1 until now -> "Matured"
                        dueTimestamp in now until (now + thirtyDays) -> "Due Soon"
                        else -> "Active"
                    }

                    onConfirm(
                        cleanName,
                        description.trim(),
                        amtVal,
                        createdDate.trim(),
                        dueDate.trim(),
                        dueTimestamp,
                        computedStatus,
                        selectedType.trim(),
                        platform.trim(),
                        accountOrFolioNumber.trim(),
                        nomineeName.trim(),
                        notes.trim()
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = NavyDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_investment_button")
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onDelete != null) {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Delete")
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
