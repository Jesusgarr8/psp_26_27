package Unidad2.Ejercicio3;

public class Jefe extends Thread {

    public Trabajo trabajo;

    public Jefe(Trabajo trabajo, String nombre) {
        super(nombre);
        this.trabajo = trabajo;
    }

    public void run() {
        int numero = 1;
        while (!trabajo.isQuiebra() && !trabajo.isObjetivoCumplido()) {
            String tarea = "Tarea" + numero + " de" + getName();
            numero++;
            if (trabajo.anadirTarea(tarea)) {
                System.out.println(getName() + " ha añadido la tarea " + tarea + " Hay un total de " + trabajo.getTareasPendientes() + " tareas pendientes");
            }
        }
    }
}
