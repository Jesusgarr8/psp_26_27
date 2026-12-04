package Unidad2.EntregableU2.Ejercicio1;

import Unidad2.Examen25_26.FantasyToys.Juguete;

import java.util.ArrayList;
import java.util.List;

public class Tolva {
    //donde se comunica el productor y el consumidor

    private final List<CajaAceituna> cajas = new ArrayList<>();
    private final int maximaCapacidad;
    private int numRecolectores;
    private boolean produccionTerminada;

    public Tolva(int maximaCapacidad, int numRecolectores) {
        this.maximaCapacidad = maximaCapacidad;
        this.numRecolectores = numRecolectores;
    }


    //metodo para añadir una caja
    public synchronized void traerCaja(CajaAceituna caja) throws InterruptedException {
        while (cajas.size() >= maximaCapacidad) { //si se llega a la capacidad maxima se espera (se levantara cuando la prensa se lleve cajas con su notifyall)
            wait();
        }
        cajas.add(caja); //se añade la caja a la lista
        System.out.println("Caja añadida " + caja);
        notifyAll(); //se llama a las prensas
    }

    public synchronized List<CajaAceituna> retirarCaja(int tamanoCaja) throws InterruptedException {
        Variedad variedadLista = buscarVariedadCaeituna(tamanoCaja);

        while (variedadLista == null && !produccionTerminada) {
            wait();
            variedadLista = buscarVariedadCaeituna(tamanoCaja);
        }
        if (variedadLista == null) {
            if (cajas.isEmpty()) {
                return null;
            }
            variedadLista = cajas.get(0).getTipoCaja();
        }
        int numCajas = Math.min(cajas.size(), tamanoCaja);
        List<CajaAceituna> caja = new ArrayList<>();

        for (int i = 0; i < cajas.size(); i++) {
            if (cajas.get(i).getTipoCaja() == variedadLista) {

                caja.add(cajas.get(i));
                if (caja.size() == tamanoCaja) {
                    break;
                }
            }
        }
        cajas.removeAll(caja);
        notifyAll(); //importante avisar de que se ha liberado hueco
        return caja;
    }

    private Variedad buscarVariedadCaeituna(int cantidad) {
        for (Variedad variedad : Variedad.values()) {
            int contador = 0;
            for (CajaAceituna c : cajas) {
                if (c.getTipoCaja() == variedad) {
                    contador++;
                }
            }
            if (contador >= cantidad) {
                return variedad;
            }
        }
        return null;
    }

    public synchronized void recolectorTerminado() {
        numRecolectores--;
        if (numRecolectores == 0) {
            produccionTerminada = true;
            notifyAll(); // despierta a prensas dormidas para que salgan
        }
    }

}
