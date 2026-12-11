package Unidad2.Examen3_25_26.Ejercicio2;

import java.util.concurrent.atomic.AtomicInteger;

public class Alumno extends Thread {
    //beben botellines del cubo
    //si el cubo esta vacio esperan a q se llene
    //son 6
    //beben un total de botellines
    //tiempo de espera diferente. va aumentando por cada botellin e tEspera * 2 para el segundo, tEspera * 3 para el tercero, y así sucesivamente.
    //queremos clcular el tiempo que cada alumno tarda en beber

    private final int idAlumno;
    private final int tEspera;
    private final AtomicInteger contadorBotellines = new AtomicInteger(1);
    private final Cubo cubo;
    private int numBotellines;


    public Alumno(int idAlumno, int tEspera, Cubo cubo) {
        this.idAlumno = idAlumno;
        this.tEspera = tEspera;
        this.cubo = cubo;

    }

    public void run(){
        //if cubo vacio
        //wait();
        //si no esta vacio llamaras al metodo cogerCerveza
        //y notifyall pa ver si el cubo se ha vaciado
        while(true)
        try {
            if (cubo.isAcabado()) {
                break;
            }
            cubo.cogerCerveza(this);
            numBotellines = contadorBotellines.getAndIncrement();
            Thread.sleep((long) tEspera * numBotellines);

            System.out.println("El alumno  " + idAlumno + " se ha bebido un botellin, espera " + tEspera * numBotellines + " milisegundos");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
