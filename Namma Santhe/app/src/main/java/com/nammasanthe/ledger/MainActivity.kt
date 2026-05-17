package com.nammasanthe.ledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.nammasanthe.ledger.data.local.LedgerDatabase
import com.nammasanthe.ledger.domain.repository.LedgerRepository
import com.nammasanthe.ledger.ui.LedgerApp
import com.nammasanthe.ledger.ui.theme.NammaSantheLedgerTheme
import com.nammasanthe.ledger.ui.viewmodel.LedgerViewModel
import com.nammasanthe.ledger.ui.viewmodel.LedgerViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = LedgerDatabase.getDatabase(this)
        val repository = LedgerRepository(database.customerDao, database.transactionDao)
        val factory = LedgerViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[LedgerViewModel::class.java]

        setContent {
            NammaSantheLedgerTheme {
                LedgerApp(viewModel)
            }
        }
    }
}
