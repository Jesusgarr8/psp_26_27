package Unidad2.Examen3_25_26.Ejercicio1;

import Unidad2.Examen25_26.BuenaMesa.Plato;

import java.util.concurrent.ThreadLocalRandom;

public class Granja extends Thread {
    //dos granjas
    //obtienen los jamones en intervalos de un segundo
    //cada granja produce 30 jamones
    //granja con nombre: Granja 1 y Granja2
    //la granja 2 es mas eficiente ??
    private final int idGranja;
    private final int produccion = 30;
    private final String nombre;
    private final int tiempoMs;
    private final Secadero secadero;

    public Granja(int idGranja, Secadero secadero) {
        this.idGranja = idGranja;
        this.nombre = "Granja " + idGranja;
        this.secadero = secadero;
        this.tiempoMs =  ThreadLocalRandom.current().nextInt(1, 1000);;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < produccion; i++) {
                Thread.sleep(tiempoMs);
                Jamon jamon = new Jamon(this.idGranja);
                secadero.traerJamon(jamon);
                System.out.println(nombre + " añade " + jamon);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            secadero.granjaTerminada(); // Siempre avisar al acabar
        }
    }


}
