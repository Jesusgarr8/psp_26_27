package Unidad2.EntregableU2.Ejercicio2Corregido;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Representa un hilo Avion que ejecuta obligatoriamente las 6 fases del aeropuerto.
 * Implementa Runnable para separar la lógica del avión del objeto Thread.
 */
public class Avion implements Runnable {
    // STATIC obligatorio: compartido por todos los aviones para generar códigos únicos SH-101, SH-102...
    private static final AtomicInteger contadorVuelos = new AtomicInteger(101);

    private static final int TIEMPO_ATERRIZAJE_MS = 1000;
    private static final int TIEMPO_DESPEGUE_MS = 1000;

    private final String codigoVuelo;
    private final TipoAvion tipo;
    private final EstadoCombustible combustible;
    private final int pasajeros;
    private final int tiempoPuertaMs;
    private final Aeropuerto aeropuerto;

    public Avion(Aeropuerto aeropuerto) {
        this.codigoVuelo = "SH-" + contadorVuelos.getAndIncrement();

        // Elegimos un tipo aleatorio entre REGIONAL, MEDIO y LARGO_RADIO
        TipoAvion[] tipos = TipoAvion.values();
        this.tipo = tipos[ThreadLocalRandom.current().nextInt(tipos.length)];

        // 20 % de probabilidad de llegar con COMBUSTIBLE_BAJO; 80 % NORMAL
        this.combustible = (ThreadLocalRandom.current().nextDouble() < 0.20)
                ? EstadoCombustible.COMBUSTIBLE_BAJO
                : EstadoCombustible.NORMAL;

        // Pasajeros y tiempo en puerta determinados por el tipo de avión
        this.pasajeros = this.tipo.generarPasajeros();
        this.tiempoPuertaMs = this.tipo.generarTiempoPuertaMs();
        this.aeropuerto = aeropuerto;
    }

    @Override
    public void run() {
        System.out.println("[LLEGADA] " + this + " entra en el espacio aéreo.");

        try {
            // =========================================================================
            // PASO 1: Reservar una PuertaEmbarque libre ANTES de pedir pista.
            // (Evita el deadlock por espera circular entre pistas llenas y puertas llenas).
            // =========================================================================
            PuertaEmbarque puerta = aeropuerto.solicitarPuerta(this);
            boolean puertaLiberada = false;

            try {
                // =====================================================================
                // PASO 2: Solicitar una Pista libre para ATERRIZAR (esAterrizaje = true).
                // Si el avión trae COMBUSTIBLE_BAJO, tendrá prioridad aquí.
                // =====================================================================
                Pista pistaAterrizaje = aeropuerto.solicitarPista(this, true);
                try {
                    // El aterrizaje dura 1 segundo (FUERA de synchronized para permitir usar la otra pista)
                    Thread.sleep(TIEMPO_ATERRIZAJE_MS);
                } finally {
                    // =================================================================
                    // PASO 3: Liberar la Pista al terminar el aterrizaje.
                    // =================================================================
                    aeropuerto.liberarPista(pistaAterrizaje, this, "aterrizaje");
                }

                // =====================================================================
                // PASO 4: Desembarcar y embarcar pasajeros en la PuertaEmbarque.
                // =====================================================================
                System.out.printf("[EMBARQUE] %s en %s (%d pasajeros, %.2fs)...%n",
                        this, puerta.getId(), pasajeros, tiempoPuertaMs / 1000.0);
                Thread.sleep(tiempoPuertaMs);

                // =====================================================================
                // PASO 5: Solicitar una Pista libre para DESPEGAR (esAterrizaje = false).
                // Aquí ya NO tiene prioridad aunque hubiese llegado con combustible bajo.
                // =====================================================================
                Pista pistaDespegue = aeropuerto.solicitarPista(this, false);
                try {
                    // =================================================================
                    // PASO 6 (parte A): Liberar la PuertaEmbarque AL INICIAR el despegue.
                    // =================================================================
                    aeropuerto.liberarPuerta(puerta, this);
                    puertaLiberada = true;

                    // El despegue dura 1 segundo (FUERA de synchronized)
                    Thread.sleep(TIEMPO_DESPEGUE_MS);
                } finally {
                    // =================================================================
                    // PASO 6 (parte B): Liberar la Pista AL TERMINAR el despegue.
                    // =================================================================
                    aeropuerto.liberarPista(pistaDespegue, this, "despegue");
                }

                System.out.println("[SALIDA] " + this + " ha despegado y abandona Sky Harbor.");

            } finally {
                // Seguridad: si el hilo fue interrumpido antes de despegar, liberamos la puerta igualmente
                if (!puertaLiberada) {
                    aeropuerto.liberarPuerta(puerta, this);
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public String getCodigoVuelo() {
        return codigoVuelo;
    }

    public TipoAvion getTipo() {
        return tipo;
    }

    public EstadoCombustible getCombustible() {
        return combustible;
    }

    public int getPasajeros() {
        return pasajeros;
    }

    @Override
    public String toString() {
        return codigoVuelo + " (" + tipo + ", " + combustible + ", " + pasajeros + " pax)";
    }
}
