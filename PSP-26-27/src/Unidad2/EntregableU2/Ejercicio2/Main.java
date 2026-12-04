package Unidad2.EntregableU2.Ejercicio2;

import Unidad2.Examen25_26_2.PeajeInteligente.CabinaPeaje;


public class Main {
    static void main(String[] args) throws InterruptedException {
        Aeropuerto aeropuerto = new Aeropuerto(2, 4);


        Avion[] aviones = new Avion[12];

        // 1. Crear y arrancar los 10 vehículos
        for (int i = 0; i < aviones.length; i++) {
            aviones[i] = new Avion(aeropuerto);
            aviones[i].start();
        }

        // 2. Esperar a que todos terminen
        for (int i = 0; i < aviones.length; i++) {
            aviones[i].join();
        }


        // Esperar a que terminen todos los aviones
        for (Avion avion : aviones) {
            avion.join();
        }

// ESTADÍSTICAS FINALES
        System.out.println("\n===== ESTADÍSTICAS FINALES =====");

// Pistas
        for (Pista pista : aeropuerto.getPistas()) {
            System.out.println(pista + ": " + pista.getNumUsos() + " operaciones");
        }

// Puertas
        for (PuertaEmbarque puerta : aeropuerto.getPuertas()) {
            System.out.println(puerta + ": " + puerta.getNumUsos() + " usos");
        }

// Pasajeros
        System.out.println("Total pasajeros: " + aeropuerto.getPasajerosTotales());

// Espera media


        System.out.println("Espera media combustible normal: "
                + (aeropuerto.getEsperaNormal() / 1_000_000.0) + " ms");

        System.out.println("Espera media combustible bajo: "
                + (aeropuerto.getEsperaBajo() / 1_000_000.0) + " ms");

        System.out.println("===============================");


    }

}
