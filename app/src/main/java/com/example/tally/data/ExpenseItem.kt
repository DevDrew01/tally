package com.example.tally.data

import androidx.compose.ui.graphics.Color
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val category: String,
    val amount: Double,
    val date: String,
    val note: String = "",
    @ColumnInfo(name = "color")
    val colorValue: Long
) {
    @get:Ignore
    val color: Color get() = Color(colorValue.toULong())
}
