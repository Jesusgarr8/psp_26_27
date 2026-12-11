package Unidad2.Examen2.ej2_montana_rusa;


import java.util.ArrayList;
import java.util.List;

public class Parque {
    private final List<Visitante> numeroPasajeros = new ArrayList<>();
    private final int numVisitantes;
    private final int capacidadVagon;


    public Parque(int numVisitantes, int capacidadVagon) {
        this.numVisitantes = numVisitantes;
        this.capacidadVagon = capacidadVagon;
    }

    public synchronized void montar(Vagon vagon, Visitante visitante) throws InterruptedException {
        while (true) {
            if (numeroPasajeros.size() < capacidadVagon && vagon.isAbierto()) {
                numeroPasajeros.add(visitante);
                System.out.println("Visitante " + visitante.getId() + " montado en el asiento " + numeroPasajeros.size());
                notifyAll();
            }
            wait();
        }
    }

    public synchronized void salida(Vagon vagon) throws InterruptedException {
        while (numeroPasajeros.size() < capacidadVagon) {
            wait();
        }
        System.out.println("Dando una vuelta en el vagon");
        vagon.setAbierto(false);
        Thread.sleep(3000);
        notifyAll();
    }

    public synchronized void desembarque(Vagon vagon) {
        System.out.println("Viaje acabado. Todos fuera");
        for (int i = 0; i < vagon.getPasajeros().size(); i++) {
            vagon.getPasajeros().removeFirst();
        }
        vagon.setAbierto(true);
        notifyAll();
    }
}
