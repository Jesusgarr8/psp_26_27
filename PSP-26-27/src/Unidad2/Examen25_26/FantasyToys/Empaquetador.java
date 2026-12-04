package Unidad2.Examen25_26.FantasyToys;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Empaquetador extends Thread {
    private final int id;
    private static final AtomicInteger idCaja = new AtomicInteger(1); //importante que sea static
    private int pesoTotal = 0;
    private final CintaTransportadora cintaTransportadora;

    public Empaquetador(int id, CintaTransportadora cintaTransportadora) {
        this.id = id;
        this.cintaTransportadora = cintaTransportadora;
    }

    public void run() {
        while (true) {
            try {
                List<Juguete> caja = cintaTransportadora.empaquetarCaja(6);
                if (caja == null) break;
                pesoTotal = 0;
                for (int i = 0; i < caja.size(); i++) {
                    pesoTotal += caja.get(i).getPeso();
                }
                System.out.println("Prensa " + id + " Caja: " + caja + " ID:" + idCaja.getAndIncrement() + " Peso:" + pesoTotal);

                Thread.sleep(4000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
