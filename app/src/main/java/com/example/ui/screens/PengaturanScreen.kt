package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Upload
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.ActiveSession
import com.example.model.StaffAccount
import com.example.model.StoreSettings
import com.example.model.ToastType
import com.example.model.UserRole
import com.example.ui.components.StoreLogoAvatar
import com.example.ui.components.VeesConfirmDialog
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber800
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold100
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold50
import com.example.ui.theme.Gold600
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.Navy50
import com.example.ui.theme.Navy600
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
import com.example.util.todayIsoDate
import kotlinx.coroutines.launch

@Composable
fun PengaturanScreen(
    currentUser: ActiveSession?,
    settings: StoreSettings,
    staffs: List<StaffAccount>,
    onSaveUserProfile: (name: String, wa: String, address: String) -> Unit,
    onUnlockOwner: (pin: String) -> Unit,
    onSaveStoreSettings: (StoreSettings) -> Unit,
    onSaveStaff: (id: String?, name: String, wa: String, address: String, pin: String, active: Boolean) -> Unit,
    onToggleStaffActive: (StaffAccount) -> Unit,
    onDeleteStaff: (StaffAccount) -> Unit,
    onPersistPickedImage: suspend (Uri, String) -> String?,
    onExportJson: suspend () -> String,
    onRestoreJson: (String) -> Unit,
    onLogoutClick: () -> Unit,
    onShowToast: (String, ToastType) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isOwner = currentUser?.role == UserRole.OWNER

    // User profile form state
    var userName by remember(currentUser?.name) { mutableStateOf(currentUser?.name ?: "") }
    var userWa by remember(currentUser?.wa) { mutableStateOf(currentUser?.wa ?: "") }
    var userAddress by remember(currentUser?.address) { mutableStateOf(currentUser?.address ?: "") }

    // Unlock Owner PIN state
    var unlockPin by remember { mutableStateOf("") }

    // Store profile form state
    var storeLogo by remember(settings.logo) { mutableStateOf(settings.logo) }
    var storeLogoUrl by remember(settings.logo) { mutableStateOf(if (settings.logo == "DEFAULT_SVG") "" else settings.logo) }
    var storeName by remember(settings.storeName) { mutableStateOf(settings.storeName) }
    var storeWa by remember(settings.storeWa) { mutableStateOf(settings.storeWa) }
    var storeSlogan by remember(settings.slogan) { mutableStateOf(settings.slogan) }
    var storeAddress by remember(settings.address) { mutableStateOf(settings.address) }
    var ownerName by remember(settings.ownerName) { mutableStateOf(settings.ownerName) }
    var ownerWa by remember(settings.ownerWa) { mutableStateOf(settings.ownerWa) }
    var ownerPin by remember(settings.ownerPin) { mutableStateOf(settings.ownerPin) }

    // Staff modal & dialogs
    var editingStaff by remember { mutableStateOf<StaffAccount?>(null) }
    var showStaffDialog by remember { mutableStateOf(false) }
    var deletingStaff by remember { mutableStateOf<StaffAccount?>(null) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onPersistPickedImage(uri, "store_logo")
                if (path != null) {
                    storeLogo = path
                    storeLogoUrl = path
                }
            }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val jsonStr = onExportJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(jsonStr.toByteArray(Charsets.UTF_8))
                    }
                    onShowToast("File backup JSON berhasil diunduh!", ToastType.SUCCESS)
                }.onFailure {
                    onShowToast("Gagal menyimpan file backup JSON.", ToastType.ERROR)
                }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!text.isNullOrBlank()) {
                    pendingRestoreJson = text
                }
            }.onFailure {
                onShowToast("Gagal membaca file JSON!", ToastType.ERROR)
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text("Pengaturan", style = MaterialTheme.typography.headlineMedium, color = Navy600)
                Text("Kelola Pengaturan Anda", style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
        }

        // 1. Profil User
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Navy600, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Gold400, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Profil User", style = MaterialTheme.typography.titleMedium, color = Navy600)
                            Text("Sesi aktif saat ini", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Normal)
                        }
                    }
                    HorizontalDivider(color = Slate100)
                    OutlinedTextField(
                        value = userName,
                        onValueChange = { userName = it },
                        label = { Text("Nama User") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = userWa,
                        onValueChange = { userWa = it },
                        label = { Text("Nomor WhatsApp") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = userAddress,
                        onValueChange = { userAddress = it },
                        label = { Text("Alamat") },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveUserProfile(userName, userWa, userAddress) },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Save Profil User", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 2. Backup & Restore (JSON)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Gold400, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Storage, contentDescription = null, tint = Navy900, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Backup & Restore (JSON)", style = MaterialTheme.typography.titleMedium, color = Navy600)
                            Text("Cadangkan & pulihkan seluruh data toko", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Normal)
                        }
                    }
                    HorizontalDivider(color = Slate100)
                    Text(
                        text = "Semua produk, varian, transaksi, catatan kas, hutang pelanggan, dan akun pegawai tersimpan lokal di perangkat. Unduh file JSON secara berkala untuk cadangan aman.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { exportJsonLauncher.launch("backup-vees-shop-${todayIsoDate()}.json") },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Unduh JSON", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null, tint = Navy600, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore JSON", style = MaterialTheme.typography.labelMedium, color = Slate800)
                        }
                    }
                    HorizontalDivider(color = Slate100)
                    Button(
                        onClick = onLogoutClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Rose50, contentColor = Rose600),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Logout dari Sistem", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // 3. Profil Toko & Owner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Navy600, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Store, contentDescription = null, tint = Gold400, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Profil Toko & Owner", style = MaterialTheme.typography.titleMedium, color = Navy600)
                                Text("Only the Owner can edit", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Normal)
                            }
                        }
                        Surface(
                            color = if (isOwner) Emerald100 else Gold100,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (isOwner) "Terbuka (Owner)" else "Terkunci (Owner)",
                                color = if (isOwner) Emerald600 else Navy800,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = Slate100)

                    if (!isOwner) {
                        Surface(
                            color = Slate50,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Slate200),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(Gold100, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = Gold600)
                                }
                                Text("Owner Only Access", style = MaterialTheme.typography.titleMedium, color = Navy600)
                                Text(
                                    text = "Anda masuk sebagai Pegawai. Masukkan PIN Owner untuk membuka pengaturan toko dan manajemen pegawai.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = unlockPin,
                                        onValueChange = { unlockPin = it },
                                        placeholder = { Text("Ketik PIN Owner...") },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            onUnlockOwner(unlockPin)
                                            unlockPin = ""
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(52.dp)
                                    ) {
                                        Text("Buka", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    } else {
                        // Store Logo Picker
                        Surface(
                            color = Slate50,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Slate200)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    StoreLogoAvatar(
                                        logoValue = storeLogo,
                                        size = 72.dp,
                                        borderWidth = 2.dp
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Logo Toko", style = MaterialTheme.typography.labelLarge, color = Slate700)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    logoPicker.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text("Upload Logo", style = MaterialTheme.typography.labelSmall)
                                            }
                                            Button(
                                                onClick = {
                                                    storeLogo = "DEFAULT_SVG"
                                                    storeLogoUrl = ""
                                                    onShowToast("Logo dikembalikan ke logo vektor bawaan Vee's Shop", ToastType.INFO)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Gold100, contentColor = Navy800),
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text("Logo Default", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = storeLogoUrl,
                                    onValueChange = { url ->
                                        storeLogoUrl = url
                                        storeLogo = url.trim().ifBlank { "DEFAULT_SVG" }
                                    },
                                    label = { Text("URL gambar logo (opsional)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        OutlinedTextField(
                            value = storeName,
                            onValueChange = { storeName = it },
                            label = { Text("Nama Toko *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = storeWa,
                            onValueChange = { storeWa = it },
                            label = { Text("Nomor WhatsApp Toko *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = storeSlogan,
                            onValueChange = { storeSlogan = it },
                            label = { Text("Slogan Toko") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = storeAddress,
                            onValueChange = { storeAddress = it },
                            label = { Text("Alamat Toko") },
                            maxLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        HorizontalDivider(color = Slate200)
                        Text("IDENTITAS & PIN OWNER", style = MaterialTheme.typography.labelMedium, color = Navy600)

                        OutlinedTextField(
                            value = ownerName,
                            onValueChange = { ownerName = it },
                            label = { Text("Nama Owner") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = ownerWa,
                                onValueChange = { ownerWa = it },
                                label = { Text("WhatsApp Owner") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = ownerPin,
                                onValueChange = { if (it.length <= 8) ownerPin = it },
                                label = { Text("PIN Owner") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.75f)
                            )
                        }

                        Button(
                            onClick = {
                                onSaveStoreSettings(
                                    settings.copy(
                                        logo = storeLogo.ifBlank { "DEFAULT_SVG" },
                                        storeName = storeName.trim().ifBlank { "Vee's Shop" },
                                        storeWa = storeWa.trim(),
                                        slogan = storeSlogan.trim(),
                                        address = storeAddress.trim(),
                                        ownerName = ownerName.trim().ifBlank { "vee3yah" },
                                        ownerWa = ownerWa.trim(),
                                        ownerPin = ownerPin.trim().ifBlank { "1234" }
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Simpan Pengaturan Toko", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // 4. Manajemen Akun Pegawai (Owner Only)
        if (isOwner) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Gold400, RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Badge, contentDescription = null, tint = Navy900, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Manajemen Akun Pegawai", style = MaterialTheme.typography.titleMedium, color = Navy600)
                                    Text("Pegawai login dengan akun aktif", style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Normal)
                                }
                            }
                            Button(
                                onClick = {
                                    editingStaff = null
                                    showStaffDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("add_staff_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Gold400, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tambah", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        HorizontalDivider(color = Slate100)

                        if (staffs.isEmpty()) {
                            Surface(
                                color = Slate50,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Slate300),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Text("Belum ada akun pegawai yang didaftarkan", style = MaterialTheme.typography.labelLarge, color = Slate600)
                                    Text("Ketuk \"Tambah\" agar pegawai bisa masuk ke aplikasi.", style = MaterialTheme.typography.bodySmall, color = Slate400)
                                }
                            }
                        } else {
                            staffs.forEach { st ->
                                Surface(
                                    color = if (st.active) Slate50 else Rose50.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (st.active) Slate200 else Rose100)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(st.name, style = MaterialTheme.typography.titleMedium, color = Slate900)
                                                Surface(
                                                    color = if (st.active) Emerald100 else Rose100,
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        text = if (st.active) "AKTIF" else "NONAKTIF",
                                                        color = if (st.active) Emerald600 else Rose600,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Phone, contentDescription = null, tint = Emerald600, modifier = Modifier.size(13.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(st.wa, style = MaterialTheme.typography.bodySmall, color = Slate600)
                                            }
                                            if (st.address.isNotBlank()) {
                                                Text(st.address, style = MaterialTheme.typography.labelSmall, color = Slate500, fontWeight = FontWeight.Normal)
                                            }
                                            Text(
                                                text = "PIN Pegawai: ${st.pin}",
                                                fontFamily = MonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Navy800
                                            )
                                        }

                                        HorizontalDivider(color = Slate200)

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = if (st.active) Amber100 else Emerald100,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.clickable { onToggleStaffActive(st) }
                                            ) {
                                                Text(
                                                    text = if (st.active) "Nonaktifkan" else "Aktifkan",
                                                    color = if (st.active) Amber800 else Emerald600,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                )
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Surface(
                                                    color = Color.White,
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, Slate200),
                                                    modifier = Modifier.clickable {
                                                        editingStaff = st
                                                        showStaffDialog = true
                                                    }
                                                ) {
                                                    Box(modifier = Modifier.padding(8.dp)) {
                                                        Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_edit), tint = Navy600, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                Surface(
                                                    color = Color.White,
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, Slate200),
                                                    modifier = Modifier.clickable { deletingStaff = st }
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
            }
        }
    }

    if (showStaffDialog) {
        StaffFormDialog(
            initial = editingStaff,
            onSave = { name, wa, address, pin, active ->
                onSaveStaff(editingStaff?.id, name, wa, address, pin, active)
                showStaffDialog = false
            },
            onDismiss = { showStaffDialog = false }
        )
    }

    deletingStaff?.let { staff ->
        VeesConfirmDialog(
            title = "Hapus Akun Pegawai",
            message = "Hapus akun pegawai \"${staff.name}\"? Pegawai tidak akan bisa login lagi.",
            isDestructive = true,
            onConfirm = {
                onDeleteStaff(staff)
                deletingStaff = null
            },
            onDismiss = { deletingStaff = null }
        )
    }

    pendingRestoreJson?.let { raw ->
        VeesConfirmDialog(
            title = "Restore Data Backup",
            message = "Data saat ini akan digantikan dengan data dari file backup. Lanjutkan?",
            onConfirm = {
                onRestoreJson(raw)
                pendingRestoreJson = null
            },
            onDismiss = { pendingRestoreJson = null }
        )
    }
}

@Composable
private fun StaffFormDialog(
    initial: StaffAccount?,
    onSave: (name: String, wa: String, address: String, pin: String, active: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var wa by remember { mutableStateOf(initial?.wa ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var pin by remember { mutableStateOf(initial?.pin ?: "") }
    var active by remember { mutableStateOf(initial?.active ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initial != null) "Edit Akun Pegawai" else "Tambah Akun Pegawai",
                        style = MaterialTheme.typography.titleMedium,
                        color = Navy600
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Pegawai *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = wa,
                    onValueChange = { wa = it },
                    label = { Text("Nomor WhatsApp Pegawai *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat Pegawai") },
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 8) pin = it },
                    label = { Text("PIN / Kode Akses *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = active,
                        onClick = { active = true },
                        label = { Text("Aktif (Bisa Login)", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Emerald600, selectedLabelColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !active,
                        onClick = { active = false },
                        label = { Text("Nonaktif", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Rose600, selectedLabelColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                        Text("Batal")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(name, wa, address, pin, active) },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Simpan Pegawai", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
