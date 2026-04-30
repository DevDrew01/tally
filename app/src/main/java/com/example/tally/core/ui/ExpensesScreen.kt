package com.example.tally.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tally.core.viewmodel.ExpenseViewModel
import com.example.tally.data.Category
import com.example.tally.data.ExpenseItem
import com.example.tally.ui.theme.*
import java.util.Locale

@Composable
fun ExpensesScreen(
    viewModel: ExpenseViewModel? = null,
    onAddClick: () -> Unit = {},
    onEditClick: (ExpenseItem) -> Unit = {}
) {
    val expenses by viewModel?.expenses?.collectAsState() ?: remember { mutableStateOf(emptyList()) }
    val categories by viewModel?.categories?.collectAsState() ?: remember { mutableStateOf(Category.defaultCategories) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

    val filteredExpenses = if (selectedCategory == null) {
        expenses
    } else {
        expenses.filter { it.category == selectedCategory }
    }

    val totalForSelection = filteredExpenses.sumOf { it.amount }

    Scaffold(
        containerColor = BgLight
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // Header with the "Box" design and StatCard copied from Home
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = DarkBg,
                            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 32.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "EXPENSES",
                                    fontSize = 10.sp,
                                    color = GreenMid,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = if (selectedCategory == null) "Transaction History" else "$selectedCategory Records",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            IconButton(
                                onClick = { showAddCategoryDialog = true },
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(Color.White.copy(0.1f), RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Default.PostAdd, contentDescription = "Add Category", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Stat Card exactly like HomeScreen design
                        StatCard(
                            label = if (selectedCategory == null) "TOTAL OVERALL" else "TOTAL FOR ${selectedCategory?.uppercase()}",
                            value = "₱${String.format(Locale.getDefault(), "%,.2f", totalForSelection)}",
                            modifier = Modifier.fillMaxWidth(),
                            isPrimary = true
                        )
                    }
                }
            }

            // Category Filter Row
            item {
                LazyRow(
                    modifier = Modifier.padding(vertical = 16.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GreenPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = BorderColor,
                                selectedBorderColor = Color.Transparent,
                                borderWidth = 1.dp,
                                enabled = true,
                                selected = selectedCategory == null
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category.name,
                            onClick = { selectedCategory = category.name },
                            label = { Text(category.name, fontWeight = FontWeight.Bold) },
                            trailingIcon = if (category.isCustom) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Delete",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { categoryToDelete = category },
                                        tint = if (selectedCategory == category.name) Color.White else TextSub
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GreenPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = BorderColor,
                                selectedBorderColor = Color.Transparent,
                                borderWidth = 1.dp,
                                enabled = true,
                                selected = selectedCategory == category.name
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Transaction List
            if (filteredExpenses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Inbox, contentDescription = null, tint = TextSub.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No transactions found", color = TextSub)
                        }
                    }
                }
            } else {
                items(filteredExpenses, key = { it.id }) { expense ->
                    val categoryObj = categories.find { it.name == expense.category }
                    ExpenseItemRow(
                        expense = expense,
                        category = categoryObj,
                        onEditClick = { onEditClick(expense) }
                    )
                }
            }
        }
    }

    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { name ->
                viewModel?.addCategory(
                    Category(
                        name = name,
                        iconName = "Category",
                        colorValue = CatOther.value.toLong(),
                        isCustom = true
                    )
                )
                showAddCategoryDialog = false
            }
        )
    }

    categoryToDelete?.let { category ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Delete Category", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Delete '${category.name}'? Transactions using this category won't be deleted, but the category label will be lost.", color = TextSub) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel?.deleteCategory(category)
                        if (selectedCategory == category.name) {
                            selectedCategory = null
                        }
                        categoryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF87171)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) {
                    Text("Cancel", color = TextSub)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier, isPrimary: Boolean = false) {
    Surface(
        modifier = modifier,
        color = if (isPrimary) GreenPrimary.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (isPrimary) GreenPrimary.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 9.sp, color = if (isPrimary) GreenMid else Color.White.copy(0.6f), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
private fun ExpenseItemRow(
    expense: ExpenseItem,
    category: Category?,
    onEditClick: () -> Unit
) {
    Surface(
        onClick = onEditClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background((category?.color ?: expense.color).copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category?.icon ?: Icons.Default.Category,
                    contentDescription = null,
                    tint = category?.color ?: expense.color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("${expense.category} • ${expense.date}", fontSize = 11.sp, color = TextSub)
            }
            Text(
                text = "₱" + String.format(Locale.getDefault(), "%,.2f", expense.amount),
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun AddCategoryDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var categoryName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Category", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Custom categories allow you to organize your spending your way.", fontSize = 13.sp, color = TextSub, modifier = Modifier.padding(bottom = 16.dp))
                OutlinedTextField(
                    value = categoryName,
                    onValueChange = { categoryName = it },
                    placeholder = { Text("e.g. Business") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = BorderColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        unfocusedContainerColor = BgLight,
                        focusedContainerColor = BgLight
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (categoryName.isNotBlank()) onConfirm(categoryName) },
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Add Category")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSub)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp)
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ExpensesScreenPreview() {
    ExpensesScreen()
}
