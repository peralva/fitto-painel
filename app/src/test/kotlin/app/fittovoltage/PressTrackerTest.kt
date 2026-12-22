package app.fittovoltage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PressTrackerTest {

    private fun pressed(): PressTracker {
        val tracker = PressTracker()
        tracker.onDown()
        return tracker
    }

    @Test
    fun releasingWithoutMovingBeforeTheTimeoutIsATap() {
        val tracker = pressed()

        assertEquals(PressResult.TAP, tracker.onUp())
    }

    @Test
    fun holdingUntilTheTimeoutFiresTheLongPressOnce() {
        val tracker = pressed()

        assertTrue(tracker.onLongPressTimeout())
        assertFalse(tracker.onLongPressTimeout())
    }

    @Test
    fun releasingAfterALongPressIsNotATap() {
        val tracker = pressed()
        tracker.onLongPressTimeout()

        assertEquals(PressResult.NONE, tracker.onUp())
    }

    @Test
    fun draggingPreventsTheLongPress() {
        val tracker = pressed()
        tracker.onMoveBeyondSlop()

        assertFalse(tracker.onLongPressTimeout())
    }

    @Test
    fun releasingAfterDraggingIsNotATap() {
        val tracker = pressed()
        tracker.onMoveBeyondSlop()

        assertEquals(PressResult.NONE, tracker.onUp())
    }

    @Test
    fun timeoutAfterReleaseDoesNotFire() {
        val tracker = pressed()
        tracker.onUp()

        assertFalse(tracker.onLongPressTimeout())
    }

    @Test
    fun timeoutAfterCancelDoesNotFire() {
        val tracker = pressed()
        tracker.onCancel()

        assertFalse(tracker.onLongPressTimeout())
    }

    @Test
    fun cancelledGestureIsNotATap() {
        val tracker = pressed()
        tracker.onCancel()

        assertEquals(PressResult.NONE, tracker.onUp())
    }

    @Test
    fun releaseWithoutPressIsNothing() {
        assertEquals(PressResult.NONE, PressTracker().onUp())
    }

    @Test
    fun aNewPressStartsFreshAfterADragAndALongPress() {
        val tracker = pressed()
        tracker.onMoveBeyondSlop()
        tracker.onUp()
        tracker.onDown()
        tracker.onLongPressTimeout()
        tracker.onUp()

        tracker.onDown()

        assertEquals(PressResult.TAP, tracker.onUp())
    }

    @Test
    fun longPressTakesOneSecond() {
        assertEquals(1000L, PressTracker.LONG_PRESS_MS)
    }
}
