package Unidad2.Examen25_26.BuenaMesa;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// --- CONSUMIDOR ---
public class Camarero extends Thread {
    private final int id;
 //   private static final AtomicInteger idTanda = new AtomicInteger(1);
    private final BarraPase barraPase;
    private int tandasServidas = 0;
    private int platosServidos = 0;

    public Camarero(int id, BarraPase barraPase) {
        this.id = id;
        this.barraPase = barraPase;
    }

    @Override
    public void run() {
        try {
            while (true) {
                List<Plato> tanda = barraPase.sacarTanda(id, 4);
                if (tanda == null) break; // Fin limpio
                tandasServidas++;
                platosServidos += tanda.size();
                Thread.sleep(5000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


    public int getIdCamarero() {
        return id;
    }

    public int getTandasServidas() {
        return tandasServidas;
    }

    public int getPlatosServidos() {
        return platosServidos;
    }
}

// --- MAIN ---
// 1. Instanciar Almacen
// 2. Crear listas/arrays de productores y consumidores y llamar a .start()
// 3. Hacer .join() de TODOS los productores y TODOS los consumidores
// 4. Imprimir estadísticas finales