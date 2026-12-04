package Unidad2.EntregableU2.Ejercicio2;


import java.util.Arrays;

public class Aeropuerto {
    //2 pistas y 4 puertas de embarque. 12 aviones intervale entre 0.5 y 1.5 segundos (aleatorio)
    private final Pista[] pistas;
    private final PuertaEmbarque[] puertas;
    private int avionesCombustibleBajo = 0;
    private int pasajerosTotales = 0;
    private long esperaNormal = 0;
    private long esperaBajo = 0;
    private int avionesNormales = 0;
    private int avionesBajos = 0;

    public Aeropuerto(int numPistas, int numPuertas) {
        this.pistas = new Pista[numPistas];
        this.puertas = new PuertaEmbarque[numPuertas];

        for (int i = 0; i < pistas.length; i++) {
            pistas[i] = new Pista("PISTA-" + (i + 1));
        }

        for (int i = 0; i < puertas.length; i++) {
            puertas[i] = new PuertaEmbarque("PUERTA-" + (i + 1));
        }
    }

    public synchronized void liberarPuerta(PuertaEmbarque puerta) {
        if (puerta.isOcupado()) {
            puerta.setOcupado(false);
            notifyAll(); //avisa a todos
        }
    }

    public synchronized void liberarPista(Pista pista) {
        if (pista.isOcupado()) {
            pista.setOcupado(false);
            notifyAll(); //avisa a todos
        }
    }

    public synchronized PuertaEmbarque reservarPuerta(Avion avion) throws InterruptedException {
        while (true) {
            for (int i = 0; i < puertas.length; i++) {
                if (!puertas[i].isOcupado()) {
                    puertas[i].setOcupado(true);
                    puertas[i].incrementarUsos();
                    System.out.println("Avion asignado a puerta" + avion);
                    return puertas[i]; //sale del for
                }
            }
            wait(); //espera a q se libere una puerta
        }
    }

    public synchronized Pista solicitarPista(Avion avion, boolean aterrizaje) throws InterruptedException {
        boolean prioritario = aterrizaje = avion.getCombustible() == EstadoCombustible.COMBUSTIBLE_BAJO;

        if (prioritario) { //si es prioritario se añade al contador
            avionesCombustibleBajo++;
        }
        while (true) {
            if (!prioritario && avionesCombustibleBajo > 0) {
                wait();
                continue;
            }
            for (int i = 0; i < pistas.length; i++) {
                if (!pistas[i].isOcupado()) {
                    pistas[i].setOcupado(true);
                    pistas[i].incrementarUsos();
                    if (prioritario) {
                        avionesCombustibleBajo--; // Ya tiene pista, deja de esperar
                        notifyAll(); // Despierta a normales por si quedan otras pistas libres
                    }
                    System.out.println("Avion asignado a pista" + avion);
                    return pistas[i]; //sale del for
                }
            }
            wait(); //espera a q se libere una pista
        }
    }

    //metodos para registrar las estadisticas finales
    public synchronized void registrarPasajeros(int pasajeros) {
        pasajerosTotales += pasajeros;
    }

    public synchronized void registrarEspera(EstadoCombustible combustible, long tiempo) {
        if (combustible == EstadoCombustible.COMBUSTIBLE_BAJO) {
            esperaBajo += tiempo;
            avionesBajos++;
        } else {
            esperaNormal += tiempo;
            avionesNormales++;
        }
    }


    public Pista[] getPistas() {
        return pistas;
    }

    public PuertaEmbarque[] getPuertas() {
        return puertas;
    }

    public int getPasajerosTotales() {
        return pasajerosTotales;
    }

    public long getEsperaNormal() {
        return esperaNormal;
    }

    public long getEsperaBajo() {
        return esperaBajo;
    }

    public int getAvionesNormales() {
        return avionesNormales;
    }

    public int getAvionesBajos() {
        return avionesBajos;
    }

    public int getAvionesCombustibleBajo() {
        return avionesCombustibleBajo;
    }

    @Override
    public String toString() {
        return "Aeropuerto{" +
                "pistas=" + Arrays.toString(pistas) +
                ", puertas=" + Arrays.toString(puertas) +
                ", avionesCombustibleBajo=" + avionesCombustibleBajo +
                '}';
    }
}
