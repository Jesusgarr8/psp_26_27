package Unidad2.Examen25_26.FantasyToys;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class CintaTransportadora {
    //son 4 atributos: (Hacerlos private)
    //La lista (en este caso juguetes)
    //El numero maximo que puede soportar
    //El numero de productores (clase que le añade productos a la lista)
    //Booleano para ver si esta terminado o no (en este caso cuando los productores lleguen a un numero)

    private final List<Juguete> listaJuguetes = new ArrayList<>();
    private final int maximaCapacidad;
    private int numOperarios;
    private boolean produccionTerminada;

    //Constructor (para la clase que gestione el programa, en este caso FabricaJuguete)
    public CintaTransportadora(int maximaCapacidad, int numOperarios) {
        this.maximaCapacidad = maximaCapacidad;
        this.numOperarios = numOperarios;
    }

    //Metodos para hacer que funcione (synchronized)
    //Necesitaremos un metodo para el productor (añade un juguete)
    //Un metodo para el empaquetador (recoge una tanda de juguetes)
    //Un metodo para cuando acabe el productor poder pararlo
    //Los metodos son public y synchronized


    //metodo para añadir un juguete
    public synchronized void fabricarJuguete(Juguete juguete) throws InterruptedException {
        while (listaJuguetes.size() >=  maximaCapacidad){ //si se llega a la capacidad maxima se espera (se levantara cuando el empaquetador se lleve paquetes con su notifyall)
            wait();
        }
        listaJuguetes.add(juguete); //se añade el juguete a la lista
        System.out.println("Juguete añadido" + juguete);
        notifyAll(); //se llama a los empaquetadores
    }

    //metodo para recoger caja de juguetes
    public synchronized List<Juguete> empaquetarCaja(int tamanoCaja) throws InterruptedException {
        while(listaJuguetes.size() < tamanoCaja && !produccionTerminada){ //no hay suficiente para llenar una caja y la produccion sigue
            wait();
        }
        if (produccionTerminada && listaJuguetes.isEmpty()){
            return null;
        }
        int numJuguetes = Math.min(listaJuguetes.size(), tamanoCaja);
        List <Juguete> caja = new ArrayList<>();
        for (int i = 0; i < numJuguetes; i++){
            caja.add(listaJuguetes.removeFirst()); //se añade a la lista de la caja los juguetes que se van eliminando de la cinta transportadora
        }
        notifyAll(); //importante avisar de que se ha liberado hueco
        return caja;
    }

    public synchronized void operarioTerminado() {
        numOperarios--;
        if (numOperarios == 0) {
            produccionTerminada = true;
            notifyAll(); // CLAVE: despierta a consumidores dormidos para que salgan
        }
    }
}
