package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.core.utils.QrTicketGenerator
import com.example.domain.model.CurrencyMode
import com.example.domain.model.HotspotAgent
import com.example.domain.model.HotspotPlan
import com.example.domain.model.HotspotVoucher
import com.example.domain.model.MikroTikRouter
import com.example.domain.model.PaymentMethod
import com.example.domain.model.formatCurrency
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkySoftContainer

@Composable
fun KpiStatCard(
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  highlightedNavy: Boolean = false
) {
  val containerColor = if (highlightedNavy) NavyDeep else MaterialTheme.colorScheme.surface
  val titleColor = if (highlightedNavy) SkySoftContainer else MaterialTheme.colorScheme.onSurfaceVariant
  val valueColor = if (highlightedNavy) PureWhite else MaterialTheme.colorScheme.onSurface
  val subColor = if (highlightedNavy) SkyLight else MaterialTheme.colorScheme.onSurfaceVariant

  Card(
    modifier = modifier,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    elevation = CardDefaults.cardElevation(defaultElevation = if (highlightedNavy) 4.dp else 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = titleColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(accentColor.copy(alpha = if (highlightedNavy) 0.22f else 0.14f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accentColor,
            modifier = Modifier.size(20.dp)
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = subColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun StatusBadge(
  label: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(50),
    modifier = modifier
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = contentColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      maxLines = 1
    )
  }
}

@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
    if (actionLabel != null && onAction != null) {
      TextButton(onClick = onAction) {
        Text(text = actionLabel, color = SkyAccent)
      }
    }
  }
}

@Composable
fun QrTicketDialog(
  voucher: HotspotVoucher,
  ssid: String,
  portalUrl: String,
  currencyMode: CurrencyMode,
  usdRate: Double,
  onPrint: () -> Unit,
  onShare: () -> Unit,
  onDismiss: () -> Unit
) {
  val qrBitmap = remember(voucher.qrPayload) {
    QrTicketGenerator.createQrBitmap(voucher.qrPayload, 480)
  }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(NavyDeep),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Wifi,
                contentDescription = null,
                tint = SkyLight,
                modifier = Modifier.size(18.dp)
              )
            }
            Column {
              Text(
                text = "TICKET WI-FI QR",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "MASSEILLAN HOTSPOT",
                style = MaterialTheme.typography.labelMedium,
                color = SkyAccent
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = "Fermer l'aperçu du ticket")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
          modifier = Modifier
            .size(196.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PureWhite)
            .border(2.dp, SkySoftContainer, RoundedCornerShape(16.dp))
            .padding(10.dp),
          contentAlignment = Alignment.Center
        ) {
          Image(
            bitmap = qrBitmap.asImageBitmap(),
            contentDescription = stringResource(R.string.cd_qr_ticket),
            modifier = Modifier.size(176.dp)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
          color = SkySoftContainer,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = voucher.code,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = NavyDeep
            )
            Text(
              text = "PIN : ${voucher.pin}",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(10.dp))

        TicketRow("Forfait", voucher.planName)
        TicketRow("Réseau Wi-Fi", ssid)
        TicketRow("Zone routeur", voucher.routerName)
        TicketRow("Tarif", formatCurrency(voucher.priceHtg, currencyMode, usdRate))
        TicketRow("Portail", portalUrl)

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = onShare,
            modifier = Modifier
              .weight(1f)
              .testTag("ticket_share_button")
          ) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Partager")
          }
          Button(
            onClick = onPrint,
            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
            modifier = Modifier
              .weight(1f)
              .testTag("ticket_print_button")
          ) {
            Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Imprimer")
          }
        }
      }
    }
  }
}

