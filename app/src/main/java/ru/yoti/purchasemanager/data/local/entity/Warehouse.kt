package ru.yoti.purchasemanager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "warehouses")
data class Warehouse(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productName: String,
    val quantity: Int,
    val lastUpdated: String
)
