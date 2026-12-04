package Unidad2.Examen25_26_2.PeajeInteligente;

import java.util.concurrent.atomic.AtomicInteger;

public class BarreraSalida {
    private final int id;
    private final int tiempoBarrera;
    private final AtomicInteger numCoches = new AtomicInteger();

    public BarreraSalida(int id, int tiempoBarrera) {
        this.id = id;
        this.tiempoBarrera = tiempoBarrera;
    }

    //no necesita wait ni notify porq solo es un hilo, no tiene que esperar a otros como si pasa en cabinas que son 3 diferentes.
    //Cuando sale del metodo vuelve a entrar otro vehiculo y ya.
    public synchronized void pasarBarrera(Vehiculo vehiculo) throws InterruptedException {
        Thread.sleep(tiempoBarrera);
        System.out.println("Cruza el vehiculo " + vehiculo);
        numCoches.getAndIncrement();
    }

    public AtomicInteger getNumCoches() {
        return numCoches;
    }
}
