package Unidad2.Examen25_26_2.PeajeInteligente;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        GestorPeaje gestor = new GestorPeaje(3);
        BarreraSalida barrera = new BarreraSalida(1, 300);

        Vehiculo[] vehiculos = new Vehiculo[10];

        // 1. Crear y arrancar los 10 vehículos
        for (int i = 0; i < vehiculos.length; i++) {
            vehiculos[i] = new Vehiculo(gestor, barrera);
            vehiculos[i].start();
        }

        // 2. Esperar a que todos terminen
        for (int i = 0; i < vehiculos.length; i++) {
            vehiculos[i].join();
        }

        // 3. Resumen final
        System.out.println("\n--- RESUMEN DEL PEAJE ---");
        for (CabinaPeaje c : gestor.getCabinas()) {
            System.out.println("Cabina " + c.getId() + " atendió: " + c.getNumVehiculos() + " vehículos");
        }
        System.out.println("Total vehículos que cruzaron la barrera: " + barrera.getNumCoches());
    }
}