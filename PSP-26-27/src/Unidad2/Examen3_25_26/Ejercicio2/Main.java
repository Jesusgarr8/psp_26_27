package Unidad2.Examen3_25_26.Ejercicio2;

public class Main {
    static void main(String[] args) throws InterruptedException {
        Cubo cubo = new Cubo(20);

        Camarero camarero1 = new Camarero(1, cubo);
        Camarero camarero2 = new Camarero(2, cubo);

        Alumno alumno1 = new Alumno(1, 300, cubo);
        Alumno alumno2 = new Alumno(2, 350, cubo);
        Alumno alumno3 = new Alumno(3, 400, cubo);
        Alumno alumno4 = new Alumno(4, 450, cubo);
        Alumno alumno5 = new Alumno(5, 500, cubo);
        Alumno alumno6 = new Alumno(6, 550, cubo);

        System.out.println("hilos creados");
        camarero1.start();
        camarero2.start();

        alumno1.start();
        alumno2.start();
        alumno3.start();
        alumno4.start();
        alumno5.start();
        alumno6.start();

        camarero1.join();
        camarero2.join();

        alumno1.join();
        alumno2.join();
        alumno3.join();
        alumno4.join();
        alumno5.join();
        alumno6.join();
    }
}
