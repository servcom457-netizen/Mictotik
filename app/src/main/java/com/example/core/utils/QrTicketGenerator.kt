package com.example.core.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.domain.model.CurrencyMode
import com.example.domain.model.HotspotVoucher
import com.example.domain.model.formatCurrency
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

object QrTicketGenerator {

  fun createQrBitmap(content: String, sizePx: Int = 512): Bitmap {
    val hints = mapOf(
      EncodeHintType.MARGIN to 1,
      EncodeHintType.CHARACTER_SET to "UTF-8"
    )
    val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val width = bitMatrix.width
    val height = bitMatrix.height
    val pixels = IntArray(width * height)
    for (y in 0 until height) {
      val offset = y * width
      for (x in 0 until width) {
        pixels[offset + x] = if (bitMatrix[x, y]) Color.parseColor("#0A192F") else Color.WHITE
      }
    }
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
      setPixels(pixels, 0, width, 0, 0, width, height)
    }
  }

  fun printVoucherTicket(
    context: Context,
    voucher: HotspotVoucher,
    ssid: String,
    portalUrl: String,
    currencyMode: CurrencyMode,
    usdRate: Double
  ) {
    val webView = WebView(context)
    val priceFormatted = formatCurrency(voucher.priceHtg, currencyMode, usdRate)
    val html = """
      <!DOCTYPE html>
      <html>
      <head>
        <meta charset="utf-8" />
        <style>
          body { font-family: sans-serif; color: #0A192F; padding: 16px; max-width: 320px; margin: auto; }
          .ticket { border: 2px dashed #0EA5E9; border-radius: 12px; padding: 16px; text-align: center; }
          .brand { font-size: 16px; font-weight: 800; letter-spacing: 1px; color: #0A192F; }
          .sub { font-size: 11px; color: #475569; margin-bottom: 12px; }
          .code-box { background: #F0F9FF; border: 1px solid #BAE6FD; border-radius: 8px; padding: 10px; margin: 12px 0; }
          .code { font-family: monospace; font-size: 20px; font-weight: 700; color: #0369A1; }
          .pin { font-family: monospace; font-size: 13px; color: #334155; margin-top: 4px; }
          .meta { font-size: 12px; text-align: left; margin-top: 12px; border-top: 1px solid #E2E8F0; padding-top: 10px; }
          .meta div { display: flex; justify-content: space-between; margin-bottom: 4px; }
          .footer { font-size: 10px; color: #64748B; margin-top: 12px; }
        </style>
      </head>
      <body>
        <div class="ticket">
          <div class="brand">MASSEILLAN HOTSPOT</div>
          <div class="sub">Ticket d'accès Wi-Fi Haut Débit</div>
          <div class="code-box">
            <div class="code">${voucher.code}</div>
            <div class="pin">PIN : ${voucher.pin}</div>
          </div>
          <div class="meta">
            <div><span>Forfait :</span><strong>${voucher.planName}</strong></div>
            <div><span>Réseau Wi-Fi :</span><strong>$ssid</strong></div>
            <div><span>Zone :</span><strong>${voucher.routerName}</strong></div>
            <div><span>Tarif :</span><strong>$priceFormatted</strong></div>
          </div>
          <div class="footer">Connectez-vous au Wi-Fi puis ouvrez $portalUrl</div>
        </div>
      </body>
      </html>
    """.trimIndent()

    webView.webViewClient = object : WebViewClient() {
      override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
      override fun onPageFinished(view: WebView?, url: String?) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val printAdapter = webView.createPrintDocumentAdapter("Ticket_${voucher.code}")
        printManager.print(
          "Masseillan_Ticket_${voucher.code}",
          printAdapter,
          PrintAttributes.Builder().build()
        )
      }
    }
    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
  }

  fun shareVoucherText(context: Context, voucher: HotspotVoucher, ssid: String, portalUrl: String) {
    val text = buildString {
      appendLine("MASSEILLAN HOTSPOT MANAGER — Ticket Wi-Fi")
      appendLine("--------------------------------")
      appendLine("Code : ${voucher.code}")
      appendLine("PIN  : ${voucher.pin}")
      appendLine("Forfait : ${voucher.planName}")
      appendLine("Wi-Fi SSID : $ssid")
      appendLine("Tarif : ${voucher.priceHtg} HTG")
      appendLine("Portail : $portalUrl")
      appendLine("Lien QR : ${voucher.qrPayload}")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, "Ticket Wi-Fi ${voucher.code}")
      putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Partager le ticket Wi-Fi"))
  }

  fun shareCsvExport(context: Context, csvContent: String, title: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/csv"
      putExtra(Intent.EXTRA_SUBJECT, title)
      putExtra(Intent.EXTRA_TEXT, csvContent)
    }
    context.startActivity(Intent.createChooser(intent, "Exporter le rapport financier"))
  }
}
