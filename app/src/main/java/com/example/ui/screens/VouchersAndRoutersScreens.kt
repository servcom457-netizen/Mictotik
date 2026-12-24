package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.ActiveConnection
import com.example.domain.model.HotspotAgent
import com.example.domain.model.HotspotPlan
import com.example.domain.model.HotspotVoucher
import com.example.domain.model.MikroTikRouter
import com.example.domain.model.RouterApiProtocol
import com.example.domain.model.RouterInterfaceState
import com.example.domain.model.VoucherStatus
import com.example.domain.model.formatCurrency
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkySoftContainer
import com.example.ui.viewmodel.HotspotUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VouchersScreen(
  state: HotspotUiState,
  onGenerateBatch: (HotspotPlan, MikroTikRouter, Int, String, HotspotAgent?) -> Unit,
  onOpenTicket: (HotspotVoucher) -> Unit,
  onRevokeVoucher: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val currency = state.settings.currencyMode
  val usdRate = state.settings.usdRateHtg

  var selectedPlan by remember(state.plans) { mutableStateOf(state.plans.firstOrNull()) }
  var selectedRouter by remember(state.routers) { mutableStateOf(state.routers.firstOrNull()) }
  var selectedAgent by remember { mutableStateOf<HotspotAgent?>(null) }
  var quantity by remember { mutableIntStateOf(5) }
  var prefix by remember { mutableStateOf(state.settings.defaultCodePrefix) }

  var planExpanded by remember { mutableStateOf(false) }
  var routerExpanded by remember { mutableStateOf(false) }
  var agentExpanded by remember { mutableStateOf(false) }

  var statusFilter by remember { mutableStateOf<VoucherStatus?>(null) }
  var searchQuery by remember { mutableStateOf("") }

  val filteredVouchers = remember(state.vouchers, statusFilter, searchQuery) {
    state.vouchers.filter { v ->
      val matchStatus = statusFilter == null || v.status == statusFilter
      val q = searchQuery.trim().lowercase()
      val matchQuery = q.isEmpty() ||
        v.code.lowercase().contains(q) ||
        v.planName.lowercase().contains(q) ||
        v.routerName.lowercase().contains(q) ||
        (v.assignedAgentName?.lowercase()?.contains(q) == true)
      matchStatus && matchQuery
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(NavyDeep),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, tint = SkyLight)
            }
            Column {
              Text(
                text = "Générateur de codes Wi-Fi uniques",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "Créez des lots de tickets prêts pour impression QR & MikroTik",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            ExposedDropdownMenuBox(
              expanded = planExpanded,
              onExpandedChange = { planExpanded = !planExpanded },
              modifier = Modifier.weight(1f)
            ) {
              OutlinedTextField(
                value = selectedPlan?.name ?: "Forfait",
                onValueChange = {},
                readOnly = true,
                label = { Text("Forfait") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planExpanded) },
                modifier = Modifier
                  .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                  .fillMaxWidth()
              )
              ExposedDropdownMenu(expanded = planExpanded, onDismissRequest = { planExpanded = false }) {
                state.plans.forEach { p ->
                  DropdownMenuItem(
                    text = { Text("${p.name} • ${formatCurrency(p.priceHtg, currency, usdRate)}") },
                    onClick = {
                      selectedPlan = p
                      planExpanded = false
                    }
                  )
                }
              }
            }

            ExposedDropdownMenuBox(
              expanded = routerExpanded,
              onExpandedChange = { routerExpanded = !routerExpanded },
              modifier = Modifier.weight(1f)
            ) {
              OutlinedTextField(
                value = selectedRouter?.zone?.substringBefore("•")?.trim() ?: "Zone",
                onValueChange = {},
                readOnly = true,
                label = { Text("Routeur / Zone") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = routerExpanded) },
                modifier = Modifier
                  .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                  .fillMaxWidth()
              )
              ExposedDropdownMenu(expanded = routerExpanded, onDismissRequest = { routerExpanded = false }) {
                state.routers.forEach { r ->
                  DropdownMenuItem(
                    text = { Text("${r.name} (${r.zone})") },
                    onClick = {
                      selectedRouter = r
                      routerExpanded = false
                    }
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = prefix,
              onValueChange = { if (it.length <= 5) prefix = it.uppercase() },
              label = { Text("Préfixe") },
              singleLine = true,
              modifier = Modifier.weight(0.9f)
            )

            ExposedDropdownMenuBox(
              expanded = agentExpanded,
              onExpandedChange = { agentExpanded = !agentExpanded },
              modifier = Modifier.weight(1.4f)
            ) {
              OutlinedTextField(
                value = selectedAgent?.fullName ?: "Stock Admin",
                onValueChange = {},
                readOnly = true,
                label = { Text("Attribuer à un agent") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = agentExpanded) },
                modifier = Modifier
                  .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                  .fillMaxWidth()
              )
              ExposedDropdownMenu(expanded = agentExpanded, onDismissRequest = { agentExpanded = false }) {
                DropdownMenuItem(
                  text = { Text("Stock Admin (non attribué)") },
                  onClick = {
                    selectedAgent = null
                    agentExpanded = false
                  }
                )
                state.agents.forEach { agent ->
                  DropdownMenuItem(
                    text = { Text("${agent.fullName} (${agent.zone})") },
                    onClick = {
                      selectedAgent = agent
                      agentExpanded = false
                    }
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Quantité :",
              style = MaterialTheme.typography.labelLarge
            )
            listOf(1, 5, 10, 20, 50).forEach { count ->
              FilterChip(
                selected = quantity == count,
                onClick = { quantity = count },
                label = { Text("$count") },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NavyDeep,
                  selectedLabelColor = PureWhite
                )
              )
            }
          }

          Button(
            onClick = {
              val p = selectedPlan
              val r = selectedRouter
              if (p != null && r != null) {
                onGenerateBatch(p, r, quantity, prefix, selectedAgent)
              }
            },
            enabled = selectedPlan != null && selectedRouter != null,
            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("generate_vouchers_btn")
          ) {
            Icon(Icons.Filled.QrCode2, contentDescription = null, tint = SkyLight, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Générer $quantity code(s) & Aperçu Ticket QR")
          }
        }
      }
    }

    item {
      SectionHeader(
        title = "Stock & Tickets Wi-Fi",
        subtitle = "${filteredVouchers.size} ticket(s) correspondant(s)"
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          placeholder = { Text("Rechercher un code, zone, forfait ou agent...") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = statusFilter == null,
            onClick = { statusFilter = null },
            label = { Text("Tous (${state.vouchers.size})") }
          )
          VoucherStatus.entries.forEach { st ->
            FilterChip(
              selected = statusFilter == st,
              onClick = { statusFilter = st },
              label = { Text(st.label) }
            )
          }
        }
      }
    }

    items(filteredVouchers, key = { it.id }) { voucher ->
      VoucherCard(
        voucher = voucher,
        priceText = formatCurrency(voucher.priceHtg, currency, usdRate),
        onOpenTicket = { onOpenTicket(voucher) },
        onRevoke = { onRevokeVoucher(voucher.id) }
      )
    }
  }
}

