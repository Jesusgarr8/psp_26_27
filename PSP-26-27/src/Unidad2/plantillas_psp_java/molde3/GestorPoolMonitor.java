package molde3;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * [ADAPTAR] Monitor del pool de recursos con soporte de prioridad y estadísticas de espera.
 * Ejemplos: GestorPeaje, Aeropuerto, Taller...
 *
 * Si el enunciado pide DOS pools distintos (ej: Puertas y Pistas en Sky Harbor):
 *  - Crea dos instancias de GestorPoolMonitor (o duplica los métodos) y respeta siempre
 *    el mismo orden de adquisición (ej: 1º Puerta -> 2º Pista) para impedir espera circular (deadlock).
 */
public class GestorPoolMonitor {

    private final PuestoAtencion[] puestos;
    private final AtomicInteger urgentesEsperando = new AtomicInteger(0);
    private final AtomicInteger totalCompletados = new AtomicInteger(0);
    private final AtomicInteger[] conteoPorTipo;

    // Estadísticas de tiempos de espera (siempre en milisegundos con System.currentTimeMillis())
    private final AtomicLong sumaEsperaNormal = new AtomicLong(0);
    private final AtomicInteger countNormal = new AtomicInteger(0);
    private final AtomicLong sumaEsperaUrgente = new AtomicLong(0);
    private final AtomicInteger countUrgente = new AtomicInteger(0);

    public GestorPoolMonitor(int numPuestos) {
        this.puestos = new PuestoAtencion[numPuestos];
        for (int i = 0; i < numPuestos; i++) {
            this.puestos[i] = new PuestoAtencion(i + 1);
        }

        this.conteoPorTipo = new AtomicInteger[TipoVehiculoPool.values().length];
        for (int i = 0; i < conteoPorTipo.length; i++) {
            conteoPorTipo[i] = new AtomicInteger(0);
        }
    }

    /**
     * Sobrecarga rápida cuando siempre se desea registrar el tiempo de espera.
     */
    public synchronized PuestoAtencion asignarPuesto(String nombreCliente, boolean esUrgente) throws InterruptedException {
        return asignarPuesto(nombreCliente, esUrgente, true);
    }

    /**
     * Asigna un puesto libre respetando la prioridad de los hilos urgentes.
     *
     * @param esUrgente       [ADAPTAR] true si tiene prioridad (ej: combustible bajo SOLO al aterrizar).
     * @param registrarEspera [ADAPTAR] true si esta solicitud cuenta para la media de espera (ej: aterrizaje sí, despegue no).
     */
    public synchronized PuestoAtencion asignarPuesto(String nombreCliente, boolean esUrgente, boolean registrarEspera)
            throws InterruptedException {
        long inicioEspera = System.currentTimeMillis();

        // NO hacemos notifyAll() al sumar: un urgente nuevo no libera puestos, solo frena a los normales
        if (esUrgente) {
            urgentesEsperando.incrementAndGet();
        }

        PuestoAtencion asignado = null;
        try {
            // Usamos 'while' (NUNCA 'if') para reevaluar prioridad y disponibilidad tras cada despertar
            while (asignado == null) {
                if (esUrgente || urgentesEsperando.get() == 0) {
                    asignado = buscarPuestoLibre();
                }

                if (asignado == null) {
                    System.out.println("[" + nombreCliente + "] Puestos ocupados"
                            + (esUrgente ? " [PRIORIDAD]" : "") + ", esperando...");
                    wait();
                }
            }

            if (registrarEspera) {
                long esperado = System.currentTimeMillis() - inicioEspera;
                if (esUrgente) {
                    sumaEsperaUrgente.addAndGet(esperado);
                    countUrgente.incrementAndGet();
                } else {
                    sumaEsperaNormal.addAndGet(esperado);
                    countNormal.incrementAndGet();
                }
            }

            System.out.println("[" + nombreCliente + "] Asignado a Puesto " + asignado.getId()
                    + (esUrgente ? " [PRIORIDAD]" : ""));
            return asignado;

        } finally {
            // En finally garantizamos restar siempre el contador (evita deadlock permanente de normales)
            // Solo despertamos a los normales cuando ya no queda ningún urgente esperando.
            if (esUrgente && urgentesEsperando.decrementAndGet() == 0) {
                notifyAll();
            }
        }
    }

    /**
     * Libera el puesto y despierta a todos los hilos en espera.
     */
    public synchronized void liberarPuesto(PuestoAtencion puesto, String nombreCliente, int importe) {
        puesto.registrarOperacion(importe);
        puesto.liberar();
        System.out.println("[" + nombreCliente + "] Servicio completado. Libera Puesto " + puesto.getId());

        // notifyAll() obligatorio para despertar tanto a urgentes como a normales en cola
        notifyAll();
    }

    private PuestoAtencion buscarPuestoLibre() {
        for (PuestoAtencion p : puestos) {
            if (!p.isOcupado()) {
                p.ocupar(); // Se ocupa dentro de synchronized para evitar doble asignación
                return p;
            }
        }
        return null;
    }

    public void registrarSalidaTotal(TipoVehiculoPool tipo) {
        totalCompletados.incrementAndGet();
        conteoPorTipo[tipo.ordinal()].incrementAndGet();
    }

    public PuestoAtencion[] getPuestos() {
        return puestos;
    }

    public int getTotalCompletados() {
        return totalCompletados.get();
    }

    public int getConteoTipo(TipoVehiculoPool tipo) {
        return conteoPorTipo[tipo.ordinal()].get();
    }

    public double getMediaEsperaNormal() {
        return countNormal.get() == 0 ? 0.0 : (double) sumaEsperaNormal.get() / countNormal.get();
    }

    public double getMediaEsperaUrgente() {
        return countUrgente.get() == 0 ? 0.0 : (double) sumaEsperaUrgente.get() / countUrgente.get();
    }
}