@Composable
private fun TicketRow(label: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 3.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordSaleDialog(
  plans: List<HotspotPlan>,
  routers: List<MikroTikRouter>,
  agents: List<HotspotAgent>,
  currencyMode: CurrencyMode,
  usdRate: Double,
  onConfirmSale: (HotspotPlan, MikroTikRouter, PaymentMethod, HotspotAgent?, String) -> Unit,
  onDismiss: () -> Unit
) {
  var selectedPlan by remember { mutableStateOf(plans.firstOrNull()) }
  var selectedRouter by remember { mutableStateOf(routers.firstOrNull()) }
  var selectedMethod by remember { mutableStateOf(PaymentMethod.MONCASH) }
  var selectedAgent by remember { mutableStateOf<HotspotAgent?>(agents.firstOrNull()) }
  var clientName by remember { mutableStateOf("") }

  var planMenuExpanded by remember { mutableStateOf(false) }
  var routerMenuExpanded by remember { mutableStateOf(false) }
  var agentMenuExpanded by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Nouvelle vente & Ticket QR",
        style = MaterialTheme.typography.titleLarge
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        ExposedDropdownMenuBox(
          expanded = planMenuExpanded,
          onExpandedChange = { planMenuExpanded = !planMenuExpanded }
        ) {
          OutlinedTextField(
            value = selectedPlan?.let {
              "${it.name} • ${formatCurrency(it.priceHtg, currencyMode, usdRate)}"
            } ?: "Choisir un forfait",
            onValueChange = {},
            readOnly = true,
            label = { Text("Forfait Wi-Fi") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = planMenuExpanded) },
            modifier = Modifier
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth()
          )
          ExposedDropdownMenu(
            expanded = planMenuExpanded,
            onDismissRequest = { planMenuExpanded = false }
          ) {
            plans.forEach { plan ->
              DropdownMenuItem(
                text = { Text("${plan.name} (${formatCurrency(plan.priceHtg, currencyMode, usdRate)})") },
                onClick = {
                  selectedPlan = plan
                  planMenuExpanded = false
                }
              )
            }
          }
        }

        ExposedDropdownMenuBox(
          expanded = routerMenuExpanded,
          onExpandedChange = { routerMenuExpanded = !routerMenuExpanded }
        ) {
          OutlinedTextField(
            value = selectedRouter?.zone ?: "Choisir une zone",
            onValueChange = {},
            readOnly = true,
            label = { Text("Zone / Routeur MikroTik") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = routerMenuExpanded) },
            modifier = Modifier
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth()
          )
          ExposedDropdownMenu(
            expanded = routerMenuExpanded,
            onDismissRequest = { routerMenuExpanded = false }
          ) {
            routers.forEach { router ->
              DropdownMenuItem(
                text = { Text("${router.name} (${router.zone})") },
                onClick = {
                  selectedRouter = router
                  routerMenuExpanded = false
                }
              )
            }
          }
        }

        ExposedDropdownMenuBox(
          expanded = agentMenuExpanded,
          onExpandedChange = { agentMenuExpanded = !agentMenuExpanded }
        ) {
          OutlinedTextField(
            value = selectedAgent?.let { "${it.fullName} (${it.commissionRatePercent}%)" } ?: "Vente Directe Admin (0%)",
            onValueChange = {},
            readOnly = true,
            label = { Text("Agent vendeur") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = agentMenuExpanded) },
            modifier = Modifier
              .menuAnchor(MenuAnchorType.PrimaryNotEditable)
              .fillMaxWidth()
          )
          ExposedDropdownMenu(
            expanded = agentMenuExpanded,
            onDismissRequest = { agentMenuExpanded = false }
          ) {
            DropdownMenuItem(
              text = { Text("Vente Directe Admin (0%)") },
              onClick = {
                selectedAgent = null
                agentMenuExpanded = false
              }
            )
            agents.forEach { agent ->
              DropdownMenuItem(
                text = { Text("${agent.fullName} • ${agent.zone}") },
                onClick = {
                  selectedAgent = agent
                  agentMenuExpanded = false
                }
              )
            }
          }
        }

        Text(
          text = "Mode de paiement",
          style = MaterialTheme.typography.labelLarge
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          PaymentMethod.entries.forEach { method ->
            val isSelected = method == selectedMethod
            Surface(
              onClick = { selectedMethod = method },
              color = if (isSelected) NavyDeep else MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = method.shortLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1
                )
              }
            }
          }
        }

        OutlinedTextField(
          value = clientName,
          onValueChange = { clientName = it },
          label = { Text("Nom du client (optionnel)") },
          placeholder = { Text("Ex : Jean-Baptiste Luc") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val plan = selectedPlan
          val router = selectedRouter
          if (plan != null && router != null) {
            onConfirmSale(plan, router, selectedMethod, selectedAgent, clientName)
          }
        },
        enabled = selectedPlan != null && selectedRouter != null,
        modifier = Modifier.testTag("confirm_sale_button")
      ) {
        Text("Encaisser & Générer QR")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Annuler")
      }
    }
  )
}
