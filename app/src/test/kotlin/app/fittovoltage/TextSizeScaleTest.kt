package app.fittovoltage

import org.junit.Assert.assertEquals
import org.junit.Test

class TextSizeScaleTest {

    @Test
    fun increaseAddsOneStep() {
        assertEquals(20, TextSizeScale.increase(18))
    }

    @Test
    fun decreaseRemovesOneStep() {
        assertEquals(16, TextSizeScale.decrease(18))
    }

    @Test
    fun increaseStopsAtMaximum() {
        assertEquals(TextSizeScale.MAX_SP, TextSizeScale.increase(TextSizeScale.MAX_SP))
        assertEquals(TextSizeScale.MAX_SP, TextSizeScale.increase(TextSizeScale.MAX_SP - 1))
    }

    @Test
    fun decreaseStopsAtMinimum() {
        assertEquals(TextSizeScale.MIN_SP, TextSizeScale.decrease(TextSizeScale.MIN_SP))
        assertEquals(TextSizeScale.MIN_SP, TextSizeScale.decrease(TextSizeScale.MIN_SP + 1))
    }

    @Test
    fun clampBringsOutOfRangeValuesIntoRange() {
        assertEquals(TextSizeScale.MIN_SP, TextSizeScale.clamp(-5))
        assertEquals(TextSizeScale.MAX_SP, TextSizeScale.clamp(500))
        assertEquals(30, TextSizeScale.clamp(30))
    }

    @Test
    fun stepsFromOutOfRangeValueStartFromTheLimit() {
        assertEquals(TextSizeScale.MAX_SP, TextSizeScale.increase(500))
        assertEquals(TextSizeScale.MIN_SP + TextSizeScale.STEP_SP, TextSizeScale.increase(-5))
        assertEquals(TextSizeScale.MAX_SP - TextSizeScale.STEP_SP, TextSizeScale.decrease(500))
    }
}
