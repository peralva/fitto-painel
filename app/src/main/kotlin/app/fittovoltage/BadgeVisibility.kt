package app.fittovoltage

/** Decide se um selo deve aparecer: precisa estar ativado e, para ACC e ré, a condição do carro. */
object BadgeVisibility {

    fun isVisible(badge: BadgeId, enabled: Boolean, state: VehicleState): Boolean {
        if (!enabled) {
            return false
        }
        return when (badge) {
            BadgeId.VOLTAGE -> true
            BadgeId.SPEED -> true
            BadgeId.ACC -> state.showAcc
            BadgeId.REVERSE -> state.showReverse
        }
    }
}
