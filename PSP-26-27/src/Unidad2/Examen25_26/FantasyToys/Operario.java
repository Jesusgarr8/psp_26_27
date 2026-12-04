package Unidad2.Examen25_26.FantasyToys;

import Unidad2.EntregableU2.Ejercicio1.CajaAceituna;

public class Operario extends Thread {
    private final int id;
    private final double tiempo;
    private final int maxFabricado;
    private final CintaTransportadora cintaTransportadora; //importante añadirlo para el constructor del main

    public Operario(int id, double tiempo, int maxFabricado, CintaTransportadora cintaTransportadora) {
        this.id = id;
        this.tiempo = tiempo;
        this.maxFabricado = maxFabricado;
        this.cintaTransportadora = cintaTransportadora;
    }


    //tenemos que hacer un metodo que espere el tiempo que tarda en fabricar y luego cree todos los juguetes pedidos
    public void run() {
        try {
            for (int i = 0; i < maxFabricado; i++) {

                Thread.sleep((long) (tiempo * 1_000));
                Juguete juguete = new Juguete(id);
                cintaTransportadora.fabricarJuguete(juguete);

                System.out.println("Operario fabrica " + juguete + " ID operario: " + id);
            }

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            cintaTransportadora.operarioTerminado();
        }
    }
}
