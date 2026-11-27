package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.ActiveSession
import com.example.model.CartItem
import com.example.model.DebtRecord
import com.example.model.FinanceLog
import com.example.model.FinancePeriod
import com.example.model.FinanceSubTab
import com.example.model.MainTab
import com.example.model.Product
import com.example.model.ProductBarcodeVariant
import com.example.model.ProductFilterTab
import com.example.model.StaffAccount
import com.example.model.StoreSettings
import com.example.model.ToastType
import com.example.model.TransactionRecord
import com.example.model.UserRole
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.VeesConfirmDialog
import com.example.ui.theme.Gold400
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.Navy50
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy700
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose500
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600

@Composable
fun MainAppScreen(
    settings: StoreSettings,
    currentUser: ActiveSession?,
    activeTab: MainTab,
    products: List<Product>,
    staffs: List<StaffAccount>,
    financeLogs: List<FinanceLog>,
    debts: List<DebtRecord>,
    posSearchQuery: String,
    posSelectedCategory: String,
    posCart: List<CartItem>,
    posDiscount: Long,
    activeReceipt: TransactionRecord?,
    productFilterTab: ProductFilterTab,
    productSelectedCategory: String,
    productSearchQuery: String,
    financeSubTab: FinanceSubTab,
    financePeriod: FinancePeriod,
    onSwitchTab: (MainTab) -> Unit,
    onOpenPublicCatalog: (String?) -> Unit,
    onLogout: () -> Unit,
    onSaveSyncRoom: (String) -> Unit,
    onPosSearchChange: (String) -> Unit,
    onPosSearchEnter: () -> Boolean,
    onPosSelectCategory: (String) -> Unit,
    onFindByBarcode: (String) -> Pair<Product, String>?,
    onAddToPosCart: (String, Int, String) -> Unit,
    onUpdatePosCartQty: (Int, Int) -> Unit,
    onSetPosCartQtyDirect: (Int, Int) -> Unit,
    onClearPosCart: () -> Unit,
    onPosDiscountChange: (Long) -> Unit,
    onCheckout: (String, String, Long, String, String, () -> Unit) -> Unit,
    onDismissReceipt: () -> Unit,
    onSelectProductFilterTab: (ProductFilterTab) -> Unit,
    onSelectProductCategory: (String) -> Unit,
    onProductSearchChange: (String) -> Unit,
    onSaveProduct: (String?, String, String, Long, Long, Int, Int, String, List<ProductBarcodeVariant>) -> Unit,
    onDeleteProduct: (Product) -> Unit,
    onPersistPickedImage: suspend (Uri, String) -> String?,
    onSelectFinanceSubTab: (FinanceSubTab) -> Unit,
    onSelectFinancePeriod: (FinancePeriod) -> Unit,
    onSaveFinanceLog: (String?, String, String, Long, String) -> Unit,
    onDeleteFinanceLog: (FinanceLog) -> Unit,
    onSaveDebt: (String?, String, String, String, Long, String) -> Unit,
    onPayDebt: (String, Long) -> Unit,
    onDeleteDebt: (DebtRecord) -> Unit,
    onSaveUserProfile: (String, String, String) -> Unit,
    onUnlockOwner: (String) -> Unit,
    onSaveStoreSettings: (StoreSettings) -> Unit,
    onSaveStaff: (String?, String, String, String, String, Boolean) -> Unit,
    onToggleStaffActive: (StaffAccount) -> Unit,
    onDeleteStaff: (StaffAccount) -> Unit,
    onExportJson: suspend () -> String,
    onRestoreJson: (String) -> Unit,
    onShowToast: (String, ToastType) -> Unit
) {
    var showSyncDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val navItems: List<Triple<MainTab, ImageVector, String>> = listOf(
        Triple(MainTab.KASIR, Icons.Default.PointOfSale, "Kasir"),
        Triple(MainTab.BARANG, Icons.Default.Inventory2, "Barang"),
        Triple(MainTab.KEUANGAN, Icons.Default.AccountBalanceWallet, "Keuangan"),
        Triple(MainTab.PENGATURAN, Icons.Default.Settings, "Pengaturan")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Slate50,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                Surface(color = Navy600, shadowElevation = 4.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            StoreLogoAvatar(logoValue = settings.logo, size = 40.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = settings.storeName,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val isOwner = currentUser?.role == UserRole.OWNER
                                    Surface(
                                        color = if (isOwner) Gold400 else Color.White.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (isOwner) "OWNER" else "PEGAWAI",
                                            color = if (isOwner) Navy900 else Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = currentUser?.name ?: "",
                                        color = Slate200,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Local Sync / Room Badge
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Gold400.copy(alpha = 0.45f)),
                                modifier = Modifier.clickable { showSyncDialog = true }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .background(Gold400, CircleShape)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text("Lokal", color = Gold400, style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .size(38.dp)
                                    .clickable { onOpenPublicCatalog(null) }
                                    .testTag("top_catalog_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = stringResource(R.string.cd_public_catalog),
                                        tint = Gold400,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Surface(
                                color = Rose500.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .size(38.dp)
                                    .clickable { showLogoutDialog = true }
                                    .testTag("top_logout_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = stringResource(R.string.cd_logout),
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
                if (!useRail) {
                    NavigationBar(
                        containerColor = Navy700,
                        contentColor = Color.White
                    ) {
                        navItems.forEach { (tab, icon, label) ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSwitchTab(tab) },
                                icon = {
                                    Icon(imageVector = icon, contentDescription = label)
                                },
                                label = {
                                    Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Navy900,
                                    selectedTextColor = Gold400,
                                    indicatorColor = Gold400,
                                    unselectedIconColor = Color.White.copy(alpha = 0.78f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.78f)
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = Navy700,
                        contentColor = Color.White,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { (tab, icon, label) ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSwitchTab(tab) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Navy900,
                                    selectedTextColor = Gold400,
                                    indicatorColor = Gold400,
                                    unselectedIconColor = Color.White.copy(alpha = 0.78f),
                                    unselectedTextColor = Color.White.copy(alpha = 0.78f)
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (activeTab) {
                        MainTab.KASIR -> KasirScreen(
                            settings = settings,
                            products = products,
                            searchQuery = posSearchQuery,
                            selectedCategory = posSelectedCategory,
                            cart = posCart,
                            discount = posDiscount,
                            activeReceipt = activeReceipt,
                            onSearchChange = onPosSearchChange,
                            onSearchEnter = onPosSearchEnter,
                            onSelectCategory = onPosSelectCategory,
                            onFindByBarcode = onFindByBarcode,
                            onAddToCart = onAddToPosCart,
                            onUpdateCartQty = onUpdatePosCartQty,
                            onSetCartQtyDirect = onSetPosCartQtyDirect,
                            onClearCart = onClearPosCart,
                            onDiscountChange = onPosDiscountChange,
                            onCheckout = onCheckout,
                            onDismissReceipt = onDismissReceipt,
                            onShowToast = onShowToast
                        )

                        MainTab.BARANG -> BarangScreen(
                            settings = settings,
                            products = products,
                            filterTab = productFilterTab,
                            selectedCategory = productSelectedCategory,
                            searchQuery = productSearchQuery,
                            onSelectFilterTab = onSelectProductFilterTab,
                            onSelectCategory = onSelectProductCategory,
                            onSearchChange = onProductSearchChange,
                            onSaveProduct = onSaveProduct,
                            onDeleteProduct = onDeleteProduct,
                            onPersistPickedImage = onPersistPickedImage,
                            onOpenPublicCatalogHighlight = { prodId -> onOpenPublicCatalog(prodId) },
                            onShowToast = onShowToast
                        )

                        MainTab.KEUANGAN -> KeuanganScreen(
                            settings = settings,
                            userRole = currentUser?.role ?: UserRole.STAFF,
                            subTab = financeSubTab,
                            period = financePeriod,
                            financeLogs = financeLogs,
                            debts = debts,
                            onSelectSubTab = onSelectFinanceSubTab,
                            onSelectPeriod = onSelectFinancePeriod,
                            onSaveFinanceLog = onSaveFinanceLog,
                            onDeleteFinanceLog = onDeleteFinanceLog,
                            onSaveDebt = onSaveDebt,
                            onPayDebt = onPayDebt,
                            onDeleteDebt = onDeleteDebt,
                            onShowToast = onShowToast
                        )

                        MainTab.PENGATURAN -> PengaturanScreen(
                            currentUser = currentUser,
                            settings = settings,
                            staffs = staffs,
                            onSaveUserProfile = onSaveUserProfile,
                            onUnlockOwner = onUnlockOwner,
                            onSaveStoreSettings = onSaveStoreSettings,
                            onSaveStaff = onSaveStaff,
                            onToggleStaffActive = onToggleStaffActive,
                            onDeleteStaff = onDeleteStaff,
                            onPersistPickedImage = onPersistPickedImage,
                            onExportJson = onExportJson,
                            onRestoreJson = onRestoreJson,
                            onLogoutClick = { showLogoutDialog = true },
                            onShowToast = onShowToast
                        )
                    }
                }
            }
        }
    }

    if (showSyncDialog) {
        SyncRoomDialog(
            currentRoomCode = settings.syncRoomCode,
            onSaveRoomCode = { code ->
                onSaveSyncRoom(code)
                showSyncDialog = false
            },
            onGoToBackup = {
                showSyncDialog = false
                onSwitchTab(MainTab.PENGATURAN)
            },
            onDismiss = { showSyncDialog = false }
        )
    }

    if (showLogoutDialog) {
        VeesConfirmDialog(
            title = "Logout Akun",
            message = "Apakah Anda yakin ingin keluar dari sesi saat ini?",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun SyncRoomDialog(
    currentRoomCode: String,
    onSaveRoomCode: (String) -> Unit,
    onGoToBackup: () -> Unit,
    onDismiss: () -> Unit
) {
    var roomCode by remember(currentRoomCode) { mutableStateOf(currentRoomCode) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Sinkronisasi HP 1 & HP 2", style = MaterialTheme.typography.titleMedium, color = Navy600)
                        Text("Status: Lokal (Database Perangkat)", style = MaterialTheme.typography.labelSmall, color = Slate600)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                Surface(
                    color = Navy50,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Kode Ruang Toko", style = MaterialTheme.typography.labelMedium, color = Navy900)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = roomCode,
                                onValueChange = { roomCode = it.uppercase() },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Black),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onSaveRoomCode(roomCode) },
                                colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Simpan", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Text(
                            text = "Saat ini data berjalan lokal secara offline-first di database SQLite perangkat. Gunakan Backup & Restore JSON di menu Pengaturan untuk memindahkan data antar HP.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate600,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }

                Button(
                    onClick = onGoToBackup,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold400, contentColor = Navy900),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Buka Menu Backup & Restore JSON", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
