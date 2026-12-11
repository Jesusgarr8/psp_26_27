package Unidad2.Examen2.ej1_bicicletas;

import java.util.List;

public class Montador extends Thread {
    //hilo consumidor
    private final int idMontador;
    private final Almacen almacen;
    private int bicicletasMontadas = 0;


    public Montador(int idMontador, Almacen almacen) {
        this.idMontador = idMontador;
        this.almacen = almacen;
    }


    @Override
    public void run() {
        try {
            while (true) {  //solo para cuando e llega null desde Almacen
                List<Pieza> bicicleta = almacen.montarBicicleta(idMontador, 1, 2);
                if (bicicleta == null) break; // Fin limpio
                bicicletasMontadas++;
                Thread.sleep(4000); //tarda 4 ssegundos
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getIdMontador() {
        return idMontador;
    }

    public int getBicicletasMontadas() {
        return bicicletasMontadas;
    }
}
