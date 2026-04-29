package com.example.tally.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

import com.example.tally.ui.theme.*

data class CategorySummary(
    val label: String,
    val emoji: String,
    val amount: Double,
    val percent: Int,
    val color: Color
)

val sampleSummary = listOf(
    CategorySummary("Bills",         "💡", 1420.0, 45, Color(0xFF1E88E5)),
    CategorySummary("Shopping",      "🛒",  850.0, 27, Color(0xFF00897B)),
    CategorySummary("Entertainment", "🎬",  299.0, 10, Color(0xFF8E24AA)),
    CategorySummary("Health",        "💊",  340.0, 11, Color(0xFFD81B60)),
    CategorySummary("Food",          "🍔",  180.0,  6, Color(0xFFE53935)),
    CategorySummary("Transport",     "🚌",   36.0,  1, Color(0xFFFB8C00)),
)

@Composable
fun SummaryScreen() {
    val total = sampleSummary.sumOf { it.amount }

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
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "SPENDING SUMMARY",
                    fontSize = 10.sp,
                    color = GreenMid,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text("This Month", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GreenPrimary.copy(alpha = 0.18f))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL SPENT", fontSize = 9.sp, color = GreenMid, fontWeight = FontWeight.Bold)
                        Text(
                            text = "₱${String.format(Locale.getDefault(), "%,.2f", total)}",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${sampleSummary.size} records", fontSize = 11.sp, color = GreenMid)
                        Text("July 2025", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GreenMid)
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Spacer(modifier = Modifier.height(4.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Category Breakdown", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp))) {
                        sampleSummary.forEach { cat ->
                            Box(modifier = Modifier.weight(cat.percent.toFloat()).fillMaxHeight().background(cat.color))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    sampleSummary.forEach { cat ->
                        CategoryRowItem(cat = cat)
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("HIGHLIGHTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSub, modifier = Modifier.padding(bottom = 8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCardItem(label = "HIGHEST SPEND", value = "₱1,420", sub = "Electricity Bill", valueColor = Color(0xFFE53935), modifier = Modifier.weight(1f))
                KpiCardItem(label = "AVG PER ENTRY", value = "₱520", sub = "per expense", valueColor = Color(0xFF1E88E5), modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCardItem(label = "CATEGORIES", value = "6", sub = "active", valueColor = Color(0xFF8E24AA), modifier = Modifier.weight(1f))
                KpiCardItem(label = "MOST SPENT", value = "Bills", sub = "45% of total", valueColor = Color(0xFFFB8C00), modifier = Modifier.weight(1f))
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
            Text(text = cat.emoji, fontSize = 15.sp)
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
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextSub)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
            Text(sub, fontSize = 10.sp, color = TextSub)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SummaryScreenPreview() {
    SummaryScreen()
}