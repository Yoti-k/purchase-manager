
package ru.yoti.purchasemanager.data.local.repository

import ru.yoti.purchasemanager.data.local.dao.SupplierDao
import ru.yoti.purchasemanager.data.local.entity.Supplier

class SupplierRepository(
    private val supplierDao: SupplierDao
) {

    suspend fun insertSupplier(supplier: Supplier) {
        supplierDao.insertSupplier(supplier)
    }

    suspend fun getAllSuppliers(): List<Supplier> {
        return supplierDao.getAllSuppliers()
    }

    suspend fun updateSupplier(supplier: Supplier) {
        supplierDao.updateSupplier(supplier)
    }

    suspend fun deleteSupplier(supplier: Supplier) {
        supplierDao.deleteSupplier(supplier)
    }
}
