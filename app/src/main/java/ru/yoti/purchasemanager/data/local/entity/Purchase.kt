package ru.yoti.purchasemanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "purchases")
data class Purchase(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productName: String,
    val supplierName: String,
    val date: String,
    val quantity: Int,
    val unitPrice: Double = 0.0,
    val totalPrice: Double,
    val invoiceNumber: String = "",
    val deliveryDate: String = "",
    val status: String = ""
)
