package app.fittovoltage

/** Consulta a fonte de tensão periodicamente e entrega cada leitura na thread principal. */
class VoltagePoller(
    source: RawVoltageSource,
    listener: (Reading) -> Unit,
) : Poller<Reading>({ Reading.read(source) }, listener)
