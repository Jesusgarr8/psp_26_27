package molde3;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * [ADAPTAR] Recurso individual dentro del pool.
 * Ejemplos: CabinaPeaje, Pista, PuertaEmbarque, Elevador...
 */
public class PuestoAtencion {

    private final int id;
    private boolean ocupado = false;

    // SIN static: cada puesto lleva sus propios contadores independientes
    private final AtomicInteger atendidos = new AtomicInteger(0);
    private final AtomicInteger recaudado = new AtomicInteger(0);

    public PuestoAtencion(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public void ocupar() {
        this.ocupado = true;
    }

    public void liberar() {
        this.ocupado = false;
    }

    public void registrarOperacion(int importe) {
        atendidos.incrementAndGet();
        recaudado.addAndGet(importe);
    }

    public int getAtendidos() {
        return atendidos.get();
    }

    public int getRecaudado() {
        return recaudado.get();
    }
}
