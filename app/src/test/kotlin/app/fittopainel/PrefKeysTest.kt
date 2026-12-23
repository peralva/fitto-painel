package app.fittopainel

import org.junit.Assert.assertEquals
import org.junit.Test

class PrefKeysTest {

    @Test
    fun voltageUsesKeysWithoutPrefix() {
        assertEquals("text_size_sp", PrefKeys.textSize(BadgeId.VOLTAGE))
        assertEquals("x", PrefKeys.x(BadgeId.VOLTAGE))
        assertEquals("y", PrefKeys.y(BadgeId.VOLTAGE))
    }

    @Test
    fun otherBadgesUseTheirOwnPrefix() {
        assertEquals("speed_text_size_sp", PrefKeys.textSize(BadgeId.SPEED))
        assertEquals("acc_x", PrefKeys.x(BadgeId.ACC))
        assertEquals("reverse_y", PrefKeys.y(BadgeId.REVERSE))
        assertEquals("lights_enabled", PrefKeys.enabled(BadgeId.LIGHTS))
    }

    @Test
    fun enabledKeyIsPerBadge() {
        assertEquals("enabled", PrefKeys.enabled(BadgeId.VOLTAGE))
        assertEquals("speed_enabled", PrefKeys.enabled(BadgeId.SPEED))
    }

    @Test
    fun noKeyIsSharedBetweenBadges() {
        val keys = BadgeId.values().flatMap {
            listOf(PrefKeys.textSize(it), PrefKeys.x(it), PrefKeys.y(it), PrefKeys.enabled(it))
        }
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun badgesStartAtDifferentHeights() {
        val heights = BadgeId.values().map { it.defaultY }
        assertEquals(heights.size, heights.toSet().size)
    }

    @Test
    fun voltageStartsAtTheTop() {
        assertEquals(8, BadgeId.VOLTAGE.defaultY)
    }
}
