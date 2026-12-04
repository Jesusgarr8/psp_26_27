package Unidad2.EntregableU2.Ejercicio1;

public class Main {
    static void main(String[] args) throws InterruptedException {
        Tolva tolva = new Tolva(10, 3);

        Recolector recolector1 = new Recolector(1, 1.5, 20, tolva);
        Recolector recolector2 = new Recolector(2, 2, 20, tolva);
        Recolector recolector3 = new Recolector(3, 2.5, 20, tolva);

        Prensa prensa1 = new Prensa(1, tolva);
        Prensa prensa2 = new Prensa(2, tolva);
        System.out.println("hilos creados");

        recolector1.start();
        recolector2.start();
        recolector3.start();
        prensa1.start();
        prensa2.start();

        recolector1.join();
        recolector2.join();
        recolector3.join();
        prensa1.join();
        prensa2.join();

        System.out.println("terminado");
    }
}
