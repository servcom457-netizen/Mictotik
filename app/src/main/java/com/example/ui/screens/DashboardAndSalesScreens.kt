package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.HotspotAgent
import com.example.domain.model.HotspotVoucher
import com.example.domain.model.PaymentMethod
import com.example.domain.model.SaleTransaction
import com.example.domain.model.formatCurrency
import com.example.ui.components.AgentPerformanceChartCard
import com.example.ui.components.KpiStatCard
import com.example.ui.components.PaymentBreakdownCard
import com.example.ui.components.RevenueBarChartCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.paymentMethodColor
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkySoftContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.viewmodel.HotspotUiState

@Composable
fun DashboardScreen(
  state: HotspotUiState,
  onOpenNewSale: () -> Unit,
  onNavigateToSales: () -> Unit,
  onNavigateToVouchers: () -> Unit,
  onNavigateToRouters: () -> Unit,
  onNavigateToReports: () -> Unit,
  onToggleCurrency: () -> Unit,
  onOpenTicket: (HotspotVoucher) -> Unit,
  modifier: Modifier = Modifier
) {
  val currency = state.settings.currencyMode
  val usdRate = state.settings.usdRateHtg

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 720.dp

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        HeroNetworkBannerCard(
          currencyCode = currency.code,
          activeConnectionsCount = state.activeConnections.size,
          readyRoutersCount = state.readyRoutersCount,
          totalRouters = state.routers.size,
          onToggleCurrency = onToggleCurrency,
          onOpenNewSale = onOpenNewSale
        )
      }

      item {
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            KpiStatCard(
              title = "Revenus du jour",
              value = formatCurrency(state.todayRevenueHtg, currency, usdRate),
              subtitle = "${state.todaySalesCount} ventes aujourd'hui",
              icon = Icons.Filled.AttachMoney,
              accentColor = SkyLight,
              highlightedNavy = true,
              modifier = Modifier.weight(1f)
            )
            KpiStatCard(
              title = "Revenus du mois",
              value = formatCurrency(state.monthRevenueHtg, currency, usdRate),
              subtitle = "${state.monthSalesCount} tickets ce mois",
              icon = Icons.Filled.CalendarMonth,
              accentColor = SkyAccent,
              modifier = Modifier.weight(1f)
            )
            KpiStatCard(
              title = "Connexions actives",
              value = "${state.activeConnections.size}",
              subtitle = "${state.availableVoucherCount} codes en stock",
              icon = Icons.Filled.WifiTethering,
              accentColor = EmeraldSuccess,
              modifier = Modifier.weight(1f)
            )
            KpiStatCard(
              title = "Routeurs MikroTik",
              value = "${state.readyRoutersCount}/${state.routers.size}",
              subtitle = "Interfaces API prêtes",
              icon = Icons.Filled.Router,
              accentColor = AmberWarning,
              modifier = Modifier.weight(1f)
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              KpiStatCard(
                title = "Revenus du jour",
                value = formatCurrency(state.todayRevenueHtg, currency, usdRate),
                subtitle = "${state.todaySalesCount} ventes",
                icon = Icons.Filled.AttachMoney,
                accentColor = SkyLight,
                highlightedNavy = true,
                modifier = Modifier.weight(1f)
              )
              KpiStatCard(
                title = "Revenus du mois",
                value = formatCurrency(state.monthRevenueHtg, currency, usdRate),
                subtitle = "${state.monthSalesCount} tickets",
                icon = Icons.Filled.CalendarMonth,
                accentColor = SkyAccent,
                modifier = Modifier.weight(1f)
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              KpiStatCard(
                title = "Sessions actives",
                value = "${state.activeConnections.size}",
                subtitle = "${state.availableVoucherCount} codes dispos",
                icon = Icons.Filled.WifiTethering,
                accentColor = EmeraldSuccess,
                modifier = Modifier.weight(1f)
              )
              KpiStatCard(
                title = "Routeurs MikroTik",
                value = "${state.readyRoutersCount}/${state.routers.size}",
                subtitle = "API RouterOS prête",
                icon = Icons.Filled.Router,
                accentColor = AmberWarning,
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          QuickActionPill(
            label = "Nouvelle vente",
            icon = Icons.Filled.AddCard,
            isPrimary = true,
            testTag = "dash_new_sale_btn",
            onClick = onOpenNewSale
          )
          QuickActionPill(
            label = "Générer codes Wi-Fi",
            icon = Icons.Filled.ConfirmationNumber,
            isPrimary = false,
            testTag = "dash_vouchers_btn",
            onClick = onNavigateToVouchers
          )
          QuickActionPill(
            label = "Routeurs MikroTik",
            icon = Icons.Filled.Router,
            isPrimary = false,
            testTag = "dash_routers_btn",
            onClick = onNavigateToRouters
          )
          QuickActionPill(
            label = "Rapports financiers",
            icon = Icons.Filled.Assessment,
            isPrimary = false,
            testTag = "dash_reports_btn",
            onClick = onNavigateToReports
          )
        }
      }

      item {
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            RevenueBarChartCard(
              history = state.dailyRevenueHistory,
              currencyMode = currency,
              usdRate = usdRate,
              modifier = Modifier.weight(1.3f)
            )
            PaymentBreakdownCard(
              breakdown = state.paymentBreakdown,
              currencyMode = currency,
              usdRate = usdRate,
              modifier = Modifier.weight(1f)
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            RevenueBarChartCard(
              history = state.dailyRevenueHistory,
              currencyMode = currency,
              usdRate = usdRate
            )
            PaymentBreakdownCard(
              breakdown = state.paymentBreakdown,
              currencyMode = currency,
              usdRate = usdRate
            )
          }
        }
      }

      item {
        SectionHeader(
          title = "Dernières ventes",
          subtitle = "Touchez une vente pour imprimer son ticket QR",
          actionLabel = "Voir tout",
          onAction = onNavigateToSales
        )
      }

      items(state.transactions.take(4), key = { it.id }) { tx ->
        SaleTransactionCard(
          tx = tx,
          currencyMode = currency,
          usdRate = usdRate,
          onClick = {
            state.vouchers.find { it.code == tx.voucherCode }?.let(onOpenTicket)
          }
        )
      }
    }
  }
}

