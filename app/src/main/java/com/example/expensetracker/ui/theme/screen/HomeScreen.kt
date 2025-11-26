package com.example.expensetracker.ui.theme.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.material3.CheckboxDefaults.colors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.util.getTotalChangedRows
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.ui.theme.viewmodel.ExpenseViewModel
import com.example.expensetracker.utils.Resource
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ExpenseViewModel,
    onAddClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("My Wallet", fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add, contentDescription = "Add Expense"
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),

        ) {
            item {
                if (state.expense is Resource.Success) {
                    DashboardSection(
                        totalAmount = state.totalAmount,
                        categoryTotals = state.categoryTotals
                    )
                }
            }

            item {
                Text(
                    "Transactions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp)
                )
                FilterSection(
                    selectedCategory = state.selectedCategory,
                    onCategoryChange = { viewModel.setCategory(it) },
                    onResetClick = {
                        viewModel.setCategory("All")
                        viewModel.setStartDate("")
                        viewModel.setEndDate("")
                    }
                )
            }

            when (val expState = state.expense) {
                is Resource.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .size(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is Resource.Error -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .size(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                expState.message ?: "An unknown error occurred",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                is Resource.Success->{
                    val expense = expState.data ?: emptyList()

                    if(expense.isEmpty()){
                        item {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ){
                                Text(
                                    text = "No transactions found",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(top = 20.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }else {
                        items(  expense) { item ->
                            ExpenseCardItem(
                                expense = item,
                                onDelete = { viewModel.deleteExpense(item.id) }
                            )
                        }
                    }

                }
            }


        }
    }
}
@Composable
fun ExpenseCardItem(
    expense: Expense,
    onDelete: () -> Unit
){
    val dateFormatter = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    val formattedDate = dateFormatter.format(Date(expense.date))

    Card (
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ){
        Row(
            modifier = Modifier.fillMaxWidth().padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.padding(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ){
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = Color.Black
                )
            }
            Spacer(modifier = Modifier.width(12.dp))

            Column (
                modifier = Modifier.weight(1f)
            ){
                Text(expense.description,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(formattedDate,
                    fontWeight = FontWeight.Normal,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                "₹${expense.amount}",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(12.dp)
            )

            TextButton(
                onClick = onDelete
            ) {
                Text("Delete",
                    color = Color.Black,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }

}

@Composable
fun FilterSection(
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    onResetClick: () -> Unit
) {
    val categoryList = listOf(
        "Food",
        "Transport",
        "Shopping",
        "Bills",
        "Groceries",
        "Rent",
        "Travel",
        "Entertainment",
        "Recharge",
        "Medical",
        "Education",
        "Fuel",
        "EMI",
        "Gifts",
        "Subscription",
        "Pets",
        "Investments",
        "Savings",
        "Maintenance",
        "Other"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        // Category Filter Dropdown
        CategoryDropdown(
            categoryList = categoryList,
            selected = selectedCategory,
            onSelect = { onCategoryChange(it) }
        )

        OutlinedButton(onClick = onResetClick) {
            Text("Reset Filters")
        }
    }
}

@Composable
fun DashboardSection(
    totalAmount: Double,
    categoryTotals: Map<String, Double>
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.primary),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Total Spend",
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }

                Text(
                    text = formatCurrency(totalAmount),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Nov 2025", // Ideally dynamic
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
            }
        }

        if (categoryTotals.isNotEmpty()) {
            Text(
                "Analytics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(categoryTotals.toList()) { (category, amount) ->
                    CategoryStatsCard(category, amount)
                }
            }
        }
    }
}

@Composable
fun CategoryStatsCard(category: String, amount: Double) {
    Card(
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                category,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${amount.toInt()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun formatCurrency(amount: Double): String {
    return NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(amount)
}