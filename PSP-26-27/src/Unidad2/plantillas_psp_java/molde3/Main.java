package molde3;

import java.util.concurrent.ThreadLocalRandom;

/**
 * ============================================================================
 * MOLDE 3: POOL DE RECURSOS + PRIORIDAD + PASO ÚNICO (TIPO 2)
 * ============================================================================
 * Flujo lineal:
 *  - Cada hilo solicita un puesto, lo usa FUERA de synchronized, lo libera
 *    en un finally y (opcionalmente) cruza un paso único de 1 en 1.
 *  - El Main solo hace join() a todos los hilos clientes y muestra estadísticas.
 * ============================================================================
 */
public class Main {

    public static void main(String[] args) {
        // [ADAPTAR] Constantes según el enunciado
        final int NUM_PUESTOS = 3;
        final int NUM_CLIENTES = 10;
        final double PROBABILIDAD_URGENTE = 0.25; // [ADAPTAR] Poner 0.0 si NO hay prioridad
        final int TIEMPO_PASO_UNICO_MS = 300;
        final int LLEGADA_MIN_MS = 100;
        final int LLEGADA_MAX_MS = 300;

        GestorPoolMonitor gestor = new GestorPoolMonitor(NUM_PUESTOS);
        // [ADAPTAR] Poner 'null' si el enunciado NO tiene barrera/paso único final
        PasoUnico barrera = new PasoUnico();

        TipoVehiculoPool[] tipos = TipoVehiculoPool.values();
        Thread[] hilos = new Thread[NUM_CLIENTES];

        // 1. Crear y arrancar todos los clientes con llegada escalonada (bucle solo para .start())
        for (int i = 0; i < NUM_CLIENTES; i++) {
            TipoVehiculoPool tipo = tipos[ThreadLocalRandom.current().nextInt(tipos.length)];
            boolean esUrgente = ThreadLocalRandom.current().nextDouble() < PROBABILIDAD_URGENTE;

            ClientePool cliente = new ClientePool(i + 1, tipo, esUrgente, gestor, barrera, TIEMPO_PASO_UNICO_MS);
            hilos[i] = new Thread(cliente);
            hilos[i].start();

            try {
                Thread.sleep(ThreadLocalRandom.current().nextInt(LLEGADA_MIN_MS, LLEGADA_MAX_MS + 1));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // 2. Esperar a que todos los hilos terminen su ciclo completo (bucle separado para .join())
        try {
            for (Thread t : hilos) {
                t.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 3. Informe final de estadísticas
        System.out.println("\n=== ESTADÍSTICAS FINALES (MOLDE 3) ===");
        int recaudacionTotal = 0;
        for (PuestoAtencion p : gestor.getPuestos()) {
            System.out.println("Puesto " + p.getId() + ": " + p.getAtendidos()
                    + " clientes atendidos | Recaudado: " + p.getRecaudado() + "€");
            recaudacionTotal += p.getRecaudado();
        }
        System.out.println("Total clientes completados: " + gestor.getTotalCompletados());
        if (barrera != null) {
            System.out.println("Total salidas por paso único: " + barrera.getTotalCruzados());
        }
        System.out.println("Total recaudado: " + recaudacionTotal + "€");
        System.out.println("Espera media NORMAL: " + String.format("%.2f", gestor.getMediaEsperaNormal()) + " ms");
        System.out.println("Espera media URGENTE: " + String.format("%.2f", gestor.getMediaEsperaUrgente()) + " ms");
        System.out.println("--- Distribución por Tipo ---");
        for (TipoVehiculoPool t : TipoVehiculoPool.values()) {
            System.out.println("  " + t + ": " + gestor.getConteoTipo(t));
        }
    }
}
