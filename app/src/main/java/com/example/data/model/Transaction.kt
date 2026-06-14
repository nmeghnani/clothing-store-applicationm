package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "SALE", "PURCHASE", "EXPENSE", "DISCOUNT"
    val partyId: Int? = null,
    val partyName: String = "",
    val amount: Double = 0.0,
    val discount: Double = 0.0,
    val netAmount: Double = 0.0,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
