package com.example.tally.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

import com.example.tally.ui.theme.*

data class ExpenseItem(
    val title: String,
    val category: String,
    val amount: Double,
    val date: String,
    val color: Color
)

val sampleExpenses = listOf(
    ExpenseItem("Jollibee Lunch",        "Food",          180.0,  "July 14", Color(0xFFE53935)),
    ExpenseItem("Jeepney Fare",          "Transport",     36.0,   "July 14", Color(0xFFFB8C00)),
    ExpenseItem("Electricity Bill",      "Bills",         1420.0, "July 13", Color(0xFF1E88E5)),
    ExpenseItem("Netflix Subscription",  "Entertainment", 299.0,  "July 12", Color(0xFF8E24AA)),
    ExpenseItem("Groceries",             "Shopping",      850.0,  "July 12", Color(0xFF00897B)),
    ExpenseItem("Medicine",              "Health",        340.0,  "July 11", Color(0xFFD81B60)),
)

@Composable
fun HomeScreen(
    onAddClick: () -> Unit = {},
    onEditClick: () -> Unit = {}
) {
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
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = GreenPrimary.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, GreenPrimary.copy(alpha = 0.5f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("E", color = GreenMid, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(label = "TOTAL BALANCE", value = "₱3,125", modifier = Modifier.weight(1.2f), isPrimary = true)
                            StatCard(label = "TODAY", value = "₱216", modifier = Modifier.weight(1f))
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
                    Text(
                        text = "View All",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                }
            }

            items(sampleExpenses) { expense ->
                ExpenseCard(
                    expense = expense,
                    onEditClick = onEditClick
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
private fun ExpenseCard(
    expense: ExpenseItem,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(expense.color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getCategoryIconHome(expense.category),
                    contentDescription = null,
                    tint = expense.color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(expense.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("${expense.category} • ${expense.date}", fontSize = 11.sp, color = TextSub)
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₱${String.format(Locale.getDefault(), "%,.0f", expense.amount)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Row(modifier = Modifier.padding(top = 4.dp)) {
                    IconButton(onClick = onEditClick, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = TextSub, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

private fun getCategoryIconHome(category: String): ImageVector = when (category) {
    "Food"          -> Icons.Default.Restaurant
    "Transport"     -> Icons.Default.DirectionsBus
    "Bills"         -> Icons.AutoMirrored.Filled.ReceiptLong
    "Entertainment" -> Icons.Default.ConfirmationNumber
    "Shopping"      -> Icons.Default.LocalMall
    "Health"        -> Icons.Default.MedicalServices
    else            -> Icons.Default.Category
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}