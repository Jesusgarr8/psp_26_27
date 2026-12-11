package molde2;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * [ADAPTAR] Hilo Cliente finito que realiza N consumos y finaliza.
 * Ejemplos: Vehiculo (Petromax), Alumno (100 Montaditos), Estudiante...
 */
public class ClienteTanque implements Runnable {

    private final int id;
    private final TipoClienteTanque tipo;
    private final int numOperaciones;
    private final int tiempoBaseMs; // Usado si el enunciado pide espera progresiva (Opción B)
    private final TanqueMonitor tanque;

    // Estadísticas individuales
    private final AtomicInteger cantidadTotalConsumida = new AtomicInteger(0);
    private final AtomicInteger operacionesCompletadas = new AtomicInteger(0);
    private final AtomicLong tiempoTotalMs = new AtomicLong(0);

    public ClienteTanque(int id, TipoClienteTanque tipo, int numOperaciones, int tiempoBaseMs, TanqueMonitor tanque) {
        this.id = id;
        this.tipo = tipo;
        this.numOperaciones = numOperaciones;
        this.tiempoBaseMs = tiempoBaseMs;
        this.tanque = tanque;
    }

    @Override
    public void run() {
        long inicioGlobal = System.currentTimeMillis();
        String nombreCliente = tipo + "-" + id;

        try {
            for (int i = 1; i <= numOperaciones; i++) {
                // [ADAPTAR] Tiempo de espera entre operaciones (SIEMPRE FUERA de synchronized):
                // - Opción A (aleatorio 1 - 3 segundos):
                int espera = ThreadLocalRandom.current().nextInt(1000, 3001);
                // - Opción B (progresivo tipo 100 Montaditos): int espera = tiempoBaseMs * i;
                Thread.sleep(espera);

                // [ADAPTAR] Cantidad a consumir:
                // - Aleatoria según rango del enum (inclusive):
                int cantidad = ThreadLocalRandom.current().nextInt(tipo.getConsumoMin(), tipo.getConsumoMax() + 1);
                // - Si es fija (ej. 1 botellín), sustituir por: int cantidad = 1;

                tanque.consumir(cantidad, nombreCliente);

                cantidadTotalConsumida.addAndGet(cantidad);
                operacionesCompletadas.incrementAndGet();

                long parcial = System.currentTimeMillis() - inicioGlobal;
                System.out.println("   -> [" + nombreCliente + "] Operación " + i + "/" + numOperaciones
                        + " completada (Tiempo acumulado: " + parcial + " ms)");
            }

            tiempoTotalMs.set(System.currentTimeMillis() - inicioGlobal);
            System.out.println("*** [" + nombreCliente + "] TERMINADO en " + tiempoTotalMs.get() + " ms ***");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public TipoClienteTanque getTipo() {
        return tipo;
    }

    public int getCantidadTotalConsumida() {
        return cantidadTotalConsumida.get();
    }

    public int getOperacionesCompletadas() {
        return operacionesCompletadas.get();
    }

    public long getTiempoTotalMs() {
        return tiempoTotalMs.get();
    }

    public String getResumen() {
        return tipo + "-" + id + " -> Operaciones: " + operacionesCompletadas.get()
                + " | Total consumido: " + cantidadTotalConsumida.get()
                + " | Tiempo total: " + tiempoTotalMs.get() + " ms";
    }
}
