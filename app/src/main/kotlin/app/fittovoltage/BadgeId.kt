package app.fittovoltage

/**
 * Os selos flutuantes. Cada um tem tamanho e posição próprios.
 *
 * [keyPrefix] separa as preferências de cada selo. O selo da tensão usa prefixo vazio para manter
 * as chaves das versões anteriores e preservar o tamanho e a posição já salvos.
 */
enum class BadgeId(val keyPrefix: String, val defaultY: Int) {
    VOLTAGE("", 8),
    SPEED("speed_", 80),
    ACC("acc_", 152),
    REVERSE("reverse_", 224),
}
