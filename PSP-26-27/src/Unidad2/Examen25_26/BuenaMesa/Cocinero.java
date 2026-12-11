package Unidad2.Examen25_26.BuenaMesa;

// --- PRODUCTOR ---
public class Cocinero extends Thread {
    private final int id;
    private final int totalAProducir;
    private final int tiempoMs;
    private final BarraPase barraPase;
    private int platosPreparados = 0;

    public Cocinero(int id, int totalAProducir, int tiempoMs, BarraPase barraPase) {
        this.id = id;
        this.totalAProducir = totalAProducir;
        this.tiempoMs = tiempoMs;
        this.barraPase = barraPase;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < totalAProducir; i++) {
                Thread.sleep(tiempoMs);
                Plato plato = new Plato(this.id, this.tiempoMs / 1000.0);
                barraPase.colocarPlato(plato);
                platosPreparados++;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            barraPase.productorTerminado(); // Siempre avisar al acabar
        }
    }


    public long getIdCocinero() {
        return id;
    }

    public int getPlatosPreparados() {
        return platosPreparados;
    }
}

// --- MAIN ---
// 1. Instanciar Almacen
// 2. Crear listas/arrays de productores y consumidores y llamar a .start()
// 3. Hacer .join() de TODOS los productores y TODOS los consumidores
// 4. Imprimir estadísticas finales