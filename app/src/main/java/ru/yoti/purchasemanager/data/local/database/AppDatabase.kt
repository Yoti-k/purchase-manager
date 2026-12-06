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
    entities = [Product::class, Supplier::class, Purchase::class, Warehouse::class],
    version = 3,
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

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE products ADD COLUMN article TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE products ADD COLUMN barcode TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE products ADD COLUMN manufacturer TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE products ADD COLUMN description TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE products ADD COLUMN expirationDate TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE products ADD COLUMN photoPath TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE products ADD COLUMN minStock INTEGER NOT NULL DEFAULT 0")

                database.execSQL("ALTER TABLE suppliers ADD COLUMN inn TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE suppliers ADD COLUMN rating REAL NOT NULL DEFAULT 0")

                database.execSQL("ALTER TABLE purchases ADD COLUMN unitPrice REAL NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE purchases ADD COLUMN invoiceNumber TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE purchases ADD COLUMN deliveryDate TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "purchase_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
