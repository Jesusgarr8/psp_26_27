package molde1;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * [ADAPTAR] Monitor / Buffer compartido entre productores y consumidores.
 * Ejemplos: Almacen, Secadero, BarraPase, CintaTransportadora...
 *
 * Incluye dos métodos de extracción listos para usar:
 *  - retirarLote(...)          -> Lotes mixtos de cualquier tipo (Panadería, Restaurante...).
 *  - retirarLoteMismoTipo(...) -> Lotes estrictamente del mismo tipo (Aceitunas, Juguetes...).
 */
public class AlmacenMonitor {

    private final List<Producto> buffer = new ArrayList<>();
    private final int capacidadMaxima;
    private final AtomicInteger generadorIdLote = new AtomicInteger(1);

    // Bandera que indica a los consumidores que todos los productores han terminado
    private boolean produccionFinalizada = false;

    public AlmacenMonitor(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }

    /**
     * Método sincronizado para depositar un producto en el almacén.
     * Garantiza exclusión mutua sobre la lista 'buffer'.
     */
    public synchronized void depositar(Producto p) throws InterruptedException {
        // Usamos 'while' (NUNCA 'if') para reevaluar la condición al despertar
        // y evitar desbordar la capacidad ante despertares espurios o competencia entre hilos.
        // [ADAPTAR] Si el enunciado NO pone límite de capacidad al almacén, borra este bloque while.
        while (buffer.size() >= capacidadMaxima) {
            System.out.println("[ALMACÉN LLENO] Productor " + p.getIdProductor() + " espera hueco...");
            wait();
        }

        buffer.add(p);

        // Imprimir DENTRO de synchronized asegura que la salida por consola refleje el orden real.
        System.out.println("[Productor " + p.getIdProductor() + "] Deposita " + p
                + " | Stock: " + buffer.size() + "/" + capacidadMaxima);

        // Usamos 'notifyAll()' (NUNCA 'notify()') porque hay hilos esperando condiciones distintas
        // (productores esperando hueco vs. consumidores esperando stock) y notify() podría despertar al equivocado.
        notifyAll();
    }

    /**
     * OPCIÓN 1 (Estándar): Extrae tandas de 'tamanoLote' unidades sin filtrar por tipo.
     * Si el enunciado consume de 1 en 1, basta con pasar tamanoLote = 1.
     */
    public synchronized List<Producto> retirarLote(int tamanoLote, String nombreConsumidor) throws InterruptedException {
        // Espera mientras no haya suficientes unidades para una tanda Y la producción siga activa
        while (buffer.size() < tamanoLote && !produccionFinalizada) {
            wait();
        }

        // Condición de salida para finalizar el hilo consumidor limpiamente:
        // - Por defecto recoge también restos finales (< tamanoLote) hasta vaciar el almacén.
        if (buffer.isEmpty()) {
            return Collections.emptyList();
        }
        // [ADAPTAR] Si el enunciado dice que SOLO valen lotes completos y los restos se descartan,
        // comenta el 'if (buffer.isEmpty())' de arriba y descomenta las 3 líneas siguientes:
        // if (buffer.size() < tamanoLote) {
        //     return Collections.emptyList();
        // }

        // Math.min protege si al finalizar la producción quedara un pico menor que tamanoLote
        int cantidadReal = Math.min(tamanoLote, buffer.size());
        List<Producto> lote = new ArrayList<>();
        for (int i = 0; i < cantidadReal; i++) {
            lote.add(buffer.remove(0));
        }

        int idLote = generadorIdLote.getAndIncrement();
        System.out.println(">>> [" + nombreConsumidor + "] Retira LOTE #" + idLote
                + " (" + lote.size() + " uds): " + lote
                + " | Stock restante: " + buffer.size() + "/" + capacidadMaxima);

        // Despierta a productores que pudieran estar esperando hueco libre
        notifyAll();
        return lote;
    }

    /**
     * OPCIÓN 2 (Variante Aceitunas / Juguetes): Extrae 'tamanoLote' unidades que sean TODAS del mismo TipoProducto.
     * [OJO DEADLOCK] Si hay T tipos y lotes de tamaño K, capacidadMaxima debe ser al menos T * (K - 1) + 1
     * (ej: 3 tipos y lotes de 3 -> capacidadMaxima >= 7) para evitar bloqueo por almacén lleno sin ningún tipo completo.
     */
    public synchronized List<Producto> retirarLoteMismoTipo(int tamanoLote, String nombreConsumidor) throws InterruptedException {
        TipoProducto tipoListo = buscarTipoConStock(tamanoLote);

        // Espera mientras ningún tipo alcance 'tamanoLote' y los productores sigan trabajando
        while (tipoListo == null && !produccionFinalizada) {
            wait();
            // Obligatorio recalcular tras despertar para evitar bucles infinitos / deadlocks
            tipoListo = buscarTipoConStock(tamanoLote);
        }

        // Si ya terminó la producción y ningún tipo llega a 'tamanoLote':
        if (tipoListo == null) {
            if (buffer.isEmpty()) {
                return Collections.emptyList();
            }
            // [ADAPTAR] Si NO se deben retirar restos incompletos al final, cambia esta línea por: return Collections.emptyList();
            tipoListo = buffer.get(0).getTipo();
        }

        // 1. Seleccionamos las unidades de ese único tipo sin modificar la lista dentro del for
        List<Producto> lote = new ArrayList<>();
        for (Producto p : buffer) {
            if (p.getTipo() == tipoListo) {
                lote.add(p);
                if (lote.size() == tamanoLote) {
                    break;
                }
            }
        }
        // 2. Eliminamos de golpe fuera del bucle (evita ConcurrentModificationException sin usar Iterator)
        buffer.removeAll(lote);

        int idLote = generadorIdLote.getAndIncrement();
        System.out.println(">>> [" + nombreConsumidor + "] Retira LOTE #" + idLote
                + " del tipo " + tipoListo + " (" + lote.size() + " uds): " + lote
                + " | Stock restante: " + buffer.size() + "/" + capacidadMaxima);

        notifyAll();
        return lote;
    }

    // Auxiliar privado para la variante de lotes del mismo tipo
    private TipoProducto buscarTipoConStock(int cantidad) {
        for (TipoProducto tipo : TipoProducto.values()) {
            int contador = 0;
            for (Producto p : buffer) {
                if (p.getTipo() == tipo) {
                    contador++;
                }
            }
            if (contador >= cantidad) {
                return tipo;
            }
        }
        return null;
    }

    /**
     * Lo invoca el Main tras hacer join() a todos los productores.
     * Despierta a cualquier consumidor dormido en wait() para evitar deadlock al cierre.
     */
    public synchronized void finalizarProduccion() {
        this.produccionFinalizada = true;
        notifyAll();
    }
}
