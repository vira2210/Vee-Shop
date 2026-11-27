package com.example.model

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    OWNER,
    STAFF
}

@Serializable
data class StoreSettings(
    val storeName: String = "Vee's Shop",
    val slogan: String = "Bright Choice for Daily Needs",
    val address: String = "Jl. Melati No. 12, Jakarta",
    val storeWa: String = "081554894469",
    val logo: String = "DEFAULT_SVG",
    val ownerName: String = "vee3yah",
    val ownerWa: String = "081554894469",
    val ownerPin: String = "1234",
    val syncRoomCode: String = "VEES-SHOP-MAIN"
)

@Serializable
data class StaffAccount(
    val id: String,
    val name: String,
    val wa: String,
    val address: String = "",
    val pin: String,
    val active: Boolean = true
)

@Serializable
data class ProductBarcodeVariant(
    val code: String = "",
    val variant: String = "",
    val qty: Int = 0,
    val cartonQty: Int = 0,
    val image: String = ""
)

@Serializable
data class Product(
    val id: String,
    val name: String,
    val category: String,
    val buyPrice: Long,
    val sellPrice: Long,
    val stock: Int,
    val cartonStock: Int = 0,
    val minStock: Int = 5,
    val packSize: Int = 24,
    val barcodes: List<ProductBarcodeVariant> = emptyList(),
    val images: List<String> = emptyList()
)

@Serializable
data class CartItem(
    val productId: String,
    val name: String,
    val price: Long,
    val qty: Int,
    val variant: String = ""
)

@Serializable
data class PublicCartItem(
    val productId: String,
    val name: String,
    val price: Long,
    val qty: Int
)

@Serializable
data class TransactionRecord(
    val id: String,
    val date: String,
    val cashier: String,
    val method: String,
    val status: String,
    val customerName: String = "",
    val customerWa: String = "",
    val items: List<CartItem> = emptyList(),
    val subtotal: Long,
    val discount: Long = 0L,
    val total: Long,
    val cashReceived: Long = 0L,
    val change: Long = 0L
)

@Serializable
data class FinanceLog(
    val id: String,
    val date: String,
    val type: String, // "IN" or "OUT"
    val category: String = "Operasional / Lainnya",
    val description: String,
    val amount: Long,
    val isAuto: Boolean = false
)

@Serializable
data class DebtRecord(
    val id: String,
    val customerName: String,
    val customerWa: String = "",
    val note: String,
    val amount: Long,
    val paidAmount: Long = 0L,
    val date: String,
    val status: String = "BELUM LUNAS"
)

@Serializable
data class ActiveSession(
    val id: String,
    val name: String,
    val wa: String,
    val address: String = "",
    val role: UserRole
)

@Serializable
data class AppBackupData(
    val settings: StoreSettings = StoreSettings(),
    val staffs: List<StaffAccount> = emptyList(),
    val products: List<Product> = emptyList(),
    val transactions: List<TransactionRecord> = emptyList(),
    val financeLogs: List<FinanceLog> = emptyList(),
    val debts: List<DebtRecord> = emptyList()
)

enum class AppScreen {
    SPLASH,
    LOGIN,
    MAIN,
    PUBLIC_CATALOG
}

enum class MainTab(val label: String) {
    KASIR("Kasir"),
    BARANG("Barang"),
    KEUANGAN("Keuangan"),
    PENGATURAN("Pengaturan")
}

enum class ProductFilterTab {
    ALL,
    LOW_STOCK,
    CATEGORY
}

enum class FinanceSubTab {
    MUTASI,
    HUTANG
}

enum class FinancePeriod(val label: String) {
    TODAY("Hari Ini"),
    WEEK("Minggu Ini"),
    MONTH("Bulan Ini"),
    YEAR("Tahun Ini"),
    ALL("Semua")
}

enum class BarcodeScannerMode {
    POS,
    PRODUCT_ROW
}

enum class ToastType {
    SUCCESS,
    ERROR,
    INFO,
    WARNING
}

data class ToastMessage(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val type: ToastType = ToastType.INFO
)
