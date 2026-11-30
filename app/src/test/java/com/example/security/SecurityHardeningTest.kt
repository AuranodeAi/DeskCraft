package com.example.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SecurityHardeningTest {

    @Test
    fun `aes256 gcm encrypts with unique iv and detects tampering`() {
        val secret = "HDFC Folio 10492817 - Nominee Priya"
        val enc1 = CryptoManager.encrypt(secret)
        val enc2 = CryptoManager.encrypt(secret)

        assertTrue(CryptoManager.isEncrypted(enc1))
        assertNotEquals(secret, enc1)
        assertNotEquals("Each encryption must use a unique IV", enc1, enc2)
        assertEquals(secret, CryptoManager.decrypt(enc1))
        assertEquals(secret, CryptoManager.decrypt(enc2))

        // Legacy plaintext passes through safely for backward compatibility
        assertEquals("legacy_plain_value", CryptoManager.decrypt("legacy_plain_value"))

        // Tampered ciphertext must fail authentication tag verification
        val tampered = enc1.dropLast(4) + "AAAA"
        assertEquals("", CryptoManager.decrypt(tampered))
    }

    @Test
    fun `pbkdf2 password hashing verifies correct password and rejects wrong password`() {
        val hash1 = CryptoManager.hashPassword("VaultPass#2026")
        val hash2 = CryptoManager.hashPassword("VaultPass#2026")

        assertTrue(CryptoManager.isPasswordHashed(hash1))
        assertFalse(hash1.contains("VaultPass#2026"))
        assertNotEquals("Salted hashes must differ", hash1, hash2)

        assertTrue(CryptoManager.verifyPassword("VaultPass#2026", hash1))
        assertFalse(CryptoManager.verifyPassword("WrongPass", hash1))
        assertFalse(CryptoManager.verifyPassword("", hash1))
    }

    @Test
    fun `backup passphrase encryption roundtrip and tamper rejection`() {
        val sampleJson = """{"appName":"DeskCraft","expenses":[{"name":"Rent","amount":25000}]}"""
        val encrypted = CryptoManager.encryptBackupWithPassphrase(sampleJson, "StrongPass99!")

        assertTrue(CryptoManager.isEncryptedBackup(encrypted))
        assertFalse(encrypted.contains("Rent"))

        val decrypted = CryptoManager.decryptBackupWithPassphrase(encrypted, "StrongPass99!")
        assertTrue(decrypted.isSuccess)
        assertEquals(sampleJson, decrypted.getOrNull())

        val wrongPass = CryptoManager.decryptBackupWithPassphrase(encrypted, "WrongPass99!")
        assertTrue(wrongPass.isFailure)
    }

    @Test
    fun `input sanitizer blocks script tags, enforces url allowlist, and parses voice digits`() {
        val dirty = "<script>alert('xss')</script>Rent Payment\u0000"
        assertEquals("alert('xss')Rent Payment", InputSanitizer.sanitizeText(dirty))
        assertEquals(0.0, InputSanitizer.sanitizeAmount(-500.0), 0.001)
        assertEquals(0.0, InputSanitizer.sanitizeAmount(Double.NaN), 0.001)

        val allowed = setOf("indianrailapi.com")
        assertTrue(InputSanitizer.isAllowedHttpsUrl("https://indianrailapi.com/api/v2/PNRCheck/apikey/demo/PNRNumber/2456789012/", allowed))
        assertFalse(InputSanitizer.isAllowedHttpsUrl("http://indianrailapi.com/api/v2/PNRCheck/", allowed))
        assertFalse(InputSanitizer.isAllowedHttpsUrl("https://evil.example.com/steal", allowed))
        assertFalse(InputSanitizer.isAllowedHttpsUrl("https://169.254.169.254/latest/meta-data/", allowed))

        assertEquals("2456789012", InputSanitizer.extractDigitsFromVoice("two four five six 7 8 nine zero one two"))
        assertEquals("15000", InputSanitizer.extractDigitsFromVoice("15,000"))
    }
}
