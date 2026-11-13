package Unidad2.Ejercicio1;

public class Carrera {
    private int turnoActual = 1;

    static void main() throws InterruptedException {
        Carrera carrera = new Carrera();
        Corredores c1 = new Corredores(1, carrera);
        Corredores c2 = new Corredores(2, carrera);
        Corredores c3 = new Corredores(3, carrera);
        Corredores c4 = new Corredores(4, carrera);


        System.out.println("Los 4 hilos creados ");
        c1.start();
        c2.start();
        c3.start();
        c4.start();

        c1.join();
        c2.join();
        c3.join();
        c4.join();
        System.out.println("Todos los hilos han terminado");
    }

//    public synchronized void correr(Corredores corredor) throws InterruptedException {
//        Random random = new Random();
//        int segundos = (int) (Math.random() * 10);
//        System.out.println("Soy el hilo " + corredor + ", corriendo");
//        Thread.sleep(segundos * 1000L);
//        System.out.println("Termine, paso el testigo al siguiente hiloo");
//    }

    public synchronized void esperarTurno(int turno) throws InterruptedException {
        while (this.turnoActual != turno) {
            wait();
        }
    }

    public synchronized void pasarTestigo() {
        this.turnoActual++;
        notifyAll();
    }


}
