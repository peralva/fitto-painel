package app.fittovoltage

/** ACC e ré informados pelo MCU; nulo quando a leitura falhou. */
data class VehicleState(val accOn: Boolean?, val reverseOn: Boolean?) {

    /** O selo de ACC só aparece com o carro ligado; sem leitura, fica escondido. */
    val showAcc: Boolean get() = accOn == true

    /** O selo de ré só aparece com a ré engatada; sem leitura, fica escondido. */
    val showReverse: Boolean get() = reverseOn == true
}
