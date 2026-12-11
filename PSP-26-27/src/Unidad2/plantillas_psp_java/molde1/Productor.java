package molde1;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * [ADAPTAR] Hilo Productor.
 * Ejemplos: Panadero, Cocinero, Granja, Operario, Recolector...
 */
public class Productor implements Runnable {

    private final int id;
    private final int totalAProducir;
    private final int tiempoTrabajoMs;
    private final AlmacenMonitor almacen;

    // Estadísticas individuales del productor
    private final AtomicInteger unidadesFabricadas = new AtomicInteger(0);
    private final AtomicInteger sumaValores = new AtomicInteger(0);
    private final AtomicInteger[] conteoPorTipo;

    public Productor(int id, int totalAProducir, int tiempoTrabajoMs, AlmacenMonitor almacen) {
        this.id = id;
        this.totalAProducir = totalAProducir;
        this.tiempoTrabajoMs = tiempoTrabajoMs;
        this.almacen = almacen;

        this.conteoPorTipo = new AtomicInteger[TipoProducto.values().length];
        for (int i = 0; i < conteoPorTipo.length; i++) {
            conteoPorTipo[i] = new AtomicInteger(0);
        }
    }

    @Override
    public void run() {
        TipoProducto[] tipos = TipoProducto.values();
        try {
            for (int i = 0; i < totalAProducir; i++) {
                // Simulamos el tiempo de elaboración FUERA de synchronized para permitir
                // que todos los productores trabajen en paralelo real sin bloquear el almacén.
                Thread.sleep(tiempoTrabajoMs);

                // [ADAPTAR] Generación aleatoria segura entre hilos con ThreadLocalRandom
                TipoProducto tipoAleatorio = tipos[ThreadLocalRandom.current().nextInt(tipos.length)];
                // [ADAPTAR] Rango numérico inclusive: nextInt(min, max + 1). Ej: 200 a 300 -> (200, 301)
                int valorAleatorio = ThreadLocalRandom.current().nextInt(200, 301);

                Producto p = new Producto(tipoAleatorio, valorAleatorio, id);
                almacen.depositar(p);

                // Actualizamos estadísticas
                unidadesFabricadas.incrementAndGet();
                sumaValores.addAndGet(valorAleatorio);
                conteoPorTipo[tipoAleatorio.ordinal()].incrementAndGet();
            }
            System.out.println("*** [Productor " + id + "] HA TERMINADO (" + unidadesFabricadas.get() + " uds) ***");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getId() {
        return id;
    }

    public int getUnidadesFabricadas() {
        return unidadesFabricadas.get();
    }

    public int getSumaValores() {
        return sumaValores.get();
    }

    public int getConteoTipo(TipoProducto tipo) {
        return conteoPorTipo[tipo.ordinal()].get();
    }
}
