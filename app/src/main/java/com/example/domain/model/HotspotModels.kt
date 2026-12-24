package com.example.domain.model

import java.text.NumberFormat
import java.util.Locale

enum class CurrencyMode(val code: String, val symbol: String) {
  HTG("HTG", "G"),
  USD("USD", "$")
}

enum class PaymentMethod(val label: String, val shortLabel: String) {
  MONCASH("MonCash (Digicel)", "MonCash"),
  NATCASH("NatCash (Natcom)", "NatCash"),
  CASH("Espèces (Comptant)", "Espèces"),
  CARD_TRANSFER("Carte / Virement", "Virement")
}

enum class VoucherStatus(val label: String) {
  AVAILABLE("Disponible"),
  ACTIVE("En cours"),
  EXPIRED("Expiré"),
  REVOKED("Révoqué")
}

enum class RouterApiProtocol(val label: String, val defaultPort: Int) {
  ROUTEROS_REST_TLS("RouterOS v7 REST (HTTPS)", 443),
  ROUTEROS_API_SSL("RouterOS API-SSL (TLS)", 8729),
  ROUTEROS_API_PLAIN("RouterOS API (Port 8728)", 8728)
}

enum class RouterInterfaceState(val label: String) {
  INTERFACE_READY_DEMO("Interface prête (Mode Démo)"),
  NOT_CONNECTED("Non connecté (Socket désactivé)"),
  MAINTENANCE("Maintenance planifiée")
}

data class MikroTikRouter(
  val id: String,
  val name: String,
  val zone: String,
  val host: String,
  val apiPort: Int,
  val protocol: RouterApiProtocol,
  val username: String,
  val model: String,
  val hotspotSsid: String,
  val portalDomain: String,
  val status: RouterInterfaceState,
  val activeUsersCount: Int,
  val maxCapacity: Int,
  val cpuLoadPercent: Int,
  val bandwidthMbps: String,
  val uptimeDemo: String
)

data class HotspotPlan(
  val id: String,
  val name: String,
  val durationLabel: String,
  val durationMinutes: Int,
  val speedLimit: String, // MikroTik rate-limit e.g. "10M/4M"
  val dataLimitGb: Double?, // null = illimité
  val priceHtg: Long,
  val sharedUsers: Int,
  val badge: String?,
  val isPopular: Boolean = false
)

data class HotspotVoucher(
  val id: String,
  val code: String,
  val pin: String,
  val planId: String,
  val planName: String,
  val routerId: String,
  val routerName: String,
  val priceHtg: Long,
  val status: VoucherStatus,
  val createdAtLabel: String,
  val expiresAtLabel: String,
  val assignedAgentId: String?,
  val assignedAgentName: String?,
  val clientName: String? = null,
  val qrPayload: String
)

data class HotspotClient(
  val id: String,
  val fullName: String,
  val phone: String,
  val zone: String,
  val macAddress: String,
  val preferredPayment: PaymentMethod,
  val totalSpentHtg: Long,
  val vouchersBought: Int,
  val lastSeenLabel: String,
  val isVip: Boolean = false,
  val isBlocked: Boolean = false
)

data class ActiveConnection(
  val id: String,
  val voucherCode: String,
  val clientName: String,
  val macAddress: String,
  val ipAddress: String,
  val routerId: String,
  val routerName: String,
  val planName: String,
  val uptime: String,
  val remainingTime: String,
  val downloadMb: Int,
  val uploadMb: Int,
  val currentSpeed: String
)

data class HotspotAgent(
  val id: String,
  val fullName: String,
  val zone: String,
  val phone: String,
  val commissionRatePercent: Int,
  val salesTodayCount: Int,
  val revenueTodayHtg: Long,
  val salesMonthCount: Int,
  val revenueMonthHtg: Long,
  val commissionDueHtg: Long,
  val stockVouchersCount: Int,
  val isActive: Boolean = true
)

data class SaleTransaction(
  val id: String,
  val reference: String,
  val voucherCode: String,
  val planName: String,
  val amountHtg: Long,
  val paymentMethod: PaymentMethod,
  val agentId: String?,
  val agentName: String,
  val clientName: String,
  val routerZone: String,
  val dateLabel: String, // e.g. "Aujourd'hui • 14:22" or "23 Déc • 18:05"
  val isToday: Boolean,
  val dayOfMonth: Int,
  val commissionHtg: Long
)

data class DailyRevenuePoint(
  val dayLabel: String,
  val dayNumber: Int,
  val revenueHtg: Long,
  val salesCount: Int
)

data class SecuritySettings(
  val companyName: String = "MASSEILLAN HOTSPOT",
  val supportPhone: String = "+509 3700-4410",
  val portalUrl: String = "http://wifi.masseillan.ht",
  val currencyMode: CurrencyMode = CurrencyMode.HTG,
  val usdRateHtg: Double = 132.0,
  val enforceMacBinding: Boolean = true,
  val enforceHttpsApiOnly: Boolean = true,
  val autoDisconnectExpired: Boolean = true,
  val adminPinLockEnabled: Boolean = true,
  val auditLoggingEnabled: Boolean = true,
  val defaultCodePrefix: String = "MSC",
  val voucherCodeLength: Int = 8,
  val languageLabel: String = "Français (Haïti)"
)

fun formatCurrency(amountHtg: Long, mode: CurrencyMode = CurrencyMode.HTG, usdRate: Double = 132.0): String {
  return when (mode) {
    CurrencyMode.HTG -> {
      val nf = NumberFormat.getNumberInstance(Locale.FRANCE)
      "${nf.format(amountHtg)} HTG"
    }
    CurrencyMode.USD -> {
      val usd = amountHtg / usdRate
      String.format(Locale.US, "$%.2f USD", usd)
    }
  }
}
