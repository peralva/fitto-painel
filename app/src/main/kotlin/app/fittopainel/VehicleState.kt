package app.fittopainel

/** ACC, ré e luzes informados pelo MCU; nulo quando a leitura falhou. */
data class VehicleState(val accOn: Boolean?, val reverseOn: Boolean?, val lightsOn: Boolean?) {

    /** O selo de ACC só aparece com o carro ligado; sem leitura, fica escondido. */
    val showAcc: Boolean get() = accOn == true

    /** O selo de ré só aparece com a ré engatada; sem leitura, fica escondido. */
    val showReverse: Boolean get() = reverseOn == true

    /** O selo das luzes só aparece com as luzes do carro ligadas; sem leitura, fica escondido. */
    val showLights: Boolean get() = lightsOn == true
}
