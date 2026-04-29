package com.example.tally.core.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.tally.core.ui.ExpenseItem
import java.util.Locale

class ExpenseViewModel : ViewModel() {

    private val _expenses = mutableStateListOf<ExpenseItem>(
        ExpenseItem("Jollibee Lunch", "Food", 180.0, "2025-07-14", Color(0xFFE53935)),
        ExpenseItem("Jeepney Fare", "Transport", 36.0, "2025-07-14", Color(0xFFFB8C00)),
        ExpenseItem("Electricity Bill", "Bills", 1420.0, "2025-07-13", Color(0xFF1E88E5)),
    )

    val expenses: List<ExpenseItem> = _expenses

    fun addExpense(expense: ExpenseItem) {
        _expenses.add(0, expense)
    }

    fun deleteExpense(expense: ExpenseItem)  {
        _expenses.remove(expense)
    }

    fun getTotalExpenses(): Double = _expenses.sumOf { it.amount }

    fun getTodayExpenses(): Double {
        return _expenses.filter { it.date == "2025-07-14" }.sumOf { it.amount }
    }

    fun clearAllExpenses() {
        _expenses.clear()
    }
}