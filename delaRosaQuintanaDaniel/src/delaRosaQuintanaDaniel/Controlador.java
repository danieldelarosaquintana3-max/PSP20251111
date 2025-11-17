package delaRosaQuintanaDaniel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Controlador {
	List<Ascensor> ascensores = new ArrayList<>();
	Map<Integer, Queue<Persona>> colas = new ConcurrentHashMap<>();

	int plantas;

	// pausa
	private Lock lock = new ReentrantLock();
	private Condition condPausa = lock.newCondition();
	private boolean enPausa = false;

	public Controlador(int plantas, int ascensoresTotal, int capacidad) {
		this.plantas = plantas;

		for (int p = 0; p < plantas; p++) {
			colas.put(p, new ConcurrentLinkedQueue<>());
		}

		ExecutorService poolAscensores = Executors.newFixedThreadPool(ascensoresTotal);
		for (int i = 1; i <= ascensoresTotal; i++) {
			Ascensor a = new Ascensor(i, capacidad, plantas, this);
			ascensores.add(a);
			poolAscensores.execute(a);
		}
	}

	public void llamarAscensor(Persona p) {
		colas.get(p.origen).add(p);
	}

	public Persona obtenerPersonaEnPiso(int piso) {
		return colas.get(piso).poll();
	}

	public Ascensor ascensorMasCercano(int pisoSolicitado) {
		Ascensor mejor = ascensores.get(0);
		int distMin = Integer.MAX_VALUE;

		for (Ascensor a : ascensores) {
			int dist = Math.abs(a.piso - pisoSolicitado);
			if (dist < distMin) {
				distMin = dist;
				mejor = a;
			}
		}
		return mejor;
	}

	// pausa y reanudar

	public void pausar() {
		lock.lock();
		try {
			enPausa = true;
			System.out.println("\n=== SIMULACIÓN PAUSADA ===\n");
		} finally {
			lock.unlock();
		}
	}

	public void reanudar() {
		lock.lock();
		try {
			enPausa = false;
			condPausa.signalAll();
			System.out.println("\n=== SIMULACIÓN REANUDADA ===\n");
		} finally {
			lock.unlock();
		}
	}

	// Método pa los ascensores pa bloquearse si esta pausado
	public void esperarSiPausado() throws InterruptedException {
		lock.lock();
		try {
			while (enPausa) {
				condPausa.await();
			}
		} finally {
			lock.unlock();
		}
	}
}
