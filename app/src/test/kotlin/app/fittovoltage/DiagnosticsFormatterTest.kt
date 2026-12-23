package app.fittovoltage

import org.junit.Assert.assertEquals
import org.junit.Test

class DiagnosticsFormatterTest {

    private val ok = SignalReading.success(McuSignal.ACC_ON, "Sim")
    private val failed = SignalReading.failure(McuSignal.REVERSE_ON, "falha")

    @Test
    fun formatsOneLinePerSignal() {
        assertEquals("ACC (ignição): Sim", DiagnosticsFormatter.format(listOf(ok)))
    }

    @Test
    fun failedSignalShowsTheError() {
        assertEquals("Marcha à ré: sem leitura (falha)", DiagnosticsFormatter.format(listOf(failed)))
    }

    @Test
    fun linesAreSeparatedByNewline() {
        assertEquals(
            "ACC (ignição): Sim\nMarcha à ré: sem leitura (falha)",
            DiagnosticsFormatter.format(listOf(ok, failed)),
        )
    }

    @Test
    fun emptyListFormatsToEmptyText() {
        assertEquals("", DiagnosticsFormatter.format(emptyList()))
    }

    @Test
    fun summaryWhenEverythingWasRead() {
        assertEquals("Sinais lidos: 1 de 1", DiagnosticsFormatter.summary(listOf(ok)))
    }

    @Test
    fun summaryCountsFailures() {
        assertEquals("Sinais lidos: 1 de 2", DiagnosticsFormatter.summary(listOf(ok, failed)))
    }

    @Test
    fun summaryOfNothingIsZeroOfZero() {
        assertEquals("Sinais lidos: 0 de 0", DiagnosticsFormatter.summary(emptyList()))
    }
}
