package Unidad2.Entregable25_26.Ejercicio1;

public class Main {
    static void main(String[] args) throws InterruptedException {
        Almacen almacen = new Almacen(3);

        Panadero panadero1 = new Panadero(1, 1800, almacen);
        Panadero panadero2 = new Panadero(2, 2000, almacen);
        Panadero panadero3 = new Panadero(3, 2200, almacen);

        Repartidor repartidor1 = new Repartidor(1, almacen);
        Repartidor repartidor2 = new Repartidor(2, almacen);
        System.out.println("Hilos creados");

        panadero1.start();
        panadero2.start();
        panadero3.start();

        repartidor1.start();
        repartidor2.start();


        panadero1.join();
        panadero2.join();
        panadero3.join();
        repartidor1.join();
        repartidor2.join();

        System.out.println("Todos los hilos han finalizado");
    }
}
