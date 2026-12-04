package Unidad2.EntregableU2.Ejercicio1;


import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class CajaAceituna {
    private final static AtomicInteger idCaja = new AtomicInteger(1);
    private final int id;
    private final Variedad tipoCaja;
    private final int peso;
    private final int idRecolector;

    public CajaAceituna(int idRecolector) {
        this.id = idCaja.getAndIncrement();
        this.idRecolector = idRecolector;
        this.tipoCaja = Variedad.values()[ThreadLocalRandom.current().nextInt((Variedad.values().length))];
        this.peso = ThreadLocalRandom.current().nextInt(18, 26);
    }

    @Override
    public String toString() {
        return "CajaAceituna{" +
                "idCaja=" + id +
                ", tipoCaja=" + tipoCaja +
                ", peso=" + peso +
                ", idRecolector=" + idRecolector +
                '}';
    }

    public int getPeso() {
        return peso;
    }

    public Variedad getTipoCaja() {
        return tipoCaja;
    }
}
