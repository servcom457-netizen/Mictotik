package com.example.core.network

import com.example.domain.model.ActiveConnection
import com.example.domain.model.HotspotPlan
import com.example.domain.model.HotspotVoucher
import com.example.domain.model.MikroTikRouter
import com.example.domain.model.RouterApiProtocol

/**
 * Contrat d'intégration future avec l'API MikroTik RouterOS (v6 Binary API / v7 REST API).
 * Cette couche découple complètement l'interface utilisateur de la couche réseau réelle.
 * Aucune connexion socket n'est simulée en mode démonstration.
 */
interface MikroTikRouterGateway {

  val isDemoMode: Boolean

  suspend fun inspectGatewayCapabilities(router: MikroTikRouter): GatewayInspectionResult

  suspend fun fetchHotspotProfiles(routerId: String): Result<List<HotspotPlan>>

  suspend fun provisionVoucher(
    routerId: String,
    voucher: HotspotVoucher,
    plan: HotspotPlan
  ): Result<RouterCommandReceipt>

  suspend fun fetchActiveSessions(routerId: String): Result<List<ActiveConnection>>

  suspend fun terminateActiveSession(routerId: String, sessionId: String): Result<Unit>

  fun buildRouterOsPreviewCommands(
    router: MikroTikRouter,
    voucher: HotspotVoucher,
    plan: HotspotPlan
  ): List<String>
}

data class GatewayInspectionResult(
  val routerId: String,
  val protocol: RouterApiProtocol,
  val socketConnected: Boolean,
  val statusMessage: String,
  val expectedEndpoint: String
)

data class RouterCommandReceipt(
  val routerId: String,
  val executedCommand: String,
  val persistedRemotely: Boolean,
  val message: String
)

/**
 * Implémentation de démonstration honnête : ne simule aucune connexion socket réelle à un routeur.
 * Prépare et expose les commandes RouterOS exactes prêtes pour le pilote TCP/HTTPS ultérieur.
 */
class DemoMikroTikRouterGateway : MikroTikRouterGateway {

  override val isDemoMode: Boolean = true

  override suspend fun inspectGatewayCapabilities(router: MikroTikRouter): GatewayInspectionResult {
    val endpoint = when (router.protocol) {
      RouterApiProtocol.ROUTEROS_REST_TLS -> "https://${router.host}:${router.apiPort}/rest/ip/hotspot"
      RouterApiProtocol.ROUTEROS_API_SSL -> "tls://${router.host}:${router.apiPort}"
      RouterApiProtocol.ROUTEROS_API_PLAIN -> "tcp://${router.host}:${router.apiPort}"
    }
    return GatewayInspectionResult(
      routerId = router.id,
      protocol = router.protocol,
      socketConnected = false,
      statusMessage = "Mode démonstration : interface RouterOS prête. Aucun socket réel ouvert vers ${router.host}.",
      expectedEndpoint = endpoint
    )
  }

  override suspend fun fetchHotspotProfiles(routerId: String): Result<List<HotspotPlan>> {
    return Result.failure(
      UnsupportedOperationException(
        "Pilote RouterOS en attente de configuration réseau pour $routerId (données locales actives)."
      )
    )
  }

  override suspend fun provisionVoucher(
    routerId: String,
    voucher: HotspotVoucher,
    plan: HotspotPlan
  ): Result<RouterCommandReceipt> {
    val cmd = "/ip/hotspot/user/add name=\"${voucher.code}\" password=\"${voucher.pin}\" profile=\"${plan.name}\" limit-uptime=\"${plan.durationMinutes}m\""
    return Result.success(
      RouterCommandReceipt(
        routerId = routerId,
        executedCommand = cmd,
        persistedRemotely = false,
        message = "Ticket enregistré localement (file d'attente synchronisation RouterOS)."
      )
    )
  }

  override suspend fun fetchActiveSessions(routerId: String): Result<List<ActiveConnection>> {
    return Result.failure(
      UnsupportedOperationException("Flux temps réel RouterOS /ip/hotspot/active non connecté.")
    )
  }

  override suspend fun terminateActiveSession(routerId: String, sessionId: String): Result<Unit> {
    return Result.success(Unit)
  }

  override fun buildRouterOsPreviewCommands(
    router: MikroTikRouter,
    voucher: HotspotVoucher,
    plan: HotspotPlan
  ): List<String> {
    return listOf(
      "/ip hotspot user profile add name=\"${plan.name}\" rate-limit=\"${plan.speedLimit}\" shared-users=${plan.sharedUsers}",
      "/ip hotspot user add server=\"${router.hotspotSsid}\" name=\"${voucher.code}\" password=\"${voucher.pin}\" profile=\"${plan.name}\" comment=\"Masseillan|${voucher.priceHtg}HTG\"",
      "/ip hotspot active print where user=\"${voucher.code}\""
    )
  }
}
