package Unidad2.Entregable25_26.PetroMax;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        DepositoCombustible deposito = new DepositoCombustible(100, 30);

        CamionCisterna camion = new CamionCisterna(deposito);
        camion.start();

        Vehiculo[] vehiculos = new Vehiculo[10];
        for (int i = 0; i < vehiculos.length; i++) {
            vehiculos[i] = new Vehiculo(deposito);
            vehiculos[i].start();
        }

        // 1. Esperamos a que TODOS los clientes terminen
        for (Vehiculo v : vehiculos) {
            v.join();
        }

        // 2. Avisamos al monitor de que ya no quedan clientes (despierta al camión)
        deposito.cerrarEstacion();

        // 3. Esperamos a que el camión cierre limpiamente
        camion.join();

        System.out.println("\n--- RESUMEN PETROMAX ---");
        System.out.println("Total litros servidos: " + deposito.getTotalLitrosServidos() + "L");
        System.out.println("Total reposiciones del camión: " + deposito.getTotalReposiciones());
    }
}