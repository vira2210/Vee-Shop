package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.BarcodeScannerMode
import com.example.model.Product
import com.example.model.ProductBarcodeVariant
import com.example.model.ProductFilterTab
import com.example.model.StoreSettings
import com.example.model.ToastType
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.VeesConfirmDialog
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold300
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold50
import com.example.ui.theme.Gold600
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.Navy200
import com.example.ui.theme.Navy50
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.util.copyTextToClipboard
import com.example.util.formatRupiah
import com.example.util.formatStockWithCarton
import com.example.util.openWhatsAppMessage
import com.example.util.sharePlainText
import kotlinx.coroutines.launch

@Composable
fun BarangScreen(
    settings: StoreSettings,
    products: List<Product>,
    filterTab: ProductFilterTab,
    selectedCategory: String,
    searchQuery: String,
    onSelectFilterTab: (ProductFilterTab) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSaveProduct: (
        id: String?,
        name: String,
        category: String,
        buyPrice: Long,
        sellPrice: Long,
        packSize: Int,
        minStock: Int,
        mainImage: String,
        variants: List<ProductBarcodeVariant>
    ) -> Unit,
    onDeleteProduct: (Product) -> Unit,
    onPersistPickedImage: suspend (Uri, String) -> String?,
    onOpenPublicCatalogHighlight: (String) -> Unit,
    onShowToast: (String, ToastType) -> Unit
) {
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showProductForm by remember { mutableStateOf(false) }
    var deletingProduct by remember { mutableStateOf<Product?>(null) }
    var sharingProduct by remember { mutableStateOf<Product?>(null) }
    val cardImageIndex = remember { mutableStateMapOf<String, Int>() }

    val lowStockCount = remember(products) { products.count { it.stock <= it.minStock } }
    val categories = remember(products) {
        listOf("ALL") + products.map { it.category }.filter { it.isNotBlank() }.distinct()
    }

    val filteredProducts = remember(products, filterTab, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        products.filter { p ->
            val matchTab = when (filterTab) {
                ProductFilterTab.ALL -> true
                ProductFilterTab.LOW_STOCK -> p.stock <= p.minStock
                ProductFilterTab.CATEGORY -> selectedCategory == "ALL" || p.category == selectedCategory
            }
            val matchSearch = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.category.lowercase().contains(q) ||
                p.barcodes.any { it.code.lowercase().contains(q) || it.variant.lowercase().contains(q) }
            matchTab && matchSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Manajemen Barang", style = MaterialTheme.typography.headlineMedium, color = Navy600)
                Text("Kelola stok produk", style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
            Button(
                onClick = {
                    editingProduct = null
                    showProductForm = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Navy600, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("add_product_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Gold400, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Tambah Barang", style = MaterialTheme.typography.labelLarge)
            }
        }

        // Filter & Search Card
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Slate200)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filterTab == ProductFilterTab.ALL,
                            onClick = { onSelectFilterTab(ProductFilterTab.ALL) },
                            label = { Text("Semua Barang (${products.size})", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy600,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterTab == ProductFilterTab.LOW_STOCK,
                            onClick = { onSelectFilterTab(ProductFilterTab.LOW_STOCK) },
                            label = { Text("Stok Menipis ($lowStockCount)", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy600,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterTab == ProductFilterTab.CATEGORY,
                            onClick = { onSelectFilterTab(ProductFilterTab.CATEGORY) },
                            label = { Text("Kategori", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy600,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                if (filterTab == ProductFilterTab.CATEGORY) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { onSelectCategory(cat) },
                                label = { Text(if (cat == "ALL") "Semua Kategori" else cat, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Gold400,
                                    selectedLabelColor = Navy900
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari nama atau barcode...", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate400, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Product List
        if (filteredProducts.isEmpty()) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Belum ada data barang yang sesuai.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(28.dp)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 290.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredProducts, key = { it.id }) { prod ->
                    val imgs = prod.images
                    val curIdx = cardImageIndex[prod.id] ?: 0
                    val mainImg = if (imgs.isNotEmpty()) imgs[curIdx % imgs.size] else null
                    val isLow = prod.stock <= prod.minStock

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, Slate200, RoundedCornerShape(14.dp))
                                        .clickable(enabled = imgs.size > 1) {
                                            cardImageIndex[prod.id] = (curIdx + 1) % imgs.size
                                        }
                                ) {
                                    ProductThumbnail(
                                        imageSource = mainImg,
                                        contentDescription = prod.name,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (imgs.size > 1) {
                                        Surface(
                                            color = Navy900.copy(alpha = 0.8f),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(4.dp)
                                        ) {
                                            Text(
                                                text = "${(curIdx % imgs.size) + 1}/${imgs.size}",
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = prod.category.uppercase(),
                                            color = Gold600,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            color = if (isLow) Rose100 else Emerald100,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = formatStockWithCarton(prod.stock, prod.packSize, prod.cartonStock),
                                                color = if (isLow) Rose600 else Emerald600,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(prod.name, style = MaterialTheme.typography.titleMedium, color = Slate900, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Beli: ${formatRupiah(prod.buyPrice)}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                                        Text("Jual: ${formatRupiah(prod.sellPrice)}", style = MaterialTheme.typography.bodySmall, color = Navy600, fontWeight = FontWeight.Bold)
                                    }
                                    if (prod.barcodes.isNotEmpty()) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            items(prod.barcodes) { b ->
                                                Surface(color = Slate100, shape = RoundedCornerShape(6.dp)) {
                                                    Text(
                                                        text = "${b.variant.ifBlank { "Varian" }}: ${b.qty} pcs, ${b.cartonQty} ktn",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Slate600,
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = Slate100)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Gold50,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Gold300),
                                    modifier = Modifier.clickable { sharingProduct = prod }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = stringResource(R.string.cd_share), tint = Navy800, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Bagikan", style = MaterialTheme.typography.labelMedium, color = Navy800)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        color = Navy50,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.clickable {
                                            editingProduct = prod
                                            showProductForm = true
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_edit), tint = Navy700, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Edit", style = MaterialTheme.typography.labelMedium, color = Navy700)
                                        }
                                    }
                                    Surface(
                                        color = Rose50,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.clickable { deletingProduct = prod }
                                    ) {
                                        Box(modifier = Modifier.padding(8.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_delete), tint = Rose600, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProductForm) {
        ProductFormDialog(
            initialProduct = editingProduct,
            existingCategories = (listOf("Minuman", "Makanan", "Sembako", "Perawatan") + products.map { it.category }.filter { it.isNotBlank() }).distinct(),
            onPersistPickedImage = onPersistPickedImage,
            onSave = { name, cat, buy, sell, pack, minStock, mainImg, variants ->
                onSaveProduct(editingProduct?.id, name, cat, buy, sell, pack, minStock, mainImg, variants)
                showProductForm = false
            },
            onDismiss = { showProductForm = false }
        )
    }

    deletingProduct?.let { prod ->
        VeesConfirmDialog(
            title = "Hapus Barang",
            message = "Hapus produk \"${prod.name}\" dari daftar inventaris?",
            isDestructive = true,
            onConfirm = {
                onDeleteProduct(prod)
                deletingProduct = null
            },
            onDismiss = { deletingProduct = null }
        )
    }

    sharingProduct?.let { prod ->
        ShareProductDialog(
            settings = settings,
            product = prod,
            onCopy = { text ->
                onShowToast("Info katalog produk disalin!", ToastType.SUCCESS)
            },
            onPreviewCatalog = {
                sharingProduct = null
                onOpenPublicCatalogHighlight(prod.id)
            },
            onDismiss = { sharingProduct = null }
        )
    }
}

@Composable
private fun ProductFormDialog(
    initialProduct: Product?,
    existingCategories: List<String>,
    onPersistPickedImage: suspend (Uri, String) -> String?,
    onSave: (
        name: String,
        category: String,
        buyPrice: Long,
        sellPrice: Long,
        packSize: Int,
        minStock: Int,
        mainImage: String,
        variants: List<ProductBarcodeVariant>
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var category by remember { mutableStateOf(initialProduct?.category ?: "") }
    var buyPriceStr by remember { mutableStateOf(initialProduct?.buyPrice?.toString() ?: "") }
    var sellPriceStr by remember { mutableStateOf(initialProduct?.sellPrice?.toString() ?: "") }
    var packSizeStr by remember { mutableStateOf((initialProduct?.packSize ?: 24).toString()) }
    var mainImage by remember { mutableStateOf(initialProduct?.images?.firstOrNull() ?: "") }

    val variants = remember {
        mutableStateListOf<ProductBarcodeVariant>().apply {
            val initial = initialProduct?.barcodes
            if (!initial.isNullOrEmpty()) {
                addAll(initial)
            } else if (initialProduct != null) {
                add(ProductBarcodeVariant(qty = initialProduct.stock, cartonQty = initialProduct.cartonStock))
            } else {
                add(ProductBarcodeVariant())
            }
        }
    }

    var scanningRowIndex by remember { mutableStateOf<Int?>(null) }
    var pickingVariantImageIndex by remember { mutableIntStateOf(-1) }

    val mainPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onPersistPickedImage(uri, "prod_main")
                if (path != null) mainImage = path
            }
        }
    }

    val variantPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val idx = pickingVariantImageIndex
        if (uri != null && idx in variants.indices) {
            scope.launch {
                val path = onPersistPickedImage(uri, "prod_var")
                if (path != null) {
                    variants[idx] = variants[idx].copy(image = path)
                    if (mainImage.isBlank()) mainImage = path
                }
            }
        }
    }

    val totalPcs = variants.sumOf { it.qty.coerceAtLeast(0) }
    val totalCarton = variants.sumOf { it.cartonQty.coerceAtLeast(0) }
    val buyPrice = buyPriceStr.toLongOrNull() ?: 0L
    val sellPrice = sellPriceStr.toLongOrNull() ?: 0L
    val packSize = (packSizeStr.toIntOrNull() ?: 24).coerceAtLeast(1)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Slate50,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 720.dp)
        ) {
            Column {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Navy600)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                        }
                        Text(
                            text = if (initialProduct != null) "Edit Barang" else "Tambah Barang",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Button(
                        onClick = {
                            onSave(
                                name,
                                category,
                                buyPrice,
                                sellPrice,
                                packSize,
                                initialProduct?.minStock ?: 5,
                                mainImage,
                                variants.toList()
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold400, contentColor = Navy900),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Simpan", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Main Photo + Name + Category
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(104.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Slate100)
                                        .border(1.5.dp, Slate300, RoundedCornerShape(16.dp))
                                        .clickable {
                                            mainPhotoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (mainImage.isNotBlank()) {
                                        ProductThumbnail(
                                            imageSource = mainImage,
                                            contentDescription = "Foto Produk",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Slate400)
                                            Spacer(Modifier.height(4.dp))
                                            Text("Pilih Foto\nProduk", style = MaterialTheme.typography.labelSmall, color = Slate500, textAlign = TextAlign.Center)
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = { name = it },
                                        label = { Text("Nama Barang *") },
                                        placeholder = { Text("Contoh: Aqua 600ml") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("product_name_input")
                                    )
                                    OutlinedTextField(
                                        value = category,
                                        onValueChange = { category = it },
                                        label = { Text("Kategori *") },
                                        placeholder = { Text("Contoh: Minuman / Makanan") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(existingCategories) { cat ->
                                    Surface(
                                        color = if (category == cat) Navy600 else Slate100,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.clickable { category = cat }
                                    ) {
                                        Text(
                                            text = cat,
                                            color = if (category == cat) Gold400 else Slate700,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Variants Section
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(Navy50, RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Palette, contentDescription = null, tint = Navy600, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("Varian", style = MaterialTheme.typography.titleMedium, color = Navy700)
                                        Text("Bisa > 1 varian (stok dijumlahkan)", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Normal)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { variants.add(ProductBarcodeVariant()) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("+ Tambah Varian", style = MaterialTheme.typography.labelSmall, color = Navy700)
                                }
                            }

                            variants.forEachIndexed { idx, row ->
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
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White)
                                                    .border(1.dp, Slate200, RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        pickingVariantImageIndex = idx
                                                        variantPhotoPicker.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (row.image.isNotBlank()) {
                                                    ProductThumbnail(imageSource = row.image, contentDescription = "Varian", modifier = Modifier.fillMaxSize())
                                                } else {
                                                    Icon(Icons.Default.Image, contentDescription = "Foto Varian", tint = Slate400, modifier = Modifier.size(20.dp))
                                                }
                                            }

                                            OutlinedTextField(
                                                value = row.variant,
                                                onValueChange = { variants[idx] = row.copy(variant = it) },
                                                label = { Text("Warna / Varian") },
                                                placeholder = { Text("Putih / Biru") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            )

                                            IconButton(
                                                onClick = {
                                                    if (variants.size <= 1) {
                                                        variants[0] = ProductBarcodeVariant()
                                                    } else {
                                                        variants.removeAt(idx)
                                                    }
                                                }
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus Varian", tint = Rose600, modifier = Modifier.size(18.dp))
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = if (row.qty == 0) "" else row.qty.toString(),
                                                onValueChange = { v ->
                                                    variants[idx] = row.copy(qty = v.filter { it.isDigit() }.toIntOrNull() ?: 0)
                                                },
                                                label = { Text("Stok per Pcs") },
                                                placeholder = { Text("0") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = if (row.cartonQty == 0) "" else row.cartonQty.toString(),
                                                onValueChange = { v ->
                                                    variants[idx] = row.copy(cartonQty = v.filter { it.isDigit() }.toIntOrNull() ?: 0)
                                                },
                                                label = { Text("Stok per Karton") },
                                                placeholder = { Text("0") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = row.code,
                                                onValueChange = { variants[idx] = row.copy(code = it) },
                                                label = { Text("Kode barcode...") },
                                                singleLine = true,
                                                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                            Button(
                                                onClick = { scanningRowIndex = idx },
                                                colors = ButtonDefaults.buttonColors(containerColor = Navy600, contentColor = Gold400),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp),
                                                modifier = Modifier.height(50.dp)
                                            ) {
                                                Icon(Icons.Default.CameraAlt, contentDescription = "Scan", modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Scan", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Total Stock Summary Card
                    Surface(
                        color = Navy50,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Navy200)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Navy600, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Inventory2, contentDescription = null, tint = Gold400, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Total Stok per Pcs", style = MaterialTheme.typography.labelSmall, color = Slate700)
                                    Text("$totalPcs", style = MaterialTheme.typography.titleLarge, color = Navy700)
                                    Text("(${variants.joinToString(" + ") { it.qty.toString() }})", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Normal)
                                }
                            }
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Gold400, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Inventory2, contentDescription = null, tint = Navy900, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Total Stok per Karton", style = MaterialTheme.typography.labelSmall, color = Slate700)
                                    Text("$totalCarton", style = MaterialTheme.typography.titleLarge, color = Navy700)
                                    Text("(${variants.joinToString(" + ") { it.cartonQty.toString() }})", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Normal)
                                }
                            }
                        }
                    }

                    // Buy Price, Sell Price, Pack Size
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    OutlinedTextField(
                                        value = buyPriceStr,
                                        onValueChange = { buyPriceStr = it.filter { c -> c.isDigit() } },
                                        label = { Text("Harga Beli *") },
                                        prefix = { Text("Rp ") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text("Format: ${formatRupiah(buyPrice)}", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Normal, modifier = Modifier.padding(top = 2.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    OutlinedTextField(
                                        value = sellPriceStr,
                                        onValueChange = { sellPriceStr = it.filter { c -> c.isDigit() } },
                                        label = { Text("Harga Jual *") },
                                        prefix = { Text("Rp ") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text("Format: ${formatRupiah(sellPrice)}", style = MaterialTheme.typography.labelSmall, color = Navy600, modifier = Modifier.padding(top = 2.dp))
                                }
                            }

                            OutlinedTextField(
                                value = packSizeStr,
                                onValueChange = { packSizeStr = it.filter { c -> c.isDigit() } },
                                label = { Text("Setiap karton isi berapa pcs") },
                                suffix = { Text("pcs / karton") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "1 Karton = $packSize pcs (Harga 1 karton: ${formatRupiah(sellPrice * packSize)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate600
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSave(
                                name,
                                category,
                                buyPrice,
                                sellPrice,
                                packSize,
                                initialProduct?.minStock ?: 5,
                                mainImage,
                                variants.toList()
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_product_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Gold400, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Barang", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    scanningRowIndex?.let { idx ->
        BarcodeScannerDialog(
            mode = BarcodeScannerMode.PRODUCT_ROW,
            onBarcodeScanned = { code ->
                if (idx in variants.indices) {
                    variants[idx] = variants[idx].copy(code = code)
                }
                true
            },
            onDismiss = { scanningRowIndex = null }
        )
    }
}

@Composable
private fun ShareProductDialog(
    settings: StoreSettings,
    product: Product,
    onCopy: (String) -> Unit,
    onPreviewCatalog: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val shareMessage = "Halo! Cek produk *${product.name}* (${formatRupiah(product.sellPrice)}) di katalog *${settings.storeName}* (${settings.address}). Stok tersedia: ${product.stock} pcs."

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bagikan Katalog Produk", style = MaterialTheme.typography.titleMedium, color = Navy600)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }
                Text(
                    text = "Bagikan info produk ${product.name} ke WhatsApp pelanggan atau buka langsung di halaman Katalog Publik.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
                Surface(
                    color = Slate100,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Text(
                        text = shareMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate700,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            copyTextToClipboard(context, "Katalog ${product.name}", shareMessage)
                            onCopy(shareMessage)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Salin Teks", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            sharePlainText(context, product.name, shareMessage)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Share", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPreviewCatalog,
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Buka Katalog", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = { openWhatsAppMessage(context, "", shareMessage) },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Kirim ke WA", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
