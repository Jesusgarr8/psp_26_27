package Unidad2.Ejercicio3;

import java.util.ArrayList;
import java.util.List;

public class Trabajo {
    private List<String> tareasPendientes = new ArrayList<>();
    private final int trabajoMaximo = 10;
    private final int objetivo = 20;
    private int picoTrabajo = 0;
    private int contadorTareas;
    private boolean objetivoCumplido = false;
    private boolean quiebra = false;

    public synchronized boolean anadirTarea(String tarea) {
        if (quiebra || objetivoCumplido) {
            return false;
        } else {
            if (tareasPendientes.size() > trabajoMaximo) {
                quiebra = true;
                System.out.println("parar por quiebra");
                notifyAll();
                return false;
            } else {
                tareasPendientes.add(tarea);
                if (picoTrabajo < tareasPendientes.size()) {
                    picoTrabajo = tareasPendientes.size();
                }
                notifyAll();
                return true;
            }
        }

    }

    //dos metodos para verlo mas claro

    public synchronized void eliminarTarea(String tarea) {
        tareasPendientes.remove((tarea));
        contadorTareas++;
        if (contadorTareas >= objetivo) {
            objetivoCumplido = true;
            System.out.println("parar por objetivo");
            notifyAll();
        }
    }

    public synchronized String cogerTarea() throws InterruptedException {
        while (tareasPendientes.isEmpty() && !objetivoCumplido && !quiebra) {
            wait();
        }
        if (objetivoCumplido || quiebra) {
            return null;
        } else {
            String tareaRealizar = tareasPendientes.getFirst();
            eliminarTarea(tareaRealizar);
            return tareaRealizar;
        }
    }


    public synchronized List<String> getTareasPendientes() {
        return tareasPendientes;
    }

    public int getTrabajoMaximo() {
        return trabajoMaximo;
    }

    public int getObjetivo() {
        return objetivo;
    }

    public synchronized int getPicoTrabajo() {
        return picoTrabajo;
    }

    public synchronized boolean isQuiebra() {
        return quiebra;
    }

    public synchronized boolean isObjetivoCumplido() {
        return objetivoCumplido;
    }

    public synchronized int getContadorTareas() {
        return contadorTareas;
    }
}
