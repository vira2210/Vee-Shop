package com.example.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.VeesRepository
import com.example.model.ActiveSession
import com.example.model.AppScreen
import com.example.model.CartItem
import com.example.model.DebtRecord
import com.example.model.FinanceLog
import com.example.model.FinancePeriod
import com.example.model.FinanceSubTab
import com.example.model.MainTab
import com.example.model.Product
import com.example.model.ProductBarcodeVariant
import com.example.model.ProductFilterTab
import com.example.model.PublicCartItem
import com.example.model.StaffAccount
import com.example.model.StoreSettings
import com.example.model.ToastMessage
import com.example.model.ToastType
import com.example.model.TransactionRecord
import com.example.model.UserRole
import com.example.util.formatRupiah
import com.example.util.normalizeWaLocal
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ShopViewModel(
    private val repository: VeesRepository
) : ViewModel() {

    val settings: StateFlow<StoreSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StoreSettings())

    val staffs: StateFlow<List<StaffAccount>> = repository.staffsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<Product>> = repository.productsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionRecord>> = repository.transactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val financeLogs: StateFlow<List<FinanceLog>> = repository.financeLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val debts: StateFlow<List<DebtRecord>> = repository.debtsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _activeTab = MutableStateFlow(MainTab.KASIR)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _currentUser = MutableStateFlow<ActiveSession?>(null)
    val currentUser: StateFlow<ActiveSession?> = _currentUser.asStateFlow()

    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()

    // POS State
    private val _posSearchQuery = MutableStateFlow("")
    val posSearchQuery: StateFlow<String> = _posSearchQuery.asStateFlow()

    private val _posSelectedCategory = MutableStateFlow("ALL")
    val posSelectedCategory: StateFlow<String> = _posSelectedCategory.asStateFlow()

    private val _posCart = MutableStateFlow<List<CartItem>>(emptyList())
    val posCart: StateFlow<List<CartItem>> = _posCart.asStateFlow()

    private val _posDiscount = MutableStateFlow(0L)
    val posDiscount: StateFlow<Long> = _posDiscount.asStateFlow()

    private val _activeReceipt = MutableStateFlow<TransactionRecord?>(null)
    val activeReceipt: StateFlow<TransactionRecord?> = _activeReceipt.asStateFlow()

    // Barang State
    private val _productFilterTab = MutableStateFlow(ProductFilterTab.ALL)
    val productFilterTab: StateFlow<ProductFilterTab> = _productFilterTab.asStateFlow()

    private val _productSelectedCategory = MutableStateFlow("ALL")
    val productSelectedCategory: StateFlow<String> = _productSelectedCategory.asStateFlow()

    private val _productSearchQuery = MutableStateFlow("")
    val productSearchQuery: StateFlow<String> = _productSearchQuery.asStateFlow()

    // Keuangan State
    private val _financeSubTab = MutableStateFlow(FinanceSubTab.MUTASI)
    val financeSubTab: StateFlow<FinanceSubTab> = _financeSubTab.asStateFlow()

    private val _financePeriod = MutableStateFlow(FinancePeriod.TODAY)
    val financePeriod: StateFlow<FinancePeriod> = _financePeriod.asStateFlow()

    // Public Catalog State
    private val _sharedProductId = MutableStateFlow<String?>(null)
    val sharedProductId: StateFlow<String?> = _sharedProductId.asStateFlow()

    private val _publicCart = MutableStateFlow<List<PublicCartItem>>(emptyList())
    val publicCart: StateFlow<List<PublicCartItem>> = _publicCart.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val savedSession = repository.getSession()
            _currentUser.value = savedSession
            delay(1150L)
            _currentScreen.value = if (savedSession != null) AppScreen.MAIN else AppScreen.LOGIN
        }
    }

    fun showToast(message: String, type: ToastType = ToastType.SUCCESS) {
        val id = System.currentTimeMillis()
        _toast.value = ToastMessage(id = id, message = message, type = type)
        viewModelScope.launch {
            delay(3200L)
            if (_toast.value?.id == id) {
                _toast.value = null
            }
        }
    }

    // ==================== AUTH ====================
    fun login(nameInput: String, waInput: String, pinInput: String) {
        viewModelScope.launch {
            val s = repository.getSettingsOnce()
            val name = nameInput.trim()
            val wa = waInput.trim()
            val pin = pinInput.trim()

            if (name.equals(s.ownerName, ignoreCase = true) &&
                normalizeWaLocal(wa) == normalizeWaLocal(s.ownerWa) &&
                pin == s.ownerPin
            ) {
                val session = ActiveSession(
                    id = "OWNER",
                    name = s.ownerName.ifBlank { name },
                    wa = s.ownerWa.ifBlank { wa },
                    address = s.address,
                    role = UserRole.OWNER
                )
                repository.saveSession(session)
                _currentUser.value = session
                _activeTab.value = MainTab.KASIR
                _currentScreen.value = AppScreen.MAIN
                showToast("Selamat datang kembali, Owner ${session.name}!", ToastType.SUCCESS)
                return@launch
            }

            val staffMatch = repository.getStaffsOnce().find { st ->
                st.name.equals(name, ignoreCase = true) &&
                    normalizeWaLocal(st.wa) == normalizeWaLocal(wa) &&
                    st.pin == pin
            }

            if (staffMatch != null) {
                if (!staffMatch.active) {
                    showToast("Akun pegawai Anda sedang dinonaktifkan oleh Owner.", ToastType.ERROR)
                    return@launch
                }
                val session = ActiveSession(
                    id = staffMatch.id,
                    name = staffMatch.name,
                    wa = staffMatch.wa,
                    address = staffMatch.address,
                    role = UserRole.STAFF
                )
                repository.saveSession(session)
                _currentUser.value = session
                _activeTab.value = MainTab.KASIR
                _currentScreen.value = AppScreen.MAIN
                showToast("Login berhasil sebagai Pegawai (${staffMatch.name})", ToastType.SUCCESS)
                return@launch
            }

            showToast("Nama, Nomor WA, atau PIN tidak cocok!", ToastType.ERROR)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.saveSession(null)
            _currentUser.value = null
            _posCart.value = emptyList()
            _posDiscount.value = 0L
            _currentScreen.value = AppScreen.LOGIN
            showToast("Anda telah logout.", ToastType.INFO)
        }
    }

    fun unlockOwnerSettings(pinInput: String) {
        viewModelScope.launch {
            val s = repository.getSettingsOnce()
            val user = _currentUser.value ?: return@launch
            if (pinInput.trim() == s.ownerPin) {
                val upgraded = user.copy(role = UserRole.OWNER)
                repository.saveSession(upgraded)
                _currentUser.value = upgraded
                showToast("Akses Owner berhasil dibuka!", ToastType.SUCCESS)
            } else {
                showToast("PIN Owner salah!", ToastType.ERROR)
            }
        }
    }

    fun switchTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun openPublicCatalog(highlightProductId: String? = null) {
        _sharedProductId.value = highlightProductId
        _currentScreen.value = AppScreen.PUBLIC_CATALOG
    }

    fun exitPublicCatalog() {
        _sharedProductId.value = null
        _currentScreen.value = if (_currentUser.value != null) AppScreen.MAIN else AppScreen.LOGIN
    }

    // ==================== POS / KASIR ====================
    fun setPosSearchQuery(query: String) {
        _posSearchQuery.value = query
    }

    fun setPosSelectedCategory(category: String) {
        _posSelectedCategory.value = category
    }

    fun findProductByBarcode(code: String): Pair<Product, String>? {
        val target = code.trim().lowercase()
        if (target.isEmpty()) return null
        for (prod in products.value) {
            for (b in prod.barcodes) {
                if (b.code.trim().lowercase() == target) {
                    return prod to b.variant.trim()
                }
            }
        }
        return null
    }

    fun trySearchEnterBarcode(): Boolean {
        val q = _posSearchQuery.value.trim()
        if (q.isEmpty()) return false
        val match = findProductByBarcode(q) ?: return false
        addToPosCart(match.first.id, 1, match.second)
        _posSearchQuery.value = ""
        return true
    }

    fun addToPosCart(productId: String, qtyToAdd: Int = 1, variant: String = "") {
        val prod = products.value.find { it.id == productId } ?: return
        val addQty = qtyToAdd.coerceAtLeast(1)
        val currentInCart = _posCart.value.filter { it.productId == productId }.sumOf { it.qty }
        if (currentInCart + addQty > prod.stock) {
            showToast("Stok ${prod.name} tidak mencukupi (tersisa ${prod.stock} pcs).", ToastType.WARNING)
            return
        }

        _posCart.update { list ->
            val idx = list.indexOfFirst { it.productId == productId && it.variant == variant }
            if (idx >= 0) {
                list.toMutableList().apply {
                    this[idx] = this[idx].copy(qty = this[idx].qty + addQty)
                }
            } else {
                list + CartItem(
                    productId = prod.id,
                    name = prod.name,
                    price = prod.sellPrice,
                    qty = addQty,
                    variant = variant
                )
            }
        }
        val varText = if (variant.isNotBlank()) " ($variant)" else ""
        showToast("${prod.name}$varText +$addQty pcs", ToastType.SUCCESS)
    }

    fun updatePosCartQty(index: Int, delta: Int) {
        val list = _posCart.value
        val item = list.getOrNull(index) ?: return
        val prod = products.value.find { it.id == item.productId }
        val maxStock = prod?.stock ?: item.qty
        val otherQty = list.filterIndexed { i, it -> i != index && it.productId == item.productId }.sumOf { it.qty }
        val nextQty = item.qty + delta

        if (nextQty <= 0) {
            _posCart.value = list.toMutableList().apply { removeAt(index) }
        } else if (otherQty + nextQty > maxStock) {
            showToast("Maksimal stok tersedia $maxStock pcs.", ToastType.WARNING)
        } else {
            _posCart.value = list.toMutableList().apply {
                this[index] = item.copy(qty = nextQty)
            }
        }
    }

    fun setPosCartQtyDirect(index: Int, qty: Int) {
        val list = _posCart.value
        val item = list.getOrNull(index) ?: return
        val parsed = qty.coerceAtLeast(1)
        val prod = products.value.find { it.id == item.productId }
        val maxStock = prod?.stock ?: parsed
        val otherQty = list.filterIndexed { i, it -> i != index && it.productId == item.productId }.sumOf { it.qty }
        if (otherQty + parsed > maxStock) {
            showToast("Maksimal stok tersedia $maxStock pcs.", ToastType.WARNING)
            return
        }
        _posCart.value = list.toMutableList().apply {
            this[index] = item.copy(qty = parsed)
        }
    }

    fun clearPosCart() {
        _posCart.value = emptyList()
        _posDiscount.value = 0L
    }

    fun setPosDiscount(discount: Long) {
        _posDiscount.value = discount.coerceAtLeast(0L)
    }

    fun processCheckout(
        method: String,
        status: String,
        cashReceived: Long,
        customerName: String,
        customerWa: String,
        onSuccess: () -> Unit
    ) {
        val cart = _posCart.value
        if (cart.isEmpty()) {
            showToast("Keranjang belanja masih kosong!", ToastType.WARNING)
            return
        }
        val subtotal = cart.sumOf { it.price * it.qty }
        val discount = _posDiscount.value.coerceIn(0L, subtotal)
        val grandTotal = (subtotal - discount).coerceAtLeast(0L)

        if (status == "Hutang") {
            if (customerName.isBlank()) {
                showToast("Nama pelanggan wajib diisi untuk transaksi Hutang!", ToastType.ERROR)
                return
            }
        } else if (cashReceived < grandTotal) {
            showToast("Uang diterima kurang dari total belanja!", ToastType.ERROR)
            return
        }

        viewModelScope.launch {
            val trx = repository.processCheckout(
                cartItems = cart,
                subtotal = subtotal,
                discount = discount,
                grandTotal = grandTotal,
                method = method,
                status = status,
                cashReceived = cashReceived,
                cashierName = _currentUser.value?.name ?: "Kasir",
                customerName = customerName.trim(),
                customerWa = customerWa.trim()
            )
            _posCart.value = emptyList()
            _posDiscount.value = 0L
            _activeReceipt.value = trx
            onSuccess()
        }
    }

    fun dismissReceipt() {
        _activeReceipt.value = null
    }

    // ==================== BARANG / INVENTORY ====================
    fun setProductFilterTab(tab: ProductFilterTab) {
        _productFilterTab.value = tab
    }

    fun setProductSelectedCategory(category: String) {
        _productSelectedCategory.value = category
    }

    fun setProductSearchQuery(query: String) {
        _productSearchQuery.value = query
    }

    fun saveProduct(
        id: String?,
        name: String,
        category: String,
        buyPrice: Long,
        sellPrice: Long,
        packSize: Int,
        minStock: Int,
        mainImage: String,
        variants: List<ProductBarcodeVariant>
    ) {
        if (name.isBlank()) {
            showToast("Nama barang wajib diisi!", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            val cleanedVariants = variants.filter {
                it.variant.isNotBlank() || it.code.isNotBlank() || it.qty > 0 || it.cartonQty > 0 || it.image.isNotBlank()
            }
            val totalPcs = variants.sumOf { it.qty.coerceAtLeast(0) }
            val totalCarton = variants.sumOf { it.cartonQty.coerceAtLeast(0) }
            val images = buildList {
                if (mainImage.isNotBlank()) add(mainImage)
                cleanedVariants.forEach { v ->
                    if (v.image.isNotBlank() && !contains(v.image)) add(v.image)
                }
            }
            val product = Product(
                id = id ?: "PROD-${System.currentTimeMillis()}",
                name = name.trim(),
                category = category.trim().ifBlank { "Umum" },
                buyPrice = buyPrice.coerceAtLeast(0L),
                sellPrice = sellPrice.coerceAtLeast(0L),
                stock = totalPcs,
                cartonStock = totalCarton,
                minStock = minStock.coerceAtLeast(0),
                packSize = packSize.coerceAtLeast(1),
                barcodes = cleanedVariants,
                images = images
            )
            repository.upsertProduct(product)
            showToast(if (id != null) "Barang berhasil diperbarui!" else "Barang baru berhasil ditambahkan!", ToastType.SUCCESS)
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            showToast("Produk \"${product.name}\" dihapus.", ToastType.INFO)
        }
    }

    suspend fun persistPickedImage(uri: Uri, prefix: String): String? =
        repository.persistPickedImage(uri, prefix)

    // ==================== KEUANGAN & HUTANG ====================
    fun setFinanceSubTab(subTab: FinanceSubTab) {
        _financeSubTab.value = subTab
    }

    fun setFinancePeriod(period: FinancePeriod) {
        _financePeriod.value = period
    }

    fun saveFinanceLog(
        id: String?,
        type: String,
        description: String,
        amount: Long,
        date: String
    ) {
        if (description.isBlank() || amount <= 0L) {
            showToast("Keterangan dan nominal wajib diisi!", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            val existing = if (id != null) financeLogs.value.find { it.id == id } else null
            if (existing?.isAuto == true && _currentUser.value?.role != UserRole.OWNER) {
                showToast("Hanya Owner yang dapat mengedit mutasi otomatis!", ToastType.ERROR)
                return@launch
            }
            val log = FinanceLog(
                id = id ?: "FIN-${System.currentTimeMillis()}",
                date = date,
                type = type,
                category = existing?.category ?: "Operasional / Lainnya",
                description = description.trim(),
                amount = amount,
                isAuto = existing?.isAuto ?: false
            )
            repository.upsertFinanceLog(log)
            showToast(if (id != null) "Catatan keuangan diperbarui!" else "Catatan keuangan berhasil ditambahkan!", ToastType.SUCCESS)
        }
    }

    fun deleteFinanceLog(log: FinanceLog) {
        if (log.isAuto && _currentUser.value?.role != UserRole.OWNER) {
            showToast("Hanya Owner yang dapat menghapus mutasi otomatis!", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            repository.deleteFinanceLog(log.id)
            showToast("Catatan kas dihapus.", ToastType.INFO)
        }
    }

    fun saveDebt(
        id: String?,
        customerName: String,
        customerWa: String,
        note: String,
        amount: Long,
        date: String
    ) {
        if (customerName.isBlank() || note.isBlank() || amount <= 0L) {
            showToast("Lengkapi data hutang pelanggan!", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            val existing = if (id != null) debts.value.find { it.id == id } else null
            val paid = existing?.paidAmount ?: 0L
            val record = DebtRecord(
                id = id ?: "DBT-${System.currentTimeMillis()}",
                customerName = customerName.trim(),
                customerWa = customerWa.trim(),
                note = note.trim(),
                amount = amount,
                paidAmount = paid,
                date = date,
                status = if (amount - paid <= 0L) "LUNAS" else "BELUM LUNAS"
            )
            repository.upsertDebt(record)
            showToast(if (id != null) "Data hutang diperbarui!" else "Catatan hutang pelanggan berhasil disimpan!", ToastType.SUCCESS)
        }
    }

    fun payDebt(debtId: String, amount: Long) {
        if (amount <= 0L) return
        viewModelScope.launch {
            val paid = repository.payDebt(debtId, amount)
            if (paid > 0L) {
                showToast("Pembayaran ${formatRupiah(paid)} diterima & masuk kas!", ToastType.SUCCESS)
            }
        }
    }

    fun deleteDebt(debt: DebtRecord) {
        viewModelScope.launch {
            repository.deleteDebt(debt.id)
            showToast("Data hutang dihapus.", ToastType.INFO)
        }
    }

    // ==================== PENGATURAN & PEGAWAI ====================
    fun saveUserProfile(name: String, wa: String, address: String) {
        val current = _currentUser.value ?: return
        if (name.isBlank() || wa.isBlank()) {
            showToast("Nama dan WhatsApp wajib diisi!", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            val updated = current.copy(name = name.trim(), wa = wa.trim(), address = address.trim())
            repository.saveSession(updated)
            _currentUser.value = updated
            showToast("Profil user berhasil disimpan!", ToastType.SUCCESS)
        }
    }

    fun saveStoreSettings(updated: StoreSettings) {
        if (_currentUser.value?.role != UserRole.OWNER) {
            showToast("Hanya Owner yang dapat menyimpan profil toko!", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            repository.saveSettings(updated.copy(ownerPin = updated.ownerPin.ifBlank { "1234" }))
            showToast("Profil toko & pengaturan Owner berhasil disimpan!", ToastType.SUCCESS)
        }
    }

    fun saveSyncRoomCode(roomCode: String) {
        val cleaned = roomCode.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "")
        if (cleaned.isBlank()) {
            showToast("Kode ruang toko tidak boleh kosong!", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            val current = repository.getSettingsOnce()
            repository.saveSettings(current.copy(syncRoomCode = cleaned))
            showToast("Kode ruang toko diperbarui: $cleaned", ToastType.SUCCESS)
        }
    }

    fun saveStaff(
        id: String?,
        name: String,
        wa: String,
        address: String,
        pin: String,
        active: Boolean
    ) {
        if (_currentUser.value?.role != UserRole.OWNER) {
            showToast("Hanya Owner yang dapat mengelola akun pegawai!", ToastType.ERROR)
            return
        }
        if (name.isBlank() || wa.isBlank() || pin.isBlank()) {
            showToast("Nama, Nomor WA, dan PIN Pegawai wajib diisi!", ToastType.ERROR)
            return
        }
        viewModelScope.launch {
            val staff = StaffAccount(
                id = id ?: "STF-${System.currentTimeMillis()}",
                name = name.trim(),
                wa = wa.trim(),
                address = address.trim(),
                pin = pin.trim(),
                active = active
            )
            repository.upsertStaff(staff)
            showToast(if (id != null) "Data akun pegawai diperbarui!" else "Akun pegawai baru berhasil didaftarkan!", ToastType.SUCCESS)
        }
    }

    fun toggleStaffActive(staff: StaffAccount) {
        if (_currentUser.value?.role != UserRole.OWNER) return
        viewModelScope.launch {
            val updated = staff.copy(active = !staff.active)
            repository.upsertStaff(updated)
            showToast(
                "Status pegawai \"${staff.name}\" diubah menjadi ${if (updated.active) "AKTIF" else "NONAKTIF"}.",
                ToastType.INFO
            )
        }
    }

    fun deleteStaff(staff: StaffAccount) {
        if (_currentUser.value?.role != UserRole.OWNER) return
        viewModelScope.launch {
            repository.deleteStaff(staff.id)
            showToast("Akun pegawai dihapus.", ToastType.INFO)
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun restoreBackupJson(rawJson: String) {
        viewModelScope.launch {
            repository.restoreBackupJson(rawJson)
                .onSuccess {
                    showToast("Data berhasil dipulihkan dari backup!", ToastType.SUCCESS)
                }
                .onFailure {
                    showToast("Gagal membaca file JSON! Pastikan file backup valid.", ToastType.ERROR)
                }
        }
    }

    // ==================== KATALOG PUBLIK ====================
    fun addToPublicCart(productId: String) {
        val prod = products.value.find { it.id == productId } ?: return
        if (prod.stock <= 0) return
        val current = _publicCart.value.find { it.productId == productId }
        if (current != null && current.qty + 1 > prod.stock) {
            showToast("Maksimal stok tersedia tercapai", ToastType.WARNING)
            return
        }
        _publicCart.update { list ->
            val idx = list.indexOfFirst { it.productId == productId }
            if (idx >= 0) {
                list.toMutableList().apply { this[idx] = this[idx].copy(qty = this[idx].qty + 1) }
            } else {
                list + PublicCartItem(prod.id, prod.name, prod.sellPrice, 1)
            }
        }
        showToast("${prod.name} ditambahkan ke keranjang", ToastType.SUCCESS)
    }

    fun updatePublicCartQty(index: Int, delta: Int) {
        val list = _publicCart.value
        val item = list.getOrNull(index) ?: return
        val prod = products.value.find { it.id == item.productId }
        val maxStock = prod?.stock ?: item.qty
        val next = item.qty + delta
        if (next <= 0) {
            _publicCart.value = list.toMutableList().apply { removeAt(index) }
        } else if (next > maxStock) {
            showToast("Maksimal stok tersedia tercapai", ToastType.WARNING)
        } else {
            _publicCart.value = list.toMutableList().apply { this[index] = item.copy(qty = next) }
        }
    }

    class Factory(private val repository: VeesRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ShopViewModel(repository) as T
        }
    }
}
