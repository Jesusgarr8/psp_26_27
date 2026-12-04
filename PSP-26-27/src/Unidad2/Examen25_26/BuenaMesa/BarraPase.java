package Unidad2.Examen25_26.BuenaMesa;

import java.util.ArrayList;
import java.util.List;

public class BarraPase {
    private final List<Plato> platos = new ArrayList<>();
    private final int capacidadMax;
    private int productoresActivos;
    private boolean produccionTerminada = false;

    public BarraPase(int capacidadMax, int numProductores) {
        this.capacidadMax = capacidadMax;
        this.productoresActivos = numProductores;
    }

    // Llamado por Productores
    public synchronized void colocarPlato(Plato item) throws InterruptedException {
        while (platos.size() >= capacidadMax) {
            wait(); // Lleno: esperar hueco
        }
        platos.add(item);
        System.out.println("[Barra] Añadido " + item + " | Platos en barra: " + platos.size() + "/" + capacidadMax);
        notifyAll(); // Avisar a consumidores
    }

    // Llamado por Consumidores (devuelve null cuando ya no queda nada que procesar)
    public synchronized List<Plato> sacarTanda(int tamanoTanda) throws InterruptedException {
        while (platos.size() < tamanoTanda && !produccionTerminada) {
            wait(); // No hay suficientes y siguen produciendo: esperar
        }
        if (platos.isEmpty() && produccionTerminada) {
            return null; // Señal de fin limpio
        }
        int cantidad = Math.min(tamanoTanda, platos.size());
        List<Plato> tanda = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            tanda.add(platos.remove(0));
        }
        notifyAll(); // Avisar a productores de que hay hueco
        return tanda;
    }

    // Cada productor llama a esto en su bloque finally o al terminar su bucle for
    public synchronized void productorTerminado() {
        productoresActivos--;
        if (productoresActivos == 0) {
            produccionTerminada = true;
            notifyAll(); // CLAVE: despierta a consumidores dormidos para que salgan
        }
    }
}