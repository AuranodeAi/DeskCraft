package com.example.ui.budget

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ExpenseItem
import com.example.ui.components.VoiceInputIconButton
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldPaid
import com.example.ui.theme.NavyDark

@Composable
fun AddExpenseDialog(
    initialExpense: ExpenseItem? = null,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: String, amount: Double, isPaid: Boolean, notes: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(initialExpense?.name ?: "") }
    var amountText by remember { mutableStateOf(initialExpense?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "") }
    val categories = listOf("Housing", "Food", "Transport", "Bills", "Lifestyle", "Savings", "Other")
    var selectedCategory by remember { mutableStateOf(initialExpense?.category ?: "Housing") }
    var isPaid by remember { mutableStateOf(initialExpense?.isPaid ?: false) }
    var notes by remember { mutableStateOf(initialExpense?.notes ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialExpense == null) "Add Expense" else "Edit Expense",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Expense Title (e.g. RENT (UPI))") },
                    singleLine = true,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak expense title",
                            onResult = { name = it },
                            testTagName = "expense_name_voice_button"
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount ($currencySymbol)") },
                    singleLine = true,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak expense amount",
                            onResult = { amountText = it },
                            numericOnly = true,
                            testTagName = "expense_amount_voice_button"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_amount_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        focusedLabelColor = ChampagneGold
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = NavyDark
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isPaid,
                        onCheckedChange = { isPaid = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = EmeraldPaid
                        ),
                        modifier = Modifier.testTag("expense_paid_checkbox")
                    )
                    Text(
                        text = if (isPaid) "Marked as Paid" else "Unpaid (Pending)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isPaid) FontWeight.Bold else FontWeight.Normal,
                        color = if (isPaid) EmeraldPaid else MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / UPI Ref / Account (Optional)") },
                    maxLines = 2,
                    trailingIcon = {
                        VoiceInputIconButton(
                            prompt = "Speak expense notes",
                            onResult = { spoken ->
                                notes = if (notes.isBlank()) spoken else "$notes $spoken"
                            },
                            testTagName = "expense_notes_voice_button"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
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
                    val amountVal = amountText.toDoubleOrNull()
                    if (cleanName.isEmpty()) {
                        errorMessage = "Please enter an expense name."
                        return@Button
                    }
                    if (amountVal == null || amountVal < 0) {
                        errorMessage = "Please enter a valid amount."
                        return@Button
                    }
                    onConfirm(cleanName, selectedCategory, amountVal, isPaid, notes.trim())
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = NavyDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_expense_button")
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("delete_expense_button")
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
