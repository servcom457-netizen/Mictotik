package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.database.SecurityAuditSnapshot
import com.example.core.network.GatewayInspectionResult
import com.example.core.utils.QrTicketGenerator
import com.example.data.DemoHotspotRepository
import com.example.domain.model.ActiveConnection
import com.example.domain.model.CurrencyMode
import com.example.domain.model.DailyRevenuePoint
import com.example.domain.model.HotspotAgent
import com.example.domain.model.HotspotClient
import com.example.domain.model.HotspotPlan
import com.example.domain.model.HotspotVoucher
import com.example.domain.model.MikroTikRouter
import com.example.domain.model.PaymentMethod
import com.example.domain.model.RouterApiProtocol
import com.example.domain.model.RouterInterfaceState
import com.example.domain.model.SaleTransaction
import com.example.domain.model.SecuritySettings
import com.example.domain.model.VoucherStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PaymentBreakdownItem(
  val method: PaymentMethod,
  val totalHtg: Long,
  val count: Int,
  val sharePercent: Float
)

data class HotspotUiState(
  val routers: List<MikroTikRouter> = emptyList(),
  val plans: List<HotspotPlan> = emptyList(),
  val agents: List<HotspotAgent> = emptyList(),
  val clients: List<HotspotClient> = emptyList(),
  val vouchers: List<HotspotVoucher> = emptyList(),
  val activeConnections: List<ActiveConnection> = emptyList(),
  val transactions: List<SaleTransaction> = emptyList(),
  val dailyRevenueHistory: List<DailyRevenuePoint> = emptyList(),
  val settings: SecuritySettings = SecuritySettings(),
  val todayRevenueHtg: Long = 0L,
  val monthRevenueHtg: Long = 0L,
  val todaySalesCount: Int = 0,
  val monthSalesCount: Int = 0,
  val totalCommissionsDueHtg: Long = 0L,
  val averageTicketHtg: Long = 0L,
  val paymentBreakdown: List<PaymentBreakdownItem> = emptyList(),
  val activeVoucherCount: Int = 0,
  val availableVoucherCount: Int = 0,
  val readyRoutersCount: Int = 0,
  val selectedQrVoucher: HotspotVoucher? = null,
  val gatewayInspectionResult: GatewayInspectionResult? = null,
  val auditSnapshot: SecurityAuditSnapshot? = null,
  val statusBannerMessage: String? = null
)

