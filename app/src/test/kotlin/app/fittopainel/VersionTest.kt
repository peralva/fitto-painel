package app.fittopainel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionTest {

    @Test
    fun higherNumbersAreNewer() {
        assertTrue(Version.isNewer("2.0.1", "2.0.0"))
        assertTrue(Version.isNewer("2.10.0", "2.9.0"))
        assertTrue(Version.isNewer("v3.0.0", "2.9.9"))
        assertTrue(Version.isNewer("2.0.0.1", "2.0.0"))
    }

    @Test
    fun sameOrOlderVersionsAreNotNewer() {
        assertFalse(Version.isNewer("v2.0.0", "2.0.0"))
        assertFalse(Version.isNewer("2.0", "2.0.0"))
        assertFalse(Version.isNewer("1.3.0", "2.0.0"))
    }

    @Test
    fun unrecognizedFormatsAreNotNewer() {
        assertFalse(Version.isNewer("", "2.0.0"))
        assertFalse(Version.isNewer("3.0.0-beta", "2.0.0"))
        assertFalse(Version.isNewer("3.0.0", "desconhecida"))
        assertFalse(Version.isNewer("99999999999", "2.0.0"))
    }
}
