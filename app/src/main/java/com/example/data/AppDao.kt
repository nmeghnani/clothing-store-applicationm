package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Item
import com.example.data.model.Party
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // ---- ITEMS ----
    @Query("SELECT * FROM items ORDER BY name ASC")
    fun getAllItems(): Flow<List<Item>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: Item): Long

    @Update
    suspend fun updateItem(item: Item)

    @Query("UPDATE items SET quantity = :newQuantity WHERE id = :itemId")
    suspend fun updateItemStock(itemId: Int, newQuantity: Int)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteItemById(id: Int)


    // ---- PARTIES ----
    @Query("SELECT * FROM parties ORDER BY name ASC")
    fun getAllParties(): Flow<List<Party>>

    @Query("SELECT * FROM parties WHERE type = :type ORDER BY name ASC")
    fun getPartiesByType(type: String): Flow<List<Party>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParty(party: Party): Long

    @Update
    suspend fun updateParty(party: Party)

    @Query("UPDATE parties SET balance = :newBalance WHERE id = :partyId")
    suspend fun updatePartyBalance(partyId: Int, newBalance: Double)

    @Query("DELETE FROM parties WHERE id = :id")
    suspend fun deletePartyById(id: Int)


    // ---- TRANSACTIONS ----
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Int)
}