@Composable
private fun VoucherCard(
  voucher: HotspotVoucher,
  priceText: String,
  onOpenTicket: () -> Unit,
  onRevoke: () -> Unit
) {
  val (bgColor, fgColor) = when (voucher.status) {
    VoucherStatus.AVAILABLE -> SkySoftContainer to SkyAccent
    VoucherStatus.ACTIVE -> EmeraldSoft to EmeraldSuccess
    VoucherStatus.EXPIRED -> AmberSoft to AmberWarning
    VoucherStatus.REVOKED -> CoralSoft to CoralError
  }

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = voucher.code,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = "PIN : ${voucher.pin} • ${voucher.planName} ($priceText)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        StatusBadge(
          label = voucher.status.label,
          containerColor = bgColor,
          contentColor = fgColor
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Zone : ${voucher.routerName} • ${voucher.assignedAgentName ?: "Admin"} • ${voucher.createdAtLabel}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Button(
          onClick = onOpenTicket,
          colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
          modifier = Modifier
            .weight(1f)
            .testTag("open_qr_${voucher.id}")
        ) {
          Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Ticket QR & Imprimer")
        }
        if (voucher.status != VoucherStatus.REVOKED) {
          OutlinedButton(
            onClick = onRevoke,
            modifier = Modifier.testTag("revoke_${voucher.id}")
          ) {
            Icon(Icons.Filled.Block, contentDescription = null, tint = CoralError, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Révoquer", color = CoralError)
          }
        }
      }
    }
  }
}

