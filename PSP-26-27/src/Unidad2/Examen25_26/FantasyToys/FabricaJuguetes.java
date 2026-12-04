package Unidad2.Examen25_26.FantasyToys;

public class FabricaJuguetes {
     static void main(String[] args) throws InterruptedException {
        CintaTransportadora cinta = new CintaTransportadora(20, 3);

        Operario operario1 = new Operario(1, 1.8, 35, cinta);
        Operario operario2 = new Operario(2, 2.2, 35, cinta);
        Operario operario3 = new Operario(3, 2.6, 35, cinta);

        Empaquetador empaquetador1 = new Empaquetador(1, cinta);
        Empaquetador empaquetador2 = new Empaquetador(2, cinta);

        //empezamos los hilos
        System.out.println("Hilos creados");
        operario1.start();
        operario2.start();
        operario3.start();

        empaquetador1.start();
        empaquetador2.start();

        operario1.join();
        operario2.join();
        operario3.join();

        empaquetador1.join();
        empaquetador2.join();

        System.out.println("Todos los hilos han terminado");
    }
}
