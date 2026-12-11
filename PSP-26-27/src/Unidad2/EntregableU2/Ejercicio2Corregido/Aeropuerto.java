package Unidad2.EntregableU2.Ejercicio2Corregido;


/**
 * MONITOR PRINCIPAL: coordina el acceso concurrente a las 2 Pistas y 4 Puertas de Embarque.
 *
 * REGLA CLAVE DE CONCURRENCIA:
 * Todos los Thread.sleep() (aterrizaje, estancia en puerta y despegue) se ejecutan FUERA
 * de los métodos synchronized (en Avion.run()) para que las 2 pistas y las 4 puertas
 * trabajen en paralelo real sin bloquear el aeropuerto.
 *
 * POR QUÉ EL ORDEN DEL FLUJO EVITA DEADLOCKS:
 * Cada avión reserva SIEMPRE su PuertaEmbarque ANTES de solicitar Pista para aterrizar.
 * Si un avión pudiese aterrizar sin tener puerta reservada, podría producirse una
 * espera circular (deadlock):
 *  - Las 4 puertas quedarían ocupadas por aviones ya embarcados que intentan pedir pista
 *    para despegar (manteniendo su puerta ocupada hasta conseguir pista).
 *  - Las 2 pistas quedarían ocupadas por aviones que acaban de aterrizar esperando a que
 *    se libere una puerta para poder desalojar la pista.
 * Ningún avión podría avanzar ni liberar su recurso. Al exigir puerta antes de aterrizar,
 * nunca hay más de 4 aviones dentro del circuito y cualquier avión en puerta siempre
 * encontrará una pista libre tarde o temprano para despegar y liberar su puerta.
 */
public class Aeropuerto {
    private final Pista[] pistas;
    private final PuertaEmbarque[] puertas;

    // Contador de aviones con COMBUSTIBLE_BAJO esperando pista PARA ATERRIZAR.
    // Mientras sea > 0, los aterrizajes normales y los despegues deben ceder el paso.
    private int urgentesEsperandoAterrizar = 0;

    // Acumuladores para el tiempo medio de espera en pista al ATERRIZAR (en milisegundos).
    // Al actualizarse solo dentro de synchronized, no necesitan AtomicLong/AtomicInteger.
    private long sumaEsperaNormalMs = 0;
    private int totalAterrizajesNormal = 0;
    private long sumaEsperaBajoMs = 0;
    private int totalAterrizajesBajo = 0;

    public Aeropuerto(int numPistas, int numPuertas) {
        this.pistas = new Pista[numPistas];
        for (int i = 0; i < numPistas; i++) {
            this.pistas[i] = new Pista(i + 1);
        }

        this.puertas = new PuertaEmbarque[numPuertas];
        for (int i = 0; i < numPuertas; i++) {
            this.puertas[i] = new PuertaEmbarque(i + 1);
        }
    }

    /**
     * PASO 1: Reserva una PuertaEmbarque libre. Si las 4 están ocupadas, el hilo espera.
     */
    public synchronized PuertaEmbarque solicitarPuerta(Avion avion) throws InterruptedException {
        // Usamos while (nunca if) para reevaluar la disponibilidad tras cada despertar
        while (true) {
            for (PuertaEmbarque puerta : puertas) {
                if (!puerta.isOcupada()) {
                    puerta.setOcupada(true);
                    puerta.incrementarUsos();
                    System.out.println("[PUERTA] " + avion + " reserva " + puerta.getId());
                    return puerta;
                }
            }
            System.out.println("[ESPERA PUERTA] " + avion + " espera puerta libre...");
            wait();
        }
    }

    /**
     * PASO 6 (primera parte): Libera la PuertaEmbarque al iniciar el despegue
     * y despierta a todos los aviones que esperaban puerta.
     */
    public synchronized void liberarPuerta(PuertaEmbarque puerta, Avion avion) {
        puerta.setOcupada(false);
        System.out.println("[PUERTA LIBRE] " + avion + " libera " + puerta.getId());
        notifyAll(); // Despierta a todos los hilos en cola para reevaluar sus condiciones
    }

