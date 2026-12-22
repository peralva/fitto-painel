package app.fittovoltage;

import java.io.IOException;

/** Origem do valor bruto de tensão (na prática, o serviço do MCU; nos testes, um falso). */
public interface RawVoltageSource {

    int readRaw() throws IOException;
}
