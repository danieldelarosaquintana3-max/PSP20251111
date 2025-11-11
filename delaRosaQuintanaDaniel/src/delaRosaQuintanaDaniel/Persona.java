package delaRosaQuintanaDaniel;

import java.util.Random;
import java.util.concurrent.Semaphore;

public class Persona extends Thread {
	
    private final String name;
    private final Ascensor ascensor;
    private final Random r;
    private final int plantaQueEstoy;
    private final int plantaQueVoy;

    public Persona(String name, Ascensor ascensor) {
        this.r = new Random();
        this.name = name;
        this.plantaQueEstoy = r.nextInt(0, 20);
        int destino;
        do {
            destino = r.nextInt(0, 20);
        } while (destino == this.plantaQueEstoy);
        this.plantaQueVoy = destino;
        this.ascensor = ascensor;
        
        Thread.currentThread().setName(name);
    }

    public void subirseAscensor() {
        try {
            ascensor.getSemaphore().acquire();

            System.out.println("Persona " + name + " se ha subido al ascensor (origen " + plantaQueEstoy + ", destino " + plantaQueVoy + ")");

            ascensor.meterPersona(this,plantaQueVoy);

            ascensor.solicitarParada(this,plantaQueVoy);

            synchronized (this) {
                while (ascensor.getCurrentPiso() != plantaQueVoy) {
                    this.wait();
                }
            }

            // Al llegar, bajarse
            bajarseAscensor();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Persona " + name + " interrumpida mientras esperaba para subir/esperar ascensor");
        }
    }

    public void bajarseAscensor() {
        ascensor.sacarPersona(this);

        ascensor.getSemaphore().release();

        System.out.println("Persona " + name + " se ha salido del ascensor en la planta " + plantaQueVoy);
    }

    @Override
    public void run() {
        try {
            Thread.sleep(r.nextInt(200, 800));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        subirseAscensor();
    }

    public String getNamePersona() {
        return name;
    }

    public int getPlantaQueEstoy() {
        return plantaQueEstoy;
    }

    public int getPlantaQueVoy() {
        return plantaQueVoy;
    }

    public void notificarCambioPlanta() {
        synchronized (this) {
            this.notifyAll();
        }
    }
}
