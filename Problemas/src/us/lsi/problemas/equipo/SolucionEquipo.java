package us.lsi.problemas.equipo;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Un jugador distinto en cada posición. 
 * Representación común: jugadorDePosicion.get(p) = jugador que ocupa la posición p.
 */
public record SolucionEquipo(double rendimiento, Map<Integer, Jugador> jugadorDePosicion) {

	public static SolucionEquipo of(DatosEquipo d, List<Integer> jugadorDePosicion) {
		if (jugadorDePosicion.size() != d.numPosiciones())
			throw new IllegalArgumentException("Se esperaban " 
					+ d.numPosiciones() + " jugadores y hay " + jugadorDePosicion.size());
		double r = 0;
		Map<Integer, Jugador> m = new LinkedHashMap<>();
		for (int p = 0; p < d.numPosiciones(); p++) {
			int j = jugadorDePosicion.get(p);
			m.put(p, d.jugador(j));
			r += d.rendimiento(j, p);
		}
		return new SolucionEquipo(r, m);
	}

	/** Ningún jugador ocupa dos posiciones. */
	public boolean esValida(DatosEquipo d) {
		return new HashSet<>(jugadorDePosicion.values()).size() == jugadorDePosicion.size();
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder(String.format("Equipo: rendimiento total %.1f%n", rendimiento));
		jugadorDePosicion.forEach((p, j) -> sb.append(String.format("  Posición %d: %s%n", p, j)));
		return sb.toString();
	}
}
