package com.example.tally.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tally.core.viewmodel.ExpenseViewModel
import com.example.tally.data.Category
import com.example.tally.data.ExpenseItem

import com.example.tally.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpense(
    viewModel: ExpenseViewModel? = null,
    isEditing: Boolean = false,
    existingExpense: ExpenseItem? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: () -> Unit = {}
) {
    val categories by viewModel?.categories?.collectAsState() ?: remember { mutableStateOf(Category.defaultCategories) }
    
    var title    by remember { mutableStateOf(existingExpense?.title ?: "") }
    var amount   by remember { mutableStateOf(existingExpense?.amount?.let { if(it == 0.0) "" else it.toString() } ?: "") }
    var note     by remember { mutableStateOf(existingExpense?.note ?: "") }
    var date     by remember { mutableStateOf(existingExpense?.date ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var selected by remember { mutableStateOf(existingExpense?.category ?: "Food") }

    var isViewOnly by remember { mutableStateOf(isEditing) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if (showDatePicker && !isViewOnly) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))
                    }
                    showDatePicker = false
                }) {
                    Text("OK", color = GreenPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextSub)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete Record", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this record? This action cannot be undone.", color = TextSub) },
            confirmButton = {
                Button(
                    onClick = {
                        existingExpense?.let { viewModel?.deleteExpense(it) }
                        showDeleteConfirmation = false
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF87171)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel", color = TextSub)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = DarkBg,
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onBackClick,
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("TALLY", fontSize = 10.sp, fontWeight = FontWeight.Black, color = GreenMid, letterSpacing = 1.5.sp)
                        Text(
                            text = if (isViewOnly) "Expense Detail" else if (isEditing) "Update Record" else "New Expense",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                if (isEditing) {
                    Row {
                        IconButton(
                            onClick = { isViewOnly = !isViewOnly },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = if (isViewOnly) Icons.Outlined.Edit else Icons.Default.Close,
                                contentDescription = "Edit",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { showDeleteConfirmation = true },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(24.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    FormLabelItem("AMOUNT TO TALLY")
                    TextField(
                        value = amount,
                        onValueChange = { if (!isViewOnly) amount = it },
                        readOnly = isViewOnly,
                        prefix = { Text("₱", color = GreenPrimary, fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                        placeholder = { Text("0.00", color = TextSub.copy(alpha = 0.3f), fontSize = 24.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = if (isViewOnly) Color.Transparent else GreenPrimary,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            disabledTextColor = TextPrimary,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            fontSize = 32.sp
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        enabled = !isViewOnly
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            FormLabelItem("EXPENSE TITLE")
            OutlinedTextField(
                value = title,
                onValueChange = { if (!isViewOnly) title = it },
                readOnly = isViewOnly,
                placeholder = { Text("e.g. Weekly Groceries", color = TextSub) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenPrimary,
                    unfocusedBorderColor = BorderColor,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    disabledTextColor = TextPrimary,
                    disabledBorderColor = BorderColor,
                    disabledContainerColor = Color.White
                ),
                enabled = !isViewOnly
            )

            Spacer(modifier = Modifier.height(24.dp))

            FormLabelItem("CATEGORY")
            if (isViewOnly) {
                val cat = categories.find { it.name == selected }
                cat?.let { CategoryChipItem(category = it, isSelected = true, onClick = {}) }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(categories) { cat ->
                        CategoryChipItem(category = cat, isSelected = selected == cat.name, onClick = { selected = cat.name })
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            FormLabelItem("DATE")
            Surface(
                onClick = { if (!isViewOnly) showDatePicker = true },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, BorderColor),
                enabled = !isViewOnly
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(date, fontSize = 13.sp, color = TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            FormLabelItem("NOTES (OPTIONAL)")
            OutlinedTextField(
                value = note,
                onValueChange = { if (!isViewOnly) note = it },
                readOnly = isViewOnly,
                placeholder = { Text("Add more details...", color = TextSub) },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(16.dp),
                textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenPrimary,
                    unfocusedBorderColor = BorderColor,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    disabledTextColor = TextPrimary,
                    disabledBorderColor = BorderColor,
                    disabledContainerColor = Color.White
                ),
                enabled = !isViewOnly
            )

            if (!isViewOnly) {
                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val amountValue = amount.toDoubleOrNull() ?: 0.0
                        val selectedCategoryObj = categories.find { it.name == selected }
                        val categoryColor = selectedCategoryObj?.color ?: CatOther

                        val expense = ExpenseItem(
                            id = existingExpense?.id ?: 0,
                            title = title,
                            category = selected,
                            amount = amountValue,
                            date = date,
                            note = note,
                            colorValue = categoryColor.value.toLong()
                        )
                        viewModel?.addExpense(expense)
                        onSaveClick()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                ) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isEditing) "UPDATE RECORD" else "CONFIRM ENTRY",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChipItem(category: Category, isSelected: Boolean, onClick: () -> Unit) {
    val chipColor = category.color

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) chipColor else Color.White,
        border = BorderStroke(1.dp, if (isSelected) chipColor else BorderColor),
        modifier = Modifier.height(44.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else chipColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(category.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else TextPrimary)
        }
    }
}

@Composable
private fun FormLabelItem(text: String) {
    Text(text, fontSize = 10.sp, fontWeight = FontWeight.Black, color = TextSub, letterSpacing = 1.2.sp, modifier = Modifier.padding(bottom = 8.dp))
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddExpenseScreenPreview() = AddExpense(isEditing = false)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditExpenseScreenPreview() = AddExpense(isEditing = true)
