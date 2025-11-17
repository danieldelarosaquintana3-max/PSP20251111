package delaRosaQuintanaDaniel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

	int plantas = 21;
	int personasTotal = 100;
	int ascensoresTotal = 2;
	int capacidad = 8;

	public static void main(String[] args) {
		new Main().iniciar();
	}

	public void iniciar() {
		Controlador controlador = new Controlador(plantas, ascensoresTotal, capacidad);

		ExecutorService poolPersonas = Executors.newCachedThreadPool();
		for (int i = 1; i <= personasTotal; i++) {
			Persona p = new Persona("P" + String.format("%03d", i), controlador, plantas);
			poolPersonas.execute(p);
		}

		// Pausa y reanudarr
		try {
			Thread.sleep(8000);
			controlador.pausar();

			Thread.sleep(5000);
			controlador.reanudar();
		} catch (InterruptedException e) {
		}
		// ----------------------------------

		poolPersonas.shutdown();
	}
}
