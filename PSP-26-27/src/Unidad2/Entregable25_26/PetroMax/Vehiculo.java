package Unidad2.Entregable25_26.PetroMax;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class Vehiculo extends Thread {
    private static final AtomicInteger contadorId = new AtomicInteger(1);
    private final int id;
    private final int litrosPedidos;
    private final DepositoCombustible deposito;

    public Vehiculo(DepositoCombustible deposito) {
        this.id = contadorId.getAndIncrement();
        // Pide entre 20 y 60 litros (siempre menor o igual que capacidadMax)
        this.litrosPedidos = ThreadLocalRandom.current().nextInt(20, 61);
        this.deposito = deposito;
    }

    @Override
    public void run() {
        try {
            // Simula llegada escalonada FUERA del synchronized
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 500));
            deposito.repostar(id, litrosPedidos);
            // Simula tiempo de pago/salida FUERA del synchronized
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
