package Unidad2.EntregableU2.Ejercicio2Corregido;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Clase principal del Aeropuerto "Sky Harbor".
 * Lanza los 12 aviones de forma escalonada (0.5 - 1.5 s), espera a que todos
 * completen su ciclo mediante join() e imprime el resumen final de estadísticas.
 */
public class Main {

    public static void main(String[] args) {
        final int NUM_PISTAS = 2;
        final int NUM_PUERTAS = 4;
        final int NUM_AVIONES = 12;

        Aeropuerto aeropuerto = new Aeropuerto(NUM_PISTAS, NUM_PUERTAS);

        // Guardamos tanto las tareas Avion (para leer sus getters al final) como los hilos Thread (para join)
        Avion[] aviones = new Avion[NUM_AVIONES];
        Thread[] hilos = new Thread[NUM_AVIONES];

        System.out.println("=== INICIANDO SIMULACIÓN: AEROPUERTO SKY HARBOR ===\n");
        long inicioSimulacion = System.currentTimeMillis();

        // 1. Crear y arrancar los 12 aviones con intervalo aleatorio entre 0.5 y 1.5 segundos
        for (int i = 0; i < NUM_AVIONES; i++) {
            aviones[i] = new Avion(aeropuerto);
            hilos[i] = new Thread(aviones[i]);
            hilos[i].start();

            // Esperamos entre la llegada de un avión y el siguiente (excepto tras el último)
            if (i < NUM_AVIONES - 1) {
                try {
                    int intervaloLlegadaMs = ThreadLocalRandom.current().nextInt(500, 1501);
                    Thread.sleep(intervaloLlegadaMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        // 2. Esperar a que todos los aviones hayan aterrizado, embarcado y despegado
        for (Thread hilo : hilos) {
            try {
                hilo.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        long duracionTotalMs = System.currentTimeMillis() - inicioSimulacion;

        // 3. Calcular total de pasajeros movidos (seguro leer tras los join())
        int totalPasajeros = 0;
        for (Avion avion : aviones) {
            totalPasajeros += avion.getPasajeros();
        }

        // 4. Mostrar resumen final obligatorio
        System.out.println("\n=========== ESTADÍSTICAS FINALES: SKY HARBOR ===========");

        System.out.println("--- Operaciones por Pista (aterrizajes + despegues) ---");
        int totalOperacionesPistas = 0;
        for (Pista p : aeropuerto.getPistas()) {
            System.out.println("  " + p.getId() + ": " + p.getNumUsos() + " operaciones");
            totalOperacionesPistas += p.getNumUsos();
        }

        System.out.println("--- Aviones atendidos por Puerta de Embarque ---");
        for (PuertaEmbarque puerta : aeropuerto.getPuertas()) {
            System.out.println("  " + puerta.getId() + ": " + puerta.getNumUsos() + " aviones");
        }

        System.out.println("--- Resumen global y tiempos medios de espera al aterrizar ---");
        System.out.println("  Total operaciones en pistas: " + totalOperacionesPistas + " (esperado: " + (NUM_AVIONES * 2) + ")");
        System.out.println("  Total pasajeros movidos:     " + totalPasajeros);
        System.out.printf("  Espera media NORMAL (%d aviones):           %.2f ms%n",
                aeropuerto.getTotalAterrizajesNormal(), aeropuerto.getEsperaMediaNormalMs());
        System.out.printf("  Espera media COMBUSTIBLE_BAJO (%d aviones): %.2f ms%n",
                aeropuerto.getTotalAterrizajesBajo(), aeropuerto.getEsperaMediaBajoMs());
        System.out.printf("  Duración total simulación:                 %.2f s%n", duracionTotalMs / 1000.0);
        System.out.println("========================================================");
    }
}