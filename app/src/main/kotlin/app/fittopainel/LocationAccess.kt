package app.fittopainel

import android.os.Build

/** O que ainda falta para o GPS funcionar com os selos sobre outras telas. */
enum class LocationStep { REQUEST_PERMISSION, ALLOW_ALL_THE_TIME, NONE }

object LocationAccess {

    /**
     * A partir do Android 10 o acesso em segundo plano é uma permissão à parte: sem ela o serviço
     * iniciado junto com a multimídia não recebe posições.
     */
    fun nextStep(sdk: Int, locationGranted: Boolean, backgroundGranted: Boolean): LocationStep = when {
        !locationGranted -> LocationStep.REQUEST_PERMISSION
        sdk >= Build.VERSION_CODES.Q && !backgroundGranted -> LocationStep.ALLOW_ALL_THE_TIME
        else -> LocationStep.NONE
    }
}
