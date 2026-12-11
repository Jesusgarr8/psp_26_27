package Unidad2.Examen2.ej1_bicicletas;

public class Main {
    static void main(String[] args) throws InterruptedException {
        Almacen almacen = new Almacen();

        Fabricante fabricante1 = new Fabricante(1, 2.5, almacen);
        Fabricante fabricante2 = new Fabricante(2, 1.5, almacen);
        Fabricante fabricante3 = new Fabricante(3, 2.0, almacen);

        Montador montador1 = new Montador(1, almacen);
        Montador montador2 = new Montador(2, almacen);

        System.out.println("Todos los hilos creados");

        //iniciamos los hilos
        fabricante1.start();
        fabricante2.start();
        fabricante3.start();
        montador1.start();
        montador2.start();

        fabricante1.join();
        fabricante2.join();
        fabricante3.join();
        montador1.join();
        montador2.join();

        System.out.println("Hilos acabados");
        System.out.println("Resumen final");
        System.out.println("Fabricante " + fabricante1.getIdFabricante() + " ha producido " + fabricante1.getPiezasFabricadas());
        System.out.println("Fabricante " + fabricante2.getIdFabricante() + " ha producido " + fabricante2.getPiezasFabricadas());
        System.out.println("Fabricante " + fabricante3.getIdFabricante() + " ha producido " + fabricante3.getPiezasFabricadas());
        System.out.println("Montador " + montador1.getIdMontador() + " ha montado " + montador1.getBicicletasMontadas());
        System.out.println("Montador " + montador2.getIdMontador() + " ha montado " + montador2.getBicicletasMontadas());
        double numBicicleta = montador1.getBicicletasMontadas() + (double) montador2.getBicicletasMontadas() / 1000;
        System.out.println("Peso medio de las biciletas: " + almacen.getPesoTotal() / numBicicleta + " kg");
        System.out.println();

        System.out.println("Hace más ruido árbol que cae que bosque que crece");
        System.out.println("Proverbio popular");
    }
}
