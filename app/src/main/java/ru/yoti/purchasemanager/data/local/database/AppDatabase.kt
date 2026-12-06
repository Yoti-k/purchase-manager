package ru.yoti.purchasemanager.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ru.yoti.purchasemanager.data.local.dao.ProductDao
import ru.yoti.purchasemanager.data.local.dao.PurchaseDao
import ru.yoti.purchasemanager.data.local.dao.SupplierDao
import ru.yoti.purchasemanager.data.local.dao.WarehouseDao
import ru.yoti.purchasemanager.data.local.entity.Product
import ru.yoti.purchasemanager.data.local.entity.Purchase
import ru.yoti.purchasemanager.data.local.entity.Supplier
import ru.yoti.purchasemanager.data.local.entity.Warehouse

@Database(
    entities = [
        Product::class,
        Supplier::class,
        Purchase::class,
        Warehouse::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun supplierDao(): SupplierDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun warehouseDao(): WarehouseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS warehouses (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        productName TEXT NOT NULL,
                        quantity INTEGER NOT NULL,
                        lastUpdated TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "purchase_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
