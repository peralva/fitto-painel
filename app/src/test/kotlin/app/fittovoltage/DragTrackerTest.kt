package app.fittovoltage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DragTrackerTest {

    private fun trackerAt(windowX: Int, windowY: Int, rawX: Float, rawY: Float): DragTracker {
        val tracker = DragTracker(SLOP)
        tracker.onDown(windowX, windowY, rawX, rawY)
        return tracker
    }

    @Test
    fun smallMovementWithinSlopDoesNotMoveTheWindow() {
        val tracker = trackerAt(100, 50, 400f, 300f)

        assertNull(tracker.onMove(405f, 304f))
        assertFalse(tracker.isDragging)
    }

    @Test
    fun movementBeyondSlopMovesByTheTotalDisplacement() {
        val tracker = trackerAt(100, 50, 400f, 300f)

        assertEquals(Position(130, 40), tracker.onMove(430f, 290f))
        assertTrue(tracker.isDragging)
    }

    @Test
    fun positionDependsOnlyOnTheTotalDisplacementFromTheTouchDown() {
        val tracker = trackerAt(100, 50, 400f, 300f)

        tracker.onMove(450f, 300f)

        assertEquals(Position(200, 50), tracker.onMove(500f, 300f))
        assertEquals(Position(150, 50), tracker.onMove(450f, 300f))
    }

    @Test
    fun onceDraggingStartsSmallMovesKeepFollowingTheFinger() {
        val tracker = trackerAt(0, 0, 0f, 0f)

        tracker.onMove(50f, 0f)

        assertEquals(Position(51, 0), tracker.onMove(51f, 0f))
    }

    @Test
    fun returningToTheStartAfterDraggingPutsTheWindowBackWhereItWas() {
        val tracker = trackerAt(100, 50, 400f, 300f)

        tracker.onMove(600f, 500f)

        assertEquals(Position(100, 50), tracker.onMove(400f, 300f))
    }

    @Test
    fun onDownStartsAFreshGestureFromTheCurrentWindowPosition() {
        val tracker = trackerAt(100, 50, 400f, 300f)
        tracker.onMove(600f, 500f)
        tracker.onUp()

        tracker.onDown(300, 250, 10f, 10f)

        assertFalse(tracker.isDragging)
        assertNull(tracker.onMove(12f, 10f))
        assertEquals(Position(350, 250), tracker.onMove(60f, 10f))
    }

    @Test
    fun onUpEndsTheDrag() {
        val tracker = trackerAt(0, 0, 0f, 0f)
        tracker.onMove(100f, 0f)

        tracker.onUp()

        assertFalse(tracker.isDragging)
    }

    @Test
    fun movementExactlyAtTheSlopIsStillATap() {
        val tracker = trackerAt(0, 0, 0f, 0f)

        assertNull(tracker.onMove(SLOP.toFloat(), 0f))
    }

    private companion object {
        const val SLOP = 8
    }
}