@Composable
fun SalesAndFinanceScreen(
  state: HotspotUiState,
  onOpenNewSale: () -> Unit,
  onSettleCommission: (String) -> Unit,
  onExportCsv: () -> Unit,
  onOpenTicket: (HotspotVoucher) -> Unit,
  onToggleCurrency: () -> Unit,
  modifier: Modifier = Modifier
) {
  val currency = state.settings.currencyMode
  val usdRate = state.settings.usdRateHtg
  var selectedFilter by remember { mutableStateOf<String>("ALL") }
  var searchQuery by remember { mutableStateOf("") }

  val filteredTransactions = remember(state.transactions, selectedFilter, searchQuery) {
    state.transactions.filter { tx ->
      val matchesFilter = when (selectedFilter) {
        "TODAY" -> tx.isToday
        "MONCASH" -> tx.paymentMethod == PaymentMethod.MONCASH
        "NATCASH" -> tx.paymentMethod == PaymentMethod.NATCASH
        "CASH" -> tx.paymentMethod == PaymentMethod.CASH
        else -> true
      }
      val q = searchQuery.trim().lowercase()
      val matchesSearch = q.isEmpty() ||
        tx.voucherCode.lowercase().contains(q) ||
        tx.agentName.lowercase().contains(q) ||
        tx.clientName.lowercase().contains(q) ||
        tx.planName.lowercase().contains(q) ||
        tx.reference.lowercase().contains(q)
      matchesFilter && matchesSearch
    }
  }

  val netEstimatedMonth = (state.monthRevenueHtg - state.totalCommissionsDueHtg).coerceAtLeast(0L)

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 720.dp

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = NavyDeep),
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "TABLEAU DE BORD FINANCIER",
                  style = MaterialTheme.typography.labelLarge,
                  color = SkyLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Ventes, Revenus & Performance Agents",
                  style = MaterialTheme.typography.headlineSmall,
                  color = PureWhite
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = onToggleCurrency,
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = SkyLight),
                  modifier = Modifier.testTag("finance_currency_toggle")
                ) {
                  Text(currency.code)
                }
                Button(
                  onClick = onOpenNewSale,
                  colors = ButtonDefaults.buttonColors(containerColor = SkyAccent, contentColor = PureWhite),
                  modifier = Modifier.testTag("finance_new_sale_btn")
                ) {
                  Icon(Icons.Filled.AddCard, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Vendre")
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isWide) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                FinanceMetricPill(
                  label = "Revenus du jour",
                  value = formatCurrency(state.todayRevenueHtg, currency, usdRate),
                  sub = "${state.todaySalesCount} tickets vendus",
                  modifier = Modifier.weight(1f)
                )
                FinanceMetricPill(
                  label = "Revenus du mois",
                  value = formatCurrency(state.monthRevenueHtg, currency, usdRate),
                  sub = "${state.monthSalesCount} ventes totales",
                  modifier = Modifier.weight(1f)
                )
                FinanceMetricPill(
                  label = "Commissions dues",
                  value = formatCurrency(state.totalCommissionsDueHtg, currency, usdRate),
                  sub = "${state.agents.size} agents actifs",
                  modifier = Modifier.weight(1f)
                )
                FinanceMetricPill(
                  label = "Revenu net estimé",
                  value = formatCurrency(netEstimatedMonth, currency, usdRate),
                  sub = "Panier moy. ${formatCurrency(state.averageTicketHtg, currency, usdRate)}",
                  modifier = Modifier.weight(1f)
                )
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  FinanceMetricPill(
                    label = "Revenus du jour",
                    value = formatCurrency(state.todayRevenueHtg, currency, usdRate),
                    sub = "${state.todaySalesCount} tickets",
                    modifier = Modifier.weight(1f)
                  )
                  FinanceMetricPill(
                    label = "Revenus du mois",
                    value = formatCurrency(state.monthRevenueHtg, currency, usdRate),
                    sub = "${state.monthSalesCount} ventes",
                    modifier = Modifier.weight(1f)
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  FinanceMetricPill(
                    label = "Commissions dues",
                    value = formatCurrency(state.totalCommissionsDueHtg, currency, usdRate),
                    sub = "${state.agents.size} agents",
                    modifier = Modifier.weight(1f)
                  )
                  FinanceMetricPill(
                    label = "Revenu net mois",
                    value = formatCurrency(netEstimatedMonth, currency, usdRate),
                    sub = "Moy. ${formatCurrency(state.averageTicketHtg, currency, usdRate)}",
                    modifier = Modifier.weight(1f)
                  )
                }
              }
            }
          }
        }
      }

      item {
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
          ) {
            RevenueBarChartCard(
              history = state.dailyRevenueHistory,
              currencyMode = currency,
              usdRate = usdRate,
              modifier = Modifier.weight(1.2f)
            )
            PaymentBreakdownCard(
              breakdown = state.paymentBreakdown,
              currencyMode = currency,
              usdRate = usdRate,
              modifier = Modifier.weight(1f)
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            RevenueBarChartCard(
              history = state.dailyRevenueHistory,
              currencyMode = currency,
              usdRate = usdRate
            )
            PaymentBreakdownCard(
              breakdown = state.paymentBreakdown,
              currencyMode = currency,
              usdRate = usdRate
            )
          }
        }
      }

      item {
        AgentPerformanceChartCard(
          agents = state.agents,
          currencyMode = currency,
          usdRate = usdRate
        )
      }

      item {
        SectionHeader(
          title = "Suivi détaillé par agent",
          subtitle = "Ventes du jour, volume mensuel et commissions à verser"
        )
      }

      items(state.agents, key = { it.id }) { agent ->
        AgentPerformanceRowCard(
          agent = agent,
          currencyMode = currency,
          usdRate = usdRate,
          onSettle = { onSettleCommission(agent.id) }
        )
      }

      item {
        SectionHeader(
          title = "Journal des ventes & paiements",
          subtitle = "${filteredTransactions.size} transaction(s) affichée(s)",
          actionLabel = "Exporter CSV",
          onAction = onExportCsv
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Rechercher code, client, agent ou référence...") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("sales_search_input")
          )

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            val filters = listOf(
              "ALL" to "Toutes",
              "TODAY" to "Aujourd'hui",
              "MONCASH" to "MonCash",
              "NATCASH" to "NatCash",
              "CASH" to "Espèces"
            )
            filters.forEach { (key, label) ->
              FilterChip(
                selected = selectedFilter == key,
                onClick = { selectedFilter = key },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = NavyDeep,
                  selectedLabelColor = PureWhite
                )
              )
            }
          }
        }
      }

      if (filteredTransactions.isEmpty()) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Icon(
                imageVector = Icons.Filled.Payments,
                contentDescription = null,
                tint = SkyAccent,
                modifier = Modifier.size(36.dp)
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Aucune vente trouvée pour ce filtre",
                style = MaterialTheme.typography.titleSmall
              )
            }
          }
        }
      } else {
        items(filteredTransactions, key = { it.id }) { tx ->
          SaleTransactionCard(
            tx = tx,
            currencyMode = currency,
            usdRate = usdRate,
            onClick = {
              state.vouchers.find { it.code == tx.voucherCode }?.let(onOpenTicket)
            }
          )
        }
      }
    }
  }
}

