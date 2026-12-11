package molde3;

/**
 * [ADAPTAR] Recurso de cuello de botella estricto (pasa 1 hilo a la vez).
 * Ejemplos: BarreraSalida (Peaje), MaquinaDiagnosis, Bascula...
 * Si el enunciado NO tiene paso único, basta con pasar null en Main.
 */
public class PasoUnico {

    private int totalCruzados = 0;

    /**
     * Al ser synchronized sobre esta única instancia y tener el sleep() DENTRO,
     * garantiza que solo 1 hilo cruce simultáneamente.
     */
    public synchronized void cruzar(String nombreCliente, int tiempoPasoMs) throws InterruptedException {
        System.out.println("   [" + nombreCliente + "] Cruzando paso único...");
        Thread.sleep(tiempoPasoMs);
        totalCruzados++;
        System.out.println("   [" + nombreCliente + "] Ha salido del sistema (Total salidas: " + totalCruzados + ").");
    }

    public synchronized int getTotalCruzados() {
        return totalCruzados;
    }
}
