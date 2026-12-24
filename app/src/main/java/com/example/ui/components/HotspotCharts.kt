package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.CurrencyMode
import com.example.domain.model.DailyRevenuePoint
import com.example.domain.model.HotspotAgent
import com.example.domain.model.PaymentMethod
import com.example.domain.model.formatCurrency
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MonCashRed
import com.example.ui.theme.NatCashBlue
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkySoftContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.viewmodel.PaymentBreakdownItem
import kotlin.math.roundToInt

@Composable
fun RevenueBarChartCard(
  history: List<DailyRevenuePoint>,
  currencyMode: CurrencyMode,
  usdRate: Double,
  modifier: Modifier = Modifier
) {
  var selectedIndex by remember(history) { mutableIntStateOf((history.size - 1).coerceAtLeast(0)) }
  val maxRevenue = remember(history) {
    (history.maxOfOrNull { it.revenueHtg } ?: 1L).coerceAtLeast(1L)
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Évolution des revenus (7 jours)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Touchez une barre pour afficher le détail du jour",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        val selected = history.getOrNull(selectedIndex)
        if (selected != null) {
          Surface(
            color = SkySoftContainer,
            shape = RoundedCornerShape(12.dp)
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              horizontalAlignment = Alignment.End
            ) {
              Text(
                text = formatCurrency(selected.revenueHtg, currencyMode, usdRate),
                style = MaterialTheme.typography.labelLarge,
                color = NavyDeep,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "${selected.dayLabel} • ${selected.salesCount} tickets",
                style = MaterialTheme.typography.labelMedium,
                color = NavyElevated
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      if (history.isEmpty()) {
        Text(
          text = "Aucune donnée de revenus disponible.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(172.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Bottom
        ) {
          history.forEachIndexed { index, point ->
            val ratio = (point.revenueHtg.toFloat() / maxRevenue.toFloat()).coerceIn(0.08f, 1f)
            val animatedRatio by animateFloatAsState(
              targetValue = ratio,
              animationSpec = tween(durationMillis = 450),
              label = "bar_anim_$index"
            )
            val isSelected = index == selectedIndex

            Column(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(10.dp))
                .clickable { selectedIndex = index }
                .padding(horizontal = 2.dp, vertical = 4.dp)
                .testTag("revenue_bar_$index"),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Bottom
            ) {
              Text(
                text = "${(point.revenueHtg / 1000f).let { String.format("%.1f", it) }}k",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) SkyAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
              )
              Spacer(modifier = Modifier.height(6.dp))
              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter
              ) {
                val barColor = if (isSelected) {
                  Brush.verticalGradient(listOf(SkyLight, SkyAccent))
                } else {
                  Brush.verticalGradient(
                    listOf(
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                      MaterialTheme.colorScheme.primary
                    )
                  )
                }
                Box(
                  modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .fillMaxHeight(animatedRatio)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                    .background(barColor)
                )
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = point.dayLabel.substringBefore(" "),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun PaymentBreakdownCard(
  breakdown: List<PaymentBreakdownItem>,
  currencyMode: CurrencyMode,
  usdRate: Double,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = "Répartition des encaissements",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "MonCash, NatCash, Espèces & Virements",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        val total = breakdown.sumOf { it.totalHtg }.coerceAtLeast(1L)
        Box(
          modifier = Modifier.size(116.dp),
          contentAlignment = Alignment.Center
        ) {
          Canvas(modifier = Modifier.size(108.dp)) {
            val strokeWidth = 18.dp.toPx()
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            var startAngle = -90f
            breakdown.forEach { item ->
              val sweep = (item.totalHtg.toFloat() / total.toFloat()) * 360f
              if (sweep > 1f) {
                drawArc(
                  color = paymentMethodColor(item.method),
                  startAngle = startAngle,
                  sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                  useCenter = false,
                  topLeft = topLeft,
                  size = arcSize,
                  style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                startAngle += sweep
              }
            }
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${breakdown.sumOf { it.count }}",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "ventes",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          breakdown.forEach { item ->
            val color = paymentMethodColor(item.method)
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .size(10.dp)
                      .clip(CircleShape)
                      .background(color)
                  )
                  Text(
                    text = item.method.shortLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
                Text(
                  text = "${item.sharePercent.roundToInt()}%",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Text(
                text = "${formatCurrency(item.totalHtg, currencyMode, usdRate)} (${item.count})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun AgentPerformanceChartCard(
  agents: List<HotspotAgent>,
  currencyMode: CurrencyMode,
  usdRate: Double,
  modifier: Modifier = Modifier
) {
  val topRevenue = remember(agents) {
    (agents.maxOfOrNull { it.revenueMonthHtg } ?: 1L).coerceAtLeast(1L)
  }

  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = "Performance mensuelle par agent",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "Classement selon le chiffre d'affaires généré ce mois-ci",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(14.dp))

      agents.forEachIndexed { idx, agent ->
        val progress = (agent.revenueMonthHtg.toFloat() / topRevenue.toFloat()).coerceIn(0.05f, 1f)
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Surface(
                color = if (idx == 0) SkyAccent else MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape
              ) {
                Text(
                  text = "#${idx + 1}",
                  style = MaterialTheme.typography.labelMedium,
                  color = if (idx == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
              }
              Column {
                Text(
                  text = agent.fullName,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "${agent.zone} • ${agent.salesTodayCount} ventes auj. / ${agent.salesMonthCount} ce mois",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = formatCurrency(agent.revenueMonthHtg, currencyMode, usdRate),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(8.dp)),
            color = if (idx == 0) SkyAccent else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
          )
        }
      }
    }
  }
}

fun paymentMethodColor(method: PaymentMethod): Color = when (method) {
  PaymentMethod.MONCASH -> MonCashRed
  PaymentMethod.NATCASH -> NatCashBlue
  PaymentMethod.CASH -> EmeraldSuccess
  PaymentMethod.CARD_TRANSFER -> AmberWarning
}
