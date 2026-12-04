package Unidad2.Entregable25_26.PetroMax;

import java.util.concurrent.atomic.AtomicInteger;

public class DepositoCombustible {
    private final int capacidadMax;
    private final int umbralMinimo;
    private int litrosActuales;

    private boolean necesitaReposicion = false;
    private boolean abierta = true; // Clave del Tipo 1B para apagar el camión al final

    private final AtomicInteger totalLitrosServidos = new AtomicInteger(0);
    private final AtomicInteger totalReposiciones = new AtomicInteger(0);

    public DepositoCombustible(int capacidadMax, int umbralMinimo) {
        this.capacidadMax = capacidadMax;
        this.umbralMinimo = umbralMinimo;
        this.litrosActuales = capacidadMax; // Empieza lleno
    }

    // Llamado por los Vehículos (Consumidores)
    public synchronized void repostar(int idVehiculo, int litrosPedidos) throws InterruptedException {
        while (litrosActuales < litrosPedidos) {
            // Avisamos al camión antes de dormirnos (evita deadlock si hay más del umbral pero menos de lo que pido)
            necesitaReposicion = true;
            notifyAll();
            System.out.println("Vehículo #" + idVehiculo + " espera (pide " + litrosPedidos + "L, quedan " + litrosActuales + "L)");
            wait();
        }

        litrosActuales -= litrosPedidos;
        totalLitrosServidos.addAndGet(litrosPedidos);
        System.out.println("Vehículo #" + idVehiculo + " reposta " + litrosPedidos + "L. Quedan: " + litrosActuales + "L");

        // Si bajamos del umbral mínimo, despertamos al camión preventivamente
        if (litrosActuales <= umbralMinimo) {
            necesitaReposicion = true;
            notifyAll();
        }
    }

    // Paso 1 del Camión: espera dormido hasta que haga falta reponer o cierren la estación
    public synchronized boolean esperarReposicion() throws InterruptedException {
        while (abierta && !necesitaReposicion) {
            wait();
        }
        return abierta; // Si devuelve false, el camión sale de su bucle y termina
    }

    // Paso 2 del Camión (tras el Thread.sleep de descarga): rellena y despierta a los vehículos
    public synchronized void rellenar() {
        if (!abierta) return; // Por si cerraron mientras el camión venía de camino
        int anadidos = capacidadMax - litrosActuales;
        litrosActuales = capacidadMax;
        necesitaReposicion = false;
        totalReposiciones.incrementAndGet();
        System.out.println(">>> CAMIÓN CISTERNA rellena +" + anadidos + "L. Depósito lleno (" + litrosActuales + "L)");
        notifyAll(); // Despierta a todos los vehículos esperando gasolina
    }

    // Llamado por el Main cuando TODOS los vehículos han terminado (.join())
    public synchronized void cerrarEstacion() {
        abierta = false;
        notifyAll(); // Despierta al camión si estaba en wait() para que no haya deadlock
    }

    public int getTotalLitrosServidos() { return totalLitrosServidos.get(); }
    public int getTotalReposiciones() { return totalReposiciones.get(); }
}