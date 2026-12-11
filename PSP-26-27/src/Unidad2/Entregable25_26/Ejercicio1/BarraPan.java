package Unidad2.Entregable25_26.Ejercicio1;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class BarraPan {
    //id unico, peso entre 200 y 300, identificador del panadero
    private final static AtomicInteger contadorId = new AtomicInteger(1);
    private final int id;
    private final int peso;
    private final int idPanadero;

    public BarraPan(int idPanadero) {
        this.id = contadorId.getAndIncrement();
        this.peso = ThreadLocalRandom.current().nextInt(200, 301);
        this.idPanadero = idPanadero;
    }

    @Override
    public String toString() {
        return "BarraPan{" +
                "id=" + id +
                ", peso=" + peso +
                ", idPanadero=" + idPanadero +
                '}';
    }
}
