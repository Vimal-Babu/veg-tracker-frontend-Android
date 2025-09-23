package com.example.expencetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.expencetracker.ui.theme.ExpenceTrackerTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenceTrackerTheme {
                ExpenseTrackerApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTrackerApp() {
    var itemName by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var expenses by remember { mutableStateOf(listOf<Expense>()) }

    val total = expenses.sumOf { it.amount }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Vegetable Expense Tracker") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Item") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Amount") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val amount = amountText.toIntOrNull() ?: 0
                    if (itemName.isNotBlank() && amount > 0) {
                        val newExpense = Expense(itemName, amount)

                        // 🚀 Save to backend using coroutine
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                ApiClient.api.addExpense(newExpense)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }

                        // Update UI immediately
                        expenses = expenses + newExpense
                        itemName = ""
                        amountText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Expense")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Expenses:", style = MaterialTheme.typography.titleMedium)
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(expenses) { expense ->
                    Text("${expense.item} - ₹${expense.amount}")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Total: ₹$total", style = MaterialTheme.typography.titleLarge)
        }
    }
}
