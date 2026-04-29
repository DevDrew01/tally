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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.tally.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpense(
    isEditing: Boolean = false,
    onBackClick: () -> Unit = {},
    onSaveClick: () -> Unit = {}
) {
    var title    by remember { mutableStateOf(if (isEditing) "Jollibee Lunch" else "") }
    var amount   by remember { mutableStateOf(if (isEditing) "180.00" else "") }
    var note     by remember { mutableStateOf("") }
    var date     by remember { mutableStateOf("July 14, 2025") }
    var selected by remember { mutableStateOf("Food") }

    val categories = listOf("Food", "Transport", "Bills", "Entertainment", "Shopping", "Health", "Others")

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
                        text = if (isEditing) "Update Record" else "New Expense",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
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
                        onValueChange = { amount = it },
                        prefix = { Text("₱", color = GreenPrimary, fontWeight = FontWeight.Bold, fontSize = 24.sp) },
                        placeholder = { Text("0.00", color = TextSub.copy(alpha = 0.3f), fontSize = 24.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = GreenPrimary,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            fontSize = 32.sp
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            FormLabelItem("EXPENSE TITLE")
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("e.g. Weekly Groceries", color = TextSub) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenPrimary,
                    unfocusedBorderColor = BorderColor,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            FormLabelItem("CATEGORY")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(categories) { cat ->
                    CategoryChipItem(label = cat, isSelected = selected == cat, onClick = { selected = cat })
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            FormLabelItem("DATE")
            Surface(
                onClick = { /* Picker */ },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, BorderColor)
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
                onValueChange = { note = it },
                placeholder = { Text("Add more details...", color = TextSub) },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GreenPrimary,
                    unfocusedBorderColor = BorderColor,
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onSaveClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
            ) {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("CONFIRM ENTRY", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun CategoryChipItem(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val chipColor = when(label) {
        "Food" -> CatFood
        "Transport" -> CatTransport
        "Bills" -> CatBills
        "Health" -> CatHealth
        "Shopping" -> CatShopping
        else -> CatOther
    }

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
                imageVector = getCategoryIconItem(label),
                contentDescription = null,
                tint = if (isSelected) Color.White else chipColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else TextPrimary)
        }
    }
}

private fun getCategoryIconItem(category: String): ImageVector = when (category) {
    "Food" -> Icons.Default.Restaurant
    "Transport" -> Icons.Default.DirectionsBus
    "Bills" -> Icons.AutoMirrored.Filled.ReceiptLong
    "Entertainment" -> Icons.Default.ConfirmationNumber
    "Shopping" -> Icons.Default.LocalMall
    "Health" -> Icons.Default.MedicalServices
    else -> Icons.Default.Category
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