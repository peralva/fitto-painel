package app.fittovoltage

/** Chaves das preferências de cada selo. */
object PrefKeys {
    fun textSize(badge: BadgeId): String = badge.keyPrefix + "text_size_sp"

    fun enabled(badge: BadgeId): String = badge.keyPrefix + "enabled"

    fun x(badge: BadgeId): String = badge.keyPrefix + "x"

    fun y(badge: BadgeId): String = badge.keyPrefix + "y"
}
