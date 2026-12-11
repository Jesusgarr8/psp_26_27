package Unidad2.EntregableU2.Ejercicio2Corregido;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Define los 3 tipos de avión según el enunciado, encapsulando sus rangos
 * de pasajeros y tiempos de estancia en puerta (en milisegundos).
 */
public enum TipoAvion {
    REGIONAL(50, 90, 2000, 3000),
    MEDIO(120, 200, 3000, 4000),
    LARGO_RADIO(250, 400, 5000, 6000);

    private final int minPasajeros;
    private final int maxPasajeros;
    private final int minTiempoPuertaMs;
    private final int maxTiempoPuertaMs;

    TipoAvion(int minPasajeros, int maxPasajeros, int minTiempoPuertaMs, int maxTiempoPuertaMs) {
        this.minPasajeros = minPasajeros;
        this.maxPasajeros = maxPasajeros;
        this.minTiempoPuertaMs = minTiempoPuertaMs;
        this.maxTiempoPuertaMs = maxTiempoPuertaMs;
    }

    /**
     * Genera un número aleatorio de pasajeros dentro del rango [min, max] ambos inclusive.
     */
    public int generarPasajeros() {
        return ThreadLocalRandom.current().nextInt(minPasajeros, maxPasajeros + 1);
    }

    /**
     * Genera un tiempo aleatorio de embarque/desembarque en milisegundos [min, max] inclusive.
     */
    public int generarTiempoPuertaMs() {
        return ThreadLocalRandom.current().nextInt(minTiempoPuertaMs, maxTiempoPuertaMs + 1);
    }
}