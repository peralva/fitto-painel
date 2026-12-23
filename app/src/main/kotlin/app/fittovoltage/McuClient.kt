package app.fittovoltage

import android.os.IBinder
import android.os.Parcel
import android.os.RemoteException
import java.io.IOException

/**
 * Cliente Binder do serviço im_mcu_service da multimídia Fitto (plataforma IMT).
 *
 * As classes android.mcu.* da firmware são marcadas como API oculta bloqueada, então não podem ser
 * usadas por reflexão. Em vez disso, as chamadas de IMcuManager são refeitas à mão (descritor e
 * códigos extraídos da firmware oficial NAG-09264). Só são usados métodos de leitura sem argumentos.
 */
class McuClient : McuTransport {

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

    /** Faz a chamada sem argumentos e entrega a resposta, já sem a exceção remota, a [parse]. */
    private fun <T> call(code: Int, parse: (Parcel) -> T): T {
        val remote = requireBinder()
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeInterfaceToken(DESCRIPTOR)
            if (!remote.transact(code, data, reply, 0)) {
                throw IOException("transact($code) recusado pelo serviço")
            }
            reply.readException()
            return parse(reply)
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

    @Throws(IOException::class)
    override fun readInt(code: Int): Int = call(code) { it.readInt() }

    @Throws(IOException::class)
    override fun readBoolean(code: Int): Boolean = call(code) { it.readInt() != 0 }

    @Throws(IOException::class)
    override fun readString(code: Int): String = call(code) { it.readString().orEmpty() }

    private companion object {
        const val SERVICE_NAME = "im_mcu_service"
        const val DESCRIPTOR = "android.mcu.IMcuManager"
    }
}
