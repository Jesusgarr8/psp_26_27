package Unidad2.Examen3_25_26.Ejercicio1;



import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Mensajero extends Thread{
    //hilo del consumidor
    //saca tandas de 3 jamones cada 300 ms
    //imprime el lote con su id
    private final int idMensajero;
    private final int tamanoTanda = 3;
    private final int tiempoMs = 300;
    private final Secadero secadero;
    private static final AtomicInteger idTanda = new AtomicInteger(1);


    public Mensajero(int idMensajero, Secadero secadero) {
        this.idMensajero = idMensajero;
        this.secadero = secadero;
    }

    @Override
    public void run() {
        try {
            while (true) {
                List<Jamon> tanda = secadero.sacarTanda(tamanoTanda);
                if (tanda == null) break; // Fin limpio
                System.out.println("Mensajero " + idMensajero + " recoge " + tanda +" ID: " + idTanda.getAndIncrement());
                Thread.sleep(tiempoMs);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
