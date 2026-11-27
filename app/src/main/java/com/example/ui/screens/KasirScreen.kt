package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.BarcodeScannerMode
import com.example.model.CartItem
import com.example.model.Product
import com.example.model.ProductBarcodeVariant
import com.example.model.StoreSettings
import com.example.model.ToastType
import com.example.model.TransactionRecord
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.BarcodeSimulatorDialog
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber800
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Gold600
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.Navy100
import com.example.ui.theme.Navy50
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.util.buildReceiptPlainText
import com.example.util.formatDateTimeIndo
import com.example.util.formatRupiah
import com.example.util.formatStockWithCarton
import com.example.util.printThermalReceipt
import com.example.util.sharePlainText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirScreen(
    settings: StoreSettings,
    products: List<Product>,
    searchQuery: String,
    selectedCategory: String,
    cart: List<CartItem>,
    discount: Long,
    activeReceipt: TransactionRecord?,
    onSearchChange: (String) -> Unit,
    onSearchEnter: () -> Boolean,
    onSelectCategory: (String) -> Unit,
    onFindByBarcode: (String) -> Pair<Product, String>?,
    onAddToCart: (String, Int, String) -> Unit,
    onUpdateCartQty: (Int, Int) -> Unit,
    onSetCartQtyDirect: (Int, Int) -> Unit,
    onClearCart: () -> Unit,
    onDiscountChange: (Long) -> Unit,
    onCheckout: (method: String, status: String, cashReceived: Long, customerName: String, customerWa: String, onSuccess: () -> Unit) -> Unit,
    onDismissReceipt: () -> Unit,
    onShowToast: (String, ToastType) -> Unit
) {
    var showCartSheet by remember { mutableStateOf(false) }
    var showScannerDialog by remember { mutableStateOf(false) }
    var showSimulatorDialog by remember { mutableStateOf(false) }
    var variantSelectorProduct by remember { mutableStateOf<Product?>(null) }

    val categories = remember(products) {
        listOf("ALL") + products.map { it.category }.filter { it.isNotBlank() }.distinct()
    }

    val filteredProducts = remember(products, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        products.filter { p ->
            val matchCat = selectedCategory == "ALL" || p.category == selectedCategory
            val matchText = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.category.lowercase().contains(q) ||
                p.barcodes.any { it.code.lowercase().contains(q) || it.variant.lowercase().contains(q) }
            matchCat && matchText
        }
    }

    val totalCartItems = cart.sumOf { it.qty }
    val subtotal = cart.sumOf { it.price * it.qty }
    val appliedDiscount = discount.coerceIn(0L, subtotal)
    val grandTotal = (subtotal - appliedDiscount).coerceAtLeast(0L)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search & Barcode Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Slate200),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Scan barcode atau ketik nama barang...", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = { Icon(Icons.Default.QrCode, contentDescription = null, tint = Navy600, modifier = Modifier.size(20.dp)) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Hapus Pencarian", tint = Slate400, modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearchEnter() }),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pos_search_input")
                        )

                        Button(
                            onClick = { showScannerDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold400, contentColor = Navy900),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("pos_camera_scan_button")
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = stringResource(R.string.cd_scan_barcode), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Scan", style = MaterialTheme.typography.labelLarge)
                        }

                        Surface(
                            color = Navy600,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .size(52.dp)
                                .clickable { showSimulatorDialog = true }
                                .testTag("pos_simulator_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = stringResource(R.string.cd_barcode_list),
                                    tint = Gold400,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Category Pills
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            val active = selectedCategory == cat
                            FilterChip(
                                selected = active,
                                onClick = { onSelectCategory(cat) },
                                label = {
                                    Text(
                                        text = if (cat == "ALL") "Semua" else cat,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Navy600,
                                    selectedLabelColor = Gold400,
                                    containerColor = Slate100,
                                    labelColor = Slate700
                                ),
                                border = null,
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }
            }

            // Product Grid
            if (filteredProducts.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text("Tidak ada produk yang cocok", style = MaterialTheme.typography.titleMedium, color = Slate600)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Coba kata kunci lain atau tambah barang baru di menu Barang.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    contentPadding = PaddingValues(bottom = 92.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredProducts, key = { it.id }) { prod ->
                        PosProductCard(
                            product = prod,
                            onClick = {
                                if (prod.stock <= 0) {
                                    onShowToast("Stok ${prod.name} habis!", ToastType.WARNING)
                                } else {
                                    val namedVariants = prod.barcodes.filter { it.variant.isNotBlank() }
                                    val hasCartonOption = prod.packSize > 1 && prod.stock >= prod.packSize
                                    if (namedVariants.size > 1 || hasCartonOption) {
                                        variantSelectorProduct = prod
                                    } else if (namedVariants.size == 1) {
                                        onAddToCart(prod.id, 1, namedVariants.first().variant.trim())
                                    } else {
                                        onAddToCart(prod.id, 1, "")
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        // Floating Cart Bar
        Surface(
            color = Navy600,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, Gold400.copy(alpha = 0.75f)),
            shadowElevation = 10.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .clickable { showCartSheet = true }
                .testTag("pos_floating_cart_bar")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    BadgedBox(
                        badge = {
                            Badge(containerColor = Rose600, contentColor = Color.White) {
                                Text("$totalCartItems", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(Gold400, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = stringResource(R.string.cd_cart),
                                tint = Navy900,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (totalCartItems > 0) "Keranjang Belanja ($totalCartItems pcs)" else "Keranjang Belanja",
                            color = Slate200,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formatRupiah(grandTotal),
                            color = Gold400,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Lihat Keranjang ->",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }

    // Cart Bottom Sheet
    if (showCartSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = null
        ) {
            CartDrawerContent(
                products = products,
                cart = cart,
                discount = discount,
                subtotal = subtotal,
                grandTotal = grandTotal,
                onUpdateCartQty = onUpdateCartQty,
                onSetCartQtyDirect = onSetCartQtyDirect,
                onClearCart = onClearCart,
                onDiscountChange = onDiscountChange,
                onCheckout = { method, status, cash, custName, custWa ->
                    onCheckout(method, status, cash, custName, custWa) {
                        showCartSheet = false
                    }
                },
                onClose = { showCartSheet = false }
            )
        }
    }

    // Variant & Carton Selector Dialog
    variantSelectorProduct?.let { prod ->
        VariantSelectorDialog(
            product = prod,
            onConfirm = { selections ->
                val totalReq = selections.sumOf { it.second }
                if (totalReq <= 0) {
                    onShowToast("Pilih minimal 1 pcs atau karton terlebih dahulu.", ToastType.WARNING)
                } else if (totalReq > prod.stock) {
                    onShowToast("Jumlah melebihi sisa stok (${prod.stock} pcs)!", ToastType.ERROR)
                } else {
                    selections.forEach { (variantName, qty) ->
                        if (qty > 0) onAddToCart(prod.id, qty, variantName)
                    }
                    variantSelectorProduct = null
                }
            },
            onDismiss = { variantSelectorProduct = null }
        )
    }

    // Barcode Scanner Dialog
    if (showScannerDialog) {
        BarcodeScannerDialog(
            mode = BarcodeScannerMode.POS,
            onBarcodeScanned = { code ->
                val match = onFindByBarcode(code)
                if (match != null) {
                    onAddToCart(match.first.id, 1, match.second)
                    true
                } else {
                    onShowToast("Barcode \"$code\" belum terdaftar di produk!", ToastType.WARNING)
                    false
                }
            },
            onOpenSimulator = { showSimulatorDialog = true },
            onDismiss = { showScannerDialog = false }
        )
    }

    // Barcode Simulator Dialog
    if (showSimulatorDialog) {
        BarcodeSimulatorDialog(
            products = products,
            onSimulateScan = { code ->
                val match = onFindByBarcode(code)
                if (match != null) {
                    onAddToCart(match.first.id, 1, match.second)
                } else {
                    onShowToast("Barcode tidak ditemukan!", ToastType.WARNING)
                }
            },
            onDismiss = { showSimulatorDialog = false }
        )
    }

    // Thermal Receipt Dialog
    activeReceipt?.let { trx ->
        ThermalReceiptDialog(
            settings = settings,
            trx = trx,
            onDismiss = onDismissReceipt
        )
    }
}

@Composable
private fun PosProductCard(
    product: Product,
    onClick: () -> Unit
) {
    val isOut = product.stock <= 0
    val isLow = !isOut && product.stock <= product.minStock
    val stockLabel = formatStockWithCarton(product.stock, product.packSize, product.cartonStock)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isOut) 0.6f else 1f)
            .clickable(enabled = !isOut, onClick = onClick)
            .testTag("pos_product_card_${product.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                ProductThumbnail(
                    imageSource = product.images.firstOrNull(),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = when {
                        isOut -> Slate800
                        isLow -> Rose600
                        else -> Navy600.copy(alpha = 0.94f)
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Stok: $stockLabel",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(11.dp)) {
                Text(
                    text = product.category.uppercase(),
                    color = Gold600,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate800,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = formatRupiah(product.sellPrice),
                    style = MaterialTheme.typography.titleMedium,
                    color = Navy600,
                    fontWeight = FontWeight.Black
                )
                if (product.packSize > 1) {
                    Text(
                        text = "1 Karton = ${product.packSize} pcs (${formatRupiah(product.sellPrice * product.packSize)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate500,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CartDrawerContent(
    products: List<Product>,
    cart: List<CartItem>,
    discount: Long,
    subtotal: Long,
    grandTotal: Long,
    onUpdateCartQty: (Int, Int) -> Unit,
    onSetCartQtyDirect: (Int, Int) -> Unit,
    onClearCart: () -> Unit,
    onDiscountChange: (Long) -> Unit,
    onCheckout: (method: String, status: String, cashReceived: Long, customerName: String, customerWa: String) -> Unit,
    onClose: () -> Unit
) {
    var paymentMethod by remember { mutableStateOf("Offline") }
    var paymentStatus by remember { mutableStateOf("Lunas") }
    var cashInput by remember { mutableStateOf("") }
    var discountInput by remember(discount) { mutableStateOf(if (discount > 0) discount.toString() else "") }
    var debtName by remember { mutableStateOf("") }
    var debtWa by remember { mutableStateOf("") }

    val cashReceived = cashInput.toLongOrNull() ?: 0L
    val change = if (paymentStatus == "Hutang") 0L else (cashReceived - grandTotal).coerceAtLeast(0L)
    val totalPcs = cart.sumOf { it.qty }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 680.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy600)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Gold400, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Navy900, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Keranjang Belanja", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text("$totalPcs pcs dipilih", color = Gold400, style = MaterialTheme.typography.labelSmall)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onClearCart) {
                    Icon(Icons.Default.Delete, contentDescription = "Kosongkan Keranjang", tint = Color.White)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }
        }

        // Scrollable Body
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (cart.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(Slate100, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Slate400)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Keranjang masih kosong", style = MaterialTheme.typography.titleMedium, color = Slate600)
                    Text(
                        "Ketuk produk di katalog atau scan barcode untuk memulai transaksi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                cart.forEachIndexed { idx, item ->
                    val prod = products.find { it.id == item.productId }
                    val packSize = prod?.packSize ?: 1
                    val remainingStock = prod?.stock ?: 0
                    val cartonInfo = if (packSize > 1 && item.qty >= packSize) {
                        " (${formatStockWithCarton(item.qty, packSize)})"
                    } else ""

                    Surface(
                        color = Slate50,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.labelLarge, color = Slate800)
                                    if (item.variant.isNotBlank()) {
                                        Surface(color = Gold100, shape = RoundedCornerShape(6.dp), modifier = Modifier.padding(top = 2.dp)) {
                                            Text(
                                                text = item.variant,
                                                color = Navy900,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${formatRupiah(item.price)} x ${item.qty} pcs$cartonInfo = ${formatRupiah(item.price * item.qty)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Navy600,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Sisa stok toko: ${formatStockWithCarton(remainingStock, packSize, prod?.cartonStock)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate400,
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .background(Color.White, RoundedCornerShape(10.dp))
                                        .border(1.dp, Slate200, RoundedCornerShape(10.dp))
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(Slate100, RoundedCornerShape(7.dp))
                                            .clickable { onUpdateCartQty(idx, -1) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("-", fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = "${item.qty}",
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(Slate100, RoundedCornerShape(7.dp))
                                            .clickable { onUpdateCartQty(idx, 1) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("+", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (packSize > 1) {
                                HorizontalDivider(color = Slate200)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("1 Karton = $packSize pcs", style = MaterialTheme.typography.labelSmall, color = Slate500)
                                    Surface(
                                        color = Navy600,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.clickable { onUpdateCartQty(idx, packSize) }
                                    ) {
                                        Text(
                                            text = "+1 Karton ($packSize pcs)",
                                            color = Gold400,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Totals & Discount Box
            Surface(
                color = Slate50,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal Belanja", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        Text(formatRupiah(subtotal), style = MaterialTheme.typography.labelLarge, color = Slate700)
                    }
                    Text("Diskon / Potongan (Rp)", style = MaterialTheme.typography.labelMedium, color = Rose600)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(2000L to "-2rb", 5000L to "-5rb", 10000L to "-10rb").forEach { (amt, lbl) ->
                            Surface(
                                color = Rose50,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Rose100),
                                modifier = Modifier.clickable {
                                    val next = discount + amt
                                    discountInput = next.toString()
                                    onDiscountChange(next)
                                }
                            ) {
                                Text(lbl, color = Rose600, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                            }
                        }
                        OutlinedTextField(
                            value = discountInput,
                            onValueChange = { raw ->
                                val clean = raw.filter { it.isDigit() }
                                discountInput = clean
                                onDiscountChange(clean.toLongOrNull() ?: 0L)
                            },
                            placeholder = { Text("0") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = Slate200)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Akhir", style = MaterialTheme.typography.labelLarge, color = Slate700)
                        Text(formatRupiah(grandTotal), style = MaterialTheme.typography.titleLarge, color = Navy600, fontWeight = FontWeight.Black)
                    }
                }
            }

            // Payment Method & Status
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Metode Pembayaran", style = MaterialTheme.typography.labelMedium, color = Slate600)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Offline" to "Offline (Tunai/QRIS)", "Online" to "Online (Transfer/WA)").forEach { (value, label) ->
                        FilterChip(
                            selected = paymentMethod == value,
                            onClick = { paymentMethod = value },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy600,
                                selectedLabelColor = Gold400
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Status Pembayaran", style = MaterialTheme.typography.labelMedium, color = Slate600)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Lunas" to "Lunas", "Hutang" to "Hutang Pelanggan").forEach { (value, label) ->
                        FilterChip(
                            selected = paymentStatus == value,
                            onClick = { paymentStatus = value },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (value == "Hutang") Rose600 else Navy600,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (paymentStatus == "Hutang") {
                Surface(
                    color = Amber50,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Amber200)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Data Pelanggan (Wajib untuk Hutang)", style = MaterialTheme.typography.labelMedium, color = Amber800)
                        OutlinedTextField(
                            value = debtName,
                            onValueChange = { debtName = it },
                            label = { Text("Nama Pelanggan *") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = debtWa,
                            onValueChange = { debtWa = it },
                            label = { Text("Nomor WhatsApp Pelanggan") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Uang Diterima (Rp)", style = MaterialTheme.typography.labelMedium, color = Slate600)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = Navy100,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { cashInput = grandTotal.toString() }
                            ) {
                                Text("Uang Pas", color = Navy700, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                            }
                            Surface(
                                color = Slate200,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { cashInput = ((cashInput.toLongOrNull() ?: 0L) + 50000L).toString() }
                            ) {
                                Text("+50rb", color = Slate700, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                            }
                            Surface(
                                color = Slate200,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { cashInput = ((cashInput.toLongOrNull() ?: 0L) + 100000L).toString() }
                            ) {
                                Text("+100rb", color = Slate700, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                            }
                        }
                    }
                    OutlinedTextField(
                        value = cashInput,
                        onValueChange = { cashInput = it.filter { c -> c.isDigit() } },
                        placeholder = { Text("0") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_cash_received_input")
                    )
                    Surface(
                        color = Slate50,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Kembalian", style = MaterialTheme.typography.labelLarge, color = Slate600)
                            Text(
                                text = formatRupiah(change),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (cashReceived in 1 until grandTotal) Rose600 else Emerald600,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onCheckout(paymentMethod, paymentStatus, cashReceived, debtName, debtWa) },
                colors = ButtonDefaults.buttonColors(containerColor = Navy600, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pos_checkout_button")
            ) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = Gold400, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Bayar & Cetak Struk", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun VariantSelectorDialog(
    product: Product,
    onConfirm: (List<Pair<String, Int>>) -> Unit,
    onDismiss: () -> Unit
) {
    val variants = remember(product) {
        if (product.barcodes.isNotEmpty()) product.barcodes
        else listOf(ProductBarcodeVariant(code = "", variant = "Standar", qty = product.stock, cartonQty = product.cartonStock))
    }
    val pcsMap = remember(product.id) {
        mutableStateMapOf<Int, Int>().apply {
            variants.indices.forEach { put(it, if (it == 0) 1 else 0) }
        }
    }
    val ktnMap = remember(product.id) {
        mutableStateMapOf<Int, Int>().apply {
            variants.indices.forEach { put(it, 0) }
        }
    }

    val packSize = product.packSize.coerceAtLeast(1)
    val totalPcs = variants.indices.sumOf { idx ->
        (pcsMap[idx] ?: 0) + (ktnMap[idx] ?: 0) * packSize
    }
    val totalAmount = totalPcs * product.sellPrice

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.name, style = MaterialTheme.typography.titleMedium, color = Navy600)
                        Text(
                            text = "Sisa stok: ${formatStockWithCarton(product.stock, packSize, product.cartonStock)} • ${formatRupiah(product.sellPrice)}/pcs",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                Text(
                    text = "Atur jumlah beli Pcs dan Karton untuk masing-masing varian:",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 300.dp)
                ) {
                    itemsIndexed(variants) { idx, variant ->
                        val vName = variant.variant.ifBlank { "Varian ${idx + 1}" }
                        val pcsVal = pcsMap[idx] ?: 0
                        val ktnVal = ktnMap[idx] ?: 0

                        Surface(
                            color = Slate50,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Slate200)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(vName, style = MaterialTheme.typography.labelLarge, color = Slate900)
                                    Text("${formatRupiah(product.sellPrice)}/pcs", style = MaterialTheme.typography.labelMedium, color = Navy600)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StepperBox(
                                        label = "Pcs",
                                        value = pcsVal,
                                        onStep = { delta -> pcsMap[idx] = (pcsVal + delta).coerceAtLeast(0) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    StepperBox(
                                        label = "Ktn",
                                        value = ktnVal,
                                        onStep = { delta -> ktnMap[idx] = (ktnVal + delta).coerceAtLeast(0) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val selections = variants.mapIndexed { idx, v ->
                            val vName = v.variant.trim().ifBlank { "Varian ${idx + 1}" }
                            val qty = (pcsMap[idx] ?: 0) + (ktnMap[idx] ?: 0) * packSize
                            vName to qty
                        }.filter { it.second > 0 }
                        onConfirm(selections)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Masukkan ke Keranjang ($totalPcs pcs • ${formatRupiah(totalAmount)})",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperBox(
    label: String,
    value: Int,
    onStep: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(10.dp))
            .border(1.dp, Slate200, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Slate600)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(Slate100, RoundedCornerShape(6.dp))
                    .clickable { onStep(-1) },
                contentAlignment = Alignment.Center
            ) {
                Text("-", fontWeight = FontWeight.Bold)
            }
            Text("$value", style = MaterialTheme.typography.labelLarge)
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(Slate100, RoundedCornerShape(6.dp))
                    .clickable { onStep(1) },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ThermalReceiptDialog(
    settings: StoreSettings,
    trx: TransactionRecord,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 640.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Navy600)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Struk Transaksi", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StoreLogoAvatar(logoValue = settings.logo, size = 56.dp, borderWidth = 1.dp, borderColor = Slate200)
                        Spacer(Modifier.height(6.dp))
                        Text(settings.storeName.uppercase(), fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(settings.slogan, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = Slate600)
                        if (settings.address.isNotBlank()) {
                            Text(settings.address, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = Slate600, textAlign = TextAlign.Center)
                        }
                    }

                    HorizontalDivider(color = Slate400)

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        ReceiptRow("No. Nota:", "#${trx.id}", boldValue = true)
                        ReceiptRow("Tanggal:", formatDateTimeIndo(trx.date))
                        ReceiptRow("Kasir:", trx.cashier)
                        ReceiptRow("Metode:", trx.method)
                        if (trx.customerName.isNotBlank()) {
                            ReceiptRow("Pelanggan:", trx.customerName, boldValue = true)
                        }
                    }

                    HorizontalDivider(color = Slate400)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        trx.items.forEach { it ->
                            Column {
                                val varLabel = if (it.variant.isNotBlank()) " (${it.variant})" else ""
                                Text("${it.name}$varLabel", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${it.qty} pcs x ${formatRupiah(it.price)}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = Slate600)
                                    Text(formatRupiah(it.qty * it.price), fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = Slate400)

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        ReceiptRow("Subtotal", formatRupiah(trx.subtotal))
                        if (trx.discount > 0L) {
                            ReceiptRow("Diskon / Potongan", "- ${formatRupiah(trx.discount)}", valueColor = Rose600, boldValue = true)
                        }
                        ReceiptRow("TOTAL BELANJA", formatRupiah(trx.total), boldLabel = true, boldValue = true)
                        ReceiptRow("Status Bayar", trx.status.uppercase(), boldValue = true)
                        ReceiptRow("Uang Diterima", formatRupiah(trx.cashReceived))
                        ReceiptRow("Kembalian", formatRupiah(trx.change), boldLabel = true, boldValue = true)
                    }

                    HorizontalDivider(color = Slate400)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terima kasih telah berbelanja!", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, color = Slate600)
                        Text("Happy Shopping Gais", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = Slate600)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate50)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { printThermalReceipt(context, settings, trx) },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold400, contentColor = Navy900),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Print, contentDescription = stringResource(R.string.cd_print), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cetak", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { sharePlainText(context, "Struk ${trx.id}", buildReceiptPlainText(settings, trx)) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = stringResource(R.string.cd_share), modifier = Modifier.size(16.dp))
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Selesai", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    boldLabel: Boolean = false,
    boldValue: Boolean = false,
    valueColor: Color = Slate900
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            fontFamily = MonoFontFamily,
            fontWeight = if (boldLabel) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.labelSmall,
            color = Slate700
        )
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            fontWeight = if (boldValue) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.labelSmall,
            color = valueColor
        )
    }
}
