package Unidad2.Examen2.ej1_bicicletas;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Pieza {
    //2 tipos
    private final static AtomicInteger contadorId = new AtomicInteger(1);
    private final int id;
    private final TipoPieza tipo;
    private final int peso;
    private final int idFabricante;

    public Pieza(int idFabricante) {
        this.idFabricante = idFabricante;
        this.id = contadorId.getAndIncrement();
        //fendra un peso y un tipo distinto depende del fabricante
        if (idFabricante == 1) {
            this.tipo = TipoPieza.CUADRO;
            this.peso = ThreadLocalRandom.current().nextInt(1800, 2601);
        } else {
            this.tipo = TipoPieza.RUEDA;
            this.peso = ThreadLocalRandom.current().nextInt(700, 1101);
        }
    }

    public TipoPieza getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        return "Pieza{" +
                ", id=" + id +
                ", tipo=" + tipo +
                ", peso=" + peso +
                ", idFabricante=" + idFabricante +
                '}';
    }

    public int getPeso() {
        return peso;
    }
}
