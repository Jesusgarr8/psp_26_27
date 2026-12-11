package Unidad2.Examen2.ej2_montana_rusa;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Visitante extends Thread {
    //20 visitantes
    private final static AtomicInteger contadorId = new AtomicInteger(1);
    private final int id;
    private final TipoEntrada entrada;
    private final int tiempoVueltaMs;
    private final int numVeces;
    private final Parque parque;
    private final Vagon vagon;

    public Visitante(Parque parque, Vagon vagon) {
        this.parque = parque;
        this.vagon = vagon;
        this.id = contadorId.getAndIncrement();
        this.entrada = TipoEntrada.values()[ThreadLocalRandom.current().nextInt((TipoEntrada.values().length))];
        this.tiempoVueltaMs = ThreadLocalRandom.current().nextInt(1000, 3001);
        ;
        if (entrada.equals(TipoEntrada.ANUAL)) {
            this.numVeces = 2;
        } else {
            this.numVeces = 1;
        }
    }

    public void run() {
        for (int i = 0; i < numVeces; i++) {

            try {
                parque.montar(vagon, this);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public String toString() {
        return "Visitante{" +
                "id=" + id +
                ", entrada=" + entrada +
                ", tiempoVueltaMs=" + tiempoVueltaMs +
                ", numVeces=" + numVeces +
                '}';
    }

    @Override
    public long getId() {
        return id;
    }
}
