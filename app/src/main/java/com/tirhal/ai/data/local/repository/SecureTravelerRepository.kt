package com.tirhal.ai.data.local.repository

import com.tirhal.ai.data.local.dao.TravelerDao
import com.tirhal.ai.data.local.entity.TravelerEntity
import com.tirhal.ai.security.PassportCrypto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Application-facing traveler access. DAO rows contain ciphertext; values returned
 * to presentation code are decrypted only in memory.
 */
class SecureTravelerRepository(
    private val dao: TravelerDao,
    private val crypto: PassportCrypto
) {
    fun getAllTravelers(): Flow<List<TravelerEntity>> =
        dao.getAllTravelers().map { rows -> rows.map(::decryptForPresentation) }

    fun getTravelersByClientId(clientId: Long): Flow<List<TravelerEntity>> =
        dao.getTravelersByClientId(clientId).map { rows -> rows.map(::decryptForPresentation) }

    suspend fun getTravelerById(id: Long): TravelerEntity? =
        dao.getTravelerById(id)?.let(::decryptForPresentation)

    suspend fun insertTraveler(traveler: TravelerEntity): Long =
        dao.insertTraveler(encryptForStorage(traveler))

    suspend fun updateTraveler(traveler: TravelerEntity) =
        dao.updateTraveler(encryptForStorage(traveler))

    suspend fun deleteTraveler(traveler: TravelerEntity) =
        dao.deleteTraveler(traveler.copy(passportNumber = null, passportNumberLookupHmac = null))

    private fun decryptForPresentation(row: TravelerEntity): TravelerEntity {
        val stored = row.passportNumber ?: return row
        val plaintext = if (crypto.isEncrypted(stored)) crypto.decrypt(stored) else stored
        return row.copy(passportNumber = plaintext)
    }

    private fun encryptForStorage(value: TravelerEntity): TravelerEntity {
        val passport = value.passportNumber ?: return value.copy(passportNumberLookupHmac = null)
        val plaintext = if (crypto.isEncrypted(passport)) crypto.decrypt(passport) else passport
        return value.copy(
            passportNumber = crypto.encrypt(plaintext),
            passportNumberLookupHmac = crypto.lookupHmac(plaintext)
        )
    }
}
