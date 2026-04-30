package com.example.tally.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tally.core.viewmodel.ExpenseViewModel
import com.example.tally.data.Category
import com.example.tally.data.ExpenseItem
import java.util.Locale

import com.example.tally.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: ExpenseViewModel? = null,
    onAddClick: () -> Unit = {},
    onEditClick: (ExpenseItem) -> Unit = {}
) {
    val expenses by viewModel?.expenses?.collectAsState() ?: remember { mutableStateOf(emptyList<ExpenseItem>()) }
    val categories by viewModel?.categories?.collectAsState() ?: remember { mutableStateOf(Category.defaultCategories) }
    val totalSpent by viewModel?.totalExpenses?.collectAsState() ?: remember { mutableStateOf(0.0) }
    val todayExpenses by viewModel?.todayExpenses?.collectAsState() ?: remember { mutableStateOf(0.0) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = GreenPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense", modifier = Modifier.size(28.dp))
            }
        },
        containerColor = BgLight
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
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
                                    text = "WELCOME BACK",
                                    fontSize = 10.sp,
                                    color = GreenMid,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = "Tally Dashboard",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(label = "TOTAL SPENT", value = "₱${String.format(Locale.getDefault(), "%,.0f", totalSpent)}", modifier = Modifier.weight(1.2f), isPrimary = true)
                            StatCard(label = "TODAY", value = "₱${String.format(Locale.getDefault(), "%,.0f", todayExpenses)}", modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "RECENT ACTIVITY",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = TextSub,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }

            // Limit display to 7 items and make them non-clickable
            items(expenses.take(7), key = { it.id }) { expense ->
                val categoryObj = categories.find { it.name == expense.category }
                RecentExpenseCard(
                    expense = expense,
                    category = categoryObj
                )
            }
        }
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
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
private fun RecentExpenseCard(
    expense: ExpenseItem,
    category: Category?
) {
    Surface(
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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
