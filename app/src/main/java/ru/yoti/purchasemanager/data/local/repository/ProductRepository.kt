
package ru.yoti.purchasemanager.data.local.repository

import ru.yoti.purchasemanager.data.local.dao.ProductDao
import ru.yoti.purchasemanager.data.local.entity.Product

class ProductRepository(
    private val productDao: ProductDao
) {

    suspend fun insertProduct(product: Product) {
        productDao.insertProduct(product)
    }

    suspend fun getAllProducts(): List<Product> {
        return productDao.getAllProducts()
    }

    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
    }

    suspend fun getProductById(productId: Int): Product? {
        return productDao.getProductById(productId)
    }
}
