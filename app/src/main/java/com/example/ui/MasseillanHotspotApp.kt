package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.QrTicketDialog
import com.example.ui.components.RecordSaleDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ManagementHubScreen
import com.example.ui.screens.ManagementTab
import com.example.ui.screens.NetworkHubScreen
import com.example.ui.screens.NetworkTab
import com.example.ui.screens.SalesAndFinanceScreen
import com.example.ui.screens.VouchersScreen
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkySoftContainer
import com.example.ui.viewmodel.HotspotViewModel

enum class AppSection(
  val label: String,
  val shortLabel: String,
  val icon: ImageVector
) {
  DASHBOARD("Tableau de bord", "Tableau", Icons.Filled.Dashboard),
  SALES("Ventes & Finances", "Ventes", Icons.Filled.Payments),
  VOUCHERS("Codes & Tickets QR", "Codes QR", Icons.Filled.ConfirmationNumber),
  NETWORK("Réseau MikroTik", "Réseau", Icons.Filled.Router),
  MANAGEMENT("Gestion & Rapports", "Gestion", Icons.Filled.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasseillanHotspotApp(
  viewModel: HotspotViewModel = viewModel()
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  var currentSection by rememberSaveable { mutableStateOf(AppSection.DASHBOARD) }
  var networkTab by rememberSaveable { mutableStateOf(NetworkTab.ROUTERS) }
  var managementTab by rememberSaveable { mutableStateOf(ManagementTab.AGENTS) }
  var showRecordSaleDialog by remember { mutableStateOf(false) }

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(state.statusBannerMessage) {
    val msg = state.statusBannerMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearBanner()
    }
  }

  BackHandler(enabled = currentSection != AppSection.DASHBOARD) {
    currentSection = AppSection.DASHBOARD
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isDesktopOrTablet = maxWidth >= 720.dp

    if (isDesktopOrTablet) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
      ) {
        DesktopNavySidebar(
          currentSection = currentSection,
          networkTab = networkTab,
          managementTab = managementTab,
          onSelectDashboard = { currentSection = AppSection.DASHBOARD },
          onSelectSales = { currentSection = AppSection.SALES },
          onSelectVouchers = { currentSection = AppSection.VOUCHERS },
          onSelectNetwork = { tab ->
            networkTab = tab
            currentSection = AppSection.NETWORK
          },
          onSelectManagement = { tab ->
            managementTab = tab
            currentSection = AppSection.MANAGEMENT
          }
        )

        Scaffold(
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(snackbarHostState) },
          floatingActionButton = {
            FloatingActionButton(
              onClick = { showRecordSaleDialog = true },
              containerColor = SkyAccent,
              contentColor = PureWhite,
              modifier = Modifier.testTag("fab_new_sale")
            ) {
              Icon(Icons.Filled.AddCard, contentDescription = "Nouvelle vente")
            }
          },
          modifier = Modifier.weight(1f)
        ) { innerPadding ->
          Box(modifier = Modifier.padding(innerPadding)) {
            MainContentRouter(
              currentSection = currentSection,
              networkTab = networkTab,
              managementTab = managementTab,
              state = state,
              viewModel = viewModel,
              onOpenNewSale = { showRecordSaleDialog = true },
              onSelectSection = { currentSection = it },
              onSelectNetworkTab = { networkTab = it },
              onSelectManagementTab = { managementTab = it }
            )
          }
        }
      }
    } else {
      Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
          TopAppBar(
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Image(
                  painter = painterResource(R.drawable.ic_hotspot_launcher),
                  contentDescription = stringResource(R.string.cd_brand_logo),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                )
                Column {
                  Text(
                    text = "MASSEILLAN",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                  )
                  Text(
                    text = currentSection.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = SkyLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            },
            actions = {
              IconButton(
                onClick = { showRecordSaleDialog = true },
                modifier = Modifier.testTag("topbar_new_sale_btn")
              ) {
                Icon(
                  imageVector = Icons.Filled.AddCard,
                  contentDescription = "Enregistrer une vente",
                  tint = SkyLight
                )
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = NavyDeep,
              titleContentColor = PureWhite
            )
          )
        },
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
          ) {
            AppSection.entries.forEach { section ->
              NavigationBarItem(
                selected = currentSection == section,
                onClick = { currentSection = section },
                icon = {
                  Icon(section.icon, contentDescription = section.label)
                },
                label = {
                  Text(
                    text = section.shortLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = NavyDeep,
                  selectedTextColor = NavyDeep,
                  indicatorColor = SkySoftContainer
                ),
                modifier = Modifier.testTag("nav_${section.name.lowercase()}")
              )
            }
          }
        }
      ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
          MainContentRouter(
            currentSection = currentSection,
            networkTab = networkTab,
            managementTab = managementTab,
            state = state,
            viewModel = viewModel,
            onOpenNewSale = { showRecordSaleDialog = true },
            onSelectSection = { currentSection = it },
            onSelectNetworkTab = { networkTab = it },
            onSelectManagementTab = { managementTab = it }
          )
        }
      }
    }
  }

  if (showRecordSaleDialog) {
    RecordSaleDialog(
      plans = state.plans,
      routers = state.routers,
      agents = state.agents,
      currencyMode = state.settings.currencyMode,
      usdRate = state.settings.usdRateHtg,
      onConfirmSale = { plan, router, method, agent, clientName ->
        showRecordSaleDialog = false
        viewModel.recordSale(plan, router, method, agent, clientName)
      },
      onDismiss = { showRecordSaleDialog = false }
    )
  }

  val activeQrVoucher = state.selectedQrVoucher
  if (activeQrVoucher != null) {
    val routerSsid = state.routers.find { it.id == activeQrVoucher.routerId }?.hotspotSsid ?: "MASSEILLAN-WIFI"
    QrTicketDialog(
      voucher = activeQrVoucher,
      ssid = routerSsid,
      portalUrl = state.settings.portalUrl,
      currencyMode = state.settings.currencyMode,
      usdRate = state.settings.usdRateHtg,
      onPrint = { viewModel.printVoucher(context, activeQrVoucher) },
      onShare = { viewModel.shareVoucher(context, activeQrVoucher) },
      onDismiss = { viewModel.dismissTicketPreview() }
    )
  }

  val inspection = state.gatewayInspectionResult
  if (inspection != null) {
    AlertDialog(
      onDismissRequest = { viewModel.dismissGatewayInspection() },
      title = { Text("Inspection Interface RouterOS") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Protocole : ${inspection.protocol.label}", style = MaterialTheme.typography.titleSmall)
          Text("Point d'accès prévu : ${inspection.expectedEndpoint}", style = MaterialTheme.typography.labelSmall)
          Text("Socket actif : Non (Mode Démo)", style = MaterialTheme.typography.bodySmall)
          Text(inspection.statusMessage, style = MaterialTheme.typography.bodyMedium)
        }
      },
      confirmButton = {
        TextButton(onClick = { viewModel.dismissGatewayInspection() }) {
          Text("Compris")
        }
      }
    )
  }
}

