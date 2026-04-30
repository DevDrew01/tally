package com.example.tally.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tally.core.viewmodel.ExpenseViewModel
import com.example.tally.data.Category as CategoryEntity
import com.example.tally.data.ExpenseItem
import java.util.Locale

import com.example.tally.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar

data class CategorySummary(
    val label: String,
    val icon: ImageVector,
    val amount: Double,
    val percent: Int,
    val color: Color
)

@Composable
fun SummaryScreen(viewModel: ExpenseViewModel? = null) {
    val expenses by viewModel?.expenses?.collectAsState() ?: remember { mutableStateOf(emptyList<ExpenseItem>()) }
    val categories by viewModel?.categories?.collectAsState() ?: remember { mutableStateOf(CategoryEntity.defaultCategories) }

    val currentMonth = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Calendar.getInstance().time)
    val currentMonthPrefix = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Calendar.getInstance().time)
    
    val monthlyExpenses = expenses.filter { it.date.startsWith(currentMonthPrefix) }
    val totalSpent = monthlyExpenses.sumOf { it.amount }

    val categorySummaries = monthlyExpenses
        .groupBy { it.category }
        .map { (catName, items) ->
            val catTotal = items.sumOf { it.amount }
            val catObj = categories.find { it.name == catName }
            CategorySummary(
                label = catName,
                icon = catObj?.icon ?: Icons.Default.Category,
                amount = catTotal,
                percent = if (totalSpent > 0) ((catTotal / totalSpent) * 100).toInt() else 0,
                color = catObj?.color ?: CatOther
            )
        }.sortedByDescending { it.amount }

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
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SPENDING SUMMARY",
                            fontSize = 10.sp,
                            color = GreenMid,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "This Month",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Consistent StatCard look
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = GreenPrimary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, GreenPrimary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TOTAL SPENT", fontSize = 9.sp, color = GreenMid, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₱${String.format(Locale.getDefault(), "%,.2f", totalSpent)}",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${monthlyExpenses.size} records", fontSize = 11.sp, color = Color.White.copy(0.6f))
                            Text(currentMonth, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GreenMid)
                        }
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Spacer(modifier = Modifier.height(4.dp))

            if (categorySummaries.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Category Breakdown", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp))) {
                            categorySummaries.forEach { cat ->
                                Box(modifier = Modifier.weight(if (cat.percent > 0) cat.percent.toFloat() else 0.01f).fillMaxHeight().background(cat.color))
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        categorySummaries.forEach { cat ->
                            CategoryRowItem(cat = cat)
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("No expenses recorded this month", color = TextSub)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (categorySummaries.isNotEmpty()) {
                Text("HIGHLIGHTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSub, modifier = Modifier.padding(bottom = 8.dp))

                val highestSpend = monthlyExpenses.maxByOrNull { it.amount }
                val avgSpend = if (monthlyExpenses.isNotEmpty()) totalSpent / monthlyExpenses.size else 0.0

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCardItem(label = "HIGHEST SPEND", value = "₱${String.format(Locale.getDefault(), "%,.0f", highestSpend?.amount ?: 0.0)}", sub = highestSpend?.title ?: "N/A", valueColor = Color(0xFFE53935), modifier = Modifier.weight(1f))
                    KpiCardItem(label = "AVG PER ENTRY", value = "₱${String.format(Locale.getDefault(), "%,.0f", avgSpend)}", sub = "per expense", valueColor = Color(0xFF1E88E5), modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(10.dp))

                val topCategory = categorySummaries.firstOrNull()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCardItem(label = "CATEGORIES", value = "${categorySummaries.size}", sub = "active", valueColor = Color(0xFF8E24AA), modifier = Modifier.weight(1f))
                    KpiCardItem(label = "MOST SPENT", value = topCategory?.label ?: "N/A", sub = "${topCategory?.percent ?: 0}% of total", valueColor = Color(0xFFFB8C00), modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun CategoryRowItem(cat: CategorySummary) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(cat.color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(cat.icon, contentDescription = null, tint = cat.color, modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(cat.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text("₱${String.format(Locale.getDefault(), "%,.2f", cat.amount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFFF0F0F0))) {
                Box(modifier = Modifier.fillMaxWidth(cat.percent / 100f).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(cat.color))
            }
        }

        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "${cat.percent}%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = cat.color, modifier = Modifier.width(34.dp))
    }
}

@Composable
private fun KpiCardItem(label: String, value: String, sub: String, valueColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextSub)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
            Text(sub, fontSize = 10.sp, color = TextSub, maxLines = 1)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SummaryScreenPreview() {
    SummaryScreen()
}
