package molde2;

/**
 * [ADAPTAR] Tipos de cliente con rango mínimo y máximo de consumo por operación.
 * Ejemplos: TipoVehiculo (MOTO, COCHE, FURGONETA), PerfilAlumno (100 Montaditos)...
 * Nota: El consumo máximo de cualquier tipo debe ser SIEMPRE <= capacidadMax del tanque.
 */
public enum TipoClienteTanque {
    MOTO(15, 25),
    COCHE(30, 50),
    FURGONETA(45, 60);

    private final int consumoMin;
    private final int consumoMax;

    TipoClienteTanque(int consumoMin, int consumoMax) {
        this.consumoMin = consumoMin;
        this.consumoMax = consumoMax;
    }

    public int getConsumoMin() {
        return consumoMin;
    }

    public int getConsumoMax() {
        return consumoMax;
    }
}
