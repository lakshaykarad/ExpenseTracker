package com.example.expensetracker.ui.theme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.model.repository.ExpenseRepositoryImpl
import com.example.expensetracker.data.repository.ExpenseInterface
import com.example.expensetracker.ui.theme.state.ExpenseUiState
import com.example.expensetracker.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.type.Date
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.lang.Exception
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val repo: ExpenseInterface,
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _state = MutableStateFlow(ExpenseUiState())
    val state: StateFlow<ExpenseUiState> = _state

    init {
        loadExpenses()
    }


    fun loginUser(
        email : String,
        password : String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ){
        if (email.isBlank() || password.isBlank()) {
            onError("Email and password required")
            return
        }
        if (password.length < 6) {
            onError("Password must be at least 6 characters")
            return
        }
        auth.signInWithEmailAndPassword(email,password)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e-> onError(e.message ?: "Login failed") }
    }


    fun registerUser(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ){
        if(email.isBlank() || password.isBlank()){
            onError("Please fill all details")
            return
        }
        if (password.length < 6) {
            onError("Password must be at least 6 characters")
            return
        }
        auth.createUserWithEmailAndPassword(email,password)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e->e.message ?: "Signup failed" }

    }


    fun loadExpenses() {
        viewModelScope.launch {

            // show loading
            _state.value = _state.value.copy(
                expense = Resource.Loading()
            )
            // set up data
            try {
                val s = _state.value

                val list = repo.getExpenses(
                    category = s.selectedCategory,
                    startDate = s.startDate?.toLongOrNull(),
                    endDate = s.endDate?.toLongOrNull()
                )

                val total = list.sumOf { it.amount }

                val catTotals = list.groupBy { it.category }
                    .mapValues { (_, items) ->
                        items.sumOf { it.amount }
                    }

                // Update UI state
                _state.value = _state.value.copy(
                    expense = Resource.Success(list),
                    totalAmount = total,
                    categoryTotals = catTotals
                )

            } catch (e: kotlin.Exception) {
                _state.value = _state.value.copy(
                    expense = Resource.Error(e.message ?: "Somthing Went Wrong")
                )
            }


        }
    }

    fun saveExpense(
        id: String?,
        amount: Double,
        desc: String,
        category: String,
        date: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (amount <= 0) {
            onError("Invalid amount")
            return
        }

        if (desc.isBlank()) {
            onError("Description required")
            return
        }

        val expense = Expense(
            id = id ?: "",
            amount = amount,
            description = desc,
            category = category,
            date = date
        )

        viewModelScope.launch {
            try {
                if (id == null) repo.addExpense(expense)
                else repo.updateExpense(expense)
                loadExpenses()
                onSuccess()
            } catch (e: kotlin.Exception) {
                _state.value = _state.value.copy(
                    expense = Resource.Error(e.message ?: "Somthing Went Wrong")
                )
            }
        }
    }

    fun deleteExpense(id: String) {
        viewModelScope.launch {
            try {
                repo.deleteExpense(id)
                loadExpenses()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    expense = Resource.Error(e.message ?: "Somthing Went Wrong")
                )
            }
        }
    }

    fun setCategory(cat: String) {
        _state.value = _state.value.copy(selectedCategory = cat)
        loadExpenses()
    }

    fun setStartDate(date: String) {
        _state.value = _state.value.copy(startDate = date)
        loadExpenses()
    }

    fun setEndDate(date: String) {
        _state.value = _state.value.copy(endDate = date)
        loadExpenses()
    }

}