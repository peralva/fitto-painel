package app.fittopainel

import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateScheduleTest {

    @Test
    fun successWaitsTheNormalInterval() {
        assertEquals(UpdateSchedule.SUCCESS_DELAY_MS, UpdateSchedule.nextDelayMs(0))
    }

    @Test
    fun failuresDoubleTheWaitUpToTheLimit() {
        assertEquals(60_000L, UpdateSchedule.nextDelayMs(1))
        assertEquals(120_000L, UpdateSchedule.nextDelayMs(2))
        assertEquals(30 * 60_000L, UpdateSchedule.nextDelayMs(6))
        assertEquals(30 * 60_000L, UpdateSchedule.nextDelayMs(Int.MAX_VALUE))
    }
}
