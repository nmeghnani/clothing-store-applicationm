package com.example.data

import com.example.data.model.Item
import com.example.data.model.Party
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class Repository(private val dao: AppDao) {

    val allItems: Flow<List<Item>> = dao.getAllItems()
    val allParties: Flow<List<Party>> = dao.getAllParties()
    val allTransactions: Flow<List<Transaction>> = dao.getAllTransactions()

    suspend fun insertItem(item: Item) = withContext(Dispatchers.IO) {
        dao.insertItem(item)
    }

    suspend fun updateItem(item: Item) = withContext(Dispatchers.IO) {
        dao.updateItem(item)
    }

    suspend fun deleteItem(item: Item) = withContext(Dispatchers.IO) {
        dao.deleteItemById(item.id)
    }

    suspend fun insertParty(party: Party) = withContext(Dispatchers.IO) {
        dao.insertParty(party)
    }

    suspend fun updateParty(party: Party) = withContext(Dispatchers.IO) {
        dao.updateParty(party)
    }

    suspend fun deleteParty(party: Party) = withContext(Dispatchers.IO) {
        dao.deletePartyById(party.id)
    }

    suspend fun insertTransaction(transaction: Transaction) = withContext(Dispatchers.IO) {
        dao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transactionId: Int) = withContext(Dispatchers.IO) {
        dao.deleteTransactionById(transactionId)
    }

    // Business Logic: Make Sale
    suspend fun makeSale(
        item: Item,
        quantity: Int,
        pricePerUnit: Double,
        discount: Double,
        selectedParty: Party?,
        notes: String
    ) = withContext(Dispatchers.IO) {
        val totalAmount = pricePerUnit * quantity
        val netAmount = maxOf(0.0, totalAmount - discount)

        // 1. Update stock
        val newQty = maxOf(0, item.quantity - quantity)
        dao.updateItemStock(item.id, newQty)

        // 2. If party exists (Debtor / Customer), adjust balance
        if (selectedParty != null) {
            // For a DEBTOR, a sale adds to what they owe us (balance increases)
            // For standard CUSTOMER, could be cash or ledger. Let's record in balance.
            val newBalance = selectedParty.balance + netAmount
            dao.updatePartyBalance(selectedParty.id, newBalance)
        }

        // 3. Record transaction
        val transaction = Transaction(
            type = "SALE",
            partyId = selectedParty?.id,
            partyName = selectedParty?.name ?: "Cash Customer",
            amount = totalAmount,
            discount = discount,
            netAmount = netAmount,
            description = "${item.name} x $quantity ($notes)",
            timestamp = System.currentTimeMillis()
        )
        dao.insertTransaction(transaction)
    }

    // Business Logic: Make Purchase
    suspend fun makePurchase(
        item: Item,
        quantity: Int,
        costPerUnit: Double,
        selectedParty: Party?,
        notes: String
    ) = withContext(Dispatchers.IO) {
        val totalAmount = costPerUnit * quantity

        // 1. Update stock
        val newQty = item.quantity + quantity
        dao.updateItemStock(item.id, newQty)

        // 2. If party exists (Creditor), adjust balance (we owe them more)
        if (selectedParty != null) {
            val newBalance = selectedParty.balance + totalAmount
            dao.updatePartyBalance(selectedParty.id, newBalance)
        }

        // 3. Record transaction
        val transaction = Transaction(
            type = "PURCHASE",
            partyId = selectedParty?.id,
            partyName = selectedParty?.name ?: "Cash Vendor",
            amount = totalAmount,
            discount = 0.0,
            netAmount = totalAmount,
            description = "${item.name} x $quantity ($notes)",
            timestamp = System.currentTimeMillis()
        )
        dao.insertTransaction(transaction)
    }

    // Business Logic: Add Stock (Adjustment)
    suspend fun tallyStock(item: Item, newQuantity: Int) = withContext(Dispatchers.IO) {
        dao.updateItemStock(item.id, newQuantity)
        
        // Log an adjustment transaction for audit
        val diff = newQuantity - item.quantity
        if (diff != 0) {
            val type = if (diff > 0) "STOCK_IN" else "STOCK_OUT"
            val transaction = Transaction(
                type = type,
                amount = 0.0,
                netAmount = 0.0,
                description = "Stock Tally: ${item.name} set to $newQuantity (Diff: $diff)",
                timestamp = System.currentTimeMillis()
            )
            dao.insertTransaction(transaction)
        }
    }

    // Business Logic: Add Stock Direct
    suspend fun addStock(item: Item, qtyToAdd: Int) = withContext(Dispatchers.IO) {
        val newQty = item.quantity + qtyToAdd
        dao.updateItemStock(item.id, newQty)

        val transaction = Transaction(
            type = "STOCK_IN",
            amount = 0.0,
            netAmount = 0.0,
            description = "Quick Add Stock: +$qtyToAdd to ${item.name}",
            timestamp = System.currentTimeMillis()
        )
        dao.insertTransaction(transaction)
    }

    // Business Logic: Record standalone/general discount
    suspend fun makeStandaloneDiscount(amount: Double, selectedParty: Party?, notes: String) = withContext(Dispatchers.IO) {
        if (selectedParty != null) {
            val newBalance = maxOf(0.0, selectedParty.balance - amount)
            dao.updatePartyBalance(selectedParty.id, newBalance)
        }
        val transaction = Transaction(
            type = "DISCOUNT",
            partyId = selectedParty?.id,
            partyName = selectedParty?.name ?: "General Storewide",
            amount = amount,
            discount = amount,
            netAmount = 0.0,
            description = "Discount Given: $notes",
            timestamp = System.currentTimeMillis()
        )
        dao.insertTransaction(transaction)
    }

    // Business Logic: Record expense
    suspend fun addExpense(title: String, category: String, amount: Double) = withContext(Dispatchers.IO) {
        val transaction = Transaction(
            type = "EXPENSE",
            amount = amount,
            netAmount = amount,
            description = "[$category] $title",
            timestamp = System.currentTimeMillis()
        )
        dao.insertTransaction(transaction)
    }

    // Business Logic: Party Payment/Received (to reduce balances)
    suspend fun recordPartyPayment(party: Party, amountPaid: Double) = withContext(Dispatchers.IO) {
        val newBalance = maxOf(0.0, party.balance - amountPaid)
        dao.updatePartyBalance(party.id, newBalance)

        val type = if (party.type == "CREDITOR") "PAYMENT_OUT" else "PAYMENT_IN"
        val label = if (party.type == "CREDITOR") "Paid to creditor" else "Received from debtor"

        val transaction = Transaction(
            type = type,
            partyId = party.id,
            partyName = party.name,
            amount = amountPaid,
            netAmount = amountPaid,
            description = "$label: $party.name",
            timestamp = System.currentTimeMillis()
        )
        dao.insertTransaction(transaction)
    }
}
