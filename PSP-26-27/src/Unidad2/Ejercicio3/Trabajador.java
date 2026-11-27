package Unidad2.Ejercicio3;

public class Trabajador extends Thread {
    private final Trabajo trabajo;


    public Trabajador(Trabajo trabajo, String nombre) {
        super(nombre);
        this.trabajo = trabajo;
    }

    public void run() {
        while (!trabajo.isQuiebra() && !trabajo.isObjetivoCumplido()) {
            try {
                String tarea = trabajo.cogerTarea();

                if (tarea == null) {
                    break;
                }
                System.out.println(getName() + "  ha realizado la tarea " + tarea + " Quedan ahora " + trabajo.getTareasPendientes() + " pendientes");

            } catch (InterruptedException e) {
                break;
            }
        }
        System.out.println(getName() + " ha terminado su trabajo");
    }
}
