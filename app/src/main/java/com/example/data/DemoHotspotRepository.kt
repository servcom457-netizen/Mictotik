package com.example.data

import com.example.core.database.DemoSecureDatabaseAdapter
import com.example.core.database.SecureDatabaseAdapter
import com.example.core.network.DemoMikroTikRouterGateway
import com.example.core.network.MikroTikRouterGateway
import com.example.domain.model.ActiveConnection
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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class DemoHotspotRepository(
  val routerGateway: MikroTikRouterGateway = DemoMikroTikRouterGateway(),
  val secureDatabase: SecureDatabaseAdapter = DemoSecureDatabaseAdapter()
) {

  private val _routers = MutableStateFlow(seedRouters())
  val routers: StateFlow<List<MikroTikRouter>> = _routers.asStateFlow()

  private val _plans = MutableStateFlow(seedPlans())
  val plans: StateFlow<List<HotspotPlan>> = _plans.asStateFlow()

  private val _agents = MutableStateFlow(seedAgents())
  val agents: StateFlow<List<HotspotAgent>> = _agents.asStateFlow()

  private val _clients = MutableStateFlow(seedClients())
  val clients: StateFlow<List<HotspotClient>> = _clients.asStateFlow()

  private val _vouchers = MutableStateFlow(seedVouchers())
  val vouchers: StateFlow<List<HotspotVoucher>> = _vouchers.asStateFlow()

  private val _activeConnections = MutableStateFlow(seedConnections())
  val activeConnections: StateFlow<List<ActiveConnection>> = _activeConnections.asStateFlow()

  private val _transactions = MutableStateFlow(seedTransactions())
  val transactions: StateFlow<List<SaleTransaction>> = _transactions.asStateFlow()

  private val _dailyRevenueHistory = MutableStateFlow(seedDailyRevenueHistory())
  val dailyRevenueHistory: StateFlow<List<DailyRevenuePoint>> = _dailyRevenueHistory.asStateFlow()

  private val _settings = MutableStateFlow(SecuritySettings())
  val settings: StateFlow<SecuritySettings> = _settings.asStateFlow()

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
    val newRouter = MikroTikRouter(
      id = "rtr-${System.currentTimeMillis()}",
      name = name.trim(),
      zone = zone.trim(),
      host = host.trim(),
      apiPort = apiPort,
      protocol = protocol,
      username = username.trim().ifEmpty { "masseillan-api" },
      model = model.trim().ifEmpty { "MikroTik RouterOS v7" },
      hotspotSsid = ssid.trim().ifEmpty { "MASSEILLAN-WIFI" },
      portalDomain = _settings.value.portalUrl,
      status = RouterInterfaceState.INTERFACE_READY_DEMO,
      activeUsersCount = 0,
      maxCapacity = 250,
      cpuLoadPercent = 0,
      bandwidthMbps = "En attente API",
      uptimeDemo = "Interface configurée"
    )
    _routers.update { listOf(newRouter) + it }
  }

  fun addOrUpdatePlan(
    name: String,
    durationLabel: String,
    durationMinutes: Int,
    speedLimit: String,
    dataLimitGb: Double?,
    priceHtg: Long,
    sharedUsers: Int
  ) {
    val plan = HotspotPlan(
      id = "pln-${System.currentTimeMillis()}",
      name = name.trim(),
      durationLabel = durationLabel.trim(),
      durationMinutes = durationMinutes,
      speedLimit = speedLimit.trim(),
      dataLimitGb = dataLimitGb,
      priceHtg = priceHtg,
      sharedUsers = sharedUsers,
      badge = "Personnalisé",
      isPopular = false
    )
    _plans.update { listOf(plan) + it }
  }

  fun generateVoucherBatch(
    plan: HotspotPlan,
    router: MikroTikRouter,
    quantity: Int,
    prefix: String,
    agent: HotspotAgent?
  ): List<HotspotVoucher> {
    val cleanPrefix = prefix.trim().uppercase().ifEmpty { _settings.value.defaultCodePrefix }
    val generated = (1..quantity.coerceIn(1, 50)).map {
      val code = "$cleanPrefix-${randomAlphaNum(4)}-${randomAlphaNum(3)}"
      val pin = (1000..9999).random().toString()
      HotspotVoucher(
        id = "vch-${System.nanoTime()}-$it",
        code = code,
        pin = pin,
        planId = plan.id,
        planName = plan.name,
        routerId = router.id,
        routerName = router.zone,
        priceHtg = plan.priceHtg,
        status = VoucherStatus.AVAILABLE,
        createdAtLabel = "À l'instant",
        expiresAtLabel = plan.durationLabel,
        assignedAgentId = agent?.id,
        assignedAgentName = agent?.fullName,
        qrPayload = "${_settings.value.portalUrl}/login?username=$code&password=$pin"
      )
    }
    _vouchers.update { generated + it }
    if (agent != null) {
      _agents.update { list ->
        list.map {
          if (it.id == agent.id) it.copy(stockVouchersCount = it.stockVouchersCount + generated.size)
          else it
        }
      }
    }
    return generated
  }

  fun recordSale(
    plan: HotspotPlan,
    router: MikroTikRouter,
    paymentMethod: PaymentMethod,
    agent: HotspotAgent?,
    clientName: String
  ): HotspotVoucher {
    val prefix = _settings.value.defaultCodePrefix
    val code = "$prefix-${randomAlphaNum(4)}-${randomAlphaNum(3)}"
    val pin = (1000..9999).random().toString()
    val cleanClient = clientName.trim().ifEmpty { "Client Comptoir" }

    val voucher = HotspotVoucher(
      id = "vch-${System.nanoTime()}",
      code = code,
      pin = pin,
      planId = plan.id,
      planName = plan.name,
      routerId = router.id,
      routerName = router.zone,
      priceHtg = plan.priceHtg,
      status = VoucherStatus.ACTIVE,
      createdAtLabel = "Aujourd'hui • Maintenant",
      expiresAtLabel = plan.durationLabel,
      assignedAgentId = agent?.id,
      assignedAgentName = agent?.fullName,
      clientName = cleanClient,
      qrPayload = "${_settings.value.portalUrl}/login?username=$code&password=$pin"
    )
    _vouchers.update { listOf(voucher) + it }

    val commission = if (agent != null) (plan.priceHtg * agent.commissionRatePercent) / 100 else 0L
    val tx = SaleTransaction(
      id = "tx-${System.nanoTime()}",
      reference = "MSC-TX-${(10000..99999).random()}",
      voucherCode = code,
      planName = plan.name,
      amountHtg = plan.priceHtg,
      paymentMethod = paymentMethod,
      agentId = agent?.id,
      agentName = agent?.fullName ?: "Vente Directe Admin",
      clientName = cleanClient,
      routerZone = router.zone,
      dateLabel = "Aujourd'hui • À l'instant",
      isToday = true,
      dayOfMonth = 24,
      commissionHtg = commission
    )
    _transactions.update { listOf(tx) + it }

    if (agent != null) {
      _agents.update { list ->
        list.map {
          if (it.id == agent.id) {
            it.copy(
              salesTodayCount = it.salesTodayCount + 1,
              revenueTodayHtg = it.revenueTodayHtg + plan.priceHtg,
              salesMonthCount = it.salesMonthCount + 1,
              revenueMonthHtg = it.revenueMonthHtg + plan.priceHtg,
              commissionDueHtg = it.commissionDueHtg + commission
            )
          } else it
        }
      }
    }

    _dailyRevenueHistory.update { history ->
      if (history.isEmpty()) history
      else {
        val last = history.last()
        history.dropLast(1) + last.copy(
          revenueHtg = last.revenueHtg + plan.priceHtg,
          salesCount = last.salesCount + 1
        )
      }
    }

    return voucher
  }

  fun revokeVoucher(voucherId: String) {
    _vouchers.update { list ->
      list.map { if (it.id == voucherId) it.copy(status = VoucherStatus.REVOKED) else it }
    }
  }

  fun disconnectDemoSession(connectionId: String) {
    _activeConnections.update { list -> list.filterNot { it.id == connectionId } }
  }

  fun addClient(fullName: String, phone: String, zone: String, payment: PaymentMethod) {
    val client = HotspotClient(
      id = "cli-${System.currentTimeMillis()}",
      fullName = fullName.trim(),
      phone = phone.trim(),
      zone = zone.trim(),
      macAddress = "En attente 1ère connexion",
      preferredPayment = payment,
      totalSpentHtg = 0L,
      vouchersBought = 0,
      lastSeenLabel = "Nouveau client",
      isVip = false
    )
    _clients.update { listOf(client) + it }
  }

  fun toggleClientBlock(clientId: String) {
    _clients.update { list ->
      list.map { if (it.id == clientId) it.copy(isBlocked = !it.isBlocked) else it }
    }
  }

  fun addAgent(fullName: String, zone: String, phone: String, commissionPercent: Int) {
    val agent = HotspotAgent(
      id = "agt-${System.currentTimeMillis()}",
      fullName = fullName.trim(),
      zone = zone.trim(),
      phone = phone.trim(),
      commissionRatePercent = commissionPercent.coerceIn(5, 40),
      salesTodayCount = 0,
      revenueTodayHtg = 0L,
      salesMonthCount = 0,
      revenueMonthHtg = 0L,
      commissionDueHtg = 0L,
      stockVouchersCount = 0,
      isActive = true
    )
    _agents.update { listOf(agent) + it }
  }

  fun settleAgentCommission(agentId: String) {
    _agents.update { list ->
      list.map { if (it.id == agentId) it.copy(commissionDueHtg = 0L) else it }
    }
  }

  fun updateSettings(transform: (SecuritySettings) -> SecuritySettings) {
    _settings.update(transform)
  }

  fun resetDemoData() {
    _routers.value = seedRouters()
    _plans.value = seedPlans()
    _agents.value = seedAgents()
    _clients.value = seedClients()
    _vouchers.value = seedVouchers()
    _activeConnections.value = seedConnections()
    _transactions.value = seedTransactions()
    _dailyRevenueHistory.value = seedDailyRevenueHistory()
    _settings.value = SecuritySettings()
  }

  private fun randomAlphaNum(length: Int): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    return (1..length).map { chars[Random.nextInt(chars.length)] }.joinToString("")
  }

  private fun seedRouters(): List<MikroTikRouter> = listOf(
    MikroTikRouter(
      id = "rtr-pv",
      name = "RB5009-PétionVille-01",
      zone = "Pétion-Ville • Place St-Pierre",
      host = "192.168.88.1",
      apiPort = 8729,
      protocol = RouterApiProtocol.ROUTEROS_API_SSL,
      username = "masseillan-sync",
      model = "MikroTik RB5009UG+S+IN",
      hotspotSsid = "MASSEILLAN-PV",
      portalDomain = "wifi.masseillan.ht",
      status = RouterInterfaceState.INTERFACE_READY_DEMO,
      activeUsersCount = 84,
      maxCapacity = 250,
      cpuLoadPercent = 28,
      bandwidthMbps = "142 / 300 Mbps",
      uptimeDemo = "18j 06h (Démo)"
    ),
    MikroTikRouter(
      id = "rtr-delmas",
      name = "CCR2004-Delmas33-Core",
      zone = "Delmas 33 • Carrefour",
      host = "10.20.33.1",
      apiPort = 443,
      protocol = RouterApiProtocol.ROUTEROS_REST_TLS,
      username = "rest-admin",
      model = "MikroTik CCR2004-16G-2S+",
      hotspotSsid = "MASSEILLAN-DELMAS",
      portalDomain = "delmas.masseillan.ht",
      status = RouterInterfaceState.INTERFACE_READY_DEMO,
      activeUsersCount = 136,
      maxCapacity = 500,
      cpuLoadPercent = 34,
      bandwidthMbps = "218 / 500 Mbps",
      uptimeDemo = "41j 11h (Démo)"
    ),
    MikroTikRouter(
      id = "rtr-cap",
      name = "hAP-ax3-CapHaitien",
      zone = "Cap-Haïtien • Boulevard",
      host = "172.16.40.1",
      apiPort = 8729,
      protocol = RouterApiProtocol.ROUTEROS_API_SSL,
      username = "masseillan-cap",
      model = "MikroTik hAP ax³",
      hotspotSsid = "MASSEILLAN-CAP",
      portalDomain = "cap.masseillan.ht",
      status = RouterInterfaceState.INTERFACE_READY_DEMO,
      activeUsersCount = 52,
      maxCapacity = 150,
      cpuLoadPercent = 21,
      bandwidthMbps = "74 / 150 Mbps",
      uptimeDemo = "9j 19h (Démo)"
    ),
    MikroTikRouter(
      id = "rtr-jacmel",
      name = "LHG-AC-Jacmel-Sud",
      zone = "Jacmel • Centre-Ville",
      host = "10.45.12.1",
      apiPort = 8728,
      protocol = RouterApiProtocol.ROUTEROS_API_PLAIN,
      username = "jacmel-ops",
      model = "MikroTik LHG XL 5 ac",
      hotspotSsid = "MASSEILLAN-JACMEL",
      portalDomain = "jacmel.masseillan.ht",
      status = RouterInterfaceState.MAINTENANCE,
      activeUsersCount = 19,
      maxCapacity = 120,
      cpuLoadPercent = 14,
      bandwidthMbps = "29 / 100 Mbps",
      uptimeDemo = "Maintenance TLS"
    )
  )

  private fun seedPlans(): List<HotspotPlan> = listOf(
    HotspotPlan(
      id = "pln-1h",
      name = "Express 1 Heure",
      durationLabel = "1 heure",
      durationMinutes = 60,
      speedLimit = "8M/3M",
      dataLimitGb = null,
      priceHtg = 50L,
      sharedUsers = 1,
      badge = "Rapide"
    ),
    HotspotPlan(
      id = "pln-3h",
      name = "Surf 3 Heures",
      durationLabel = "3 heures",
      durationMinutes = 180,
      speedLimit = "10M/4M",
      dataLimitGb = null,
      priceHtg = 100L,
      sharedUsers = 1,
      badge = "Populaire",
      isPopular = true
    ),
    HotspotPlan(
      id = "pln-24h",
      name = "Pass 24 Heures",
      durationLabel = "24 heures",
      durationMinutes = 1440,
      speedLimit = "12M/5M",
      dataLimitGb = null,
      priceHtg = 200L,
      sharedUsers = 1,
      badge = "Best-seller",
      isPopular = true
    ),
    HotspotPlan(
      id = "pln-7d",
      name = "Semaine Pro",
      durationLabel = "7 jours",
      durationMinutes = 10080,
      speedLimit = "15M/6M",
      dataLimitGb = 35.0,
      priceHtg = 850L,
      sharedUsers = 2,
      badge = "2 appareils"
    ),
    HotspotPlan(
      id = "pln-30d",
      name = "Mensuel Résidence",
      durationLabel = "30 jours",
      durationMinutes = 43200,
      speedLimit = "20M/8M",
      dataLimitGb = null,
      priceHtg = 2500L,
      sharedUsers = 3,
      badge = "Famille / Bureau"
    )
  )

  private fun seedAgents(): List<HotspotAgent> = listOf(
    HotspotAgent(
      id = "agt-1",
      fullName = "Jean-Marc Pierre",
      zone = "Delmas 33",
      phone = "+509 3841-2209",
      commissionRatePercent = 15,
      salesTodayCount = 28,
      revenueTodayHtg = 5450L,
      salesMonthCount = 412,
      revenueMonthHtg = 86400L,
      commissionDueHtg = 12960L,
      stockVouchersCount = 45
    ),
    HotspotAgent(
      id = "agt-2",
      fullName = "Widline Joseph",
      zone = "Pétion-Ville",
      phone = "+509 4412-9071",
      commissionRatePercent = 15,
      salesTodayCount = 24,
      revenueTodayHtg = 4900L,
      salesMonthCount = 365,
      revenueMonthHtg = 78200L,
      commissionDueHtg = 11730L,
      stockVouchersCount = 60
    ),
    HotspotAgent(
      id = "agt-3",
      fullName = "Frantzcy Desir",
      zone = "Cap-Haïtien",
      phone = "+509 3678-1144",
      commissionRatePercent = 12,
      salesTodayCount = 17,
      revenueTodayHtg = 3150L,
      salesMonthCount = 248,
      revenueMonthHtg = 52850L,
      commissionDueHtg = 6342L,
      stockVouchersCount = 32
    ),
    HotspotAgent(
      id = "agt-4",
      fullName = "Mireille Toussaint",
      zone = "Jacmel",
      phone = "+509 3190-5582",
      commissionRatePercent = 12,
      salesTodayCount = 9,
      revenueTodayHtg = 1650L,
      salesMonthCount = 164,
      revenueMonthHtg = 34200L,
      commissionDueHtg = 4104L,
      stockVouchersCount = 28
    )
  )

  private fun seedClients(): List<HotspotClient> = listOf(
    HotspotClient("cli-1", "Kensley Augustin", "+509 3712-8840", "Delmas 33", "A4:83:E7:21:9B:0C", PaymentMethod.MONCASH, 12500L, 18, "En ligne", isVip = true),
    HotspotClient("cli-2", "Fabienne Charles", "+509 4819-3021", "Pétion-Ville", "5C:F9:38:7A:44:12", PaymentMethod.NATCASH, 8450L, 14, "Il y a 12 min", isVip = true),
    HotspotClient("cli-3", "Stevenson Noël", "+509 3409-7715", "Cap-Haïtien", "D8:BB:C1:09:3E:77", PaymentMethod.CASH, 3200L, 9, "En ligne"),
    HotspotClient("cli-4", "Nadège Laurent", "+509 4120-6634", "Pétion-Ville", "88:66:5A:14:CD:90", PaymentMethod.MONCASH, 5900L, 11, "Hier"),
    HotspotClient("cli-5", "Ronald Michel", "+509 3988-0211", "Jacmel", "3C:22:FB:90:18:45", PaymentMethod.CASH, 1750L, 5, "Il y a 2h"),
    HotspotClient("cli-6", "Appareil Inconnu #92", "Non renseigné", "Delmas 33", "00:1A:2B:3C:4D:5E", PaymentMethod.CASH, 100L, 1, "Bloqué", isBlocked = true)
  )

  private fun seedVouchers(): List<HotspotVoucher> = listOf(
    HotspotVoucher(
      id = "vch-1", code = "MSC-7K9P-42A", pin = "8412", planId = "pln-24h", planName = "Pass 24 Heures",
      routerId = "rtr-delmas", routerName = "Delmas 33", priceHtg = 200L, status = VoucherStatus.ACTIVE,
      createdAtLabel = "Aujourd'hui • 08:15", expiresAtLabel = "24 heures", assignedAgentId = "agt-1",
      assignedAgentName = "Jean-Marc Pierre", clientName = "Kensley Augustin",
      qrPayload = "http://wifi.masseillan.ht/login?username=MSC-7K9P-42A&password=8412"
    ),
    HotspotVoucher(
      id = "vch-2", code = "MSC-9X2D-88M", pin = "3190", planId = "pln-3h", planName = "Surf 3 Heures",
      routerId = "rtr-pv", routerName = "Pétion-Ville", priceHtg = 100L, status = VoucherStatus.AVAILABLE,
      createdAtLabel = "Aujourd'hui • 09:05", expiresAtLabel = "3 heures", assignedAgentId = "agt-2",
      assignedAgentName = "Widline Joseph",
      qrPayload = "http://wifi.masseillan.ht/login?username=MSC-9X2D-88M&password=3190"
    ),
    HotspotVoucher(
      id = "vch-3", code = "MSC-4Q8L-19R", pin = "5527", planId = "pln-7d", planName = "Semaine Pro",
      routerId = "rtr-cap", routerName = "Cap-Haïtien", priceHtg = 850L, status = VoucherStatus.ACTIVE,
      createdAtLabel = "Hier • 17:40", expiresAtLabel = "7 jours", assignedAgentId = "agt-3",
      assignedAgentName = "Frantzcy Desir", clientName = "Stevenson Noël",
      qrPayload = "http://wifi.masseillan.ht/login?username=MSC-4Q8L-19R&password=5527"
    ),
    HotspotVoucher(
      id = "vch-4", code = "MSC-6W3T-71B", pin = "9041", planId = "pln-30d", planName = "Mensuel Résidence",
      routerId = "rtr-pv", routerName = "Pétion-Ville", priceHtg = 2500L, status = VoucherStatus.ACTIVE,
      createdAtLabel = "20 Déc • 10:12", expiresAtLabel = "30 jours", assignedAgentId = "agt-2",
      assignedAgentName = "Widline Joseph", clientName = "Fabienne Charles",
      qrPayload = "http://wifi.masseillan.ht/login?username=MSC-6W3T-71B&password=9041"
    ),
    HotspotVoucher(
      id = "vch-5", code = "MSC-2M5V-64K", pin = "1738", planId = "pln-1h", planName = "Express 1 Heure",
      routerId = "rtr-delmas", routerName = "Delmas 33", priceHtg = 50L, status = VoucherStatus.EXPIRED,
      createdAtLabel = "23 Déc • 15:20", expiresAtLabel = "Expiré", assignedAgentId = "agt-1",
      assignedAgentName = "Jean-Marc Pierre",
      qrPayload = "http://wifi.masseillan.ht/login?username=MSC-2M5V-64K&password=1738"
    )
  )

  private fun seedConnections(): List<ActiveConnection> = listOf(
    ActiveConnection("con-1", "MSC-7K9P-42A", "Kensley Augustin", "A4:83:E7:21:9B:0C", "10.5.50.14", "rtr-delmas", "Delmas 33", "Pass 24 Heures", "04h 18m", "19h 42m", 1480, 210, "11.4 Mbps"),
    ActiveConnection("con-2", "MSC-4Q8L-19R", "Stevenson Noël", "D8:BB:C1:09:3E:77", "10.5.52.31", "rtr-cap", "Cap-Haïtien", "Semaine Pro", "16h 05m", "6j 07h", 4250, 620, "14.2 Mbps"),
    ActiveConnection("con-3", "MSC-6W3T-71B", "Fabienne Charles", "5C:F9:38:7A:44:12", "10.5.48.88", "rtr-pv", "Pétion-Ville", "Mensuel Résidence", "3j 11h", "26j 13h", 18420, 2150, "18.9 Mbps"),
    ActiveConnection("con-4", "MSC-8P1N-33H", "Client MonCash #41", "74:DA:38:19:AC:04", "10.5.50.92", "rtr-delmas", "Delmas 33", "Surf 3 Heures", "01h 12m", "01h 48m", 530, 84, "9.1 Mbps"),
    ActiveConnection("con-5", "MSC-5R7C-90Z", "Client Comptoir", "BC:54:2F:71:E0:19", "10.5.48.105", "rtr-pv", "Pétion-Ville", "Express 1 Heure", "00h 27m", "00h 33m", 190, 24, "7.8 Mbps")
  )

  private fun seedTransactions(): List<SaleTransaction> = listOf(
    SaleTransaction("tx-1", "MSC-TX-84920", "MSC-7K9P-42A", "Pass 24 Heures", 200L, PaymentMethod.MONCASH, "agt-1", "Jean-Marc Pierre", "Kensley Augustin", "Delmas 33", "Aujourd'hui • 08:15", true, 24, 30L),
    SaleTransaction("tx-2", "MSC-TX-84919", "MSC-6W3T-71B", "Mensuel Résidence", 2500L, PaymentMethod.NATCASH, "agt-2", "Widline Joseph", "Fabienne Charles", "Pétion-Ville", "Aujourd'hui • 08:02", true, 24, 375L),
    SaleTransaction("tx-3", "MSC-TX-84918", "MSC-4Q8L-19R", "Semaine Pro", 850L, PaymentMethod.MONCASH, "agt-3", "Frantzcy Desir", "Stevenson Noël", "Cap-Haïtien", "Aujourd'hui • 07:48", true, 24, 102L),
    SaleTransaction("tx-4", "MSC-TX-84917", "MSC-9X2D-88M", "Surf 3 Heures", 100L, PaymentMethod.CASH, "agt-2", "Widline Joseph", "Client Comptoir", "Pétion-Ville", "Aujourd'hui • 07:20", true, 24, 15L),
    SaleTransaction("tx-5", "MSC-TX-84916", "MSC-8P1N-33H", "Pass 24 Heures", 200L, PaymentMethod.MONCASH, "agt-1", "Jean-Marc Pierre", "Client MonCash #41", "Delmas 33", "Aujourd'hui • 06:55", true, 24, 30L),
    SaleTransaction("tx-6", "MSC-TX-84915", "MSC-3Z8B-11C", "Mensuel Résidence", 2500L, PaymentMethod.CARD_TRANSFER, null, "Vente Directe Admin", "Cabinet Médical PV", "Pétion-Ville", "Aujourd'hui • 06:30", true, 24, 0L),
    SaleTransaction("tx-7", "MSC-TX-84914", "MSC-1F4J-52N", "Semaine Pro", 850L, PaymentMethod.NATCASH, "agt-4", "Mireille Toussaint", "Ronald Michel", "Jacmel", "Aujourd'hui • 06:10", true, 24, 102L),
    SaleTransaction("tx-8", "MSC-TX-84890", "MSC-2M5V-64K", "Express 1 Heure", 50L, PaymentMethod.CASH, "agt-1", "Jean-Marc Pierre", "Passant Delmas", "Delmas 33", "23 Déc • 19:40", false, 23, 8L),
    SaleTransaction("tx-9", "MSC-TX-84882", "MSC-5T9W-21P", "Mensuel Résidence", 2500L, PaymentMethod.MONCASH, "agt-2", "Widline Joseph", "Nadège Laurent", "Pétion-Ville", "23 Déc • 16:12", false, 23, 375L),
    SaleTransaction("tx-10", "MSC-TX-84871", "MSC-7B2K-09X", "Semaine Pro", 850L, PaymentMethod.CASH, "agt-3", "Frantzcy Desir", "Studio Nord", "Cap-Haïtien", "22 Déc • 14:05", false, 22, 102L)
  )

  private fun seedDailyRevenueHistory(): List<DailyRevenuePoint> = listOf(
    DailyRevenuePoint("18 Déc", 18, 11850L, 48),
    DailyRevenuePoint("19 Déc", 19, 14200L, 56),
    DailyRevenuePoint("20 Déc", 20, 16900L, 67),
    DailyRevenuePoint("21 Déc", 21, 13450L, 51),
    DailyRevenuePoint("22 Déc", 22, 18750L, 74),
    DailyRevenuePoint("23 Déc", 23, 21400L, 83),
    DailyRevenuePoint("24 Déc", 24, 15150L, 61)
  )
}