@Composable
private fun MainContentRouter(
  currentSection: AppSection,
  networkTab: NetworkTab,
  managementTab: ManagementTab,
  state: com.example.ui.viewmodel.HotspotUiState,
  viewModel: HotspotViewModel,
  onOpenNewSale: () -> Unit,
  onSelectSection: (AppSection) -> Unit,
  onSelectNetworkTab: (NetworkTab) -> Unit,
  onSelectManagementTab: (ManagementTab) -> Unit
) {
  val context = LocalContext.current

  when (currentSection) {
    AppSection.DASHBOARD -> {
      DashboardScreen(
        state = state,
        onOpenNewSale = onOpenNewSale,
        onNavigateToSales = { onSelectSection(AppSection.SALES) },
        onNavigateToVouchers = { onSelectSection(AppSection.VOUCHERS) },
        onNavigateToRouters = {
          onSelectNetworkTab(NetworkTab.ROUTERS)
          onSelectSection(AppSection.NETWORK)
        },
        onNavigateToReports = {
          onSelectManagementTab(ManagementTab.REPORTS)
          onSelectSection(AppSection.MANAGEMENT)
        },
        onToggleCurrency = { viewModel.toggleCurrencyMode() },
        onOpenTicket = { viewModel.openTicketPreview(it) }
      )
    }

    AppSection.SALES -> {
      SalesAndFinanceScreen(
        state = state,
        onOpenNewSale = onOpenNewSale,
        onSettleCommission = { viewModel.settleAgentCommission(it) },
        onExportCsv = { viewModel.exportFinancialCsv(context) },
        onOpenTicket = { viewModel.openTicketPreview(it) },
        onToggleCurrency = { viewModel.toggleCurrencyMode() }
      )
    }

    AppSection.VOUCHERS -> {
      VouchersScreen(
        state = state,
        onGenerateBatch = { p, r, qty, prefix, agent ->
          viewModel.generateVouchers(p, r, qty, prefix, agent)
        },
        onOpenTicket = { viewModel.openTicketPreview(it) },
        onRevokeVoucher = { viewModel.revokeVoucher(it) }
      )
    }

    AppSection.NETWORK -> {
      NetworkHubScreen(
        state = state,
        activeTab = networkTab,
        onSelectTab = onSelectNetworkTab,
        onInspectRouter = { viewModel.inspectRouterGateway(it) },
        onBuildCliPreview = { viewModel.buildCliPreview(it) },
        onAddRouter = { n, z, h, port, proto, u, m, ssid ->
          viewModel.addRouter(n, z, h, port, proto, u, m, ssid)
        },
        onDisconnectSession = { viewModel.disconnectSession(it) },
        onAddPlan = { n, dLabel, dMin, speed, dataGb, price, shared ->
          viewModel.addPlan(n, dLabel, dMin, speed, dataGb, price, shared)
        }
      )
    }

    AppSection.MANAGEMENT -> {
      ManagementHubScreen(
        state = state,
        activeTab = managementTab,
        onSelectTab = onSelectManagementTab,
        onAddClient = { n, phone, zone, method -> viewModel.addClient(n, phone, zone, method) },
        onToggleClientBlock = { viewModel.toggleClientBlock(it) },
        onAddAgent = { n, zone, phone, comm -> viewModel.addAgent(n, zone, phone, comm) },
        onSettleCommission = { viewModel.settleAgentCommission(it) },
        onExportCsv = { viewModel.exportFinancialCsv(context) },
        onToggleCurrency = { viewModel.toggleCurrencyMode() },
        onUpdateSettings = { viewModel.updateSecuritySettings(it) },
        onResetDemoData = { viewModel.resetDemoData() }
      )
    }
  }
}

