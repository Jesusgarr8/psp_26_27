package molde2;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * [ADAPTAR] Hilo Proveedor / Reponedor infinito hasta cierre de simulación.
 * Ejemplos: CamionCisterna, Camarero, Tecnico...
 */
public class Proveedor implements Runnable {

    private final String nombre;
    private final int tiempoRellenoMs;
    private final TanqueMonitor tanque;
    private final AtomicInteger recargasRealizadas = new AtomicInteger(0);

    public Proveedor(String nombre, int tiempoRellenoMs, TanqueMonitor tanque) {
        this.nombre = nombre;
        this.tiempoRellenoMs = tiempoRellenoMs;
        this.tanque = tanque;
    }

    @Override
    public void run() {
        boolean rellenoIniciado = false;
        try {
            // Sigue activo mientras iniciarRelleno() devuelva true (simulación abierta)
            while (tanque.iniciarRelleno(nombre)) {
                rellenoIniciado = true;

                // Simulamos el tiempo de llegada/descarga FUERA de synchronized
                // para que los clientes puedan seguir consumiendo el stock disponible.
                Thread.sleep(tiempoRellenoMs);

                if (tanque.completarRelleno(nombre)) {
                    recargasRealizadas.incrementAndGet();
                }
                rellenoIniciado = false;
            }
            System.out.println("*** [" + nombre + "] Fin de turno (Recargas: " + recargasRealizadas.get() + ") ***");
        } catch (InterruptedException e) {
            // Si nos interrumpen durante el sleep(), liberamos la bandera 'rellenando' para no bloquear el monitor
            if (rellenoIniciado) {
                tanque.cancelarRelleno();
            }
            Thread.currentThread().interrupt();
        }
    }

    public String getNombre() {
        return nombre;
    }

    public int getRecargasRealizadas() {
        return recargasRealizadas.get();
    }
}
