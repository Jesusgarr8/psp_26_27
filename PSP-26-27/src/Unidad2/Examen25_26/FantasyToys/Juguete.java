package Unidad2.Examen25_26.FantasyToys;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Juguete {
    private final static AtomicInteger idJuguete = new AtomicInteger(1);
    private final TipoJuguete tipo;
    private final int peso;
    private final int operario;

    public Juguete(int operario) {
        this.tipo = TipoJuguete.values()[ThreadLocalRandom.current().nextInt((TipoJuguete.values().length))];
        this.peso = ThreadLocalRandom.current().nextInt(150, 401);;
        this.operario = operario;

    }

    @Override
    public String toString() {
        return "Juguete{" + "Tipo=" + tipo + ", Peso=" + peso + ", Operario=" + operario + '}';
    }

    public int getPeso() {
        return peso;
    }
}