@Composable
private fun DesktopNavySidebar(
  currentSection: AppSection,
  networkTab: NetworkTab,
  managementTab: ManagementTab,
  onSelectDashboard: () -> Unit,
  onSelectSales: () -> Unit,
  onSelectVouchers: () -> Unit,
  onSelectNetwork: (NetworkTab) -> Unit,
  onSelectManagement: (ManagementTab) -> Unit
) {
  Surface(
    color = NavyDeep,
    modifier = Modifier
      .width(248.dp)
      .fillMaxHeight()
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
      ) {
        Image(
          painter = painterResource(R.drawable.ic_hotspot_launcher),
          contentDescription = stringResource(R.string.cd_brand_logo),
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
        )
        Column {
          Text(
            text = "MASSEILLAN",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PureWhite
          )
          Text(
            text = "HOTSPOT MANAGER",
            style = MaterialTheme.typography.labelMedium,
            color = SkyLight
          )
        }
      }

      HorizontalDivider(color = NavyElevated, modifier = Modifier.padding(vertical = 8.dp))

      SidebarGroupTitle("ACTIVITÉ & FINANCES")
      SidebarItem(
        label = "Tableau de bord",
        icon = Icons.Filled.Dashboard,
        selected = currentSection == AppSection.DASHBOARD,
        onClick = onSelectDashboard
      )
      SidebarItem(
        label = "Ventes & Finances",
        icon = Icons.Filled.Payments,
        selected = currentSection == AppSection.SALES,
        onClick = onSelectSales
      )
      SidebarItem(
        label = "Codes Wi-Fi & QR",
        icon = Icons.Filled.ConfirmationNumber,
        selected = currentSection == AppSection.VOUCHERS,
        onClick = onSelectVouchers
      )

      Spacer(modifier = Modifier.height(6.dp))
      SidebarGroupTitle("INFRASTRUCTURE MIKROTIK")
      SidebarItem(
        label = "Routeurs MikroTik",
        icon = Icons.Filled.Router,
        selected = currentSection == AppSection.NETWORK && networkTab == NetworkTab.ROUTERS,
        onClick = { onSelectNetwork(NetworkTab.ROUTERS) }
      )
      SidebarItem(
        label = "Connexions actives",
        icon = Icons.Filled.WifiTethering,
        selected = currentSection == AppSection.NETWORK && networkTab == NetworkTab.CONNECTIONS,
        onClick = { onSelectNetwork(NetworkTab.CONNECTIONS) }
      )
      SidebarItem(
        label = "Forfaits & Tarifs",
        icon = Icons.Filled.Speed,
        selected = currentSection == AppSection.NETWORK && networkTab == NetworkTab.PLANS,
        onClick = { onSelectNetwork(NetworkTab.PLANS) }
      )

      Spacer(modifier = Modifier.height(6.dp))
      SidebarGroupTitle("OPÉRATIONS & SÉCURITÉ")
      SidebarItem(
        label = "Clients",
        icon = Icons.Filled.People,
        selected = currentSection == AppSection.MANAGEMENT && managementTab == ManagementTab.CLIENTS,
        onClick = { onSelectManagement(ManagementTab.CLIENTS) }
      )
      SidebarItem(
        label = "Agents revendeurs",
        icon = Icons.Filled.Badge,
        selected = currentSection == AppSection.MANAGEMENT && managementTab == ManagementTab.AGENTS,
        onClick = { onSelectManagement(ManagementTab.AGENTS) }
      )
      SidebarItem(
        label = "Rapports financiers",
        icon = Icons.Filled.Assessment,
        selected = currentSection == AppSection.MANAGEMENT && managementTab == ManagementTab.REPORTS,
        onClick = { onSelectManagement(ManagementTab.REPORTS) }
      )
      SidebarItem(
        label = "Paramètres & Sécurité",
        icon = Icons.Filled.Security,
        selected = currentSection == AppSection.MANAGEMENT && managementTab == ManagementTab.SETTINGS,
        onClick = { onSelectManagement(ManagementTab.SETTINGS) }
      )
    }
  }
}

@Composable
private fun SidebarGroupTitle(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelMedium,
    color = SkyLight.copy(alpha = 0.78f),
    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
  )
}

@Composable
private fun SidebarItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit
) {
  NavigationDrawerItem(
    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
    selected = selected,
    onClick = onClick,
    icon = { Icon(icon, contentDescription = label) },
    colors = NavigationDrawerItemDefaults.colors(
      selectedContainerColor = NavyPrimary,
      unselectedContainerColor = Color.Transparent,
      selectedTextColor = PureWhite,
      unselectedTextColor = SkySoftContainer.copy(alpha = 0.85f),
      selectedIconColor = SkyLight,
      unselectedIconColor = SkySoftContainer.copy(alpha = 0.75f)
    ),
    shape = RoundedCornerShape(12.dp)
  )
}
