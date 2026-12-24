package com.tirhal.ai

import android.util.Base64
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tirhal.ai.data.local.PassportDataInitializer
import com.tirhal.ai.data.local.TirhalDatabase
import com.tirhal.ai.data.local.entity.TravelerEntity
import com.tirhal.ai.data.local.repository.SecureTravelerRepository
import com.tirhal.ai.security.PassportCrypto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PassportEncryptionInstrumentedTest {
    private lateinit var db: TirhalDatabase
    private val crypto = PassportCrypto()

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            TirhalDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun encryptionRoundTripAndUniqueIv() {
        val first = crypto.encrypt("A12345678")
        val second = crypto.encrypt("A12345678")
        assertNotEquals(first, second)
        assertEquals("A12345678", crypto.decrypt(first))
        assertEquals("A12345678", crypto.decrypt(second))
    }

    @Test(expected = Exception::class)
    fun modifiedCiphertextIsRejected() {
        val encrypted = crypto.encrypt("A12345678")
        val payload = Base64.decode(encrypted.removePrefix("v1:"), Base64.NO_WRAP)
        payload[payload.lastIndex] = (payload.last().toInt() xor 0x01).toByte()
        crypto.decrypt("v1:" + Base64.encodeToString(payload, Base64.NO_WRAP))
    }

    @Test
    fun repositoryStoresCiphertextAndReturnsPlaintext() = runBlocking {
        val repository = SecureTravelerRepository(db.travelerDao(), crypto)
        val id = repository.insertTraveler(
            TravelerEntity(fullName = "سارة علي", passportNumber = "A12345678")
        )
        val stored = db.travelerDao().getTravelerById(id)
        assertNotNull(stored?.passportNumber)
        assertTrue(crypto.isEncrypted(stored!!.passportNumber!!))
        assertNotEquals("A12345678", stored.passportNumber)
        assertNotEquals("A12345678", stored.passportNumberLookupHmac)
        assertEquals("A12345678", repository.getTravelerById(id)?.passportNumber)
    }

    @Test
    fun legacyPlaintextIsMigratedTransactionally() = runBlocking {
        val id = db.travelerDao().insertTraveler(
            TravelerEntity(fullName = "مسافر تجريبي", passportNumber = "B98765432")
        )
        PassportDataInitializer.migrateLegacyValues(db, crypto)
        val stored = db.travelerDao().getTravelerById(id)!!
        assertTrue(crypto.isEncrypted(stored.passportNumber!!))
        assertNotNull(stored.passportNumberLookupHmac)
        assertEquals(
            "B98765432",
            SecureTravelerRepository(db.travelerDao(), crypto).getTravelerById(id)?.passportNumber
        )
    }
}
