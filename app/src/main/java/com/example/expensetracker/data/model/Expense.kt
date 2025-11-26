package com.example.expensetracker.data.model

data class Expense(
    val id : String = "",
    val userId : String = "",
    val amount : Double = 0.0,
    val description : String = "",
    val category : String = "",
    val date : Long = System.currentTimeMillis()
)