package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parties")
data class Party(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phoneNumber: String = "",
    val type: String, // "DEBTOR", "CREDITOR", "CUSTOMER"
    val balance: Double = 0.0 // Amount outstanding
)
