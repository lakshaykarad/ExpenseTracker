package com.example.expensetracker.data.repository

import com.example.expensetracker.data.model.Expense


interface ExpenseInterface {
    suspend fun addExpense(expense: Expense)
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(id : String)
    suspend fun getExpenses(
        category: String? = null,
        startDate : Long? = null,
        endDate : Long? = null
    ) : List<Expense>
}