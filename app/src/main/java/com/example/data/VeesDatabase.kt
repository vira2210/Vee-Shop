package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.model.ActiveSession
import com.example.model.CartItem
import com.example.model.DebtRecord
import com.example.model.FinanceLog
import com.example.model.Product
import com.example.model.ProductBarcodeVariant
import com.example.model.StaffAccount
import com.example.model.StoreSettings
import com.example.model.TransactionRecord
import com.example.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

private val dbJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

class VeesConverters {
    @TypeConverter
    fun fromBarcodeList(value: List<ProductBarcodeVariant>): String =
        dbJson.encodeToString(value)

    @TypeConverter
    fun toBarcodeList(value: String): List<ProductBarcodeVariant> =
        runCatching { dbJson.decodeFromString<List<ProductBarcodeVariant>>(value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromStringList(value: List<String>): String =
        dbJson.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        runCatching { dbJson.decodeFromString<List<String>>(value) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromCartItemList(value: List<CartItem>): String =
        dbJson.encodeToString(value)

    @TypeConverter
    fun toCartItemList(value: String): List<CartItem> =
        runCatching { dbJson.decodeFromString<List<CartItem>>(value) }.getOrDefault(emptyList())
}

@Entity(tableName = "store_settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val storeName: String,
    val slogan: String,
    val address: String,
    val storeWa: String,
    val logo: String,
    val ownerName: String,
    val ownerWa: String,
    val ownerPin: String,
    val syncRoomCode: String
)

@Entity(tableName = "staffs")
data class StaffEntity(
    @PrimaryKey val id: String,
    val name: String,
    val wa: String,
    val address: String,
    val pin: String,
    val active: Boolean
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val buyPrice: Long,
    val sellPrice: Long,
    val stock: Int,
    val cartonStock: Int,
    val minStock: Int,
    val packSize: Int,
    val barcodes: List<ProductBarcodeVariant>,
    val images: List<String>,
    val sortOrder: Long
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val date: String,
    val cashier: String,
    val method: String,
    val status: String,
    val customerName: String,
    val customerWa: String,
    val items: List<CartItem>,
    val subtotal: Long,
    val discount: Long,
    val total: Long,
    val cashReceived: Long,
    val change: Long,
    val createdAtMillis: Long
)

@Entity(tableName = "finance_logs")
data class FinanceLogEntity(
    @PrimaryKey val id: String,
    val date: String,
    val type: String,
    val category: String,
    val description: String,
    val amount: Long,
    val isAuto: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val customerWa: String,
    val note: String,
    val amount: Long,
    val paidAmount: Long,
    val date: String,
    val status: String,
    val createdAtMillis: Long
)

@Entity(tableName = "active_session")
data class SessionEntity(
    @PrimaryKey val key: Int = 1,
    val userId: String,
    val name: String,
    val wa: String,
    val address: String,
    val role: String
)

fun SettingsEntity.toModel() = StoreSettings(
    storeName = storeName,
    slogan = slogan,
    address = address,
    storeWa = storeWa,
    logo = logo,
    ownerName = ownerName,
    ownerWa = ownerWa,
    ownerPin = ownerPin,
    syncRoomCode = syncRoomCode
)

fun StoreSettings.toEntity() = SettingsEntity(
    id = 1,
    storeName = storeName,
    slogan = slogan,
    address = address,
    storeWa = storeWa,
    logo = logo,
    ownerName = ownerName,
    ownerWa = ownerWa,
    ownerPin = ownerPin,
    syncRoomCode = syncRoomCode
)

fun StaffEntity.toModel() = StaffAccount(id, name, wa, address, pin, active)
fun StaffAccount.toEntity() = StaffEntity(id, name, wa, address, pin, active)

fun ProductEntity.toModel() = Product(
    id = id,
    name = name,
    category = category,
    buyPrice = buyPrice,
    sellPrice = sellPrice,
    stock = stock,
    cartonStock = cartonStock,
    minStock = minStock,
    packSize = packSize,
    barcodes = barcodes,
    images = images
)

fun Product.toEntity(sortOrder: Long = System.currentTimeMillis()) = ProductEntity(
    id = id,
    name = name,
    category = category,
    buyPrice = buyPrice,
    sellPrice = sellPrice,
    stock = stock,
    cartonStock = cartonStock,
    minStock = minStock,
    packSize = packSize,
    barcodes = barcodes,
    images = images,
    sortOrder = sortOrder
)

fun TransactionEntity.toModel() = TransactionRecord(
    id, date, cashier, method, status, customerName, customerWa, items, subtotal, discount, total, cashReceived, change
)

fun TransactionRecord.toEntity(createdAtMillis: Long = System.currentTimeMillis()) = TransactionEntity(
    id, date, cashier, method, status, customerName, customerWa, items, subtotal, discount, total, cashReceived, change, createdAtMillis
)

fun FinanceLogEntity.toModel() = FinanceLog(id, date, type, category, description, amount, isAuto)
fun FinanceLog.toEntity(createdAtMillis: Long = System.currentTimeMillis()) =
    FinanceLogEntity(id, date, type, category, description, amount, isAuto, createdAtMillis)

fun DebtEntity.toModel() = DebtRecord(id, customerName, customerWa, note, amount, paidAmount, date, status)
fun DebtRecord.toEntity(createdAtMillis: Long = System.currentTimeMillis()) =
    DebtEntity(id, customerName, customerWa, note, amount, paidAmount, date, status, createdAtMillis)

fun SessionEntity.toModel() = ActiveSession(
    id = userId,
    name = name,
    wa = wa,
    address = address,
    role = if (role == UserRole.OWNER.name) UserRole.OWNER else UserRole.STAFF
)

fun ActiveSession.toEntity() = SessionEntity(1, id, name, wa, address, role.name)

@Dao
interface VeesDao {
    @Query("SELECT * FROM store_settings WHERE id = 1")
    fun observeSettings(): Flow<SettingsEntity?>

    @Query("SELECT * FROM store_settings WHERE id = 1")
    suspend fun getSettingsOnce(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: SettingsEntity)

    @Query("SELECT * FROM staffs ORDER BY rowid DESC")
    fun observeStaffs(): Flow<List<StaffEntity>>

    @Query("SELECT * FROM staffs ORDER BY rowid DESC")
    suspend fun getStaffsOnce(): List<StaffEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStaff(staff: StaffEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllStaffs(staffs: List<StaffEntity>)

    @Query("DELETE FROM staffs WHERE id = :id")
    suspend fun deleteStaffById(id: String)

    @Query("DELETE FROM staffs")
    suspend fun clearStaffs()

    @Query("SELECT * FROM products ORDER BY sortOrder DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY sortOrder DESC")
    suspend fun getProductsOnce(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: String)

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Query("SELECT * FROM transactions ORDER BY createdAtMillis DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY createdAtMillis DESC")
    suspend fun getTransactionsOnce(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(trx: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTransactions(trxs: List<TransactionEntity>)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("SELECT * FROM finance_logs ORDER BY createdAtMillis DESC")
    fun observeFinanceLogs(): Flow<List<FinanceLogEntity>>

    @Query("SELECT * FROM finance_logs ORDER BY createdAtMillis DESC")
    suspend fun getFinanceLogsOnce(): List<FinanceLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFinanceLog(log: FinanceLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFinanceLogs(logs: List<FinanceLogEntity>)

    @Query("DELETE FROM finance_logs WHERE id = :id")
    suspend fun deleteFinanceLogById(id: String)

    @Query("DELETE FROM finance_logs")
    suspend fun clearFinanceLogs()

    @Query("SELECT * FROM debts ORDER BY createdAtMillis DESC")
    fun observeDebts(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts ORDER BY createdAtMillis DESC")
    suspend fun getDebtsOnce(): List<DebtEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDebt(debt: DebtEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDebts(debts: List<DebtEntity>)

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteDebtById(id: String)

    @Query("DELETE FROM debts")
    suspend fun clearDebts()

    @Query("SELECT * FROM active_session WHERE `key` = 1")
    suspend fun getSessionOnce(): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: SessionEntity)

    @Query("DELETE FROM active_session")
    suspend fun clearSession()

    @Transaction
    suspend fun replaceAllData(
        settings: SettingsEntity,
        staffs: List<StaffEntity>,
        products: List<ProductEntity>,
        transactions: List<TransactionEntity>,
        financeLogs: List<FinanceLogEntity>,
        debts: List<DebtEntity>
    ) {
        upsertSettings(settings)
        clearStaffs()
        insertAllStaffs(staffs)
        clearProducts()
        insertAllProducts(products)
        clearTransactions()
        insertAllTransactions(transactions)
        clearFinanceLogs()
        insertAllFinanceLogs(financeLogs)
        clearDebts()
        insertAllDebts(debts)
    }
}

@Database(
    entities = [
        SettingsEntity::class,
        StaffEntity::class,
        ProductEntity::class,
        TransactionEntity::class,
        FinanceLogEntity::class,
        DebtEntity::class,
        SessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(VeesConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun veesDao(): VeesDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vees_shop_pos.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
