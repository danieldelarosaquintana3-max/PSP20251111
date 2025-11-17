package delaRosaQuintanaDaniel;

import java.util.*;

public class Persona implements Runnable {
	String nombre;
	int origen;
	int destino;

	Controlador controlador;

	public Persona(String nombre, Controlador controlador, int plantas) {
		this.nombre = nombre;
		this.controlador = controlador;

		Random r = new Random();
		origen = r.nextInt(plantas);
		do {
			destino = r.nextInt(plantas);
		} while (destino == origen);
	}

	public void run() {
		try {
			Thread.sleep(new Random().nextInt(1500) + 500);

			System.out.println(nombre + " espera en piso " + origen);

			controlador.llamarAscensor(this);

		} catch (InterruptedException e) {
		}
	}
}
