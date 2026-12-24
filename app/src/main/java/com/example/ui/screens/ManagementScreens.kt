package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.database.buildSettingsChecklist
import com.example.domain.model.HotspotAgent
import com.example.domain.model.HotspotClient
import com.example.domain.model.PaymentMethod
import com.example.domain.model.SecuritySettings
import com.example.domain.model.formatCurrency
import com.example.ui.components.AgentPerformanceChartCard
import com.example.ui.components.PaymentBreakdownCard
import com.example.ui.components.RevenueBarChartCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkySoftContainer
import com.example.ui.viewmodel.HotspotUiState

enum class ManagementTab(val title: String) {
  CLIENTS("Clients"),
  AGENTS("Agents"),
  REPORTS("Rapports"),
  SETTINGS("Sécurité")
}

@Composable
fun ManagementHubScreen(
  state: HotspotUiState,
  activeTab: ManagementTab,
  onSelectTab: (ManagementTab) -> Unit,
  onAddClient: (String, String, String, PaymentMethod) -> Unit,
  onToggleClientBlock: (String) -> Unit,
  onAddAgent: (String, String, String, Int) -> Unit,
  onSettleCommission: (String) -> Unit,
  onExportCsv: () -> Unit,
  onToggleCurrency: () -> Unit,
  onUpdateSettings: ((SecuritySettings) -> SecuritySettings) -> Unit,
  onResetDemoData: () -> Unit,
  modifier: Modifier = Modifier
) {
  var showAddClientDialog by remember { mutableStateOf(false) }
  var showAddAgentDialog by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxSize()) {
    PrimaryScrollableTabRow(
      selectedTabIndex = activeTab.ordinal,
      containerColor = MaterialTheme.colorScheme.surface,
      edgePadding = 12.dp
    ) {
      ManagementTab.entries.forEach { tab ->
        Tab(
          selected = activeTab == tab,
          onClick = { onSelectTab(tab) },
          text = { Text(tab.title) }
        )
      }
    }

    when (activeTab) {
      ManagementTab.CLIENTS -> {
        val currency = state.settings.currencyMode
        val usdRate = state.settings.usdRateHtg
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          item {
            SectionHeader(
              title = "Répertoire Clients (${state.clients.size})",
              subtitle = "Suivi des abonnés, adresses MAC & paiements préférés",
              actionLabel = "+ Nouveau client",
              onAction = { showAddClientDialog = true }
            )
          }
          items(state.clients, key = { it.id }) { client ->
            ClientCard(
              client = client,
              totalText = formatCurrency(client.totalSpentHtg, currency, usdRate),
              onToggleBlock = { onToggleClientBlock(client.id) }
            )
          }
        }
      }

      ManagementTab.AGENTS -> {
        val currency = state.settings.currencyMode
        val usdRate = state.settings.usdRateHtg
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          item {
            SectionHeader(
              title = "Réseau d'Agents & Revendeurs (${state.agents.size})",
              subtitle = "Gestion des points de vente, stocks de tickets & commissions",
              actionLabel = "+ Ajouter agent",
              onAction = { showAddAgentDialog = true }
            )
          }
          item {
            AgentPerformanceChartCard(
              agents = state.agents,
              currencyMode = currency,
              usdRate = usdRate
            )
          }
          items(state.agents, key = { it.id }) { agent ->
            AgentManagementCard(
              agent = agent,
              currencyMode = currency,
              usdRate = usdRate,
              onSettle = { onSettleCommission(agent.id) }
            )
          }
        }
      }

      ManagementTab.REPORTS -> {
        val currency = state.settings.currencyMode
        val usdRate = state.settings.usdRateHtg
        val zoneSummary = remember(state.transactions) {
          state.transactions.groupBy { it.routerZone }
            .map { (zone, list) -> zone to list.sumOf { it.amountHtg } }
            .sortedByDescending { it.second }
        }
        val maxZoneAmount = remember(zoneSummary) {
          (zoneSummary.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L)
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          item {
            SectionHeader(
              title = "Rapports financiers & Statistiques",
              subtitle = "Consolidation par zone, canal de paiement et période",
              actionLabel = "Exporter CSV",
              onAction = onExportCsv
            )
          }
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = NavyDeep),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "Synthèse mensuelle — Décembre 2026",
                  style = MaterialTheme.typography.titleMedium,
                  color = PureWhite
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Column {
                    Text("Chiffre d'affaires brut", style = MaterialTheme.typography.bodySmall, color = SkySoftContainer)
                    Text(
                      formatCurrency(state.monthRevenueHtg, currency, usdRate),
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                      color = SkyLight
                    )
                  }
                  Column(horizontalAlignment = Alignment.End) {
                    Text("Commissions dues", style = MaterialTheme.typography.bodySmall, color = SkySoftContainer)
                    Text(
                      formatCurrency(state.totalCommissionsDueHtg, currency, usdRate),
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                      color = PureWhite
                    )
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                  onClick = onExportCsv,
                  colors = ButtonDefaults.buttonColors(containerColor = SkyAccent),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("export_csv_btn")
                ) {
                  Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Télécharger / Partager Journal CSV")
                }
              }
            }
          }
          item {
            RevenueBarChartCard(
              history = state.dailyRevenueHistory,
              currencyMode = currency,
              usdRate = usdRate
            )
          }
          item {
            PaymentBreakdownCard(
              breakdown = state.paymentBreakdown,
              currencyMode = currency,
              usdRate = usdRate
            )
          }
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                  text = "Revenus par zone MikroTik",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold
                )
                zoneSummary.forEach { (zone, amount) ->
                  Column {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Text(zone, style = MaterialTheme.typography.bodyMedium)
                      Text(
                        formatCurrency(amount, currency, usdRate),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                      )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                      progress = { (amount.toFloat() / maxZoneAmount.toFloat()).coerceIn(0.08f, 1f) },
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(6.dp)),
                      color = SkyAccent
                    )
                  }
                }
              }
            }
          }
        }
      }

      ManagementTab.SETTINGS -> {
        val s = state.settings
        val checklist = remember(s) { buildSettingsChecklist(s) }
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          item {
            SectionHeader(
              title = "Paramètres & Sécurité",
              subtitle = "Configuration de l'entreprise, devise & garde-fous RouterOS"
            )
          }

          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = SkyAccent)
                  Text("Identité & Devise (Haïti)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text("Entreprise : ${s.companyName}", style = MaterialTheme.typography.bodyMedium)
                Text("Portail captif : ${s.portalUrl}", style = MaterialTheme.typography.bodyMedium)
                Text("Support WhatsApp : ${s.supportPhone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider()
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Text("Devise d'affichage : ${s.currencyMode.code}", style = MaterialTheme.typography.titleSmall)
                    Text("Taux de référence : 1 USD = ${s.usdRateHtg.toInt()} HTG", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  OutlinedButton(onClick = onToggleCurrency) {
                    Text("Basculer HTG / USD")
                  }
                }
              }
            }
          }

          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Icon(Icons.Filled.Security, contentDescription = null, tint = NavyDeep)
                  Text("Politiques de sécurité réseau", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                SettingSwitchRow(
                  title = "Liaison MAC stricte",
                  subtitle = "Empêche le partage non autorisé d'un ticket",
                  checked = s.enforceMacBinding,
                  onCheckedChange = { v -> onUpdateSettings { it.copy(enforceMacBinding = v) } }
                )
                SettingSwitchRow(
                  title = "Exiger TLS/HTTPS sur API MikroTik",
                  subtitle = "Recommandé pour RouterOS v7 REST & API-SSL 8729",
                  checked = s.enforceHttpsApiOnly,
                  onCheckedChange = { v -> onUpdateSettings { it.copy(enforceHttpsApiOnly = v) } }
                )
                SettingSwitchRow(
                  title = "Déconnexion auto à expiration",
                  subtitle = "Libère la bande passante dès la fin du forfait",
                  checked = s.autoDisconnectExpired,
                  onCheckedChange = { v -> onUpdateSettings { it.copy(autoDisconnectExpired = v) } }
                )
                SettingSwitchRow(
                  title = "Verrouillage PIN Administrateur",
                  subtitle = "Protège l'accès aux rapports financiers",
                  checked = s.adminPinLockEnabled,
                  onCheckedChange = { v -> onUpdateSettings { it.copy(adminPinLockEnabled = v) } }
                )
              }
            }
          }

          item {
            val audit = state.auditSnapshot
            Card(
              colors = CardDefaults.cardColors(containerColor = SkySoftContainer),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Icon(Icons.Filled.Shield, contentDescription = null, tint = NavyDeep)
                  Text("État de préparation Architecture & Sécurité", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyDeep)
                }
                if (audit != null) {
                  Text("Stockage : ${audit.storageMode}", style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                  Text("Clés API : ${audit.keyProtection}", style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                  Text("Transport : ${audit.apiTransportPolicy}", style = MaterialTheme.typography.bodySmall, color = NavyDeep)
                }
                Text(
                  "Contrôles actifs : ${checklist.count { it.second }} / ${checklist.size}",
                  style = MaterialTheme.typography.labelLarge,
                  color = NavyDeep
                )
              }
            }
          }

          item {
            OutlinedButton(
              onClick = onResetDemoData,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("reset_demo_btn")
            ) {
              Icon(Icons.Filled.RestartAlt, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Réinitialiser les données de démonstration")
            }
          }
        }
      }
    }
  }

  if (showAddClientDialog) {
    AddClientDialog(
      onConfirm = { name, phone, zone, method ->
        onAddClient(name, phone, zone, method)
        showAddClientDialog = false
      },
      onDismiss = { showAddClientDialog = false }
    )
  }

  if (showAddAgentDialog) {
    AddAgentDialog(
      onConfirm = { name, zone, phone, comm ->
        onAddAgent(name, zone, phone, comm)
        showAddAgentDialog = false
      },
      onDismiss = { showAddAgentDialog = false }
    )
  }
}

