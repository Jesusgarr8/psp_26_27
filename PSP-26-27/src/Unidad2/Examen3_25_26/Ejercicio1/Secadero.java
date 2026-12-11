package Unidad2.Examen3_25_26.Ejercicio1;

import java.util.ArrayList;
import java.util.List;

public class Secadero {
    private final List<Jamon> jamones = new ArrayList<>();
    private final int capacidadMax = 10;
    private boolean produccionTerminada = false;
    private int granjasActivas = 2;



    public Secadero() {
    }

    // Llamado por Productores
    public synchronized void traerJamon(Jamon jamon) throws InterruptedException {
        while (jamones.size() >= capacidadMax) {
            wait(); // Lleno: esperar hueco
        }
        jamones.add(jamon);
        System.out.println("[Secadero] Añadido " + jamon + " | Jamones en secadero: " + jamones.size() + "/" + capacidadMax);
        notifyAll(); // Avisar a consumidores
    }

    // Llamado por Consumidores (devuelve null cuando ya no queda nada que procesar)
    public synchronized List<Jamon> sacarTanda(int tamanoTanda) throws InterruptedException {
        while (jamones.size() < tamanoTanda && !produccionTerminada) {
            wait(); // No hay suficientes y siguen produciendo: esperar
        }
        if (jamones.isEmpty() && produccionTerminada) {
            return null; // Señal de fin limpio
        }
        int cantidad = Math.min(tamanoTanda, jamones.size());
        List<Jamon> tanda = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            tanda.add(jamones.remove(0));
        }
        notifyAll(); // Avisar a productores de que hay hueco
        return tanda;
    }

    // Cada productor llama a esto en su bloque finally o al terminar su bucle for
    public synchronized void granjaTerminada() {
        granjasActivas--;
        if (granjasActivas == 0) {
            produccionTerminada = true;
            notifyAll(); // CLAVE: despierta a consumidores dormidos para que salgan
        }
    }
}