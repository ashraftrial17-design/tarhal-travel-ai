package com.tirhal.ai.data.local

import androidx.room.withTransaction
import com.tirhal.ai.security.PassportCrypto

/**
 * Runs after Room schema migration and before protected screens are shown.
 * The operation is idempotent and transactional; interrupted row changes roll back.
 */
object PassportDataInitializer {
    suspend fun migrateLegacyValues(database: TirhalDatabase, crypto: PassportCrypto) {
        database.withTransaction {
            val dao = database.travelerDao()
            dao.getAllTravelersForSecurityMigration().forEach { row ->
                val stored = row.passportNumber ?: return@forEach
                val plaintext = if (crypto.isEncrypted(stored)) crypto.decrypt(stored) else stored
                val encrypted = if (crypto.isEncrypted(stored)) stored else crypto.encrypt(plaintext)
                val lookup = row.passportNumberLookupHmac ?: crypto.lookupHmac(plaintext)
                if (encrypted != stored || lookup != row.passportNumberLookupHmac) {
                    dao.updatePassportSecurityFields(row.id, encrypted, lookup)
                }
            }
        }
    }
}
