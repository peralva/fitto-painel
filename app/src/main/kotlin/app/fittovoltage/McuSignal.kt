package app.fittovoltage

/** Tipo do valor devolvido por um sinal do MCU. */
enum class SignalKind { FLAG, NUMBER, TEXT }

/**
 * Métodos de leitura sem argumentos de IMcuManager, com o código de chamada extraído da firmware.
 * Só entram métodos que consultam; nenhum altera o estado do MCU.
 */
enum class McuSignal(val code: Int, val label: String, val kind: SignalKind) {
    ACC_ON(35, "ACC (ignição)", SignalKind.FLAG),
    REVERSE_ON(33, "Marcha à ré", SignalKind.FLAG),
    BRAKE_ON(34, "Freio", SignalKind.FLAG),
    LIGHT_ON(36, "Luzes do carro", SignalKind.FLAG),
    BACKLIGHT_ON(37, "Luz de fundo da tela", SignalKind.FLAG),
    AUX_IN(38, "Entrada AUX", SignalKind.FLAG),
    POWER_LOST(39, "Perda de energia", SignalKind.FLAG),
    POWER_VOLTAGE(32, "Tensão da bateria", SignalKind.NUMBER),
    POWER_MODE(26, "Modo de energia (bruto)", SignalKind.NUMBER),
    POWER_SUPPLY(31, "Fonte de energia (bruto)", SignalKind.NUMBER),
    BOOT_REASON(27, "Motivo da partida (bruto)", SignalKind.NUMBER),
    BOOT_SOURCE(30, "Origem da partida", SignalKind.NUMBER),
    MEDIA_WORK_MODE(25, "Modo de mídia (bruto)", SignalKind.NUMBER),
    STEERING_WHEEL_STATUS(50, "Volante: estado (bruto)", SignalKind.NUMBER),
    MCU_VERSION(28, "Versão do MCU", SignalKind.TEXT),
    MCU_TYPE(29, "Tipo do MCU", SignalKind.TEXT),
    ;

    fun describeFlag(value: Boolean): String = if (value) "Sim" else "Não"

    fun describeNumber(value: Int): String = when (this) {
        POWER_VOLTAGE -> "${VoltageParser.format(VoltageParser.toVolts(value))} (bruto $value)"
        BOOT_SOURCE -> "${bootSourceName(value)} ($value)"
        else -> value.toString()
    }

    companion object {
        /** Nomes das constantes BOOT_SOURCE_* de android.mcu.IMcuManager. */
        fun bootSourceName(value: Int): String = when (value) {
            0 -> "ACC"
            1 -> "Botão de energia"
            2 -> "Porta"
            3 -> "Desbloqueio"
            4 -> "TBOX"
            5 -> "Sensor de impacto"
            else -> "Desconhecida"
        }
    }
}