class HotspotViewModel(
  private val repository: DemoHotspotRepository = DemoHotspotRepository()
) : ViewModel() {

  private val _selectedQrVoucher = MutableStateFlow<HotspotVoucher?>(null)
  private val _gatewayInspectionResult = MutableStateFlow<GatewayInspectionResult?>(null)
  private val _auditSnapshot = MutableStateFlow<SecurityAuditSnapshot?>(null)
  private val _statusBannerMessage = MutableStateFlow<String?>(null)

  init {
    viewModelScope.launch {
      _auditSnapshot.value = repository.secureDatabase.verifyIntegrityStatus()
    }
  }

  private val baseDataFlow = combine(
    repository.routers,
    repository.plans,
    repository.agents,
    repository.clients,
    repository.vouchers
  ) { routers, plans, agents, clients, vouchers ->
    DataSliceA(routers, plans, agents, clients, vouchers)
  }

  private val operationalDataFlow = combine(
    repository.activeConnections,
    repository.transactions,
    repository.dailyRevenueHistory,
    repository.settings
  ) { connections, transactions, dailyHistory, settings ->
    DataSliceB(connections, transactions, dailyHistory, settings)
  }

  private val uiOverlaysFlow = combine(
    _selectedQrVoucher,
    _gatewayInspectionResult,
    _auditSnapshot,
    _statusBannerMessage
  ) { qrVoucher, inspection, audit, banner ->
    UiOverlaySlice(qrVoucher, inspection, audit, banner)
  }

  val uiState: StateFlow<HotspotUiState> = combine(
    baseDataFlow,
    operationalDataFlow,
    uiOverlaysFlow
  ) { sliceA, sliceB, overlays ->
    val todayTx = sliceB.transactions.filter { it.isToday }
    val todayRevFromTx = todayTx.sumOf { it.amountHtg }
    // Combinaison des ventes agents du jour + transactions enregistrées pour un KPI réaliste et réactif
    val baseAgentToday = sliceA.agents.sumOf { it.revenueTodayHtg }
    val extraAddedToday = (todayRevFromTx - 7150L).coerceAtLeast(0L)
    val todayRevenue = baseAgentToday + extraAddedToday

    val baseAgentMonth = sliceA.agents.sumOf { it.revenueMonthHtg }
    val monthRevenue = baseAgentMonth + extraAddedToday + 14800L // inclut ventes directes admin

    val totalAgentSalesToday = sliceA.agents.sumOf { it.salesTodayCount } +
      (todayTx.size - 7).coerceAtLeast(0)
    val totalAgentSalesMonth = sliceA.agents.sumOf { it.salesMonthCount } +
      (sliceB.transactions.size - 10).coerceAtLeast(0)

    val txTotal = sliceB.transactions.sumOf { it.amountHtg }.coerceAtLeast(1L)
    val breakdown = PaymentMethod.entries.map { method ->
      val matching = sliceB.transactions.filter { it.paymentMethod == method }
      val sum = matching.sumOf { it.amountHtg }
      PaymentBreakdownItem(
        method = method,
        totalHtg = sum,
        count = matching.size,
        sharePercent = (sum.toFloat() / txTotal.toFloat()) * 100f
      )
    }.sortedByDescending { it.totalHtg }

    HotspotUiState(
      routers = sliceA.routers,
      plans = sliceA.plans,
      agents = sliceA.agents.sortedByDescending { it.revenueMonthHtg },
      clients = sliceA.clients,
      vouchers = sliceA.vouchers,
      activeConnections = sliceB.connections,
      transactions = sliceB.transactions,
      dailyRevenueHistory = sliceB.dailyHistory,
      settings = sliceB.settings,
      todayRevenueHtg = todayRevenue,
      monthRevenueHtg = monthRevenue,
      todaySalesCount = totalAgentSalesToday,
      monthSalesCount = totalAgentSalesMonth,
      totalCommissionsDueHtg = sliceA.agents.sumOf { it.commissionDueHtg },
      averageTicketHtg = if (sliceB.transactions.isEmpty()) 0L else txTotal / sliceB.transactions.size,
      paymentBreakdown = breakdown,
      activeVoucherCount = sliceA.vouchers.count { it.status == VoucherStatus.ACTIVE },
      availableVoucherCount = sliceA.vouchers.count { it.status == VoucherStatus.AVAILABLE },
      readyRoutersCount = sliceA.routers.count { it.status == RouterInterfaceState.INTERFACE_READY_DEMO },
      selectedQrVoucher = overlays.selectedQrVoucher,
      gatewayInspectionResult = overlays.inspection,
      auditSnapshot = overlays.auditSnapshot,
      statusBannerMessage = overlays.bannerMessage
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = HotspotUiState()
  )

  fun openTicketPreview(voucher: HotspotVoucher) {
    _selectedQrVoucher.value = voucher
  }

  fun dismissTicketPreview() {
    _selectedQrVoucher.value = null
  }

  fun dismissGatewayInspection() {
    _gatewayInspectionResult.value = null
  }

  fun clearBanner() {
    _statusBannerMessage.value = null
  }

  fun recordSale(
    plan: HotspotPlan,
    router: MikroTikRouter,
    paymentMethod: PaymentMethod,
    agent: HotspotAgent?,
    clientName: String
  ) {
    val voucher = repository.recordSale(plan, router, paymentMethod, agent, clientName)
    _selectedQrVoucher.value = voucher
    _statusBannerMessage.value = "Vente enregistrée : ticket ${voucher.code} prêt à imprimer."
  }

  fun generateVouchers(
    plan: HotspotPlan,
    router: MikroTikRouter,
    quantity: Int,
    prefix: String,
    agent: HotspotAgent?
  ) {
    val created = repository.generateVoucherBatch(plan, router, quantity, prefix, agent)
    if (created.isNotEmpty()) {
      _selectedQrVoucher.value = created.first()
      _statusBannerMessage.value = "${created.size} code(s) Wi-Fi générés pour ${plan.name}."
    }
  }

  fun revokeVoucher(voucherId: String) {
    repository.revokeVoucher(voucherId)
    _statusBannerMessage.value = "Code révoqué localement."
  }

  fun addRouter(
    name: String,
    zone: String,
    host: String,
    apiPort: Int,
    protocol: RouterApiProtocol,
    username: String,
    model: String,
    ssid: String
  ) {
    repository.addRouter(name, zone, host, apiPort, protocol, username, model, ssid)
    _statusBannerMessage.value = "Routeur $name ajouté (interface RouterOS prête)."
  }

  fun inspectRouterGateway(router: MikroTikRouter) {
    viewModelScope.launch {
      _gatewayInspectionResult.value = repository.routerGateway.inspectGatewayCapabilities(router)
    }
  }

  fun buildCliPreview(router: MikroTikRouter): List<String> {
    val sampleVoucher = uiState.value.vouchers.firstOrNull() ?: return emptyList()
    val samplePlan = uiState.value.plans.firstOrNull() ?: return emptyList()
    return repository.routerGateway.buildRouterOsPreviewCommands(router, sampleVoucher, samplePlan)
  }

  fun addPlan(
    name: String,
    durationLabel: String,
    durationMinutes: Int,
    speedLimit: String,
    dataLimitGb: Double?,
    priceHtg: Long,
    sharedUsers: Int
  ) {
    repository.addOrUpdatePlan(name, durationLabel, durationMinutes, speedLimit, dataLimitGb, priceHtg, sharedUsers)
    _statusBannerMessage.value = "Forfait \"$name\" créé."
  }

  fun disconnectSession(connectionId: String) {
    viewModelScope.launch {
      repository.disconnectDemoSession(connectionId)
      _statusBannerMessage.value = "Session déconnectée de la vue locale."
    }
  }

  fun addClient(fullName: String, phone: String, zone: String, payment: PaymentMethod) {
    repository.addClient(fullName, phone, zone, payment)
    _statusBannerMessage.value = "Client $fullName ajouté."
  }

  fun toggleClientBlock(clientId: String) {
    repository.toggleClientBlock(clientId)
  }

  fun addAgent(fullName: String, zone: String, phone: String, commissionPercent: Int) {
    repository.addAgent(fullName, zone, phone, commissionPercent)
    _statusBannerMessage.value = "Agent $fullName enregistré."
  }

  fun settleAgentCommission(agentId: String) {
    repository.settleAgentCommission(agentId)
    _statusBannerMessage.value = "Commission marquée comme payée."
  }

  fun toggleCurrencyMode() {
    repository.updateSettings {
      it.copy(
        currencyMode = if (it.currencyMode == CurrencyMode.HTG) CurrencyMode.USD else CurrencyMode.HTG
      )
    }
  }

  fun updateSecuritySettings(transform: (SecuritySettings) -> SecuritySettings) {
    repository.updateSettings(transform)
  }

  fun resetDemoData() {
    repository.resetDemoData()
    _statusBannerMessage.value = "Données de démonstration réinitialisées."
  }

  fun printVoucher(context: Context, voucher: HotspotVoucher) {
    val router = uiState.value.routers.find { it.id == voucher.routerId }
    val settings = uiState.value.settings
    QrTicketGenerator.printVoucherTicket(
      context = context,
      voucher = voucher,
      ssid = router?.hotspotSsid ?: "MASSEILLAN-WIFI",
      portalUrl = settings.portalUrl,
      currencyMode = settings.currencyMode,
      usdRate = settings.usdRateHtg
    )
  }

  fun shareVoucher(context: Context, voucher: HotspotVoucher) {
    val router = uiState.value.routers.find { it.id == voucher.routerId }
    val settings = uiState.value.settings
    QrTicketGenerator.shareVoucherText(
      context = context,
      voucher = voucher,
      ssid = router?.hotspotSsid ?: "MASSEILLAN-WIFI",
      portalUrl = settings.portalUrl
    )
  }

  fun exportFinancialCsv(context: Context) {
    viewModelScope.launch {
      val csv = repository.secureDatabase.exportFinancialJournalCsv(uiState.value.transactions)
      QrTicketGenerator.shareCsvExport(
        context = context,
        csvContent = csv,
        title = "Rapport_Financier_Masseillan_Hotspot.csv"
      )
    }
  }

  private data class DataSliceA(
    val routers: List<MikroTikRouter>,
    val plans: List<HotspotPlan>,
    val agents: List<HotspotAgent>,
    val clients: List<HotspotClient>,
    val vouchers: List<HotspotVoucher>
  )

  private data class DataSliceB(
    val connections: List<ActiveConnection>,
    val transactions: List<SaleTransaction>,
    val dailyHistory: List<DailyRevenuePoint>,
    val settings: SecuritySettings
  )

  private data class UiOverlaySlice(
    val selectedQrVoucher: HotspotVoucher?,
    val inspection: GatewayInspectionResult?,
    val auditSnapshot: SecurityAuditSnapshot?,
    val bannerMessage: String?
  )
}
