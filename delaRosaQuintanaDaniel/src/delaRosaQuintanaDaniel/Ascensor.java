package delaRosaQuintanaDaniel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.Semaphore;

public class Ascensor extends Thread {
    private final Semaphore semaphore;
    private int currentPiso = 0;
    private final int capacidad = 8;
    private final ArrayList<Persona> personas = new ArrayList<>();
    private final HashMap<Persona, Integer> destinos = new HashMap<>();
    private volatile boolean funcionando = true;
    private final int pisoMax = 8;

    public Ascensor() {
        semaphore = new Semaphore(capacidad);
    }

    public void solicitarParada(Persona p, int destino) throws InterruptedException {
    	
    	// MIRA SI EL PISO NO ENTRA EN EL RANGO
        if (destino < 0 || destino > pisoMax) {
            throw new IllegalArgumentException("Destino fuera de rango: " + destino);
        }
        
        
        semaphore.acquire();

        synchronized (this) {
            meterPersona(p, destino);
            System.out.println("Persona " + p.getName() + " ha subido. Destino: " + destino + ". Ocupación: " + personas.size());
            this.notifyAll();
        }
    }

    public void meterPersona(Persona p, int destino) {
        personas.add(p);
        destinos.put(p, destino);
    }

    void sacarPersona(Persona p) {
        personas.remove(p);
        destinos.remove(p);
    }

    public Semaphore getSemaphore() {
        return this.semaphore;
    }

    public int getCurrentPiso() {
        return currentPiso;
    }

    public void detenerAscensor() {
        funcionando = false;
        synchronized (this) {
            this.notifyAll();
        }
    }

    private void cambiarDePiso() {
        while (funcionando) {
            synchronized (this) {
                while (personas.isEmpty() && funcionando) {
                    try {
                        this.wait();
                    } catch (InterruptedException e) {
                    	// NUNCA VA A PASAR
                        e.printStackTrace();
                        return;
                    }
                }
            }

            if (!funcionando && personas.isEmpty()) break;

            try {
                Thread.sleep(200); 
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            if (currentPiso == pisoMax) currentPiso = 0;
            else currentPiso++;

            System.out.println("ASCENSOR en piso: " + currentPiso + " (ocupación: " + personas.size() + ")");

            boolean huboBajada = false;
            synchronized (this) {
                Iterator<Persona> it = personas.iterator();
                ArrayList<Persona> paraBajar = new ArrayList<>();
                while (it.hasNext()) {
                    Persona pers = it.next();
                    Integer dest = destinos.get(pers);
                    if (dest != null && dest == currentPiso) {
                        paraBajar.add(pers);
                    }
                }

                if (!paraBajar.isEmpty()) {
                    for (Persona p : paraBajar) {
                        sacarPersona(p);
                        semaphore.release();
                        System.out.println("Persona " + p.getName() + " ha bajado en piso " + currentPiso + ". Quedan: " + personas.size());
                    }
                    huboBajada = true;
                }
            }

            synchronized (this) {
                if (personas.isEmpty()) {
                    System.out.println("Ascensor vacío. Esperando nuevas solicitudes...");
                }
            }
        }

        System.out.println("Ascensor detenido.");
    }
    
    public ArrayList<Persona> getPersonas() {
    	return personas;
    }
    @Override
    public void run() {
        cambiarDePiso();
    }
}
