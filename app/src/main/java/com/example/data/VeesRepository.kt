package com.example.data

import android.content.Context
import android.net.Uri
import com.example.model.ActiveSession
import com.example.model.AppBackupData
import com.example.model.CartItem
import com.example.model.DebtRecord
import com.example.model.FinanceLog
import com.example.model.Product
import com.example.model.ProductBarcodeVariant
import com.example.model.StaffAccount
import com.example.model.StoreSettings
import com.example.model.TransactionRecord
import com.example.util.formatRupiah
import com.example.util.nowIsoTimestamp
import com.example.util.todayIsoDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream

class VeesRepository(
    private val context: Context,
    private val dao: VeesDao
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val settingsFlow: Flow<StoreSettings> = dao.observeSettings().map { it?.toModel() ?: StoreSettings() }
    val staffsFlow: Flow<List<StaffAccount>> = dao.observeStaffs().map { list -> list.map { it.toModel() } }
    val productsFlow: Flow<List<Product>> = dao.observeProducts().map { list -> list.map { it.toModel() } }
    val transactionsFlow: Flow<List<TransactionRecord>> = dao.observeTransactions().map { list -> list.map { it.toModel() } }
    val financeLogsFlow: Flow<List<FinanceLog>> = dao.observeFinanceLogs().map { list -> list.map { it.toModel() } }
    val debtsFlow: Flow<List<DebtRecord>> = dao.observeDebts().map { list -> list.map { it.toModel() } }

    suspend fun ensureSeeded() {
        val existingSettings = dao.getSettingsOnce()
        if (existingSettings == null) {
            dao.upsertSettings(StoreSettings().toEntity())
            dao.insertAllStaffs(
                listOf(
                    StaffAccount(
                        id = "STF-001",
                        name = "Rina Kasir",
                        wa = "081234567890",
                        address = "Jl. Melati No. 15, Jakarta",
                        pin = "5678",
                        active = true
                    ).toEntity()
                )
            )
            dao.insertAllProducts(
                listOf(
                    Product(
                        id = "PROD-001",
                        name = "Aqua 600ml",
                        category = "Minuman",
                        buyPrice = 5000L,
                        sellPrice = 7000L,
                        stock = 90,
                        cartonStock = 22,
                        minStock = 10,
                        packSize = 24,
                        barcodes = listOf(
                            ProductBarcodeVariant(
                                code = "123456789012",
                                variant = "Putih",
                                qty = 50,
                                cartonQty = 12,
                                image = ""
                            ),
                            ProductBarcodeVariant(
                                code = "987654321098",
                                variant = "Biru",
                                qty = 40,
                                cartonQty = 10,
                                image = ""
                            )
                        ),
                        images = listOf("DEFAULT_AQUA")
                    ).toEntity(System.currentTimeMillis())
                )
            )
        }
    }

    suspend fun getSession(): ActiveSession? = dao.getSessionOnce()?.toModel()

    suspend fun saveSession(session: ActiveSession?) {
        if (session == null) dao.clearSession() else dao.saveSession(session.toEntity())
    }

    suspend fun getSettingsOnce(): StoreSettings = dao.getSettingsOnce()?.toModel() ?: StoreSettings()
    suspend fun getStaffsOnce(): List<StaffAccount> = dao.getStaffsOnce().map { it.toModel() }

    suspend fun saveSettings(settings: StoreSettings) = dao.upsertSettings(settings.toEntity())

    suspend fun upsertStaff(staff: StaffAccount) = dao.upsertStaff(staff.toEntity())
    suspend fun deleteStaff(id: String) = dao.deleteStaffById(id)

    suspend fun upsertProduct(product: Product) {
        val existing = dao.getProductById(product.id)
        val sortOrder = existing?.sortOrder ?: System.currentTimeMillis()
        dao.upsertProduct(product.toEntity(sortOrder))
    }

    suspend fun deleteProduct(id: String) = dao.deleteProductById(id)

    suspend fun upsertFinanceLog(log: FinanceLog) {
        val existing = dao.getFinanceLogsOnce().find { it.id == log.id }
        val ts = existing?.createdAtMillis ?: System.currentTimeMillis()
        dao.upsertFinanceLog(log.toEntity(ts))
    }

    suspend fun deleteFinanceLog(id: String) = dao.deleteFinanceLogById(id)

    suspend fun upsertDebt(debt: DebtRecord) {
        val existing = dao.getDebtsOnce().find { it.id == debt.id }
        val ts = existing?.createdAtMillis ?: System.currentTimeMillis()
        dao.upsertDebt(debt.toEntity(ts))
    }

    suspend fun deleteDebt(id: String) = dao.deleteDebtById(id)

    suspend fun payDebt(debtId: String, payAmount: Long): Long {
        val existing = dao.getDebtsOnce().find { it.id == debtId } ?: return 0L
        val remaining = (existing.amount - existing.paidAmount).coerceAtLeast(0L)
        val actualPay = payAmount.coerceAtMost(remaining)
        if (actualPay <= 0L) return 0L

        val newPaid = existing.paidAmount + actualPay
        val updated = existing.copy(
            paidAmount = newPaid,
            status = if (newPaid >= existing.amount) "LUNAS" else "BELUM LUNAS"
        )
        dao.upsertDebt(updated)

        val nowMs = System.currentTimeMillis()
        dao.upsertFinanceLog(
            FinanceLog(
                id = "FIN-$nowMs",
                date = todayIsoDate(),
                type = "IN",
                category = "Pelunasan Hutang",
                description = "Bayar Hutang Pelanggan: ${existing.customerName}",
                amount = actualPay,
                isAuto = true
            ).toEntity(nowMs)
        )
        return actualPay
    }

    suspend fun processCheckout(
        cartItems: List<CartItem>,
        subtotal: Long,
        discount: Long,
        grandTotal: Long,
        method: String,
        status: String,
        cashReceived: Long,
        cashierName: String,
        customerName: String,
        customerWa: String
    ): TransactionRecord {
        val allProducts = dao.getProductsOnce().associateBy { it.id }
        cartItems.forEach { item ->
            val entity = allProducts[item.productId]
            if (entity != null) {
                val newStock = (entity.stock - item.qty).coerceAtLeast(0)
                val updatedBarcodes = if (item.variant.isNotBlank() && entity.barcodes.isNotEmpty()) {
                    var remToDeduct = item.qty
                    entity.barcodes.map { b ->
                        if (b.variant.equals(item.variant, ignoreCase = true) && remToDeduct > 0) {
                            val deducted = minOf(b.qty, remToDeduct)
                            remToDeduct -= deducted
                            b.copy(qty = (b.qty - deducted).coerceAtLeast(0))
                        } else b
                    }
                } else entity.barcodes
                dao.upsertProduct(entity.copy(stock = newStock, barcodes = updatedBarcodes))
            }
        }

        val nowMs = System.currentTimeMillis()
        val trxId = "TRX-${nowMs.toString().takeLast(6)}"
        val nowIso = nowIsoTimestamp()
        val today = todayIsoDate()
        val change = if (status == "Hutang") 0L else (cashReceived - grandTotal).coerceAtLeast(0L)

        val trxRecord = TransactionRecord(
            id = trxId,
            date = nowIso,
            cashier = cashierName,
            method = method,
            status = status,
            customerName = customerName,
            customerWa = customerWa,
            items = cartItems.toList(),
            subtotal = subtotal,
            discount = discount,
            total = grandTotal,
            cashReceived = if (status == "Hutang") 0L else cashReceived,
            change = change
        )
        dao.insertTransaction(trxRecord.toEntity(nowMs))

        if (status == "Lunas") {
            val discText = if (discount > 0L) " - Diskon ${formatRupiah(discount)}" else ""
            dao.upsertFinanceLog(
                FinanceLog(
                    id = "FIN-$nowMs",
                    date = today,
                    type = "IN",
                    category = "Penjualan Kasir",
                    description = "Penjualan $trxId ($method)$discText",
                    amount = grandTotal,
                    isAuto = true
                ).toEntity(nowMs)
            )
        } else {
            val itemSummary = cartItems.joinToString(", ") { "${it.name} (${it.qty} pcs)" }
            dao.upsertDebt(
                DebtRecord(
                    id = "DBT-$nowMs",
                    customerName = customerName,
                    customerWa = customerWa,
                    note = "Nota $trxId: $itemSummary",
                    amount = grandTotal,
                    paidAmount = 0L,
                    date = today,
                    status = "BELUM LUNAS"
                ).toEntity(nowMs)
            )
        }
        return trxRecord
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val backup = AppBackupData(
            settings = dao.getSettingsOnce()?.toModel() ?: StoreSettings(),
            staffs = dao.getStaffsOnce().map { it.toModel() },
            products = dao.getProductsOnce().map { it.toModel() },
            transactions = dao.getTransactionsOnce().map { it.toModel() },
            financeLogs = dao.getFinanceLogsOnce().map { it.toModel() },
            debts = dao.getDebtsOnce().map { it.toModel() }
        )
        json.encodeToString(backup)
    }

    suspend fun restoreBackupJson(rawJson: String): Result<AppBackupData> = withContext(Dispatchers.IO) {
        runCatching {
            val parsed = json.decodeFromString<AppBackupData>(rawJson)
            val baseTime = System.currentTimeMillis()
            dao.replaceAllData(
                settings = parsed.settings.toEntity(),
                staffs = parsed.staffs.map { it.toEntity() },
                products = parsed.products.mapIndexed { idx, p -> p.toEntity(baseTime - idx) },
                transactions = parsed.transactions.mapIndexed { idx, t -> t.toEntity(baseTime - idx) },
                financeLogs = parsed.financeLogs.mapIndexed { idx, f -> f.toEntity(baseTime - idx) },
                debts = parsed.debts.mapIndexed { idx, d -> d.toEntity(baseTime - idx) }
            )
            parsed
        }
    }

    suspend fun persistPickedImage(uri: Uri, prefix: String = "img"): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "images").apply { mkdirs() }
            val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            } ?: return@runCatching null
            file.absolutePath
        }.getOrNull()
    }
}
