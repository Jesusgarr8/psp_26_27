package Unidad2.Entregable25_26.Ejercicio1;


public class Panadero extends Thread{
    //3 panaderos
    //sera el hilo productor
    //intervalo de 2 segundos
    //producen 40 barras cada uno
    //pandero 1 mas rapido, 2 medio y 3 lento
    private final int idPanadero;
    private final int tiempoMs;
    private final int maxProduccion = 40;
    private final Almacen almacen;

    public Panadero(int idPanadero, int tiempoMs, Almacen almacen) {
        this.idPanadero = idPanadero;
        this.tiempoMs = tiempoMs;
        this.almacen = almacen;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < maxProduccion; i++) {
                Thread.sleep(tiempoMs);
                BarraPan barra = new BarraPan(this.idPanadero);
                almacen.hornearBarra(barra);
                System.out.println("Panadero " + idPanadero + " añade " + barra);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            almacen.productorTerminado(); // Siempre avisar al acabar
        }
    }
}