enum class NetworkTab(val title: String) {
  ROUTERS("Routeurs MikroTik"),
  CONNECTIONS("Connexions"),
  PLANS("Forfaits & Tarifs")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkHubScreen(
  state: HotspotUiState,
  activeTab: NetworkTab,
  onSelectTab: (NetworkTab) -> Unit,
  onInspectRouter: (MikroTikRouter) -> Unit,
  onBuildCliPreview: (MikroTikRouter) -> List<String>,
  onAddRouter: (String, String, String, Int, RouterApiProtocol, String, String, String) -> Unit,
  onDisconnectSession: (String) -> Unit,
  onAddPlan: (String, String, Int, String, Double?, Long, Int) -> Unit,
  modifier: Modifier = Modifier
) {
  var showAddRouterDialog by remember { mutableStateOf(false) }
  var showAddPlanDialog by remember { mutableStateOf(false) }
  var cliPreviewRouter by remember { mutableStateOf<MikroTikRouter?>(null) }

  Column(modifier = modifier.fillMaxSize()) {
    PrimaryTabRow(
      selectedTabIndex = activeTab.ordinal,
      containerColor = MaterialTheme.colorScheme.surface
    ) {
      NetworkTab.entries.forEach { tab ->
        Tab(
          selected = activeTab == tab,
          onClick = { onSelectTab(tab) },
          text = { Text(tab.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        )
      }
    }

    when (activeTab) {
      NetworkTab.ROUTERS -> {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = SkySoftContainer),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text(
                  text = "Architecture MikroTik RouterOS prête",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = NavyDeep
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Aucune connexion réseau réelle n'est simulée. Les interfaces MikroTikRouterGateway (REST HTTPS / API-SSL 8729) et les commandes RouterOS sont prêtes pour le raccordement.",
                  style = MaterialTheme.typography.bodySmall,
                  color = NavyDeep
                )
              }
            }
          }

          item {
            SectionHeader(
              title = "Parc Routeurs (${state.routers.size})",
              subtitle = "Configuration IP, protocole API & capacité hotspot",
              actionLabel = "+ Ajouter",
              onAction = { showAddRouterDialog = true }
            )
          }

          items(state.routers, key = { it.id }) { router ->
            RouterCard(
              router = router,
              onInspect = { onInspectRouter(router) },
              onShowCli = { cliPreviewRouter = router }
            )
          }
        }
      }

