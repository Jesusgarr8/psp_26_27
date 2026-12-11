package Unidad2.Examen2.ej1_bicicletas;


import java.util.ArrayList;
import java.util.List;

public class Almacen {
    private final List<Pieza> piezas = new ArrayList<>();
    private final List<Pieza> piezasRuedas = new ArrayList<>();
    private final List<Pieza> piezasCuadros = new ArrayList<>();
    private final int maxPiezas = 12;
    private final int maxCuadros = 4;
    private final int maxRuedas = 8;
    private int numFabricantes = 3;
    private boolean produccionTerminada = false;
    private int piezasBicicleta = 3;
    private int pesoTotal = 0;

    //constructor de almacen
    public Almacen() {
    }

    public synchronized void guardarPieza(Pieza pieza) throws InterruptedException {
        if (pieza.getTipo().equals(TipoPieza.CUADRO)) { //diferencia entre piezas
            while (piezas.size() >= maxPiezas && piezasCuadros.size() >= maxCuadros) {
                wait(); // Lleno: esperar hueco
            }
            piezasCuadros.add(pieza);
        } else if (pieza.getTipo().equals(TipoPieza.RUEDA)) {
            while (piezas.size() >= maxPiezas && piezasRuedas.size() >= maxRuedas) {
                wait(); // Lleno: esperar hueco
            }
            piezasRuedas.add(pieza);
        }
        piezas.add(pieza);
        System.out.println("[Almacen] Añadida " + pieza + " | Piezas en almacen: " + piezas.size() + "/" + maxPiezas);
        notifyAll(); // Avisar a montadores
    }

    public synchronized List<Pieza> montarBicicleta(int idMontador, int cuadrosSolicitados, int ruedasSolicitadas) throws InterruptedException {
        while (!produccionTerminada && cuadrosSolicitados > piezasCuadros.size() && ruedasSolicitadas > piezasRuedas.size() && piezas.size() < piezasBicicleta) {
            wait();  //mientras que la produccion no  este terminada y no haya ruedas ni cuadros suficietes espera
        }
        while (!produccionTerminada && cuadrosSolicitados > piezasCuadros.size()) { //tengo esta condicion aparte porque me daba fallo
            wait();
        }
        if (piezas.isEmpty() && produccionTerminada) {
            return null; // Señal de fin limpio
        }

        List<Pieza> bicicleta = new ArrayList<>();  //creas la lista de la bicicleta (las 3 piezas que vamos a sacar)

        //por cada pieza que necesitemos la sacamos de su lista (general y la del tipo) y la añadimos a bicicleta
        for (int i = 0; i < cuadrosSolicitados; i++) {
            piezas.removeFirst();
            bicicleta.add(piezasCuadros.removeFirst());
            pesoTotal += bicicleta.getFirst().getPeso(); //guardamos el peso de las piezas
        }
        for (int j = 0; j < ruedasSolicitadas; j++) {
            bicicleta.add(piezasRuedas.removeFirst());
            piezas.removeFirst();
            pesoTotal += bicicleta.getFirst().getPeso();
        }
        System.out.println("Montador " + idMontador + " monta bicicleta " + bicicleta);
        notifyAll(); //avisamos de que se ha liberado espacio
        return bicicleta;
    }


    public synchronized void fabricanteTerminado() {   //se llama a la funcion cuando un fabricante llega a su maximo de piezas
        numFabricantes--;
        if (numFabricantes == 0) {
            produccionTerminada = true;
            notifyAll(); // Despierta a consumidores dormidos para que salgan
        }
    }

    public int getPesoTotal() {
        return pesoTotal;
    }
}
