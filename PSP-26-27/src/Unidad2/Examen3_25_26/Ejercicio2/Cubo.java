package Unidad2.Examen3_25_26.Ejercicio2;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Cubo {
    //se sirven botellines. Capacidad: 5
    private final int capacidadMaxima = 5;
    private final List<Botellin> botellines = new ArrayList<>();
    private final int objetivoBotellines;
    private boolean acabado = false;
    private final AtomicInteger contadorBotellin = new AtomicInteger(0);
    private int numBotellines;

    public Cubo(int objetivoBotellines) {
        this.objetivoBotellines = objetivoBotellines;
        this.numBotellines = contadorBotellin.getAndIncrement();
    }

    public synchronized void llenarCubo(Camarero camarero, Botellin botellin) throws InterruptedException {
        while (!botellines.isEmpty()){
            wait();
        }
        if(numBotellines >= objetivoBotellines){
            acabado = true;
        }
        if(!acabado){
            for (int i = 0; i < capacidadMaxima; i++){
                botellines.add(botellin);
            }
            notifyAll();
        }
    }

    public synchronized void cogerCerveza(Alumno alumno) throws InterruptedException {
       while (botellines.isEmpty()){
        wait();
       }
       if(numBotellines >= objetivoBotellines){
           acabado = true;
       }
       botellines.removeFirst();

       numBotellines =  contadorBotellin.getAndIncrement();
        System.out.println("numbotellines" + numBotellines);
       notifyAll();
    }



    @Override
    public String toString() {
        return "Cubo{" +
                "capacidadMaxima=" + capacidadMaxima +
                ", botellines=" + botellines +
                ", objetivoBotellines=" + objetivoBotellines +
                ", acabado=" + acabado +
                ", contadorBotellin=" + contadorBotellin +
                '}';
    }

    public boolean isAcabado() {
        return acabado;
    }

    public void setAcabado(boolean acabado) {
        this.acabado = acabado;
    }
}
