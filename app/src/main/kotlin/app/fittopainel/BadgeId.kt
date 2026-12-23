package app.fittopainel

/**
 * Os selos flutuantes. Cada um tem tamanho e posição próprios.
 *
 * [keyPrefix] separa as preferências de cada selo. O selo da tensão usa prefixo vazio, herança de
 * quando ele era o único selo.
 */
enum class BadgeId(val keyPrefix: String, val defaultY: Int, val title: String) {
    VOLTAGE("", 8, "Tensão"),
    SPEED("speed_", 80, "Velocidade"),
    ACC("acc_", 152, "ACC (com o carro ligado)"),
    REVERSE("reverse_", 224, "Ré (com a ré engatada)"),
    LIGHTS("lights_", 296, "Luzes (com as luzes ligadas)"),
}
