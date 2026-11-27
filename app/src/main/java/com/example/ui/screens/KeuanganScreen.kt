package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Print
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.DebtRecord
import com.example.model.FinanceLog
import com.example.model.FinancePeriod
import com.example.model.FinanceSubTab
import com.example.model.StoreSettings
import com.example.model.ToastType
import com.example.model.UserRole
import com.example.ui.components.VeesConfirmDialog
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Gold400
import com.example.ui.theme.Navy50
import com.example.ui.theme.Navy600
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose50
import com.example.ui.theme.Rose500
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
import com.example.util.formatDateIndo
import com.example.util.formatRupiah
import com.example.util.isDateInPeriod
import com.example.util.printFinanceReport
import com.example.util.todayIsoDate

@Composable
fun KeuanganScreen(
    settings: StoreSettings,
    userRole: UserRole,
    subTab: FinanceSubTab,
    period: FinancePeriod,
    financeLogs: List<FinanceLog>,
    debts: List<DebtRecord>,
    onSelectSubTab: (FinanceSubTab) -> Unit,
    onSelectPeriod: (FinancePeriod) -> Unit,
    onSaveFinanceLog: (id: String?, type: String, description: String, amount: Long, date: String) -> Unit,
    onDeleteFinanceLog: (FinanceLog) -> Unit,
    onSaveDebt: (id: String?, customerName: String, customerWa: String, note: String, amount: Long, date: String) -> Unit,
    onPayDebt: (debtId: String, amount: Long) -> Unit,
    onDeleteDebt: (DebtRecord) -> Unit,
    onShowToast: (String, ToastType) -> Unit
) {
    val context = LocalContext.current
    val isOwner = userRole == UserRole.OWNER

    var editingFinance by remember { mutableStateOf<FinanceLog?>(null) }
    var showFinanceForm by remember { mutableStateOf(false) }
    var deletingFinance by remember { mutableStateOf<FinanceLog?>(null) }

    var editingDebt by remember { mutableStateOf<DebtRecord?>(null) }
    var showDebtForm by remember { mutableStateOf(false) }
    var payingDebt by remember { mutableStateOf<DebtRecord?>(null) }
    var deletingDebt by remember { mutableStateOf<DebtRecord?>(null) }

    val filteredLogs = remember(financeLogs, period) {
        financeLogs.filter { isDateInPeriod(it.date, period) }
    }
    val totalIn = remember(filteredLogs) { filteredLogs.filter { it.type == "IN" }.sumOf { it.amount } }
    val totalOut = remember(filteredLogs) { filteredLogs.filter { it.type != "IN" }.sumOf { it.amount } }
    val netProfit = totalIn - totalOut

    val unpaidCount = remember(debts) { debts.count { (it.amount - it.paidAmount) > 0L } }
    val totalUnpaid = remember(debts) { debts.sumOf { (it.amount - it.paidAmount).coerceAtLeast(0L) } }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Header + SubTab Toggle
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column {
                    Text("Keuangan & Hutang", style = MaterialTheme.typography.headlineMedium, color = Navy600)
                    Text("Arus kas otomatis, laba rugi & catatan hutang pelanggan", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }

                Surface(
                    color = Slate200.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = if (subTab == FinanceSubTab.MUTASI) Navy600 else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectSubTab(FinanceSubTab.MUTASI) }
                                .testTag("finance_tab_mutasi")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "Mutasi Kas & Laporan",
                                    color = if (subTab == FinanceSubTab.MUTASI) Color.White else Slate600,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        Surface(
                            color = if (subTab == FinanceSubTab.HUTANG) Navy600 else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectSubTab(FinanceSubTab.HUTANG) }
                                .testTag("finance_tab_hutang")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    text = "Hutang Pelanggan",
                                    color = if (subTab == FinanceSubTab.HUTANG) Color.White else Slate600,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Spacer(Modifier.width(6.dp))
                                Surface(color = Rose500, shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "$unpaidCount",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (subTab == FinanceSubTab.MUTASI) {
            // Period Filters & Actions
            item {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(FinancePeriod.entries) { p ->
                                FilterChip(
                                    selected = period == p,
                                    onClick = { onSelectPeriod(p) },
                                    label = { Text(p.label, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Navy600,
                                        selectedLabelColor = Color.White,
                                        containerColor = Slate100,
                                        labelColor = Slate600
                                    ),
                                    border = null
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    editingFinance = null
                                    showFinanceForm = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_finance_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Gold400, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Catat Keuangan", style = MaterialTheme.typography.labelLarge)
                            }
                            Surface(
                                color = Gold400,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clickable { printFinanceReport(context, settings, period, filteredLogs) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Print, contentDescription = stringResource(R.string.cd_print), tint = Navy900, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 3 Summary Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FinanceSummaryCard(
                            title = "Total Uang Masuk",
                            amount = formatRupiah(totalIn),
                            amountColor = Emerald600,
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(Emerald50, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.CallReceived, contentDescription = null, tint = Emerald600, modifier = Modifier.size(16.dp))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        FinanceSummaryCard(
                            title = "Total Uang Keluar",
                            amount = formatRupiah(totalOut),
                            amountColor = Rose600,
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(Rose50, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.CallMade, contentDescription = null, tint = Rose600, modifier = Modifier.size(16.dp))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val isProfit = netProfit >= 0L
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(2.dp, (if (isProfit) Emerald600 else Rose600).copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Laba / Rugi Bersih", style = MaterialTheme.typography.labelMedium, color = Slate600)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = formatRupiah(netProfit),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (isProfit) Emerald600 else Rose600,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Surface(
                                color = if (isProfit) Emerald100 else Rose100,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isProfit) "LABA BERSIH" else "RUGI BERSIH",
                                    color = if (isProfit) Emerald600 else Rose600,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // History Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Riwayat Mutasi Kas", style = MaterialTheme.typography.titleMedium, color = Navy600)
                    Text("Edit/Hapus mutasi khusus Owner", style = MaterialTheme.typography.labelSmall, color = Slate400, fontWeight = FontWeight.Normal)
                }
            }

            if (filteredLogs.isEmpty()) {
                item {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Slate200),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Belum ada riwayat mutasi kas pada periode ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(28.dp)
                        )
                    }
                }
            } else {
                items(filteredLogs, key = { it.id }) { log ->
                    val isIn = log.type == "IN"
                    val canModify = !log.isAuto || isOwner

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(formatDateIndo(log.date), style = MaterialTheme.typography.labelSmall, color = Slate500)
                                    Surface(
                                        color = if (isIn) Emerald100 else Rose100,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (isIn) "Uang Masuk" else "Uang Keluar",
                                            color = if (isIn) Emerald600 else Rose600,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (log.isAuto) {
                                        Surface(color = Navy50, shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = "OTOMATIS",
                                                color = Navy600,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(log.description, style = MaterialTheme.typography.titleMedium, color = Slate800)
                                Text(log.category, style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }

                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${if (isIn) "+" else "-"} ${formatRupiah(log.amount)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isIn) Emerald600 else Rose600,
                                    fontWeight = FontWeight.Black
                                )
                                if (canModify) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(
                                            onClick = {
                                                editingFinance = log
                                                showFinanceForm = true
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_edit), tint = Navy600, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = { deletingFinance = log },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_delete), tint = Rose600, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = Slate400, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Owner", style = MaterialTheme.typography.labelSmall, color = Slate400)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // HUTANG PELANGGAN SUB-TAB
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Rose600, Rose500)), RoundedCornerShape(18.dp))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TOTAL UTANG BELUM LUNAS", style = MaterialTheme.typography.labelSmall, color = Rose100)
                            Spacer(Modifier.height(4.dp))
                            Text(formatRupiah(totalUnpaid), style = MaterialTheme.typography.headlineLarge, color = Color.White)
                        }
                        Button(
                            onClick = {
                                editingDebt = null
                                showDebtForm = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Rose600),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("add_debt_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Catat Hutang", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            if (debts.isEmpty()) {
                item {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Slate200),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Slate300, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("Tidak ada catatan hutang pelanggan", style = MaterialTheme.typography.titleMedium, color = Slate700)
                        }
                    }
                }
            } else {
                items(debts, key = { it.id }) { debt ->
                    val remaining = (debt.amount - debt.paidAmount).coerceAtLeast(0L)
                    val isPaid = remaining <= 0L

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, if (isPaid) Emerald100 else Rose100)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(debt.customerName, style = MaterialTheme.typography.titleMedium, color = Slate900)
                                    Text(
                                        text = "WA: ${debt.customerWa.ifBlank { "-" }} • ${formatDateIndo(debt.date)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500
                                    )
                                }
                                Surface(
                                    color = if (isPaid) Emerald100 else Rose100,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (isPaid) "LUNAS" else "BELUM LUNAS",
                                        color = if (isPaid) Emerald600 else Rose600,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Surface(
                                color = Slate50,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Slate100),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(debt.note, style = MaterialTheme.typography.bodySmall, color = Slate600, modifier = Modifier.padding(10.dp))
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Total Hutang", style = MaterialTheme.typography.labelSmall, color = Slate400, fontWeight = FontWeight.Normal)
                                    Text(formatRupiah(debt.amount), style = MaterialTheme.typography.labelLarge, color = Slate800)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Sudah Dibayar", style = MaterialTheme.typography.labelSmall, color = Slate400, fontWeight = FontWeight.Normal)
                                    Text(formatRupiah(debt.paidAmount), style = MaterialTheme.typography.labelLarge, color = Emerald600)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Sisa Hutang", style = MaterialTheme.typography.labelSmall, color = Slate400, fontWeight = FontWeight.Normal)
                                    Text(formatRupiah(remaining), style = MaterialTheme.typography.labelLarge, color = if (isPaid) Emerald600 else Rose600)
                                }
                            }

                            HorizontalDivider(color = Slate100)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!isPaid) {
                                    Button(
                                        onClick = { payingDebt = debt },
                                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Bayar Hutang", style = MaterialTheme.typography.labelMedium)
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Emerald600, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Lunas", color = Emerald600, style = MaterialTheme.typography.labelLarge)
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        color = Slate100,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.clickable {
                                            editingDebt = debt
                                            showDebtForm = true
                                        }
                                    ) {
                                        Box(modifier = Modifier.padding(8.dp)) {
                                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_edit), tint = Slate700, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Surface(
                                        color = Rose50,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.clickable { deletingDebt = debt }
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

    // Finance Add/Edit Dialog
    if (showFinanceForm) {
        FinanceLogDialog(
            initial = editingFinance,
            onSave = { type, desc, amount, date ->
                onSaveFinanceLog(editingFinance?.id, type, desc, amount, date)
                showFinanceForm = false
            },
            onDismiss = { showFinanceForm = false }
        )
    }

    deletingFinance?.let { log ->
        VeesConfirmDialog(
            title = "Hapus Mutasi Kas",
            message = "Hapus catatan \"${log.description}\" senilai ${formatRupiah(log.amount)}?",
            isDestructive = true,
            onConfirm = {
                onDeleteFinanceLog(log)
                deletingFinance = null
            },
            onDismiss = { deletingFinance = null }
        )
    }

    // Debt Add/Edit Dialog
    if (showDebtForm) {
        DebtFormDialog(
            initial = editingDebt,
            onSave = { name, wa, note, amount, date ->
                onSaveDebt(editingDebt?.id, name, wa, note, amount, date)
                showDebtForm = false
            },
            onDismiss = { showDebtForm = false }
        )
    }

    payingDebt?.let { debt ->
        PayDebtDialog(
            debt = debt,
            onPay = { amt ->
                if (amt <= 0L) {
                    onShowToast("Masukkan nominal pembayaran yang valid!", ToastType.WARNING)
                } else {
                    onPayDebt(debt.id, amt)
                    payingDebt = null
                }
            },
            onDismiss = { payingDebt = null }
        )
    }

    deletingDebt?.let { debt ->
        VeesConfirmDialog(
            title = "Hapus Catatan Hutang",
            message = "Hapus data hutang atas nama \"${debt.customerName}\"?",
            isDestructive = true,
            onConfirm = {
                onDeleteDebt(debt)
                deletingDebt = null
            },
            onDismiss = { deletingDebt = null }
        )
    }
}

@Composable
private fun FinanceSummaryCard(
    title: String,
    amount: String,
    amountColor: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = Slate500, modifier = Modifier.weight(1f))
                icon()
            }
            Text(amount, style = MaterialTheme.typography.titleLarge, color = amountColor, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun FinanceLogDialog(
    initial: FinanceLog?,
    onSave: (type: String, description: String, amount: Long, date: String) -> Unit,
    onDismiss: () -> Unit
) {
    var type by remember { mutableStateOf(initial?.type ?: "OUT") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var amountStr by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: todayIsoDate()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initial != null) "Edit Catatan Keuangan" else "Tambah Catat Keuangan",
                        style = MaterialTheme.typography.titleMedium,
                        color = Navy600
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == "OUT",
                        onClick = { type = "OUT" },
                        label = { Text("Uang Keluar", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Rose600, selectedLabelColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = type == "IN",
                        onClick = { type = "IN" },
                        label = { Text("Uang Masuk", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Emerald600, selectedLabelColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Keterangan *") },
                    placeholder = { Text("Bayar Listrik, Air, Internet, Gaji...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter { c -> c.isDigit() } },
                    label = { Text("Nominal (Rp) *") },
                    prefix = { Text("Rp ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tanggal (YYYY-MM-DD) *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                        Text("Batal")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(type, description, amountStr.toLongOrNull() ?: 0L, date) },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Simpan Catatan", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtFormDialog(
    initial: DebtRecord?,
    onSave: (name: String, wa: String, note: String, amount: Long, date: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.customerName ?: "") }
    var wa by remember { mutableStateOf(initial?.customerWa ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var amountStr by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: todayIsoDate()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initial != null) "Edit Hutang Pelanggan" else "Catat Hutang Pelanggan",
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
                    label = { Text("Nama Pelanggan *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = wa,
                    onValueChange = { wa = it },
                    label = { Text("Nomor WhatsApp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Keterangan / Rincian Barang *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Nominal (Rp) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Tanggal *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                        Text("Batal")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(name, wa, note, amountStr.toLongOrNull() ?: 0L, date) },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy600),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Simpan Hutang", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun PayDebtDialog(
    debt: DebtRecord,
    onPay: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val remaining = (debt.amount - debt.paidAmount).coerceAtLeast(0L)
    var payStr by remember(debt.id) { mutableStateOf(remaining.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pembayaran Hutang", style = MaterialTheme.typography.titleMedium, color = Navy600)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }
                Surface(color = Slate50, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Pelanggan: ${debt.customerName}", style = MaterialTheme.typography.labelLarge, color = Slate800)
                        Text("Sisa Hutang: ${formatRupiah(remaining)}", style = MaterialTheme.typography.labelLarge, color = Rose600)
                    }
                }
                OutlinedTextField(
                    value = payStr,
                    onValueChange = { payStr = it.filter { c -> c.isDigit() } },
                    label = { Text("Jumlah Dibayar Sekarang (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Bayar Lunas Semua",
                    color = Navy600,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable { payStr = remaining.toString() }
                )
                Button(
                    onClick = { onPay(payStr.toLongOrNull() ?: 0L) },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Konfirmasi Pembayaran & Catat Kas Masuk", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
