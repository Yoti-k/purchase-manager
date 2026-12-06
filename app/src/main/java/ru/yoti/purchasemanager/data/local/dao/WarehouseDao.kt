package ru.yoti.purchasemanager.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import ru.yoti.purchasemanager.data.local.entity.Warehouse

@Dao
interface WarehouseDao {
    @Insert
    suspend fun insertWarehouse(warehouse: Warehouse)

    @Query("SELECT * FROM warehouses ORDER BY productName")
    suspend fun getAllWarehouses(): List<Warehouse>

    @Update
    suspend fun updateWarehouse(warehouse: Warehouse)

    @Delete
    suspend fun deleteWarehouse(warehouse: Warehouse)
}
