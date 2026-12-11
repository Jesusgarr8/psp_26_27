package Unidad2.Examen2.ej2_montana_rusa;


public class Main {
    static void main(String[] args) {
        final int numVisitantes = 20;


        Visitante[] visitantes = new Visitante[numVisitantes];
        Parque parque = new Parque(numVisitantes, 6);
        Vagon vagon = new Vagon(6, parque);

        for (int i = 0; i < numVisitantes; i++) {
            visitantes[i] = new Visitante(parque, vagon);
            visitantes[i].start();
        }

        for (Visitante visitante : visitantes) {
            try {
                visitante.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

    }
}
