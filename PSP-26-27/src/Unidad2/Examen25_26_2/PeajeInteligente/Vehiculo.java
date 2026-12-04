package Unidad2.Examen25_26_2.PeajeInteligente;


import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Vehiculo extends Thread {
    private static final AtomicInteger contadorId = new AtomicInteger(1);
    private final int id;
    private final TipoVehiculo tipo;
    private int tiempoPago;
    private final GestorPeaje gestorPeaje;
    private final BarreraSalida barrera;


    public Vehiculo(GestorPeaje gestorPeaje, BarreraSalida barrera) {
        this.barrera = barrera;
        this.tipo = TipoVehiculo.values()[ThreadLocalRandom.current().nextInt((TipoVehiculo.values().length))];
        this.id = contadorId.getAndIncrement();
        this.tiempoPago = switch (this.tipo) {
            case MOTO -> 500;
            case COCHE -> 1000;
            case CAMION -> 2000;
        };
        this.gestorPeaje = gestorPeaje;

    }

    public int getTiempoPago() {
        return tiempoPago;
    }

    public void run(){
        try{
            CabinaPeaje cabina = gestorPeaje.asignarCabinar(this);
            cabina.pagar(this);
            gestorPeaje.liberarCabrina(cabina);
            barrera.pasarBarrera(this);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public String toString() {
        return "Vehiculo #" + id + " [" + tipo + ", " + tiempoPago + "ms]";
    }
}
