package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Repository
import com.example.data.model.Item
import com.example.data.model.Party
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: Repository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = Repository(database.dao)
    }

    // Reactive streams from the database
    val items: StateFlow<List<Item>> = repository.allItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val parties: StateFlow<List<Party>> = repository.allParties
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val transactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Financial calculations computed in real-time
    val financialSummary: StateFlow<FinancialSummaryState> = combine(
        transactions, items, parties
    ) { txs, itemsList, partiesList ->
        var totalSales = 0.0
        var totalPurchases = 0.0
        var totalExpenses = 0.0
        var totalDiscounts = 0.0

        txs.forEach { tx ->
            when (tx.type) {
                "SALE" -> {
                    totalSales += tx.amount
                    totalDiscounts += tx.discount
                }
                "PURCHASE" -> {
                    totalPurchases += tx.amount
                }
                "EXPENSE" -> {
                    totalExpenses += tx.amount
                }
                "DISCOUNT" -> {
                    totalDiscounts += tx.amount
                }
            }
        }

        // Net Sales = Gross Sales - Sales Discounts
        val netSales = totalSales - totalDiscounts
        // Net Profit = Net Sales - Purchases - Expenses
        val netProfit = netSales - totalPurchases - totalExpenses

        // Calculate debtor and creditor aggregates
        val totalReceivable = partiesList.filter { it.type == "DEBTOR" || it.type == "CUSTOMER" }.sumOf { it.balance }
        val totalPayable = partiesList.filter { it.type == "CREDITOR" }.sumOf { it.balance }

        FinancialSummaryState(
            grossSales = totalSales,
            totalPurchases = totalPurchases,
            totalExpenses = totalExpenses,
            totalDiscounts = totalDiscounts,
            netSales = netSales,
            netProfit = netProfit,
            totalReceivable = totalReceivable,
            totalPayable = totalPayable,
            totalStockItems = itemsList.sumOf { it.quantity }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinancialSummaryState()
    )

    // ---- Operations ----

    fun addItem(name: String, code: String, category: String, purchasePrice: Double, salePrice: Double, quantity: Int, description: String) {
        viewModelScope.launch {
            val item = Item(
                name = name,
                code = code,
                category = category,
                purchasePrice = purchasePrice,
                salePrice = salePrice,
                quantity = quantity,
                description = description
            )
            repository.insertItem(item)
        }
    }

    fun updateItem(item: Item) {
        viewModelScope.launch {
            repository.updateItem(item)
        }
    }

    fun deleteItem(item: Item) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun addParty(name: String, phoneNumber: String, type: String, initialBalance: Double) {
        viewModelScope.launch {
            val party = Party(
                name = name,
                phoneNumber = phoneNumber,
                type = type, // "DEBTOR", "CREDITOR", "CUSTOMER"
                balance = initialBalance
            )
            repository.insertParty(party)
        }
    }

    fun updateParty(party: Party) {
        viewModelScope.launch {
            repository.updateParty(party)
        }
    }

    fun deleteParty(party: Party) {
        viewModelScope.launch {
            repository.deleteParty(party)
        }
    }

    fun makeSale(item: Item, quantity: Int, pricePerUnit: Double, discount: Double, party: Party?, notes: String) {
        viewModelScope.launch {
            repository.makeSale(item, quantity, pricePerUnit, discount, party, notes)
        }
    }

    fun makePurchase(item: Item, quantity: Int, costPerUnit: Double, party: Party?, notes: String) {
        viewModelScope.launch {
            repository.makePurchase(item, quantity, costPerUnit, party, notes)
        }
    }

    fun tallyStock(item: Item, newQuantity: Int) {
        viewModelScope.launch {
            repository.tallyStock(item, newQuantity)
        }
    }

    fun addStock(item: Item, qtyToAdd: Int) {
        viewModelScope.launch {
            repository.addStock(item, qtyToAdd)
        }
    }

    fun makeStandaloneDiscount(amount: Double, party: Party?, notes: String) {
        viewModelScope.launch {
            repository.makeStandaloneDiscount(amount, party, notes)
        }
    }

    fun addExpense(title: String, category: String, amount: Double) {
        viewModelScope.launch {
            repository.addExpense(title, category, amount)
        }
    }

    fun recordPartyPayment(party: Party, amountPaid: Double) {
        viewModelScope.launch {
            repository.recordPartyPayment(party, amountPaid)
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }
}

data class FinancialSummaryState(
    val grossSales: Double = 0.0,
    val totalPurchases: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val totalDiscounts: Double = 0.0,
    val netSales: Double = 0.0,
    val netProfit: Double = 0.0,
    val totalReceivable: Double = 0.0,
    val totalPayable: Double = 0.0,
    val totalStockItems: Int = 0
)

class AppViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
