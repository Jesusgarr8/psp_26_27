package Unidad2.EntregableU2.Ejercicio2;

import java.util.concurrent.atomic.AtomicInteger;

public class PuertaEmbarque {
    private final String id;
    private final AtomicInteger numUsos = new AtomicInteger();
    private boolean ocupado = false;

    public PuertaEmbarque(String id) {
        this.id = id;
    }

    public void incrementarUsos() {
        numUsos.getAndIncrement();
    }


    public boolean isOcupado() {
        return ocupado;
    }

    public void setOcupado(boolean ocupado) {
        this.ocupado = ocupado;
    }

    public String getId() {
        return id;
    }

    public AtomicInteger getNumUsos() {
        return numUsos;
    }

    @Override
    public String toString() {
        return "PuertaEmbarque{" +
                "id='" + id + '\'' +
                ", numUsos=" + numUsos +
                ", ocupado=" + ocupado +
                '}';
    }
}
