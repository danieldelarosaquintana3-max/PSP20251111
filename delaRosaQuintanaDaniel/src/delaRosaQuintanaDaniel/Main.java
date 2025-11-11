package delaRosaQuintanaDaniel;

import java.util.Random;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        int NUM_PERSONAS = 100;
        int PISOS = 9; 
        Ascensor asc = new Ascensor();
        asc.start();

        Thread[] hilosPersonas = new Thread[NUM_PERSONAS];
        Random rnd = new Random();

        for (int i = 0; i < NUM_PERSONAS; i++) {
            int idx = i;
            hilosPersonas[i] = new Thread(() -> {
                Persona p = new Persona("Persona-" + (idx + 1),asc);
                try {
                    Thread.sleep(rnd.nextInt(1000)); 
                    int destino;
                    do {
                        destino = rnd.nextInt(PISOS);
                    } while (destino == asc.getCurrentPiso());

                    asc.solicitarParada(p, destino);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Hilo-Persona-" + (i + 1));
            hilosPersonas[i].start();

            Thread.sleep(10);
        }

        for (Thread t : hilosPersonas) {
            if (t != null) t.join();
        }

        while (!asc.getPersonas().isEmpty()) {
            Thread.sleep(200);
        }

        asc.detenerAscensor();
        asc.join();

        System.out.println("Simulación terminada.");
    }
}