package Unidad2.Examen2.ej1_bicicletas;


public class Fabricante extends Thread {
    //hilo productor
    private final int idFabricante;
    private final double tiempo;
    private final int maxPiezas = 15;
    private final Almacen almacen;
    private int piezasFabricadas = 0;

    public Fabricante(int idFabricante, double tiempo, Almacen almacen) {
        this.idFabricante = idFabricante;
        this.tiempo = tiempo;
        this.almacen = almacen;
    }


    public void run() {
        try {
            for (int i = 0; i < maxPiezas; i++) {   //fabrica un numero de piezas determinado
                Thread.sleep((long) (tiempo * 1000));   //tiempo que tarda en fabricar la pieza
                Pieza pieza = new Pieza(idFabricante);
                almacen.guardarPieza(pieza);
                piezasFabricadas++;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            almacen.fabricanteTerminado();  // avisar al acabar
        }
    }

    public int getPiezasFabricadas() {
        return piezasFabricadas;
    }

    public int getIdFabricante() {
        return idFabricante;
    }
}