      NetworkTab.CONNECTIONS -> {
        var searchConn by remember { mutableStateOf("") }
        val filtered = remember(state.activeConnections, searchConn) {
          val q = searchConn.trim().lowercase()
          if (q.isEmpty()) state.activeConnections
          else state.activeConnections.filter {
            it.clientName.lowercase().contains(q) ||
              it.voucherCode.lowercase().contains(q) ||
              it.macAddress.lowercase().contains(q) ||
              it.ipAddress.contains(q)
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          item {
            SectionHeader(
              title = "Suivi des connexions (${filtered.size})",
              subtitle = "Données de démonstration prêtes pour /ip/hotspot/active"
            )
          }
          item {
            OutlinedTextField(
              value = searchConn,
              onValueChange = { searchConn = it },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
              placeholder = { Text("Filtrer par code, IP, MAC ou client...") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth()
            )
          }
          items(filtered, key = { it.id }) { conn ->
            ActiveConnectionCard(
              connection = conn,
              onDisconnect = { onDisconnectSession(conn.id) }
            )
          }
        }
      }

      NetworkTab.PLANS -> {
        val currency = state.settings.currencyMode
        val usdRate = state.settings.usdRateHtg

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          item {
            SectionHeader(
              title = "Forfaits & Tarifs (${state.plans.size})",
              subtitle = "Profils de débit & tarification adaptée au marché haïtien",
              actionLabel = "+ Nouveau forfait",
              onAction = { showAddPlanDialog = true }
            )
          }
          items(state.plans, key = { it.id }) { plan ->
            PlanCard(
              plan = plan,
              priceText = formatCurrency(plan.priceHtg, currency, usdRate)
            )
          }
        }
      }
    }
  }

  if (showAddRouterDialog) {
    AddRouterDialog(
      onConfirm = { n, z, h, port, proto, u, m, ssid ->
        onAddRouter(n, z, h, port, proto, u, m, ssid)
        showAddRouterDialog = false
      },
      onDismiss = { showAddRouterDialog = false }
    )
  }

  if (showAddPlanDialog) {
    AddPlanDialog(
      onConfirm = { n, dLabel, dMin, speed, dataGb, price, shared ->
        onAddPlan(n, dLabel, dMin, speed, dataGb, price, shared)
        showAddPlanDialog = false
      },
      onDismiss = { showAddPlanDialog = false }
    )
  }

  val targetCliRouter = cliPreviewRouter
  if (targetCliRouter != null) {
    val commands = remember(targetCliRouter) { onBuildCliPreview(targetCliRouter) }
    AlertDialog(
      onDismissRequest = { cliPreviewRouter = null },
      title = { Text("Commandes RouterOS • ${targetCliRouter.name}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Commandes prêtes à être envoyées via MikroTikRouterGateway :",
            style = MaterialTheme.typography.bodySmall
          )
          Surface(
            color = NavyDeep,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              commands.forEach { cmd ->
                Text(
                  text = cmd,
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                  color = SkyLight
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { cliPreviewRouter = null }) { Text("Fermer") }
      }
    )
  }
}

@Composable
private fun RouterCard(
  router: MikroTikRouter,
  onInspect: () -> Unit,
  onShowCli: () -> Unit
) {
  val isReady = router.status == RouterInterfaceState.INTERFACE_READY_DEMO
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(NavyDeep),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Filled.Router, contentDescription = null, tint = SkyLight)
          }
          Column {
            Text(text = router.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
              text = "${router.zone} • ${router.model}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
        StatusBadge(
          label = router.status.label,
          containerColor = if (isReady) EmeraldSoft else AmberSoft,
          contentColor = if (isReady) EmeraldSuccess else AmberWarning
        )
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Hôte : ${router.host}:${router.apiPort} (${router.protocol.label})",
            style = MaterialTheme.typography.labelSmall
          )
          Text(
            text = "SSID : ${router.hotspotSsid} • Capacité : ${router.activeUsersCount}/${router.maxCapacity} • Débit : ${router.bandwidthMbps}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onShowCli,
          modifier = Modifier.weight(1f)
        ) {
          Icon(Icons.Filled.Terminal, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Commandes API")
        }
        Button(
          onClick = onInspect,
          colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
          modifier = Modifier
            .weight(1f)
            .testTag("inspect_router_${router.id}")
        ) {
          Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Tester interface")
        }
      }
    }
  }
}

@Composable
private fun ActiveConnectionCard(
  connection: ActiveConnection,
  onDisconnect: () -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(EmeraldSoft),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Filled.WifiTethering, contentDescription = null, tint = EmeraldSuccess)
          }
          Column {
            Text(text = connection.clientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
              text = "${connection.voucherCode} • ${connection.planName}",
              style = MaterialTheme.typography.labelSmall,
              color = SkyAccent
            )
          }
        }
        StatusBadge(
          label = connection.currentSpeed,
          containerColor = SkySoftContainer,
          contentColor = NavyDeep
        )
      }

      Text(
        text = "IP ${connection.ipAddress} • MAC ${connection.macAddress} • ${connection.routerName}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Durée : ${connection.uptime} • Restant : ${connection.remainingTime} • ↓${connection.downloadMb} Mo / ↑${connection.uploadMb} Mo",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedButton(onClick = onDisconnect) {
          Icon(Icons.Filled.LinkOff, contentDescription = null, tint = CoralError, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Couper", color = CoralError)
        }
      }
    }
  }
}

