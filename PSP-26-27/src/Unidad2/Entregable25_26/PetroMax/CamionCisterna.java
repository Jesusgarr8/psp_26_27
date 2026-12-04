package Unidad2.Entregable25_26.PetroMax;

public class CamionCisterna extends Thread {
    private final DepositoCombustible deposito;

    public CamionCisterna(DepositoCombustible deposito) {
        this.deposito = deposito;
    }

    @Override
    public void run() {
        try {
            // Sigue trabajando mientras esperarReposicion() devuelva true (estación abierta)
            while (deposito.esperarReposicion()) {
                // Simula tiempo de llegada/descarga FUERA del synchronized
                Thread.sleep(800);
                deposito.rellenar();
            }
            System.out.println(">>> CAMIÓN CISTERNA termina su turno.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
