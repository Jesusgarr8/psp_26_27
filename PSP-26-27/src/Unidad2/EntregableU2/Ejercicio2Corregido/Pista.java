package Unidad2.EntregableU2.Ejercicio2Corregido;

/**
 * Recurso compartido individual que representa una pista de aterrizaje/despegue.
 * Su estado (ocupada y numUsos) solo se modifica desde métodos synchronized de Aeropuerto,
 * garantizando exclusión mutua sin condiciones de carrera.
 */
public class Pista {
    private final String id;
    private boolean ocupada = false;
    private int numUsos = 0; // Cuenta tanto aterrizajes como despegues

    public Pista(int numero) {
        this.id = "PISTA-" + numero;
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