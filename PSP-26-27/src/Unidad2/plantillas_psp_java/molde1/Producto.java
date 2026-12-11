package molde1;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * [ADAPTAR] Objeto fabricado por los productores y retirado por los consumidores.
 * Ejemplos: BarraPan, Plato, Jamon, CajaAceituna, Juguete...
 */
public class Producto {

    // STATIC obligatorio: compartido entre todos los hilos para generar IDs únicos correlativos sin condición de carrera.
    // [ADAPTAR] Cambiar valor inicial si piden otro inicio (ej: 101 para "SH-101").
    private static final AtomicInteger generadorId = new AtomicInteger(1);

    private final int id;
    private final TipoProducto tipo;
    private final int valorNumerico; // [ADAPTAR] Ej: peso en gramos, precio, tiempo de cocción...
    private final int idProductor;

    public Producto(TipoProducto tipo, int valorNumerico, int idProductor) {
        this.id = generadorId.getAndIncrement();
        this.tipo = tipo;
        this.valorNumerico = valorNumerico;
        this.idProductor = idProductor;
    }

    public int getId() {
        return id;
    }

    public TipoProducto getTipo() {
        return tipo;
    }

    public int getValorNumerico() {
        return valorNumerico;
    }

    public int getIdProductor() {
        return idProductor;
    }

    @Override
    public String toString() {
        // [ADAPTAR] Ajustar el formato al nombre del dominio (BarraPan, Plato, Caja...)
        return "Item#" + id + "[" + tipo + ", val=" + valorNumerico + ", prod=" + idProductor + "]";
    }
}
