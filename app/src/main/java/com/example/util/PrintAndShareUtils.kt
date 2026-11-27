package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.model.FinanceLog
import com.example.model.FinancePeriod
import com.example.model.StoreSettings
import com.example.model.TransactionRecord

fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun sharePlainText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

fun openWhatsAppMessage(context: Context, phoneRaw: String, message: String = "") {
    val cleanWa = normalizeWaInternational(phoneRaw)
    val url = buildString {
        append("https://wa.me/")
        if (cleanWa.isNotBlank()) append(cleanWa)
        if (message.isNotBlank()) {
            append("?text=")
            append(Uri.encode(message))
        }
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
}

fun buildReceiptPlainText(settings: StoreSettings, trx: TransactionRecord): String = buildString {
    appendLine(settings.storeName)
    appendLine(settings.slogan)
    if (settings.address.isNotBlank()) appendLine(settings.address)
    appendLine("--------------------------------")
    appendLine("No. Nota : #${trx.id}")
    appendLine("Tanggal  : ${formatDateTimeIndo(trx.date)}")
    appendLine("Kasir    : ${trx.cashier}")
    appendLine("Metode   : ${trx.method}")
    if (trx.customerName.isNotBlank()) {
        appendLine("Pelanggan: ${trx.customerName}")
    }
    appendLine("--------------------------------")
    trx.items.forEach { item ->
        val variantLabel = if (item.variant.isNotBlank()) " (${item.variant})" else ""
        appendLine("${item.name}$variantLabel")
        appendLine("  ${item.qty} pcs x ${formatRupiah(item.price)} = ${formatRupiah(item.price * item.qty)}")
    }
    appendLine("--------------------------------")
    appendLine("Subtotal      : ${formatRupiah(trx.subtotal)}")
    if (trx.discount > 0L) {
        appendLine("Diskon        : - ${formatRupiah(trx.discount)}")
    }
    appendLine("TOTAL BELANJA : ${formatRupiah(trx.total)}")
    appendLine("Status Bayar  : ${trx.status.uppercase()}")
    appendLine("Uang Diterima : ${formatRupiah(trx.cashReceived)}")
    appendLine("Kembalian     : ${formatRupiah(trx.change)}")
    appendLine("--------------------------------")
    appendLine("Terima kasih telah berbelanja!")
    appendLine("Happy Shopping Gais")
}

private fun escapeHtml(text: String): String =
    text.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

fun printHtmlDocument(context: Context, jobName: String, html: String) {
    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?) = false
        override fun onPageFinished(view: WebView?, url: String?) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
            val adapter = webView.createPrintDocumentAdapter(jobName)
            printManager.print(jobName, adapter, PrintAttributes.Builder().build())
        }
    }
    webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
}

fun printThermalReceipt(context: Context, settings: StoreSettings, trx: TransactionRecord) {
    val itemsHtml = trx.items.joinToString("") { it ->
        val v = if (it.variant.isNotBlank()) " (${escapeHtml(it.variant)})" else ""
        """
        <div style="margin-bottom:6px;">
          <div style="font-weight:bold;">${escapeHtml(it.name)}$v</div>
          <div style="display:flex;justify-content:space-between;font-size:11px;color:#334155;">
            <span>${it.qty} pcs x ${formatRupiah(it.price)}</span>
            <span style="font-weight:bold;color:#0f172a;">${formatRupiah(it.price * it.qty)}</span>
          </div>
        </div>
        """.trimIndent()
    }
    val customerRow = if (trx.customerName.isNotBlank()) {
        "<div style='display:flex;justify-content:space-between;'><span>Pelanggan:</span><b>${escapeHtml(trx.customerName)}</b></div>"
    } else ""
    val discountRow = if (trx.discount > 0L) {
        "<div style='display:flex;justify-content:space-between;color:#be123c;font-weight:bold;'><span>Diskon / Potongan</span><span>- ${formatRupiah(trx.discount)}</span></div>"
    } else ""

    val html = """
        <!DOCTYPE html>
        <html>
        <head><meta charset="utf-8"><style>
          body { font-family: monospace; font-size: 12px; color: #0f172a; max-width: 80mm; margin: 0 auto; padding: 12px; }
          .dash { border-bottom: 1px dashed #64748b; padding-bottom: 8px; margin-bottom: 8px; }
          .row { display: flex; justify-content: space-between; margin-bottom: 3px; }
        </style></head>
        <body>
          <div class="dash" style="text-align:center;">
            <div style="font-size:15px;font-weight:900;text-transform:uppercase;">${escapeHtml(settings.storeName)}</div>
            <div style="font-size:10px;color:#475569;">${escapeHtml(settings.slogan)}</div>
            <div style="font-size:10px;color:#475569;">${escapeHtml(settings.address)}</div>
          </div>
          <div class="dash" style="font-size:11px;">
            <div class="row"><span>No. Nota:</span><b>#${escapeHtml(trx.id)}</b></div>
            <div class="row"><span>Tanggal:</span><span>${escapeHtml(formatDateTimeIndo(trx.date))}</span></div>
            <div class="row"><span>Kasir:</span><span>${escapeHtml(trx.cashier)}</span></div>
            <div class="row"><span>Metode:</span><span>${escapeHtml(trx.method)}</span></div>
            $customerRow
          </div>
          <div class="dash">$itemsHtml</div>
          <div class="dash" style="font-size:11px;">
            <div class="row"><span>Subtotal</span><span>${formatRupiah(trx.subtotal)}</span></div>
            $discountRow
            <div class="row" style="font-size:13px;font-weight:900;"><span>TOTAL BELANJA</span><span>${formatRupiah(trx.total)}</span></div>
            <div class="row"><span>Status Bayar</span><b>${escapeHtml(trx.status.uppercase())}</b></div>
            <div class="row"><span>Uang Diterima</span><span>${formatRupiah(trx.cashReceived)}</span></div>
            <div class="row" style="font-weight:bold;"><span>Kembalian</span><span>${formatRupiah(trx.change)}</span></div>
          </div>
          <div style="text-align:center;font-size:10px;color:#475569;">
            <div style="font-weight:bold;">Terima kasih telah berbelanja!</div>
            <div>Happy Shopping Gais</div>
          </div>
        </body>
        </html>
    """.trimIndent()

    printHtmlDocument(context, "Struk_${trx.id}", html)
}

