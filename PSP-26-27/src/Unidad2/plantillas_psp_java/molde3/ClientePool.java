package molde3;

/**
 * [ADAPTAR] Hilo Cliente que atraviesa el pool de recursos y el paso único opcional.
 * Ejemplos: Vehiculo (Peaje), Avion (Aeropuerto), Coche (Taller)...
 */
public class ClientePool implements Runnable {

    private final int id;
    private final TipoVehiculoPool tipo;
    private final boolean esUrgente;
    private final GestorPoolMonitor gestor;
    private final PasoUnico barrera;
    private final int tiempoPasoUnicoMs;

    public ClientePool(int id, TipoVehiculoPool tipo, boolean esUrgente,
                       GestorPoolMonitor gestor, PasoUnico barrera, int tiempoPasoUnicoMs) {
        this.id = id;
        this.tipo = tipo;
        this.esUrgente = esUrgente;
        this.gestor = gestor;
        this.barrera = barrera;
        this.tiempoPasoUnicoMs = tiempoPasoUnicoMs;
    }

    @Override
    public void run() {
        // [ADAPTAR] Formato de etiqueta/código (ej: "SH-" + id)
        String etiqueta = "Vehículo-" + id + " (" + tipo + ")";
        try {
            System.out.println("[" + etiqueta + "] Llegando al sistema...");

            // 1. Reservamos un puesto libre en el pool
            PuestoAtencion puesto = gestor.asignarPuesto(etiqueta, esUrgente);

            // 2. El try/finally garantiza que el puesto SIEMPRE se libere incluso si salta InterruptedException
            try {
                // Simulamos la atención FUERA de synchronized para que los N puestos trabajen en paralelo real
                Thread.sleep(tipo.getTiempoAtencionMs());
            } finally {
                // 3. Liberamos el puesto para el siguiente hilo
                gestor.liberarPuesto(puesto, etiqueta, tipo.getTarifa());
            }

            // 4. Cruzamos el paso único de 1 en 1 (si aplica en el enunciado)
            if (barrera != null) {
                barrera.cruzar(etiqueta, tiempoPasoUnicoMs);
            }

            gestor.registrarSalidaTotal(tipo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
