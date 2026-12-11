package molde3;

/**
 * [ADAPTAR] Tipos de cliente con su tiempo de atención en puesto y tarifa/dato asociado.
 * Ejemplos: TipoVehiculo (Peaje), TipoAvion (Sky Harbor), TipoAveria (Taller)...
 */
public enum TipoVehiculoPool {
    MOTO(500, 2),
    COCHE(1000, 5),
    CAMION(2000, 10);

    private final int tiempoAtencionMs;
    private final int tarifa; // [ADAPTAR] Puede ser tarifa, pasajeros, etc.

    TipoVehiculoPool(int tiempoAtencionMs, int tarifa) {
        this.tiempoAtencionMs = tiempoAtencionMs;
        this.tarifa = tarifa;
    }

    public int getTiempoAtencionMs() {
        return tiempoAtencionMs;
    }

    public int getTarifa() {
        return tarifa;
    }
}
