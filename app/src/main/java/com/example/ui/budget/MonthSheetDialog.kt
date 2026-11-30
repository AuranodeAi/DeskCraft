package com.example.ui.budget

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.ui.components.VoiceInputIconButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.NavyDark
import java.util.Calendar

@Composable
fun MonthSheetDialog(
    currencySymbol: String,
    defaultTargetBudget: Double = 150000.0,
    onDismiss: () -> Unit,
    onConfirm: (name: String, year: Int, month: Int, targetBudget: Double) -> Unit
) {
    val currentCal = remember { Calendar.getInstance() }
    val currentYear = currentCal.get(Calendar.YEAR)
    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val defaultMonthIdx = currentCal.get(Calendar.MONTH)

    val formattedDefaultBudget = remember(defaultTargetBudget) {
        if (defaultTargetBudget % 1.0 == 0.0) {
            defaultTargetBudget.toLong().toString()
        } else {
            defaultTargetBudget.toString()
        }
    }

    var selectedMonthName by remember { mutableStateOf(monthNames[defaultMonthIdx]) }
    var selectedYear by remember { mutableStateOf(currentYear.toString()) }
    var targetBudgetText by remember { mutableStateOf(formattedDefaultBudget) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "New Monthly Sheet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "A new sheet automatically loads your saved default budget template and target limit without altering past months.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = selectedMonthName,
                    onValueChange = { selectedMonthName = it },
                    label = { Text("Month Name") },
                    singleLine = true,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak month name",
                            onResult = { selectedMonthName = it },
                            testTagName = "month_name_voice_button"
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("month_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedYear,
                        onValueChange = { selectedYear = it },
                        label = { Text("Year") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("year_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold
                        )
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    OutlinedTextField(
                        value = targetBudgetText,
                        onValueChange = { targetBudgetText = it },
                        label = { Text("Budget Limit ($currencySymbol)") },
                        singleLine = true,
                        trailingIcon = {
                            VoiceInputIconButton(
                                prompt = "Speak monthly budget limit",
                                onResult = { targetBudgetText = it },
                                numericOnly = true,
                                testTagName = "target_budget_voice_button"
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("target_budget_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            focusedLabelColor = ChampagneGold
                        )
                    )
                }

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
                    val cleanMonth = selectedMonthName.trim()
                    val yearInt = selectedYear.toIntOrNull()
                    val budgetDbl = targetBudgetText.toDoubleOrNull() ?: 0.0

                    if (cleanMonth.isEmpty()) {
                        errorMessage = "Please enter a valid month name."
                        return@Button
                    }
                    if (yearInt == null || yearInt < 2000 || yearInt > 2100) {
                        errorMessage = "Please enter a valid 4-digit year."
                        return@Button
                    }

                    val sheetFullName = "$cleanMonth $yearInt"
                    val monthNumber = (monthNames.indexOfFirst { it.equals(cleanMonth, ignoreCase = true) } + 1).let {
                        if (it > 0) it else 1
                    }

                    onConfirm(sheetFullName, yearInt, monthNumber, budgetDbl)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = NavyDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("confirm_create_sheet_button")
            ) {
                Text("Create Sheet", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}