@Composable
private fun PlanCard(
  plan: HotspotPlan,
  priceText: String
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (plan.isPopular) NavyDeep else SkySoftContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Filled.Speed,
            contentDescription = null,
            tint = if (plan.isPopular) SkyLight else NavyDeep
          )
        }
        Column {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(text = plan.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (plan.badge != null) {
              StatusBadge(
                label = plan.badge,
                containerColor = if (plan.isPopular) SkySoftContainer else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = NavyDeep
              )
            }
          }
          Text(
            text = "Validité : ${plan.durationLabel} • Débit ${plan.speedLimit} • ${if (plan.dataLimitGb == null) "Illimité" else "${plan.dataLimitGb} Go"} • ${plan.sharedUsers} app.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = priceText,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRouterDialog(
  onConfirm: (String, String, String, Int, RouterApiProtocol, String, String, String) -> Unit,
  onDismiss: () -> Unit
) {
  var name by remember { mutableStateOf("") }
  var zone by remember { mutableStateOf("") }
  var host by remember { mutableStateOf("192.168.88.1") }
  var protocol by remember { mutableStateOf(RouterApiProtocol.ROUTEROS_API_SSL) }
  var portText by remember { mutableStateOf("8729") }
  var username by remember { mutableStateOf("masseillan-api") }
  var model by remember { mutableStateOf("MikroTik RB5009") }
  var ssid by remember { mutableStateOf("MASSEILLAN-WIFI") }
  var protoExpanded by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Configurer un routeur MikroTik") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom du routeur") }, placeholder = { Text("Ex : RB5009-Carrefour") }, singleLine = true)
        OutlinedTextField(value = zone, onValueChange = { zone = it }, label = { Text("Zone / Ville") }, placeholder = { Text("Ex : Carrefour • Route Rails") }, singleLine = true)
        OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("Adresse IP ou DDNS") }, singleLine = true)
        ExposedDropdownMenuBox(expanded = protoExpanded, onExpandedChange = { protoExpanded = !protoExpanded }) {
          OutlinedTextField(
            value = protocol.label,
            onValueChange = {},
            readOnly = true,
            label = { Text("Protocole API") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = protoExpanded) },
            modifier = Modifier
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth()
          )
          ExposedDropdownMenu(expanded = protoExpanded, onDismissRequest = { protoExpanded = false }) {
            RouterApiProtocol.entries.forEach { p ->
              DropdownMenuItem(
                text = { Text(p.label) },
                onClick = {
                  protocol = p
                  portText = p.defaultPort.toString()
                  protoExpanded = false
                }
              )
            }
          }
        }
        OutlinedTextField(
          value = portText,
          onValueChange = { portText = it.filter { c -> c.isDigit() } },
          label = { Text("Port API") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true
        )
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Utilisateur API") }, singleLine = true)
        OutlinedTextField(value = ssid, onValueChange = { ssid = it }, label = { Text("SSID Wi-Fi Hotspot") }, singleLine = true)
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onConfirm(
            name.ifBlank { "MikroTik-Zone" },
            zone.ifBlank { "Port-au-Prince" },
            host.ifBlank { "192.168.88.1" },
            portText.toIntOrNull() ?: protocol.defaultPort,
            protocol,
            username,
            model,
            ssid
          )
        }
      ) {
        Text("Enregistrer")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
  )
}

@Composable
private fun AddPlanDialog(
  onConfirm: (String, String, Int, String, Double?, Long, Int) -> Unit,
  onDismiss: () -> Unit
) {
  var name by remember { mutableStateOf("") }
  var durationLabel by remember { mutableStateOf("24 heures") }
  var durationMinutes by remember { mutableStateOf("1440") }
  var speedLimit by remember { mutableStateOf("10M/4M") }
  var priceHtg by remember { mutableStateOf("200") }
  var sharedUsers by remember { mutableStateOf("1") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Créer un forfait Wi-Fi") },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom du forfait") }, placeholder = { Text("Ex : Pass Nuit Illimité") }, singleLine = true)
        OutlinedTextField(value = durationLabel, onValueChange = { durationLabel = it }, label = { Text("Libellé validité") }, singleLine = true)
        OutlinedTextField(
          value = durationMinutes,
          onValueChange = { durationMinutes = it.filter { c -> c.isDigit() } },
          label = { Text("Durée en minutes") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true
        )
        OutlinedTextField(value = speedLimit, onValueChange = { speedLimit = it }, label = { Text("Débit MikroTik (Down/Up)") }, singleLine = true)
        OutlinedTextField(
          value = priceHtg,
          onValueChange = { priceHtg = it.filter { c -> c.isDigit() } },
          label = { Text("Tarif (HTG)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true
        )
        OutlinedTextField(
          value = sharedUsers,
          onValueChange = { sharedUsers = it.filter { c -> c.isDigit() } },
          label = { Text("Appareils simultanés") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onConfirm(
            name.ifBlank { "Forfait Personnalisé" },
            durationLabel.ifBlank { "24 heures" },
            durationMinutes.toIntOrNull() ?: 1440,
            speedLimit.ifBlank { "10M/4M" },
            null,
            priceHtg.toLongOrNull() ?: 150L,
            sharedUsers.toIntOrNull() ?: 1
          )
        }
      ) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Créer")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
  )
}
