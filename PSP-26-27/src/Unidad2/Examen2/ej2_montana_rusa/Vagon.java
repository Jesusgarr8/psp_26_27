package Unidad2.Examen2.ej2_montana_rusa;

import java.util.ArrayList;
import java.util.List;

public class Vagon extends Thread {
    //embarque : los visitantes suben mientras queden asientos libres.
    //Sale cuando: esta lleno o han pasado 2 segundos desde que subio el primer visitante (hay que usar wait(timeout))
    // o  - Hay al menos un pasajero y ya no quedan viajes pendientes de ningún visitante (no va a subir nadie más).
    //recorrida dura 3 s no se sube ni baja nadie
    //se bajan los pasajeros (no puede subir nadie hasta que se bajen todos)
    private final int numAsientos;
    private final Parque parque;
    private boolean vagonLleno = false;
    private List<Visitante> pasajeros = new ArrayList<>();
    private boolean abierto = true;

    public Vagon(int numAsientos, Parque parque) {
        this.numAsientos = numAsientos;
        this.parque = parque;
    }

    public void run() {
        //Paso 1: Embarque, suben pasajeros en Visitante
        //Paso 2: salida
        try {
            parque.salida(this);
            //Paso 3
            parque.desembarque(this);

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    public boolean isVagonLleno() {
        return vagonLleno;
    }

    public List<Visitante> getPasajeros() {
        return pasajeros;
    }

    public int getNumAsientos() {
        return numAsientos;
    }

    public boolean isAbierto() {
        return abierto;
    }

    public void setAbierto(boolean abierto) {
        this.abierto = abierto;
    }
}
