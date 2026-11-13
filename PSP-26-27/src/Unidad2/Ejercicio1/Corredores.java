package Unidad2.Ejercicio1;

public class Corredores extends Thread {
    private int id;
    private Carrera carrera;

    public Corredores(int id, Carrera carrera) {
        this.id = id;
        this.carrera = carrera;
    }


    public void run() {
        try {
            int segundos = (int) (Math.random() * 11);
            carrera.esperarTurno(id);

            System.out.println("Soy el hilo " + id + ", corriendo");

            Thread.sleep(segundos * 1000L);
            System.out.println("Termine, paso el testigo al siguiente hilo");
            Thread.sleep(2000);
            carrera.pasarTestigo();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


}
