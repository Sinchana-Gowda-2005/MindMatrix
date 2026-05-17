package com.nammasanthe.ledger.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammasanthe.ledger.data.local.entity.Customer
import com.nammasanthe.ledger.data.local.entity.TransactionType
import com.nammasanthe.ledger.ui.viewmodel.LedgerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickEntryScreen(
    viewModel: LedgerViewModel,
    onNavigateBack: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var showCustomerDropdown by remember { mutableStateOf(false) }
    
    val customers by viewModel.allCustomers.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quick Entry") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Customer Selection
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedCustomer?.name ?: "Select Customer",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCustomerDropdown = true },
                    trailingIcon = { Icon(Icons.Filled.ArrowDropDown, "Dropdown") },
                    enabled = false, // To make the whole field clickable
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                DropdownMenu(
                    expanded = showCustomerDropdown,
                    onDismissRequest = { showCustomerDropdown = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    customers.forEach { customer ->
                        DropdownMenuItem(
                            text = { Text(customer.name) },
                            onClick = {
                                selectedCustomer = customer
                                showCustomerDropdown = false
                            }
                        )
                    }
                    if (customers.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("No customers. Add from Ledger.") },
                            onClick = { showCustomerDropdown = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Amount Display
            Text(
                text = "₹${if (amount.isEmpty()) "0" else amount}",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            // Large Keypad
            val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "DEL")
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(keys) { key ->
                    Button(
                        onClick = {
                            when (key) {
                                "DEL" -> if (amount.isNotEmpty()) amount = amount.dropLast(1)
                                "." -> if (!amount.contains(".")) amount += key
                                else -> amount += key
                            }
                        },
                        modifier = Modifier.height(72.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(key, fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = {
                        val amountVal = amount.toDoubleOrNull()
                        if (selectedCustomer != null && amountVal != null && amountVal > 0) {
                            viewModel.addTransaction(selectedCustomer!!, amountVal, TransactionType.CREDIT)
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("GIVE CREDIT\n(Udari)", textAlign = TextAlign.Center)
                }

                Button(
                    onClick = {
                        val amountVal = amount.toDoubleOrNull()
                        if (selectedCustomer != null && amountVal != null && amountVal > 0) {
                            viewModel.addTransaction(selectedCustomer!!, amountVal, TransactionType.PAYMENT)
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("RECORD\nPAYMENT", textAlign = TextAlign.Center)
                }
            }
        }
    }
}
