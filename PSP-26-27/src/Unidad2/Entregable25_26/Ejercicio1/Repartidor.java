package Unidad2.Entregable25_26.Ejercicio1;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Repartidor extends Thread{
    //hilo consumirdor
    //2 repartidores, recogen tandas de 5 barras cada 4 segundos
    //Tanda tiene id, id del repartidor e info de los panes
    private final int idRepartidor;
    private final int tamanoTanda = 5;
    private final int tiempoMs = 4000;
    private final Almacen almacen;
    private static final AtomicInteger idTanda = new AtomicInteger(1);


    public Repartidor(int idRepartidor, Almacen almacen) {
        this.idRepartidor = idRepartidor;
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            while (true) {
                List<BarraPan> tanda = almacen.recogerTanda(5);
                if (tanda == null) break; // Fin limpio
                System.out.println("Repartidor " + idRepartidor + " recoge " + tanda +" ID: " + idTanda.getAndIncrement());
                Thread.sleep(tiempoMs);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

