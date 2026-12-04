package Unidad2.EntregableU2.Ejercicio1;


public class Recolector extends Thread {
    //productor (trae las cajas de aceitunas)
    private final int id;
    private final double tiempo;
    private final int maxFabricado;
    private final Tolva tolva;

    public Recolector(int id, double tiempo, int maxFabricado, Tolva tolva) {
        this.id = id;
        this.tiempo = tiempo;
        this.maxFabricado = maxFabricado;
        this.tolva = tolva;
    }

    public void run() {
        try {
            for (int i = 0; i < maxFabricado; i++) {

                Thread.sleep((long) (tiempo * 1_000));
                CajaAceituna caja = new CajaAceituna(id);
                tolva.traerCaja(caja);

                System.out.println("Recolector lleva " + caja + " ID recolector: " + id);
            }

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            tolva.recolectorTerminado();
        }
    }
}
