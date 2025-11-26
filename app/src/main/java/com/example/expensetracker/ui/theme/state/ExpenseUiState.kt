package com.example.expensetracker.ui.theme.state

import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.utils.Resource

data class ExpenseUiState (
    val expense : Resource<List<Expense>> = Resource.Loading(),
    val totalAmount : Double = 0.0,
    val categoryTotals: Map<String, Double> = emptyMap(),
    val selectedCategory: String = "All",
    val startDate : String? = null,
    val endDate : String? = null
)