package delaRosaQuintanaDaniel;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Ascensor implements Runnable {
	int id;
	int piso = 0;
	boolean subiendo = true;
	int capacidad;
	int plantas;

	List<Persona> dentro = new ArrayList<>();
	Controlador controlador;

	public Ascensor(int id, int capacidad, int plantas, Controlador controlador) {
		this.id = id;
		this.capacidad = capacidad;
		this.plantas = plantas;
		this.controlador = controlador;
	}

	public synchronized boolean subirPersona(Persona p) {
		if (dentro.size() < capacidad) {
			dentro.add(p);
			System.out.println(p.nombre + " sube al ascensor " + id + " en piso " + piso);
			return true;
		}
		return false;
	}

	public void run() {
		try {
			while (true) {

				controlador.esperarSiPausado();

				Thread.sleep(400);

				if (subiendo)
					piso++;
				else
					piso--;
				if (piso == plantas - 1)
					subiendo = false;
				if (piso == 0)
					subiendo = true;

				synchronized (this) {
					Iterator<Persona> it = dentro.iterator();
					while (it.hasNext()) {
						Persona p = it.next();
						if (p.destino == piso) {
							System.out.println(p.nombre + " baja del ascensor " + id + " en piso " + piso);
							it.remove();
						}
					}
				}

				Persona siguiente = controlador.obtenerPersonaEnPiso(piso);
				if (siguiente != null) {
					synchronized (this) {
						subirPersona(siguiente);
					}
				}

				if (Math.random() < 0.1) {
					System.out.println("[Ascensor " + id + "] Piso " + piso);
				}
			}
		} catch (InterruptedException e) {
		}
	}
}
