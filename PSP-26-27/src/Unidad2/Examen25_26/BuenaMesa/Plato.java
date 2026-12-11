package Unidad2.Examen25_26.BuenaMesa;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Plato {
    //atributos del plato
    private static final AtomicInteger contadorId = new AtomicInteger(1);
    private final int id;
    private final TipoPlato tipo;
    private final double tiempoPreparacion;
    private final int idCocinero;

    //constructor
    public Plato(int idCocinero, double tiempoPreparacion) {
        this.idCocinero = idCocinero;
        this.tipo = TipoPlato.values()[ThreadLocalRandom.current().nextInt((TipoPlato.values().length))];
        this.tiempoPreparacion = tiempoPreparacion;
        this.id = contadorId.getAndIncrement();
    }

    public TipoPlato getTipo() { return tipo; }
    //to string
    @Override
    public String toString() {
        return "Plato #" + id + " [" + tipo + ", Cocinero " + idCocinero + ", " + tiempoPreparacion + "s]";    }
}
