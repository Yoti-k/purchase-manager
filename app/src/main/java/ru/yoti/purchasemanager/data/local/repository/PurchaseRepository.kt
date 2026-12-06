
package ru.yoti.purchasemanager.data.local.repository

import ru.yoti.purchasemanager.data.local.dao.PurchaseDao
import ru.yoti.purchasemanager.data.local.entity.Purchase

class PurchaseRepository(
    private val purchaseDao: PurchaseDao
) {

    suspend fun insertPurchase(purchase: Purchase) {
        purchaseDao.insertPurchase(purchase)
    }

    suspend fun getAllPurchases(): List<Purchase> {
        return purchaseDao.getAllPurchases()
    }

    suspend fun updatePurchase(purchase: Purchase) {
        purchaseDao.updatePurchase(purchase)
    }

    suspend fun deletePurchase(purchase: Purchase) {
        purchaseDao.deletePurchase(purchase)
    }
}