fun printFinanceReport(
    context: Context,
    settings: StoreSettings,
    period: FinancePeriod,
    logs: List<FinanceLog>
) {
    val totalIn = logs.filter { it.type == "IN" }.sumOf { it.amount }
    val totalOut = logs.filter { it.type != "IN" }.sumOf { it.amount }
    val net = totalIn - totalOut

    val rowsHtml = logs.joinToString("") { log ->
        val isIn = log.type == "IN"
        """
        <tr>
          <td>${escapeHtml(formatDateIndo(log.date))}</td>
          <td>${escapeHtml(log.description)}</td>
          <td>${escapeHtml(log.category)}</td>
          <td>${if (isIn) "Uang Masuk" else "Uang Keluar"}</td>
          <td style="text-align:right;font-weight:bold;color:${if (isIn) "#059669" else "#e11d48"};">${if (isIn) "+" else "-"} ${formatRupiah(log.amount)}</td>
        </tr>
        """.trimIndent()
    }

    val html = """
        <!DOCTYPE html>
        <html>
        <head><meta charset="utf-8"><style>
          body { font-family: sans-serif; font-size: 12px; color: #0f172a; padding: 16px; }
          h1 { margin: 0 0 4px 0; color: #002366; }
          .cards { display: flex; gap: 12px; margin: 16px 0; }
          .card { flex: 1; border: 1px solid #cbd5e1; border-radius: 8px; padding: 10px; }
          table { width: 100%; border-collapse: collapse; margin-top: 12px; }
          th, td { border-bottom: 1px solid #e2e8f0; padding: 8px 6px; text-align: left; font-size: 11px; }
          th { background: #f8fafc; color: #475569; text-transform: uppercase; }
        </style></head>
        <body>
          <h1>${escapeHtml(settings.storeName)} - Laporan Keuangan</h1>
          <div style="color:#64748b;font-size:11px;">Periode: ${escapeHtml(period.label)} | Dicetak: ${escapeHtml(formatDateTimeIndo(nowIsoTimestamp()))}</div>
          <div class="cards">
            <div class="card"><div style="color:#64748b;font-size:11px;">Total Uang Masuk</div><div style="font-size:16px;font-weight:800;color:#059669;">${formatRupiah(totalIn)}</div></div>
            <div class="card"><div style="color:#64748b;font-size:11px;">Total Uang Keluar</div><div style="font-size:16px;font-weight:800;color:#e11d48;">${formatRupiah(totalOut)}</div></div>
            <div class="card"><div style="color:#64748b;font-size:11px;">${if (net >= 0) "LABA BERSIH" else "RUGI BERSIH"}</div><div style="font-size:16px;font-weight:800;color:${if (net >= 0) "#059669" else "#e11d48"};">${formatRupiah(net)}</div></div>
          </div>
          <table>
            <thead><tr><th>Tanggal</th><th>Keterangan</th><th>Kategori</th><th>Jenis</th><th style="text-align:right;">Nominal</th></tr></thead>
            <tbody>$rowsHtml</tbody>
          </table>
        </body>
        </html>
    """.trimIndent()

    printHtmlDocument(context, "Laporan_Keuangan_${period.name}", html)
}
