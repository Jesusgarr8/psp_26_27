package Unidad2.Examen25_26_2.PeajeInteligente;

import java.util.concurrent.atomic.AtomicInteger;

public class CabinaPeaje {
    private final int id;
    private final AtomicInteger numVehiculos = new AtomicInteger();
    private boolean ocupado = false;

    public CabinaPeaje(int id) {
        this.id = id;
    }

    public void pagar(Vehiculo vehiculo) throws InterruptedException {
            Thread.sleep(vehiculo.getTiempoPago());
            numVehiculos.incrementAndGet();
            System.out.println("Pago completado en cabina " + id);
        }

    public boolean isOcupado() {
        return ocupado;
    }

    public void setOcupado(boolean ocupado) {
        this.ocupado = ocupado;
    }

    public int getId() {
        return id;
    }

    public AtomicInteger getNumVehiculos() {
        return numVehiculos;
    }
}
