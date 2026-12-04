package Unidad2.Examen25_26_2.PeajeInteligente;

public class GestorPeaje {

    //entiendo que aqui se crearan las cabina peaje y la barrera salida
    private final CabinaPeaje[] cabinas;

    public GestorPeaje(int numCabinas) {
        this.cabinas = new CabinaPeaje[numCabinas];
        for (int i = 0; i < numCabinas; i++) {
            cabinas[i] = new CabinaPeaje(i + 1); // Crea Cabina 1, Cabina 2 y Cabina 3
        }
    }
    //debe tener metodos que

    public synchronized void liberarCabrina(CabinaPeaje cabina){
        if(cabina.isOcupado()){
            cabina.setOcupado(false);
            notifyAll(); //avisa a todos
        }
    }

    public synchronized CabinaPeaje asignarCabinar(Vehiculo vehiculo) throws InterruptedException {
        while (true){
            for(int i = 0; i < cabinas.length; i++){
                if(!cabinas[i].isOcupado()){
                    cabinas[i].setOcupado(true);
                    System.out.println("Vehiculo asignado" + vehiculo);
                    return cabinas[i]; //sale del for
                }
            }
            wait(); //espera a q se libere una cabina
        }
    }

    public CabinaPeaje[] getCabinas() {
        return cabinas;
    }
}
