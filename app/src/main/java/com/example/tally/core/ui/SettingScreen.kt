package com.example.tally.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.tally.ui.theme.*

@Composable
fun SettingScreen() {
    var showClearDialog by remember { mutableStateOf(false) }
    var cleared         by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear All Expenses", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to delete all expense records? This cannot be undone.",
                    color = TextSub
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        cleared = true
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text("Delete All")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(18.dp)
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
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Customize your Tally",
                    fontSize = 11.sp,
                    color = GreenMid,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(1.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GreenPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("E", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Shaine Valencia", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("shainevalencia14@gmail.com", fontSize = 11.sp, color = TextSub)
                    }

                    OutlinedButton(
                        onClick = { },
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, BorderColor)
                    ) {
                        Text("Edit", fontSize = 12.sp, color = GreenPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            SectionLabelItem("APP INFO")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Column {
                    SettingsRowItem(label = "App Name",      value = "Tally")
                    HorizontalDivider(color = BorderColor, thickness = 1.dp)
                    SettingsRowItem(label = "Version",       value = "v1.0.0")
                    HorizontalDivider(color = BorderColor, thickness = 1.dp)
                    SettingsRowItem(label = "Developer",     value = "Shaine Valencia")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            SectionLabelItem("DATA MANAGEMENT")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (cleared) BorderColor else Color(0xFFFFCDD2))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("Clear All Expenses", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabelItem(text: String) {
    Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSub, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun SettingsRowItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        Text(value, fontSize = 12.sp, color = TextSub)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    SettingScreen()
}