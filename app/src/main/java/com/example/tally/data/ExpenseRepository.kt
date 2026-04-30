package com.example.tally.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {
    fun getAllExpenses(): Flow<List<ExpenseItem>> = expenseDao.getAllExpenses()

    suspend fun insertExpense(expense: ExpenseItem) {
        expenseDao.insertExpense(expense)
        expenseDao.deleteOldExpenses() // Enforce the 7-item limit
    }

    suspend fun deleteExpense(expense: ExpenseItem) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun clearAll() {
        expenseDao.clearAll()
    }

    // Category methods
    fun getAllCategories(): Flow<List<Category>> = expenseDao.getAllCategories()

    suspend fun insertCategory(category: Category) {
        expenseDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: Category) {
        expenseDao.deleteCategory(category)
    }

    suspend fun initializeDefaultCategories() {
        if (expenseDao.getCategoryCount() == 0) {
            Category.defaultCategories.forEach {
                expenseDao.insertCategory(it)
            }
        }
    }
}
