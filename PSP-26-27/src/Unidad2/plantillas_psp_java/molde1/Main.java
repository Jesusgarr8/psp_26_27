package molde1;

/**
 * ============================================================================
 * MOLDE 1: PRODUCTOR - CONSUMIDOR POR LOTES (TIPO 1A)
 * ============================================================================
 * Flujo de cierre sin deadlocks:
 *  1. Arrancar productores y consumidores.
 *  2. Hacer join() PRIMERO a todos los productores.
 *  3. Llamar a almacen.finalizarProduccion() (activa bandera + notifyAll()).
 *  4. Hacer join() a todos los consumidores para que vacíen lo restante.
 *  5. Imprimir estadísticas finales.
 * ============================================================================
 */
public class Main {

    public static void main(String[] args) {
        // [ADAPTAR] Constantes según el enunciado
        final int CAPACIDAD_ALMACEN = 12;
        final int[] TIEMPOS_PROD_MS = {1000, 1500, 2000, 2500}; // Añade o quita tiempos según nº de productores
        final int NUM_PRODUCTORES = TIEMPOS_PROD_MS.length;     // Derivado del array para evitar ArrayIndexOutOfBounds
        final int UNIDADES_POR_PRODUCTOR = 10;                  // Ej: 25 platos, 30 jamones, 40 barras
        final int NUM_CONSUMIDORES = 3;
        final int TAMANO_LOTE = 4;                              // Poner 1 si consumen de uno en uno
        final int TIEMPO_REPARTO_MS = 2500;

        AlmacenMonitor almacen = new AlmacenMonitor(CAPACIDAD_ALMACEN);

        // 1. Crear y arrancar Productores (bucle solo para .start())
        Productor[] tareasProd = new Productor[NUM_PRODUCTORES];
        Thread[] hilosProd = new Thread[NUM_PRODUCTORES];

        for (int i = 0; i < NUM_PRODUCTORES; i++) {
            tareasProd[i] = new Productor(i + 1, UNIDADES_POR_PRODUCTOR, TIEMPOS_PROD_MS[i], almacen);
            hilosProd[i] = new Thread(tareasProd[i]);
            hilosProd[i].start();
        }

        // 2. Crear y arrancar Consumidores (bucle solo para .start())
        Consumidor[] tareasCons = new Consumidor[NUM_CONSUMIDORES];
        Thread[] hilosCons = new Thread[NUM_CONSUMIDORES];

        for (int i = 0; i < NUM_CONSUMIDORES; i++) {
            // [ADAPTAR] Nombre del consumidor (Camarero, Repartidor, Mensajero...)
            tareasCons[i] = new Consumidor("Consumidor-" + (i + 1), TAMANO_LOTE, TIEMPO_REPARTO_MS, almacen);
            hilosCons[i] = new Thread(tareasCons[i]);
            hilosCons[i].start();
        }

        // 3. Cierre coordinado en bucles SEPARADOS de los .start()
        try {
            for (Thread t : hilosProd) {
                t.join();
            }

            // Avisamos al monitor de que ya no habrá más producción
            almacen.finalizarProduccion();

            for (Thread t : hilosCons) {
                t.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 4. Informe final de estadísticas
        System.out.println("\n=== INFORME FINAL DE ESTADÍSTICAS (MOLDE 1) ===");
        int totalFabricado = 0;
        int sumaGlobalValores = 0;
        int[] totalesPorTipo = new int[TipoProducto.values().length];

        for (Productor p : tareasProd) {
            System.out.println("Productor " + p.getId() + ": " + p.getUnidadesFabricadas() + " unidades fabricadas.");
            totalFabricado += p.getUnidadesFabricadas();
            sumaGlobalValores += p.getSumaValores();
            for (TipoProducto tipo : TipoProducto.values()) {
                totalesPorTipo[tipo.ordinal()] += p.getConteoTipo(tipo);
            }
        }

        int totalLotes = 0;
        int totalServido = 0;
        for (Consumidor c : tareasCons) {
            System.out.println(c.getNombre() + ": " + c.getLotesProcesados()
                    + " lotes (" + c.getUnidadesProcesadas() + " unidades).");
            totalLotes += c.getLotesProcesados();
            totalServido += c.getUnidadesProcesadas();
        }

        double promedioValor = (totalFabricado == 0) ? 0.0 : (double) sumaGlobalValores / totalFabricado;
        System.out.println("Total fabricado: " + totalFabricado + " | Total servido: " + totalServido + " (" + totalLotes + " lotes)");
        System.out.println("Valor/Peso promedio: " + String.format("%.2f", promedioValor));
        System.out.println("--- Distribución por Tipo ---");
        for (TipoProducto tipo : TipoProducto.values()) {
            System.out.println("  " + tipo + ": " + totalesPorTipo[tipo.ordinal()] + " unidades");
        }
    }
}
