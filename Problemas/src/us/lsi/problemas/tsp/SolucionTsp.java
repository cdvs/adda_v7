package us.lsi.problemas.tsp;

import java.util.HashSet;
import java.util.List;

/**
 * Ciclo del viajante. Representación común: ruta = vértices en orden de visita,
 * empezando y terminando en el mismo vértice.
 */
public record SolucionTsp(double distancia, List<Integer> ruta) {

	public static SolucionTsp of(DatosTsp d, List<Integer> ruta) {
		double dist = 0;
		for (int k = 0; k + 1 < ruta.size(); k++) dist += d.peso(ruta.get(k), ruta.get(k + 1));
		return new SolucionTsp(dist, List.copyOf(ruta));
	}

	/** Ciclo cerrado que visita todos los vértices una vez por aristas existentes. */
	public boolean esValida(DatosTsp d) {
		if (ruta.size() != d.n() + 1 || !ruta.get(0).equals(ruta.get(ruta.size() - 1))) return false;
		if (new HashSet<>(ruta).size() != d.n()) return false;
		for (int k = 0; k + 1 < ruta.size(); k++) 
			if (!d.containsEdge(ruta.get(k), ruta.get(k + 1))) return false;
		return true;
	}

	@Override
	public String toString() {
		return String.format("TSP: distancia %.2f%n  Ruta: %s%n", distancia, ruta);
	}
}
