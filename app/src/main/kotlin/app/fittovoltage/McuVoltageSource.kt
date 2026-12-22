package app.fittovoltage

import android.os.IBinder
import android.os.Parcel
import android.os.RemoteException
import java.io.IOException

/**
 * Lê a tensão de alimentação medida pelo MCU da multimídia Fitto (plataforma IMT).
 *
 * As classes android.mcu.* da firmware são marcadas como API oculta bloqueada, então não podem ser
 * usadas por reflexão. Em vez disso, a chamada Binder de IMcuManager.getPowerVoltage() é refeita
 * à mão (descritor e código extraídos da firmware oficial NAG-09264).
 */
class McuVoltageSource : RawVoltageSource {

    private var binder: IBinder? = null

    private fun lookupService(): IBinder? {
        try {
            val serviceManager = Class.forName("android.os.ServiceManager")
            val getService = serviceManager.getMethod("getService", String::class.java)
            // O retorno de Method.invoke é Any?; Class.cast evita um cast explícito.
            return IBinder::class.java.cast(getService.invoke(null, SERVICE_NAME))
        } catch (e: ReflectiveOperationException) {
            throw IOException("ServiceManager inacessível: $e", e)
        } catch (e: LinkageError) {
            throw IOException("ServiceManager inacessível: $e", e)
        }
    }

    private fun requireBinder(): IBinder {
        val current = binder
        if (current != null && current.isBinderAlive) {
            return current
        }
        val found = lookupService() ?: throw IOException("Serviço $SERVICE_NAME não encontrado")
        binder = found
        return found
    }

    @Throws(IOException::class)
    override fun readRaw(): Int {
        val remote = requireBinder()
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeInterfaceToken(DESCRIPTOR)
            if (!remote.transact(TRANSACTION_GET_POWER_VOLTAGE, data, reply, 0)) {
                throw IOException("transact(getPowerVoltage) recusado pelo serviço")
            }
            reply.readException()
            return reply.readInt()
        } catch (e: RemoteException) {
            binder = null
            throw IOException("Falha ao consultar o MCU: $e", e)
        } catch (e: SecurityException) {
            binder = null
            throw IOException("Falha ao consultar o MCU: $e", e)
        } finally {
            reply.recycle()
            data.recycle()
        }
    }

    private companion object {
        const val SERVICE_NAME = "im_mcu_service"
        const val DESCRIPTOR = "android.mcu.IMcuManager"
        const val TRANSACTION_GET_POWER_VOLTAGE = 32
    }
}
