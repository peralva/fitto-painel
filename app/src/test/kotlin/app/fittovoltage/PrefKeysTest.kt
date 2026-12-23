package app.fittovoltage

import org.junit.Assert.assertEquals
import org.junit.Test

class PrefKeysTest {

    @Test
    fun voltageKeepsTheKeysOfEarlierVersions() {
        assertEquals("text_size_sp", PrefKeys.textSize(BadgeId.VOLTAGE))
        assertEquals("x", PrefKeys.x(BadgeId.VOLTAGE))
        assertEquals("y", PrefKeys.y(BadgeId.VOLTAGE))
    }

    @Test
    fun otherBadgesUseTheirOwnPrefix() {
        assertEquals("speed_text_size_sp", PrefKeys.textSize(BadgeId.SPEED))
        assertEquals("acc_x", PrefKeys.x(BadgeId.ACC))
        assertEquals("reverse_y", PrefKeys.y(BadgeId.REVERSE))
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
    fun voltageStartsAtTheSameHeightAsBefore() {
        assertEquals(8, BadgeId.VOLTAGE.defaultY)
    }
}
