package Unidad2.Examen25_26.BuenaMesa;

public class Restaurante {
    static void main(String[] args) throws InterruptedException {


        BarraPase barraPase = new BarraPase(12, 4);
        Cocinero cocinero1 = new Cocinero(1, 25, 2000, barraPase);
        Cocinero cocinero2 = new Cocinero(2, 25, 2500, barraPase);
        Cocinero cocinero3 = new Cocinero(3, 25, 3000, barraPase);
        Cocinero cocinero4 = new Cocinero(4, 25, 3500, barraPase);

        Camarero camarero1 = new Camarero(1, barraPase);
        Camarero camarero2 = new Camarero(2, barraPase);
        Camarero camarero3 = new Camarero(3, barraPase);


        System.out.println("Los 4 hilos creados ");
        cocinero1.start();
        cocinero2.start();
        cocinero3.start();
        cocinero4.start();

        camarero1.start();
        camarero2.start();
        camarero3.start();

        cocinero1.join();
        cocinero2.join();
        cocinero3.join();
        cocinero4.join();

        camarero1.join();
        camarero2.join();
        camarero3.join();


        System.out.println("Todos los hilos han terminado");
    }
}

