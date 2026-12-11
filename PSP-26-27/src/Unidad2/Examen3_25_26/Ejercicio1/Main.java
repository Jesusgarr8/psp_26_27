package Unidad2.Examen3_25_26.Ejercicio1;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Secadero secadero = new Secadero();

        Granja granja1 = new Granja(1, secadero);
        Granja granja2 = new Granja(2, secadero);
        Mensajero mensajero = new Mensajero(1, secadero);
        System.out.println("Hilos creados");

        granja1.start();
        granja2.start();
        mensajero.start();

        granja1.join();
        granja2.join();
        mensajero.join();

        System.out.println("acabao");
    }
}
