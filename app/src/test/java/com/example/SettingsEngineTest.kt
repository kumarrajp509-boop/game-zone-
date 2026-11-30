package com.example

import com.example.settings.model.AgeCalculator
import com.example.settings.model.UpdateSecurityValidator
import com.example.settings.model.UserProfileData
import com.example.settings.model.formatStorageSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class SettingsEngineTest {

    private fun cal(year: Int, month1Based: Int, day: Int): Calendar = Calendar.getInstance().apply {
        set(year, month1Based - 1, day, 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }

    @Test
    fun ageCalculator_computesExactCalendarAgeBeforeAndAfterBirthday() {
        val ref = cal(2026, 6, 15)
        assertEquals(26, AgeCalculator.calculateAge(2000, 6, 15, ref))
        assertEquals(25, AgeCalculator.calculateAge(2000, 6, 16, ref))
        assertEquals(26, AgeCalculator.calculateAge(2000, 1, 1, ref))
        assertEquals(25, AgeCalculator.calculateAge(2000, 12, 31, ref))
    }

    @Test
    fun ageCalculator_handlesLeapDaysAndRejectsInvalidDates() {
        assertEquals(29, AgeCalculator.daysInMonth(2000, 2))
        assertEquals(28, AgeCalculator.daysInMonth(2021, 2))

        assertEquals(26, AgeCalculator.calculateAge(2000, 2, 29, cal(2026, 3, 1)))
        assertEquals(25, AgeCalculator.calculateAge(2000, 2, 29, cal(2026, 2, 28)))

        // 2021 is not a leap year
        assertNull(AgeCalculator.calculateAge(2021, 2, 29, cal(2026, 6, 15)))

        // Out-of-range month/day or future DOB
        assertNull(AgeCalculator.calculateAge(2028, 1, 1, cal(2026, 6, 15)))
        assertNull(AgeCalculator.calculateAge(2000, 13, 1, cal(2026, 6, 15)))
        assertNull(AgeCalculator.calculateAge(0, 0, 0, cal(2026, 6, 15)))
    }

    @Test
    fun userProfileData_formatsDobCleanly() {
        val unset = UserProfileData()
        assertEquals("Not set", unset.formattedDob)
        assertNull(unset.calculatedAge)

        val set = UserProfileData(dobYear = 1998, dobMonth = 4, dobDay = 7)
        assertEquals("1998-04-07", set.formattedDob)
    }

    @Test
    fun updateSecurityValidator_enforcesPublicHttpsAndBlocksPrivateAddresses() {
        assertTrue(UpdateSecurityValidator.isValidSecureHttpsUrl("https://updates.gamezone.example/releases/latest.json"))
        assertTrue(UpdateSecurityValidator.isValidSecureHttpsUrl("https://cdn.example.org/app-v2.apk"))

        // Reject cleartext HTTP and unsafe schemes
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl("http://updates.gamezone.example/latest.json"))
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl("javascript:alert(1)"))
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl("file:///etc/passwd"))
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl(""))

        // Reject loopback, private LAN, and cloud metadata endpoints
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl("https://localhost/update.json"))
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl("https://127.0.0.1/update.json"))
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl("https://10.0.0.5/update.json"))
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl("https://192.168.1.10/update.json"))
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl("https://172.16.4.2/update.json"))
        assertFalse(UpdateSecurityValidator.isValidSecureHttpsUrl("https://169.254.169.254/latest/meta-data"))
    }

    @Test
    fun updateSecurityValidator_validatesSha256AndSaltedPinHashing() {
        val validSha = "a".repeat(64)
        assertTrue(UpdateSecurityValidator.isValidSha256Hex(validSha))
        assertFalse(UpdateSecurityValidator.isValidSha256Hex("a".repeat(63)))
        assertFalse(UpdateSecurityValidator.isValidSha256Hex("z".repeat(64)))

        val salt = "0123456789abcdef0123456789abcdef"
        val hash1 = UpdateSecurityValidator.hashPinWithSalt("4829", salt)
        val hash2 = UpdateSecurityValidator.hashPinWithSalt("4829", salt)
        val wrongHash = UpdateSecurityValidator.hashPinWithSalt("4820", salt)

        assertEquals(64, hash1.length)
        assertTrue(UpdateSecurityValidator.constantTimeEquals(hash1, hash2))
        assertFalse(UpdateSecurityValidator.constantTimeEquals(hash1, wrongHash))
        assertNotEquals("4829", hash1)
    }

    @Test
    fun formatStorageSize_scalesReadableUnits() {
        assertEquals("0 B", formatStorageSize(0L))
        assertEquals("512 B", formatStorageSize(512L))
        assertEquals("2.0 KB", formatStorageSize(2048L))
        assertEquals("1.50 MB", formatStorageSize((1.5 * 1024 * 1024).toLong()))
        assertEquals("1.00 GB", formatStorageSize(1024L * 1024L * 1024L))
    }
}
