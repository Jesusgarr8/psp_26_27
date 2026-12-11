package Unidad2.Entregable25_26.Ejercicio1;


import java.util.ArrayList;
import java.util.List;

public class Almacen {
    //almacena barraPan
    //capacidad max de 15
    private final List<BarraPan> barras = new ArrayList<>();
    private final int maxCapacidad = 15;
    private boolean produccionTerminada = false;
    private int panaderosActivos;

    public Almacen(int numPanaderos) {
        this.panaderosActivos = numPanaderos;
    }

    //metodos que debe implementar: hornearBarra, recogerTanda, terminarPanadero

    public synchronized void hornearBarra(BarraPan barra) throws InterruptedException {
        while(barras.size() >= maxCapacidad){
            wait();
        }if(!produccionTerminada){ //si no ha acabado la produccion metemos la barra en el almacen y llamamos a los repartidores
            barras.add(barra);
            System.out.println("[Almacen] Añadido " + barra + " | Barras en almacen: " + barras.size() + "/" + maxCapacidad);
            notifyAll();
        }
    }

    public synchronized List<BarraPan> recogerTanda(int tamanoTanda) throws InterruptedException {

        while (barras.size() < tamanoTanda && !produccionTerminada) {
            wait();
        }
        if (produccionTerminada && barras.isEmpty()) {
            return null;
        }
        List<BarraPan> tanda = new ArrayList<>(); //creamos la lista de la tanda de barras a recoger
        int cantidad = Math.min(tamanoTanda, barras.size());
        for (int i = 0; i < cantidad; i++) {
            tanda.add(barras.remove(0));
        }

        notifyAll(); // Avisar a productores de que hay hueco
        return tanda;
    }

    // Cada productor llama a esto en su bloque finally o al terminar su bucle for
    public synchronized void productorTerminado() {
        panaderosActivos--;
        if (panaderosActivos == 0) {
            produccionTerminada = true;
            notifyAll(); // despierta a consumidores dormidos para que salgan
        }
    }
}
