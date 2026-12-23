package app.fittopainel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BootReceiverTest {

    @Test
    fun bootAndAppUpdateStartTheOverlay() {
        assertTrue(BootReceiver.startsOverlay("android.intent.action.BOOT_COMPLETED"))
        assertTrue(BootReceiver.startsOverlay("android.intent.action.MY_PACKAGE_REPLACED"))
    }

    @Test
    fun otherActionsAreIgnored() {
        assertFalse(BootReceiver.startsOverlay("android.intent.action.PACKAGE_ADDED"))
        assertFalse(BootReceiver.startsOverlay(null))
    }
}