@Composable
private fun ClientCard(
  client: HotspotClient,
  totalText: String,
  onToggleBlock: () -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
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
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (client.isBlocked) CoralSoft else SkySoftContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Filled.Person,
            contentDescription = null,
            tint = if (client.isBlocked) CoralError else NavyDeep
          )
        }
        Column {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(client.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (client.isVip) {
              StatusBadge("VIP", EmeraldSoft, EmeraldSuccess)
            }
            if (client.isBlocked) {
              StatusBadge("Bloqué", CoralSoft, CoralError)
            }
          }
          Text(
            text = "${client.phone} • ${client.zone} • ${client.preferredPayment.shortLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "MAC : ${client.macAddress} • Total : $totalText (${client.vouchersBought} achats)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      OutlinedButton(onClick = onToggleBlock) {
        Text(if (client.isBlocked) "Débloquer" else "Bloquer")
      }
    }
  }
}

@Composable
private fun AgentManagementCard(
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
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(NavyDeep),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Filled.Badge, contentDescription = null, tint = SkyLight)
          }
          Column {
            Text(agent.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("${agent.zone} • ${agent.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
        StatusBadge(
          label = "${agent.commissionRatePercent}% com.",
          containerColor = SkySoftContainer,
          contentColor = NavyDeep
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Stock : ${agent.stockVouchersCount} tickets • Mois : ${formatCurrency(agent.revenueMonthHtg, currencyMode, usdRate)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f)
        )
        if (agent.commissionDueHtg > 0L) {
          Button(
            onClick = onSettle,
            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
          ) {
            Text("Payer ${formatCurrency(agent.commissionDueHtg, currencyMode, usdRate)}")
          }
        } else {
          StatusBadge("Soldé", EmeraldSoft, EmeraldSuccess)
        }
      }
    }
  }
}

