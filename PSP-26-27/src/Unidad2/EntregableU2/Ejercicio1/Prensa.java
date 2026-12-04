package Unidad2.EntregableU2.Ejercicio1;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Prensa extends Thread {
    //consumidor

    private final int id;
    private static final AtomicInteger idCaja = new AtomicInteger(1);
    private int pesoTotal = 0;
    private double litrosObtenidos = 0;
    private final Tolva tolva;

    public Prensa(int id, Tolva tolva) {
        this.id = id;
        this.tolva = tolva;
    }

    private double calcularLitros(CajaAceituna caja, int peso) {
        double rendimiento = 0;

        switch (caja.getTipoCaja()) {
            case PICUAL:
                rendimiento = 0.22;
                break;
            case HOJIBLANCA:
                rendimiento = 0.18;
                break;
            case ARBEQUINA:
                rendimiento = 0.20;
                break;
        }
        litrosObtenidos =peso * rendimiento;
        return  litrosObtenidos;
    }

    public void run() {
        while (true) {
            try {
                List<CajaAceituna> caja = tolva.retirarCaja(3);
                if (caja == null) break;
                pesoTotal = 0;
                for (int i = 0; i < caja.size(); i++) {
                    pesoTotal += caja.get(i).getPeso();
                }
                calcularLitros(caja.get(0),  pesoTotal);
                System.out.println("Prensa " + id + " Caja: " + caja + " ID:" + idCaja.getAndIncrement() + " Peso:" + pesoTotal + " Litros:  " + litrosObtenidos);

                Thread.sleep(6000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
