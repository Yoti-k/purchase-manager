
package ru.yoti.purchasemanager.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import ru.yoti.purchasemanager.data.local.dao.ProductDao
import ru.yoti.purchasemanager.data.local.dao.SupplierDao
import ru.yoti.purchasemanager.data.local.dao.PurchaseDao
import ru.yoti.purchasemanager.data.local.entity.Product
import ru.yoti.purchasemanager.data.local.entity.Supplier
import ru.yoti.purchasemanager.data.local.entity.Purchase

@Database(
    entities = [
        Product::class,
        Supplier::class,
        Purchase::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao

    abstract fun supplierDao(): SupplierDao

    abstract fun purchaseDao(): PurchaseDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "purchase_database"
                ).build()

                INSTANCE = instance

                instance
            }
        }
    }

}
