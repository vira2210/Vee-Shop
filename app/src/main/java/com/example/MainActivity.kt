package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.model.MainTab
import com.example.model.ToastType
import com.example.ui.components.VeesToastHost
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainAppScreen
import com.example.ui.screens.PublicCatalogScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.VeesShopTheme
import com.example.viewmodel.ShopViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as VeesShopApp
        val factory = ShopViewModel.Factory(app.repository)

        setContent {
            VeesShopTheme {
                val vm: ShopViewModel = viewModel(factory = factory)

                val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
                val activeTab by vm.activeTab.collectAsStateWithLifecycle()
                val settings by vm.settings.collectAsStateWithLifecycle()
                val currentUser by vm.currentUser.collectAsStateWithLifecycle()
                val staffs by vm.staffs.collectAsStateWithLifecycle()
                val products by vm.products.collectAsStateWithLifecycle()
                val financeLogs by vm.financeLogs.collectAsStateWithLifecycle()
                val debts by vm.debts.collectAsStateWithLifecycle()
                val toast by vm.toast.collectAsStateWithLifecycle()

                val posSearchQuery by vm.posSearchQuery.collectAsStateWithLifecycle()
                val posSelectedCategory by vm.posSelectedCategory.collectAsStateWithLifecycle()
                val posCart by vm.posCart.collectAsStateWithLifecycle()
                val posDiscount by vm.posDiscount.collectAsStateWithLifecycle()
                val activeReceipt by vm.activeReceipt.collectAsStateWithLifecycle()

                val productFilterTab by vm.productFilterTab.collectAsStateWithLifecycle()
                val productSelectedCategory by vm.productSelectedCategory.collectAsStateWithLifecycle()
                val productSearchQuery by vm.productSearchQuery.collectAsStateWithLifecycle()

                val financeSubTab by vm.financeSubTab.collectAsStateWithLifecycle()
                val financePeriod by vm.financePeriod.collectAsStateWithLifecycle()

                val sharedProductId by vm.sharedProductId.collectAsStateWithLifecycle()
                val publicCart by vm.publicCart.collectAsStateWithLifecycle()

                if (currentScreen == AppScreen.MAIN && activeTab != MainTab.KASIR) {
                    BackHandler {
                        vm.switchTab(MainTab.KASIR)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        AppScreen.SPLASH -> SplashScreen(settings = settings)

                        AppScreen.LOGIN -> LoginScreen(
                            settings = settings,
                            onQuickFillInfo = { msg -> vm.showToast(msg, ToastType.INFO) },
                            onLogin = vm::login
                        )

                        AppScreen.MAIN -> MainAppScreen(
                            settings = settings,
                            currentUser = currentUser,
                            activeTab = activeTab,
                            products = products,
                            staffs = staffs,
                            financeLogs = financeLogs,
                            debts = debts,
                            posSearchQuery = posSearchQuery,
                            posSelectedCategory = posSelectedCategory,
                            posCart = posCart,
                            posDiscount = posDiscount,
                            activeReceipt = activeReceipt,
                            productFilterTab = productFilterTab,
                            productSelectedCategory = productSelectedCategory,
                            productSearchQuery = productSearchQuery,
                            financeSubTab = financeSubTab,
                            financePeriod = financePeriod,
                            onSwitchTab = vm::switchTab,
                            onOpenPublicCatalog = vm::openPublicCatalog,
                            onLogout = vm::logout,
                            onSaveSyncRoom = vm::saveSyncRoomCode,
                            onPosSearchChange = vm::setPosSearchQuery,
                            onPosSearchEnter = vm::trySearchEnterBarcode,
                            onPosSelectCategory = vm::setPosSelectedCategory,
                            onFindByBarcode = vm::findProductByBarcode,
                            onAddToPosCart = vm::addToPosCart,
                            onUpdatePosCartQty = vm::updatePosCartQty,
                            onSetPosCartQtyDirect = vm::setPosCartQtyDirect,
                            onClearPosCart = vm::clearPosCart,
                            onPosDiscountChange = vm::setPosDiscount,
                            onCheckout = vm::processCheckout,
                            onDismissReceipt = vm::dismissReceipt,
                            onSelectProductFilterTab = vm::setProductFilterTab,
                            onSelectProductCategory = vm::setProductSelectedCategory,
                            onProductSearchChange = vm::setProductSearchQuery,
                            onSaveProduct = vm::saveProduct,
                            onDeleteProduct = vm::deleteProduct,
                            onPersistPickedImage = vm::persistPickedImage,
                            onSelectFinanceSubTab = vm::setFinanceSubTab,
                            onSelectFinancePeriod = vm::setFinancePeriod,
                            onSaveFinanceLog = vm::saveFinanceLog,
                            onDeleteFinanceLog = vm::deleteFinanceLog,
                            onSaveDebt = vm::saveDebt,
                            onPayDebt = vm::payDebt,
                            onDeleteDebt = vm::deleteDebt,
                            onSaveUserProfile = vm::saveUserProfile,
                            onUnlockOwner = vm::unlockOwnerSettings,
                            onSaveStoreSettings = vm::saveStoreSettings,
                            onSaveStaff = vm::saveStaff,
                            onToggleStaffActive = vm::toggleStaffActive,
                            onDeleteStaff = vm::deleteStaff,
                            onExportJson = vm::exportBackupJson,
                            onRestoreJson = vm::restoreBackupJson,
                            onShowToast = vm::showToast
                        )

                        AppScreen.PUBLIC_CATALOG -> PublicCatalogScreen(
                            settings = settings,
                            products = products,
                            sharedProductId = sharedProductId,
                            publicCart = publicCart,
                            onAddToCart = vm::addToPublicCart,
                            onUpdateQty = vm::updatePublicCartQty,
                            onShowError = { msg -> vm.showToast(msg, ToastType.ERROR) },
                            onBack = vm::exitPublicCatalog
                        )
                    }

                    VeesToastHost(
                        toast = toast,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}
