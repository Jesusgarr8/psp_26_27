package molde2;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * [ADAPTAR] Monitor del recurso numérico con umbral de reposición.
 * Ejemplos: DepositoCombustible (Petromax), CuboBotellines (100 Montaditos), Cafetera...
 *
 * Blindajes clave incluidos:
 *  1. 'peticionUrgente' evita deadlocks si un cliente pide más que 'umbralRelleno'
 *     y evita el ping-pong entre clientes esperando.
 *  2. Rellenado en 2 fases ('iniciarRelleno' + 'completarRelleno') con 'rellenando'
 *     para que Thread.sleep() se ejecute FUERA de synchronized sin bloquear a los clientes
 *     y sin que dos proveedores rellenen a la vez.
 *  3. 'cancelarRelleno()' protege contra interrupciones durante el rellenado.
 */
public class TanqueMonitor {

    private int nivelActual;
    private final int capacidadMax;    // [ADAPTAR] Ej: 1000L (Petromax) o 5 botellines (100 Montaditos)
    private final int umbralRelleno;   // [ADAPTAR] Ej: 300 ("menos de 300") o 1 ("cuando esté vacío", i.e. < 1)
    private final int cantidadRelleno; // [ADAPTAR] Ej: 200L o 5 botellines

    // Banderas de coordinación (siempre accedidas dentro de métodos synchronized)
    private boolean rellenando = false;
    private boolean peticionUrgente = false;
    private boolean simulacionTerminada = false;

    private final AtomicInteger totalRecargas = new AtomicInteger(0);

    public TanqueMonitor(int nivelInicial, int capacidadMax, int umbralRelleno, int cantidadRelleno) {
        this.nivelActual = nivelInicial;
        this.capacidadMax = capacidadMax;
        this.umbralRelleno = umbralRelleno;
        this.cantidadRelleno = cantidadRelleno;
    }

    /**
     * FASE 1 del Proveedor: espera dormido hasta que haga falta reponer y nadie esté ya reponiendo.
     * Devuelve false si la simulación ha terminado para que el hilo proveedor cierre limpiamente.
     */
    public synchronized boolean iniciarRelleno(String nombreProveedor) throws InterruptedException {
        // Usamos 'while' para reevaluar todas las condiciones tras cada despertar
        while (!simulacionTerminada && (rellenando || (nivelActual >= umbralRelleno && !peticionUrgente))) {
            wait();
        }

        if (simulacionTerminada) {
            return false;
        }

        // Reservamos el turno de rellenado para impedir que otro proveedor rellene simultáneamente
        rellenando = true;
        System.out.println(">>> [" + nombreProveedor + "] Iniciando rellenado (Nivel actual: "
                + nivelActual + "/" + capacidadMax + ")...");
        return true;
    }

    /**
     * FASE 2 del Proveedor (tras el Thread.sleep FUERA del monitor): suma el stock y avisa a los clientes.
     * Devuelve true si la recarga se contabilizó, false si se cerró la simulación mientras venía de camino.
     */
    public synchronized boolean completarRelleno(String nombreProveedor) {
        rellenando = false;
        peticionUrgente = false;

        if (simulacionTerminada) {
            notifyAll();
            return false;
        }

        nivelActual = Math.min(capacidadMax, nivelActual + cantidadRelleno);
        totalRecargas.incrementAndGet();

        System.out.println(">>> [" + nombreProveedor + "] Rellenado completado. Nivel: "
                + nivelActual + "/" + capacidadMax);

        // Despertamos a clientes esperando stock y a otros proveedores por si aún sigue bajo el umbral
        notifyAll();
        return true;
    }

    /**
     * Seguridad: si un proveedor es interrumpido durante su sleep(), libera la bandera 'rellenando'.
     */
    public synchronized void cancelarRelleno() {
        rellenando = false;
        notifyAll();
    }

    /**
     * Llamado por los Clientes para descontar su consumo de forma atómica.
     */
    public synchronized void consumir(int cantidad, String nombreCliente) throws InterruptedException {
        while (nivelActual < cantidad) {
            // Si falta stock para este cliente (aunque nivelActual >= umbralRelleno),
            // activamos peticionUrgente UNA sola vez para despertar al proveedor sin crear bucle entre clientes.
            if (!peticionUrgente) {
                peticionUrgente = true;
                notifyAll();
            }
            System.out.println("   [" + nombreCliente + "] Espera (pide " + cantidad + ", hay " + nivelActual + ")");
            wait();
        }

        nivelActual -= cantidad;
        System.out.println("   [" + nombreCliente + "] Consume " + cantidad
                + " | Nivel restante: " + nivelActual + "/" + capacidadMax);

        // Avisamos a los proveedores si hemos bajado del umbral mínimo
        if (nivelActual < umbralRelleno) {
            notifyAll();
        }
    }

    /**
     * Lo invoca el Main cuando TODOS los clientes han terminado sus operaciones (.join()).
     */
    public synchronized void finalizarSimulacion() {
        simulacionTerminada = true;
        notifyAll(); // Despierta a todos los proveedores dormidos en wait()
    }

    public int getTotalRecargas() {
        return totalRecargas.get();
    }

    public synchronized int getNivelActual() {
        return nivelActual;
    }
}