@Composable
private fun SettingSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(title, style = MaterialTheme.typography.titleSmall)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Composable
private fun AddClientDialog(
  onConfirm: (String, String, String, PaymentMethod) -> Unit,
  onDismiss: () -> Unit
) {
  var name by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("+509 ") }
  var zone by remember { mutableStateOf("Delmas 33") }
  var method by remember { mutableStateOf(PaymentMethod.MONCASH) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Ajouter un client") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom complet") }, singleLine = true)
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Téléphone (+509)") }, singleLine = true)
        OutlinedTextField(value = zone, onValueChange = { zone = it }, label = { Text("Zone") }, singleLine = true)
        Text("Paiement préféré", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          listOf(PaymentMethod.MONCASH, PaymentMethod.NATCASH, PaymentMethod.CASH).forEach { pm ->
            Surface(
              onClick = { method = pm },
              color = if (method == pm) NavyDeep else MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.weight(1f)
            ) {
              Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                Text(
                  pm.shortLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (method == pm) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = { onConfirm(name.ifBlank { "Nouveau Client" }, phone, zone, method) }) {
        Text("Enregistrer")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
  )
}

@Composable
private fun AddAgentDialog(
  onConfirm: (String, String, String, Int) -> Unit,
  onDismiss: () -> Unit
) {
  var name by remember { mutableStateOf("") }
  var zone by remember { mutableStateOf("Port-au-Prince") }
  var phone by remember { mutableStateOf("+509 ") }
  var commission by remember { mutableStateOf("15") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Nouvel agent revendeur") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom de l'agent") }, singleLine = true)
        OutlinedTextField(value = zone, onValueChange = { zone = it }, label = { Text("Zone attribuée") }, singleLine = true)
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Téléphone (+509)") }, singleLine = true)
        OutlinedTextField(
          value = commission,
          onValueChange = { commission = it.filter { c -> c.isDigit() } },
          label = { Text("Taux commission (%)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true
        )
      }
    },
    confirmButton = {
      Button(onClick = { onConfirm(name.ifBlank { "Agent Masseillan" }, zone, phone, commission.toIntOrNull() ?: 15) }) {
        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Ajouter")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
  )
}
