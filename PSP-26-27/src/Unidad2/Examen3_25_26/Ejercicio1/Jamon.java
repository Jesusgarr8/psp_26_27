package Unidad2.Examen3_25_26.Ejercicio1;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Jamon {
    private final static AtomicInteger contadorId = new AtomicInteger(0);
    private final int id;
    private final double peso;
    private final int idGranja;

    public Jamon( int idGranja) {
        this.id = contadorId.getAndIncrement();
        this.peso  = ThreadLocalRandom.current().nextDouble(6, 10);
        this.idGranja = idGranja;
    }

    @Override
    public String toString() {
        return "Jamon{" +
                "id=" + id +
                ", peso=" + peso +
                ", idGranja=" + idGranja +
                '}';
    }
}