@Composable
private fun HeroNetworkBannerCard(
  currencyCode: String,
  activeConnectionsCount: Int,
  readyRoutersCount: Int,
  totalRouters: Int,
  onToggleCurrency: () -> Unit,
  onOpenNewSale: () -> Unit
) {
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_network_banner)
  } else {
    null
  }

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = NavyDeep),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      AsyncImage(
        model = R.drawable.img_network_banner,
        contentDescription = stringResource(R.string.cd_network_banner),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        alpha = 0.28f,
        modifier = Modifier
          .fillMaxWidth()
          .height(178.dp)
      )
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            Brush.horizontalGradient(
              listOf(NavyDeep.copy(alpha = 0.94f), NavyPrimary.copy(alpha = 0.72f))
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          StatusBadge(
            label = "Mode Démo • Interface RouterOS prête",
            containerColor = SkyLight.copy(alpha = 0.18f),
            contentColor = SkyLight
          )
          Surface(
            onClick = onToggleCurrency,
            color = PureWhite.copy(alpha = 0.14f),
            shape = RoundedCornerShape(50),
            modifier = Modifier.testTag("hero_currency_btn")
          ) {
            Text(
              text = "Devise : $currencyCode",
              style = MaterialTheme.typography.labelMedium,
              color = PureWhite,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "MASSEILLAN HOTSPOT",
          style = MaterialTheme.typography.headlineMedium,
          color = PureWhite,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "$activeConnectionsCount sessions actives • $readyRoutersCount/$totalRouters routeurs configurés • Marché Haïti",
          style = MaterialTheme.typography.bodyMedium,
          color = SkySoftContainer
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
          onClick = onOpenNewSale,
          colors = ButtonDefaults.buttonColors(containerColor = SkyAccent, contentColor = PureWhite),
          modifier = Modifier.testTag("hero_quick_sale_btn")
        ) {
          Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Vente rapide & Ticket QR")
        }
      }
    }
  }
}

