package app.fittovoltage;

import android.os.IBinder;
import android.os.Parcel;
import android.os.RemoteException;

import java.io.IOException;
import java.lang.reflect.Method;

/**
 * Lê a tensão de alimentação medida pelo MCU da multimídia Fitto (plataforma IMT).
 *
 * As classes android.mcu.* da firmware são marcadas como API oculta bloqueada, então não podem ser
 * usadas por reflexão. Em vez disso, a chamada Binder de IMcuManager.getPowerVoltage() é refeita
 * à mão (descritor e código extraídos da firmware oficial NAG-09264).
 */
public final class McuVoltageSource implements RawVoltageSource {

    static final String SERVICE_NAME = "im_mcu_service";
    static final String DESCRIPTOR = "android.mcu.IMcuManager";
    static final int TRANSACTION_GET_POWER_VOLTAGE = 32;

    private IBinder binder;

    private static IBinder lookupService() throws IOException {
        try {
            Class<?> serviceManager = Class.forName("android.os.ServiceManager");
            Method getService = serviceManager.getMethod("getService", String.class);
            // O retorno de Method.invoke é Object; Class.cast evita um cast explícito.
            return IBinder.class.cast(getService.invoke(null, SERVICE_NAME));
        } catch (ReflectiveOperationException | LinkageError e) {
            throw new IOException("ServiceManager inacessível: " + e, e);
        }
    }

    private IBinder requireBinder() throws IOException {
        if (binder == null || !binder.isBinderAlive()) {
            binder = lookupService();
        }
        if (binder == null) {
            throw new IOException("Serviço " + SERVICE_NAME + " não encontrado");
        }
        return binder;
    }

    @Override
    public int readRaw() throws IOException {
        IBinder remote = requireBinder();
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(DESCRIPTOR);
            if (!remote.transact(TRANSACTION_GET_POWER_VOLTAGE, data, reply, 0)) {
                throw new IOException("transact(getPowerVoltage) recusado pelo serviço");
            }
            reply.readException();
            return reply.readInt();
        } catch (RemoteException | SecurityException e) {
            binder = null;
            throw new IOException("Falha ao consultar o MCU: " + e, e);
        } finally {
            reply.recycle();
            data.recycle();
        }
    }
}
