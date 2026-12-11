package Unidad2.Examen3_25_26.Ejercicio2;

import java.util.concurrent.atomic.AtomicInteger;

public class Botellin {
    private final static AtomicInteger contadorId = new AtomicInteger(0);
    private final int id;

    public Botellin() {
        this.id = contadorId.getAndIncrement();
    }

    @Override
    public String toString() {
        return "Botellin{" +
                "id=" + id +
                '}';
    }
}
