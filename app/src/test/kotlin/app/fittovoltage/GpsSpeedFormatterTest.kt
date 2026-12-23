package app.fittovoltage

import org.junit.Assert.assertEquals
import org.junit.Test

class GpsSpeedFormatterTest {

    @Test
    fun convertsMetersPerSecondToKmh() {
        assertEquals(36.0, GpsSpeedFormatter.toKmh(10f), 0.001)
    }

    @Test
    fun showsRoundedSpeed() {
        assertEquals("Velocidade (GPS): 54 km/h", GpsSpeedFormatter.describe(GpsStatus.OK, 15f))
    }

    @Test
    fun roundsToNearestKmh() {
        // 13,9 m/s = 50,04 km/h
        assertEquals("Velocidade (GPS): 50 km/h", GpsSpeedFormatter.describe(GpsStatus.OK, 13.9f))
    }

    @Test
    fun noiseBelowTwoKmhIsShownAsZero() {
        assertEquals("Velocidade (GPS): 0 km/h", GpsSpeedFormatter.describe(GpsStatus.OK, 0.4f))
    }

    @Test
    fun exactlyZeroIsZero() {
        assertEquals("Velocidade (GPS): 0 km/h", GpsSpeedFormatter.describe(GpsStatus.OK, 0f))
    }

    @Test
    fun justAboveTheNoiseFloorIsShown() {
        // 0,6 m/s = 2,16 km/h
        assertEquals("Velocidade (GPS): 2 km/h", GpsSpeedFormatter.describe(GpsStatus.OK, 0.6f))
    }

    @Test
    fun okWithoutSpeedSaysSo() {
        assertEquals("Velocidade (GPS): sinal sem velocidade", GpsSpeedFormatter.describe(GpsStatus.OK, null))
    }

    @Test
    fun describesEachStatusWithoutSpeed() {
        assertEquals(
            "Velocidade (GPS): permissão de localização não concedida",
            GpsSpeedFormatter.describe(GpsStatus.NO_PERMISSION, null),
        )
        assertEquals("Velocidade (GPS): GPS desligado", GpsSpeedFormatter.describe(GpsStatus.GPS_OFF, null))
        assertEquals(
            "Velocidade (GPS): aguardando sinal de satélite",
            GpsSpeedFormatter.describe(GpsStatus.WAITING_FIX, null),
        )
        assertEquals(
            "Velocidade (GPS): sinal sem velocidade",
            GpsSpeedFormatter.describe(GpsStatus.NO_SPEED, null),
        )
    }

    @Test
    fun badgeShowsOnlyTheSpeed() {
        assertEquals("54 km/h", GpsSpeedFormatter.badgeText(GpsStatus.OK, 15f))
    }

    @Test
    fun badgeShowsZeroWhenStopped() {
        assertEquals("0 km/h", GpsSpeedFormatter.badgeText(GpsStatus.OK, 0.2f))
    }

    @Test
    fun badgeShowsPlaceholderWithoutSpeed() {
        assertEquals("-- km/h", GpsSpeedFormatter.badgeText(GpsStatus.OK, null))
        assertEquals("-- km/h", GpsSpeedFormatter.badgeText(GpsStatus.WAITING_FIX, null))
        assertEquals("-- km/h", GpsSpeedFormatter.badgeText(GpsStatus.NO_PERMISSION, null))
        assertEquals("-- km/h", GpsSpeedFormatter.badgeText(GpsStatus.GPS_OFF, null))
    }

    @Test
    fun badgeIgnoresSpeedWhenStatusIsNotOk() {
        assertEquals("-- km/h", GpsSpeedFormatter.badgeText(GpsStatus.GPS_OFF, 20f))
    }

    @Test
    fun speedIsIgnoredWhenStatusIsNotOk() {
        assertEquals(
            "Velocidade (GPS): GPS desligado",
            GpsSpeedFormatter.describe(GpsStatus.GPS_OFF, 20f),
        )
    }
}
