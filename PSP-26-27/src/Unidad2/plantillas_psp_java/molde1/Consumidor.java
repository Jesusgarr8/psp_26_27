package molde1;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * [ADAPTAR] Hilo Consumidor.
 * Ejemplos: Repartidor, Camarero, Mensajero, Empaquetador...
 */
public class Consumidor implements Runnable {

    private final String nombre;
    private final int tamanoLote;
    private final int tiempoRepartoMs;
    private final AlmacenMonitor almacen;

    // Estadísticas individuales del consumidor
    private final AtomicInteger lotesProcesados = new AtomicInteger(0);
    private final AtomicInteger unidadesProcesadas = new AtomicInteger(0);

    public Consumidor(String nombre, int tamanoLote, int tiempoRepartoMs, AlmacenMonitor almacen) {
        this.nombre = nombre;
        this.tamanoLote = tamanoLote;
        this.tiempoRepartoMs = tiempoRepartoMs;
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // [ADAPTAR] Usa retirarLote(...) para lotes mixtos o retirarLoteMismoTipo(...) si deben ser del mismo tipo.
                List<Producto> lote = almacen.retirarLote(tamanoLote, nombre);

                // Si la lista vuelve vacía, toda la producción ha sido retirada -> cierre limpio
                if (lote.isEmpty()) {
                    break;
                }

                lotesProcesados.incrementAndGet();
                unidadesProcesadas.addAndGet(lote.size());

                // Simulamos el reparto/procesado FUERA de synchronized para no bloquear el almacén
                Thread.sleep(tiempoRepartoMs);
            }
            System.out.println("*** [" + nombre + "] HA TERMINADO (Lotes: " + lotesProcesados.get() + ") ***");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public String getNombre() {
        return nombre;
    }

    public int getLotesProcesados() {
        return lotesProcesados.get();
    }

    public int getUnidadesProcesadas() {
        return unidadesProcesadas.get();
    }
}
