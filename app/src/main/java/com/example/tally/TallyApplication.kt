package com.example.tally

import android.app.Application
import com.example.tally.data.AppDatabase
import com.example.tally.data.ExpenseRepository

class TallyApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val repository: ExpenseRepository by lazy { ExpenseRepository(database.expenseDao()) }
}