@Composable
private fun FinanceMetricPill(
  label: String,
  value: String,
  sub: String,
  modifier: Modifier = Modifier
) {
  Surface(
    color = PureWhite.copy(alpha = 0.08f),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = SkySoftContainer,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = PureWhite,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = sub,
        style = MaterialTheme.typography.labelMedium,
        color = SkyLight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun QuickActionPill(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  isPrimary: Boolean,
  testTag: String,
  onClick: () -> Unit
) {
  Surface(
    onClick = onClick,
    color = if (isPrimary) NavyDeep else MaterialTheme.colorScheme.surface,
    contentColor = if (isPrimary) PureWhite else MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(14.dp),
    tonalElevation = 2.dp,
    shadowElevation = 2.dp,
    modifier = Modifier.testTag(testTag)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (isPrimary) SkyLight else SkyAccent,
        modifier = Modifier.size(18.dp)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge
      )
    }
  }
}

@Composable
fun SaleTransactionCard(
  tx: SaleTransaction,
  currencyMode: com.example.domain.model.CurrencyMode,
  usdRate: Double,
  onClick: () -> Unit
) {
  val methodColor = paymentMethodColor(tx.paymentMethod)
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(methodColor.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Filled.TrendingUp,
            contentDescription = null,
            tint = methodColor,
            modifier = Modifier.size(20.dp)
          )
        }
        Column {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = tx.voucherCode,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold
            )
            StatusBadge(
              label = tx.paymentMethod.shortLabel,
              containerColor = methodColor.copy(alpha = 0.14f),
              contentColor = methodColor
            )
          }
          Text(
            text = "${tx.planName} • ${tx.agentName}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "${tx.routerZone} • ${tx.dateLabel}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = formatCurrency(tx.amountHtg, currencyMode, usdRate),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
        if (tx.commissionHtg > 0L) {
          Text(
            text = "Com. ${formatCurrency(tx.commissionHtg, currencyMode, usdRate)}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

@Composable
private fun AgentPerformanceRowCard(
  agent: HotspotAgent,
  currencyMode: com.example.domain.model.CurrencyMode,
  usdRate: Double,
  onSettle: () -> Unit
) {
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
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(SkySoftContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Filled.Group, contentDescription = null, tint = NavyDeep)
          }
          Column {
            Text(text = agent.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
              text = "${agent.zone} • ${agent.phone} • Com. ${agent.commissionRatePercent}%",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        if (agent.commissionDueHtg > 0L) {
          OutlinedButton(
            onClick = onSettle,
            modifier = Modifier.testTag("settle_agent_${agent.id}")
          ) {
            Text("Régler")
          }
        } else {
          StatusBadge(
            label = "À jour",
            containerColor = EmeraldSoft,
            contentColor = EmeraldSuccess
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text("Aujourd'hui", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            "${formatCurrency(agent.revenueTodayHtg, currencyMode, usdRate)} (${agent.salesTodayCount})",
            style = MaterialTheme.typography.labelLarge
          )
        }
        Column {
          Text("Ce mois", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            "${formatCurrency(agent.revenueMonthHtg, currencyMode, usdRate)} (${agent.salesMonthCount})",
            style = MaterialTheme.typography.labelLarge
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text("Com. due", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            formatCurrency(agent.commissionDueHtg, currencyMode, usdRate),
            style = MaterialTheme.typography.labelLarge,
            color = if (agent.commissionDueHtg > 0L) AmberWarning else EmeraldSuccess
          )
        }
      }
    }
  }
}
