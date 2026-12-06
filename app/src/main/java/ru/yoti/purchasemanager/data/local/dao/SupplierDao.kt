
package ru.yoti.purchasemanager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import ru.yoti.purchasemanager.data.local.entity.Supplier

@Dao
interface SupplierDao {

    @Insert
    suspend fun insertSupplier(supplier: Supplier)

    @Query("SELECT * FROM suppliers")
    suspend fun getAllSuppliers(): List<Supplier>

    @Update
    suspend fun updateSupplier(supplier: Supplier)

    @Delete
    suspend fun deleteSupplier(supplier: Supplier)
}
