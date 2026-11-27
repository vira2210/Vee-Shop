package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.Product
import com.example.model.PublicCartItem
import com.example.model.StoreSettings
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold600
import com.example.ui.theme.Navy50
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.util.formatRupiah
import com.example.util.openWhatsAppMessage

@Composable
fun PublicCatalogScreen(
    settings: StoreSettings,
    products: List<Product>,
    sharedProductId: String?,
    publicCart: List<PublicCartItem>,
    onAddToCart: (String) -> Unit,
    onUpdateQty: (Int, Int) -> Unit,
    onShowError: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var showCheckoutDialog by remember { mutableStateOf(false) }

    val categories = remember(products) {
        listOf("ALL") + products.map { it.category }.filter { it.isNotBlank() }.distinct()
    }
    val sharedProduct = remember(products, sharedProductId) {
        sharedProductId?.let { id -> products.find { it.id == id } }
    }
    val filteredProducts = remember(products, search, selectedCategory) {
        val q = search.trim().lowercase()
        products.filter { p ->
            val matchCat = selectedCategory == "ALL" || p.category == selectedCategory
            val matchSearch = q.isEmpty() || p.name.lowercase().contains(q)
            matchCat && matchSearch
        }
    }

    val totalQty = publicCart.sumOf { it.qty }
    val totalAmount = publicCart.sumOf { it.price * it.qty }

    Scaffold(
        containerColor = Slate50,
        topBar = {
            Surface(color = Navy600, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        StoreLogoAvatar(logoValue = settings.logo, size = 44.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = settings.storeName,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = settings.slogan,
                                color = Gold400,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.clickable(onClick = onBack)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Kasir", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Surface(
                            color = Emerald500,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.clickable { openWhatsAppMessage(context, settings.storeWa) }
                        ) {
                            Box(
                                modifier = Modifier.padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = "Chat WhatsApp Toko",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (totalQty > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Navy600,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(2.dp, Gold400),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCheckoutDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Gold400, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$totalQty",
                                        color = Navy900,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Keranjang Pesanan", color = Slate200, style = MaterialTheme.typography.labelSmall)
                                    Text(formatRupiah(totalAmount), color = Gold400, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                            Surface(color = Emerald500, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "Pesan via WA ->",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = if (totalQty > 0) 96.dp else 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (sharedProduct != null) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SharedProductHighlightCard(
                        product = sharedProduct,
                        onAddToCart = { onAddToCart(sharedProduct.id) }
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text("Katalog Produk Toko", style = MaterialTheme.typography.titleLarge, color = Navy600)
                        Text(settings.address, style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Cari produk...", style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate400) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            val selected = selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = cat },
                                label = { Text(if (cat == "ALL") "Semua Kategori" else cat, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Navy600,
                                    selectedLabelColor = Gold400
                                )
                            )
                        }
                    }
                }
            }

            items(filteredProducts, key = { it.id }) { prod ->
                val isOut = prod.stock <= 0
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                        ) {
                            ProductThumbnail(
                                imageSource = prod.images.firstOrNull(),
                                contentDescription = prod.name,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                color = if (isOut) Slate800 else Color.White.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(8.dp),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = if (isOut) "Habis" else "Stok: ${prod.stock}",
                                    color = if (isOut) Color.White else Navy700,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = prod.category.uppercase(),
                                color = Gold600,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = prod.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate800,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = formatRupiah(prod.sellPrice),
                                style = MaterialTheme.typography.titleMedium,
                                color = Navy600,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onAddToCart(prod.id) },
                                enabled = !isOut,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Navy600,
                                    disabledContainerColor = Slate100
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isOut) "Stok Habis" else "+ Pesan",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCheckoutDialog && publicCart.isNotEmpty()) {
        PublicCheckoutDialog(
            cart = publicCart,
            onUpdateQty = onUpdateQty,
            onSubmit = { buyerName, buyerAddress ->
                if (buyerName.isBlank()) {
                    onShowError("Nama pemesan wajib diisi!")
                    return@PublicCheckoutDialog
                }
                val itemLines = publicCart.mapIndexed { idx, item ->
                    "${idx + 1}. ${item.name} (${item.qty} pcs) - ${formatRupiah(item.price * item.qty)}"
                }.joinToString("\n")
                val msg = buildString {
                    appendLine("Halo *${settings.storeName}*, saya ingin memesan produk dari katalog:")
                    appendLine()
                    appendLine("*Nama:* ${buyerName.trim()}")
                    if (buyerAddress.isNotBlank()) {
                        appendLine("*Alamat/Catatan:* ${buyerAddress.trim()}")
                    }
                    appendLine()
                    appendLine("*Daftar Pesanan:*")
                    appendLine(itemLines)
                    appendLine()
                    appendLine("*Total Estimasi:* ${formatRupiah(totalAmount)}")
                    append("Mohon info ketersediaan & pembayarannya. Terima kasih!")
                }
                openWhatsAppMessage(context, settings.storeWa, msg)
                showCheckoutDialog = false
            },
            onDismiss = { showCheckoutDialog = false }
        )
    }
}

@Composable
private fun SharedProductHighlightCard(
    product: Product,
    onAddToCart: () -> Unit
) {
    var selectedImgIdx by remember(product.id) { mutableIntStateOf(0) }
    val imgs = product.images
    val currentImg = imgs.getOrNull(selectedImgIdx)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(color = Gold100, shape = RoundedCornerShape(50)) {
            Text(
                text = "Produk Pilihan yang Dibagikan",
                color = Navy800,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(2.dp, Gold400),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductThumbnail(
                    imageSource = currentImg,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                if (imgs.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(imgs) { idx, src ->
                            ProductThumbnail(
                                imageSource = src,
                                contentDescription = "${product.name} ${idx + 1}",
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        2.dp,
                                        if (idx == selectedImgIdx) Navy600 else Slate200,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedImgIdx = idx }
                            )
                        }
                    }
                }
                Surface(color = Navy50, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = product.category,
                        color = Navy600,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(product.name, style = MaterialTheme.typography.headlineMedium, color = Slate900)
                Text(formatRupiah(product.sellPrice), style = MaterialTheme.typography.headlineMedium, color = Navy600)
                Text(
                    text = if (product.stock > 0) "Ketersediaan Stok: ${product.stock} pcs tersedia" else "Stok Habis",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (product.stock > 0) Emerald600 else Rose600,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = onAddToCart,
                    enabled = product.stock > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Gold400, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Tambah ke Keranjang Pesanan", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun PublicCheckoutDialog(
    cart: List<PublicCartItem>,
    onUpdateQty: (Int, Int) -> Unit,
    onSubmit: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var buyerName by remember { mutableStateOf("") }
    var buyerAddress by remember { mutableStateOf("") }
    val grandTotal = cart.sumOf { it.price * it.qty }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kirim Pesanan ke WhatsApp", style = MaterialTheme.typography.titleMedium, color = Navy600)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 180.dp)
                ) {
                    itemsIndexed(cart) { idx, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Slate50, RoundedCornerShape(12.dp))
                                .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.labelLarge, color = Slate800)
                                Text("${item.qty} x ${formatRupiah(item.price)}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(Color.White, CircleShape)
                                        .border(1.dp, Slate200, CircleShape)
                                        .clickable { onUpdateQty(idx, -1) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("-", fontWeight = FontWeight.Bold)
                                }
                                Text("${item.qty}", style = MaterialTheme.typography.labelLarge)
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(Color.White, CircleShape)
                                        .border(1.dp, Slate200, CircleShape)
                                        .clickable { onUpdateQty(idx, 1) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = buyerName,
                    onValueChange = { buyerName = it },
                    label = { Text("Nama Pemesan *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = buyerAddress,
                    onValueChange = { buyerAddress = it },
                    label = { Text("Alamat / Catatan Pengiriman") },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Estimasi", style = MaterialTheme.typography.labelLarge, color = Slate600)
                    Text(formatRupiah(grandTotal), style = MaterialTheme.typography.titleLarge, color = Navy600)
                }

                Button(
                    onClick = { onSubmit(buyerName, buyerAddress) },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Kirim Pesanan via WhatsApp", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
