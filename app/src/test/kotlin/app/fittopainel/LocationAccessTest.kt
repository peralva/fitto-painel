package app.fittopainel

import org.junit.Assert.assertEquals
import org.junit.Test

class LocationAccessTest {

    @Test
    fun asksForThePermissionFirst() {
        assertEquals(LocationStep.REQUEST_PERMISSION, LocationAccess.nextStep(30, false, false))
        assertEquals(LocationStep.REQUEST_PERMISSION, LocationAccess.nextStep(26, false, false))
    }

    @Test
    fun asksForAllTheTimeWhenOnlyWhileInUse() {
        assertEquals(LocationStep.ALLOW_ALL_THE_TIME, LocationAccess.nextStep(29, true, false))
        assertEquals(LocationStep.ALLOW_ALL_THE_TIME, LocationAccess.nextStep(30, true, false))
    }

    @Test
    fun needsNothingWhenAlreadyAllowedAllTheTime() {
        assertEquals(LocationStep.NONE, LocationAccess.nextStep(30, true, true))
    }

    @Test
    fun olderAndroidHasNoSeparateBackgroundPermission() {
        assertEquals(LocationStep.NONE, LocationAccess.nextStep(28, true, false))
    }
}
