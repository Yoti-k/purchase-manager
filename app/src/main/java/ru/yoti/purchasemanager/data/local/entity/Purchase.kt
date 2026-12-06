package ru.yoti.purchasemanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "purchases")
data class Purchase(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val productName: String,

    val supplierName: String,

    val quantity: Int,

    val totalPrice: Double,

    val date: String,

    val status: String
)
