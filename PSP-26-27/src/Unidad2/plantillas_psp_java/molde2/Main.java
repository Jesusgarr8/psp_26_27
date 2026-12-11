package molde2;

import java.util.concurrent.ThreadLocalRandom;

/**
 * ============================================================================
 * MOLDE 2: TANQUE / RECURSO NUMÉRICO CON UMBRAL (TIPO 1B)
 * ============================================================================
 * Flujo de cierre sin deadlocks (inverso al Molde 1):
 *  1. Arrancar proveedores y clientes.
 *  2. Hacer join() PRIMERO a todos los clientes (son los hilos finitos).
 *  3. Llamar a tanque.finalizarSimulacion() (activa bandera + notifyAll()).
 *  4. Hacer join() a los proveedores para que salgan de su bucle limpiamente.
 *  5. Imprimir estadísticas finales.
 * ============================================================================
 */
public class Main {

    public static void main(String[] args) {
        // [ADAPTAR] Parámetros del tanque: (nivelInicial, capacidadMax, umbralRelleno, cantidadRelleno)
        // - Petromax:       new TanqueMonitor(1000, 1000, 300, 200)
        // - 100 Montaditos: new TanqueMonitor(5, 5, 1, 5)
        TanqueMonitor tanque = new TanqueMonitor(1000, 1000, 300, 200);

        // [ADAPTAR] Constantes de simulación
        final int NUM_PROVEEDORES = 2;
        final int TIEMPO_RELLENO_MS = 2500;
        final int NUM_CLIENTES = 8;
        final int OPERACIONES_POR_CLIENTE = 5;
        final int TIEMPO_BASE_PROGRESIVO_MS = 500;

        // 1. Arrancar Proveedores
        Proveedor[] tareasProv = new Proveedor[NUM_PROVEEDORES];
        Thread[] hilosProv = new Thread[NUM_PROVEEDORES];
        for (int i = 0; i < NUM_PROVEEDORES; i++) {
            // [ADAPTAR] Nombre del proveedor (Cisterna, Camarero, Técnico...)
            tareasProv[i] = new Proveedor("Cisterna-" + (i + 1), TIEMPO_RELLENO_MS, tanque);
            hilosProv[i] = new Thread(tareasProv[i]);
            hilosProv[i].start();
        }

        // 2. Arrancar Clientes
        TipoClienteTanque[] tipos = TipoClienteTanque.values();
        ClienteTanque[] tareasCli = new ClienteTanque[NUM_CLIENTES];
        Thread[] hilosCli = new Thread[NUM_CLIENTES];

        for (int i = 0; i < NUM_CLIENTES; i++) {
            TipoClienteTanque tipo = tipos[ThreadLocalRandom.current().nextInt(tipos.length)];
            tareasCli[i] = new ClienteTanque(i + 1, tipo, OPERACIONES_POR_CLIENTE, TIEMPO_BASE_PROGRESIVO_MS, tanque);
            hilosCli[i] = new Thread(tareasCli[i]);
            hilosCli[i].start();
        }

        // 3. Cierre coordinado: primero esperar a los Clientes, luego apagar Proveedores
        try {
            for (Thread t : hilosCli) {
                t.join();
            }

            tanque.finalizarSimulacion();

            for (Thread t : hilosProv) {
                t.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 4. Informe final de estadísticas
        System.out.println("\n=== INFORME FINAL DE ESTADÍSTICAS (MOLDE 2) ===");
        int sumaGlobalConsumida = 0;
        int totalOperaciones = 0;
        int[] consumoPorTipo = new int[TipoClienteTanque.values().length];

        for (ClienteTanque c : tareasCli) {
            System.out.println(c.getResumen());
            sumaGlobalConsumida += c.getCantidadTotalConsumida();
            totalOperaciones += c.getOperacionesCompletadas();
            consumoPorTipo[c.getTipo().ordinal()] += c.getCantidadTotalConsumida();
        }

        for (Proveedor p : tareasProv) {
            System.out.println(p.getNombre() + ": " + p.getRecargasRealizadas() + " recargas realizadas.");
        }

        double mediaPorOperacion = (totalOperaciones == 0) ? 0.0 : (double) sumaGlobalConsumida / totalOperaciones;
        System.out.println("Total consumido global: " + sumaGlobalConsumida
                + " (Media/op: " + String.format("%.2f", mediaPorOperacion) + ")");
        System.out.println("Total recargas del sistema: " + tanque.getTotalRecargas());
        System.out.println("Nivel final del tanque: " + tanque.getNivelActual());
        System.out.println("--- Consumo por Tipo ---");
        for (TipoClienteTanque t : TipoClienteTanque.values()) {
            System.out.println("  " + t + ": " + consumoPorTipo[t.ordinal()]);
        }
    }
}
