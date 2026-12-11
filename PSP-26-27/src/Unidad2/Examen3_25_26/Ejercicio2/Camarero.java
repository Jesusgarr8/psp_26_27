package Unidad2.Examen3_25_26.Ejercicio2;

public class Camarero extends Thread {
    //rellenan el cubo cada vez que se vacia
    //es un hilo
    //hay 2 camareros
    //tardan 10 ms en rellenar el cubo

    private final int idCamarero;
    private final int tServicio = 10; //en milisegundos
    private final Cubo cubo;

    public Camarero(int idCamarero, Cubo cubo) {
        this.idCamarero = idCamarero;
        this.cubo = cubo;
    }

    public void run(){
        while(true)
        try {
            if (cubo.isAcabado()){
                break;
            }
            cubo.llenarCubo(this, new Botellin());
            Thread.sleep(tServicio);

            System.out.println("Camarero " + idCamarero + " ha llenado el cubo");
            System.out.println(cubo);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
