package ru.yoti.purchasemanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val article: String = "",
    val barcode: String = "",
    val category: String,
    val manufacturer: String = "",
    val description: String = "",
    val price: Double,
    val quantity: Int,
    val expirationDate: String = "",
    val photoPath: String = "",
    val minStock: Int = 0
)
