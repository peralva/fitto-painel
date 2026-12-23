package app.fittovoltage

import java.util.Locale

/** Converte e descreve a velocidade recebida do GPS. */
object GpsSpeedFormatter {

    private const val LABEL = "Velocidade (GPS)"

    /** Abaixo disso o GPS parado costuma oscilar, então a velocidade é mostrada como zero. */
    private const val NOISE_FLOOR_KMH = 2.0

    fun toKmh(metersPerSecond: Float): Double = metersPerSecond * 3.6

    private fun formatSpeed(metersPerSecond: Float): String {
        val kmh = toKmh(metersPerSecond)
        val shown = if (kmh < NOISE_FLOOR_KMH) 0.0 else kmh
        return String.format(Locale.ROOT, "%.0f km/h", shown)
    }

    /** Texto curto para o selo: a velocidade, ou "-- km/h" enquanto não há leitura. */
    fun badgeText(status: GpsStatus, metersPerSecond: Float?): String =
        if (status == GpsStatus.OK && metersPerSecond != null) formatSpeed(metersPerSecond) else "-- km/h"

    fun describe(status: GpsStatus, metersPerSecond: Float?): String {
        val text = when (status) {
            GpsStatus.NO_PERMISSION -> "permissão de localização não concedida"
            GpsStatus.GPS_OFF -> "GPS desligado"
            GpsStatus.WAITING_FIX -> "aguardando sinal de satélite"
            GpsStatus.NO_SPEED -> "sinal sem velocidade"
            GpsStatus.OK -> if (metersPerSecond == null) "sinal sem velocidade" else formatSpeed(metersPerSecond)
        }
        return "$LABEL: $text"
    }
}
