package Unidad2.EntregableU2.Ejercicio2;


import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Avion extends Thread {
    //necesita una pista y una puerta de embarque
    private final static AtomicInteger contadorId = new AtomicInteger();
    private final int id;
    private final TipoAvion tipo;
    private EstadoCombustible combustible;
    private int pasajeros;
    private double tiempoPuerta;
    private final Aeropuerto aeropuerto;

    public Avion(Aeropuerto aeropuerto) {
        this.id = contadorId.getAndIncrement();
        this.tipo = TipoAvion.values()[ThreadLocalRandom.current().nextInt((TipoAvion.values().length))];
        this.aeropuerto = aeropuerto;
    }

    private void estadisticasAvion() {
        switch (tipo) {
            case REGIONAL:
                pasajeros = ThreadLocalRandom.current().nextInt(50, 91);
                tiempoPuerta = ThreadLocalRandom.current().nextDouble(2, 3);
                break;
            case MEDIO:
                pasajeros = ThreadLocalRandom.current().nextInt(120, 201);
                tiempoPuerta = ThreadLocalRandom.current().nextDouble(3, 4);
                break;
            case LARGO_RADIO:
                pasajeros = ThreadLocalRandom.current().nextInt(250, 401);
                tiempoPuerta = ThreadLocalRandom.current().nextDouble(5, 6);
                break;
        }
    }

    private void estadoCombustible() {
        int aleatorio = ThreadLocalRandom.current().nextInt(100);

        if (aleatorio < 20) {
            combustible = EstadoCombustible.COMBUSTIBLE_BAJO;
        } else {
            combustible = EstadoCombustible.COMBUSTIBLE_NORMAL;
        }
    }


    public void run() {
        estadisticasAvion();
        estadoCombustible();
        try {
            PuertaEmbarque puerta = aeropuerto.reservarPuerta(this);

            long inicio = System.nanoTime(); //guardamos el tiempo inicial
            Pista pista = aeropuerto.solicitarPista(this, true); //aterrizaje
            long tiempoEspera = System.nanoTime() - inicio;
            aeropuerto.registrarEspera(combustible, tiempoEspera); //registramos el tiempo de espera

            Thread.sleep(1000); //el avion tarda un segundo en aterrizar

            aeropuerto.liberarPista(pista); //liberamos la pista
            Thread.sleep((long) (tiempoPuerta * 1000)); //tiempo de embarque y desembarque de pasajeros

            aeropuerto.registrarPasajeros(pasajeros); //calculamos num de pasajeros
            pista = aeropuerto.solicitarPista(this, false); //despegue

            aeropuerto.liberarPuerta(puerta);
            Thread.sleep(1000); //el avion tarda un segundo en despegar
            aeropuerto.liberarPista(pista);

        } catch (RuntimeException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public TipoAvion getTipo() {
        return tipo;
    }

    public EstadoCombustible getCombustible() {
        return combustible;
    }

    public int getPasajeros() {
        return pasajeros;
    }

    public double getTiempoPuerta() {
        return tiempoPuerta;
    }

    @Override
    public String toString() {
        return "Avion{" +
                "id=" + id +
                ", tipo=" + tipo +
                ", combustible=" + combustible +
                ", pasajeros=" + pasajeros +
                ", tiempoPuerta=" + tiempoPuerta +
                '}';
    }
}
