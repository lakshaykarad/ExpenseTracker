package com.example.expensetracker.data.model.repository

import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.repository.ExpenseInterface
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class ExpenseRepositoryImpl  @Inject constructor(
    private val db: FirebaseFirestore, //  use to reading/writing data
    private val auth: FirebaseAuth // auth for authentication
) : ExpenseInterface {
    // collection of data in firebase
    private val collection = db.collection("expenses")
    // return current userID
    private fun userId() : String = auth.currentUser?.uid?:""

    // store expense with uniq id
    override suspend fun addExpense(expense: Expense){
        val doc = collection.document()
        val saveData = expense.copy(
            id = doc.id,
            userId = userId()
        )
        doc.set(saveData).await()
    }

    // update expense
    override suspend fun updateExpense(expense: Expense){
        if (expense.id.isEmpty()) return
        // go to document find expense with his id set it again and put it into await
        collection.document(expense.id).set(expense).await()
    }

    override suspend fun deleteExpense(id : String){
        if (id.isEmpty()) return
        // go to document find with id and delete it
        collection.document(id).delete().await()
    }


    override suspend fun getExpenses(
        category: String?,
        startDate: Long?,
        endDate: Long?
    ): List<Expense> {

        var query = collection.whereEqualTo("userId", userId())

        if (!category.isNullOrEmpty() && category != "All") {
            query = query.whereEqualTo("category", category)
        }

        if (startDate != null) {
            query = query.whereGreaterThanOrEqualTo("date", startDate)
        }

        if (endDate != null) {
            query = query.whereLessThanOrEqualTo("date", endDate)
        }

        val snapshot = query.get().await()
        return snapshot.toObjects(Expense::class.java)
    }




}