    /**
     * PASOS 2 y 5: Solicita una Pista libre para aterrizar o despegar.
     *
     * @param avion        Avión que solicita pista.
     * @param esAterrizaje true si quiere aterrizar (aplica prioridad y mide espera),
     *                     false si quiere despegar (nunca tiene prioridad ni suma a la espera de aterrizaje).
     */
    public synchronized Pista solicitarPista(Avion avion, boolean esAterrizaje) throws InterruptedException {
        // Guardamos el instante de entrada en milisegundos (evita errores de conversión con nanoTime)
        long inicioEspera = System.currentTimeMillis();

        // Solo tiene prioridad si cumple AMBAS condiciones: viene con combustible bajo Y va a aterrizar
        boolean esPrioritario = esAterrizaje && avion.getCombustible() == EstadoCombustible.COMBUSTIBLE_BAJO;
        String tipoOperacion = esAterrizaje ? "ATERRIZAR" : "DESPEGAR";

        if (esPrioritario) {
            urgentesEsperandoAterrizar++;
        }

        // El bloque try/finally garantiza que urgentesEsperandoAterrizar SIEMPRE se decremente
        // al conseguir pista o si el hilo es interrumpido, evitando bloquear para siempre a los normales.
        try {
            while (true) {
                // Si este avión NO es prioritario y hay algún urgente esperando pista para aterrizar, cede el paso
                if (!esPrioritario && urgentesEsperandoAterrizar > 0) {
                    System.out.println("[PRIORIDAD] " + avion + " cede pista para " + tipoOperacion
                            + " (hay " + urgentesEsperandoAterrizar + " aterrizaje(s) urgente(s))");
                    wait();
                    continue;
                }

                // Buscamos una pista libre
                for (Pista pista : pistas) {
                    if (!pista.isOcupada()) {
                        pista.setOcupada(true);
                        pista.incrementarUsos();

                        // Registramos el tiempo de espera ÚNICAMENTE si la operación es un aterrizaje
                        if (esAterrizaje) {
                            long tiempoEsperaMs = System.currentTimeMillis() - inicioEspera;
                            if (avion.getCombustible() == EstadoCombustible.COMBUSTIBLE_BAJO) {
                                sumaEsperaBajoMs += tiempoEsperaMs;
                                totalAterrizajesBajo++;
                            } else {
                                sumaEsperaNormalMs += tiempoEsperaMs;
                                totalAterrizajesNormal++;
                            }
                        }

                        System.out.println("[PISTA] " + avion + " ocupa " + pista.getId()
                                + " para " + tipoOperacion + (esPrioritario ? " [PRIORIDAD]" : ""));
                        return pista;
                    }
                }

                // Todas las pistas están ocupadas -> esperamos a que se libere una
                System.out.println("[ESPERA PISTA] " + avion + " espera pista libre para " + tipoOperacion + "...");
                wait();
            }
        } finally {
            if (esPrioritario) {
                urgentesEsperandoAterrizar--;
                // Si ya no quedan urgentes esperando, avisamos a los aviones normales/despegues
                // por si quedaba otra pista libre mientras ellos cedían el paso.
                if (urgentesEsperandoAterrizar == 0) {
                    notifyAll();
                }
            }
        }
    }

    /**
     * PASOS 3 y 6 (segunda parte): Libera la Pista al terminar el aterrizaje o el despegue.
     */
    public synchronized void liberarPista(Pista pista, Avion avion, String fase) {
        pista.setOcupada(false);
        System.out.println("[PISTA LIBRE] " + avion + " libera " + pista.getId() + " tras " + fase);
        notifyAll(); // Despierta tanto a urgentes como a normales esperando pista
    }

    // ==================== GETTERS PARA EL RESUMEN FINAL ====================

    public Pista[] getPistas() {
        return pistas;
    }

    public PuertaEmbarque[] getPuertas() {
        return puertas;
    }

    public double getEsperaMediaNormalMs() {
        // Protección contra división por cero si no hubiese aviones normales
        return totalAterrizajesNormal == 0 ? 0.0 : (double) sumaEsperaNormalMs / totalAterrizajesNormal;
    }

    public double getEsperaMediaBajoMs() {
        // Protección contra división por cero si el 20% aleatorio no generase ningún avión bajo
        return totalAterrizajesBajo == 0 ? 0.0 : (double) sumaEsperaBajoMs / totalAterrizajesBajo;
    }

    public int getTotalAterrizajesNormal() {
        return totalAterrizajesNormal;
    }

    public int getTotalAterrizajesBajo() {
        return totalAterrizajesBajo;
    }
}
