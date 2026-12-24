package com.example.core.database

import com.example.domain.model.SaleTransaction
import com.example.domain.model.SecuritySettings

/**
 * Contrat d'abstraction pour l'intégration future d'une base de données sécurisée
 * (SQLCipher chiffré local + synchronisation HTTPS / PostgreSQL / API sécurisée).
 */
interface SecureDatabaseAdapter {
  val engineName: String
  val encryptionStandard: String
  val isEncryptedAtRest: Boolean

  suspend fun exportFinancialJournalCsv(transactions: List<SaleTransaction>): String
  suspend fun verifyIntegrityStatus(): SecurityAuditSnapshot
}

data class SecurityAuditSnapshot(
  val storageMode: String,
  val keyProtection: String,
  val apiTransportPolicy: String,
  val lastIntegrityCheckLabel: String,
  val readyForProductionMigration: Boolean
)

class DemoSecureDatabaseAdapter : SecureDatabaseAdapter {
  override val engineName: String = "Interface SecureVault (Prête pour SQLCipher + API HTTPS)"
  override val encryptionStandard: String = "AES-256-GCM / Android Keystore (Contrat prêt)"
  override val isEncryptedAtRest: Boolean = false // Mode démonstration en mémoire

  override suspend fun exportFinancialJournalCsv(transactions: List<SaleTransaction>): String {
    val header = "Reference;Date;Code_WiFi;Forfait;Montant_HTG;Methode;Agent;Commission_HTG;Client;Zone\n"
    val rows = transactions.joinToString("\n") { tx ->
      listOf(
        tx.reference,
        tx.dateLabel,
        tx.voucherCode,
        tx.planName,
        tx.amountHtg.toString(),
        tx.paymentMethod.shortLabel,
        tx.agentName,
        tx.commissionHtg.toString(),
        tx.clientName,
        tx.routerZone
      ).joinToString(";")
    }
    return header + rows
  }

  override suspend fun verifyIntegrityStatus(): SecurityAuditSnapshot {
    return SecurityAuditSnapshot(
      storageMode = "Démonstration locale (interfaces Room/SQLCipher prêtes)",
      keyProtection = "Android Keystore Hardware-Backed (Prêt pour clés API RouterOS)",
      apiTransportPolicy = "TLS 1.3 / RouterOS REST HTTPS uniquement recommandé",
      lastIntegrityCheckLabel = "Vérifié à l'ouverture de session",
      readyForProductionMigration = true
    )
  }
}

fun buildSettingsChecklist(settings: SecuritySettings): List<Pair<String, Boolean>> {
  return listOf(
    "Liaison MAC stricte sur tickets" to settings.enforceMacBinding,
    "Exiger TLS/HTTPS pour l'API MikroTik" to settings.enforceHttpsApiOnly,
    "Déconnexion auto à expiration" to settings.autoDisconnectExpired,
    "Verrouillage PIN Administrateur" to settings.adminPinLockEnabled,
    "Journalisation d'audit des ventes" to settings.auditLoggingEnabled
  )
}
