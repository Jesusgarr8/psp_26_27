package Unidad2.EntregableU2.Ejercicio2Corregido;

/**
 * Recurso compartido individual que representa una puerta de embarque.
 * Igual que Pista, su estado solo se modifica bajo el monitor de Aeropuerto.
 */
public class PuertaEmbarque {
    private final String id;
    private boolean ocupada = false;
    private int numUsos = 0; // Cuenta los aviones atendidos en esta puerta

    public PuertaEmbarque(int numero) {
        this.id = "PUERTA-" + numero;
    }

    public String getId() {
        return id;
    }

    public boolean isOcupada() {
        return ocupada;
    }

    public void setOcupada(boolean ocupada) {
        this.ocupada = ocupada;
    }

    public void incrementarUsos() {
        this.numUsos++;
    }

    public int getNumUsos() {
        return numUsos;
    }
}
