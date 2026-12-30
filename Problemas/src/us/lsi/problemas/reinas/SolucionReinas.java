package us.lsi.problemas.reinas;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * N reinas. El único dato es N, así que no hay clase de datos. Representación
 * común: columnaDeFila.get(f) = columna de la reina de la fila f.
 */
public record SolucionReinas(List<Integer> columnaDeFila) {

	public static SolucionReinas of(List<Integer> columnaDeFila) {
		return new SolucionReinas(List.copyOf(columnaDeFila));
	}

	public int n() { return columnaDeFila.size(); }

	/** Ninguna pareja de reinas comparte columna ni diagonal. */
	public boolean esValida() {
		Set<Integer> cols = new HashSet<>();
		Set<Integer> d1 = new HashSet<>();
		Set<Integer> d2 = new HashSet<>();
		IntStream.range(0, n()).forEach(f -> {
			int c = columnaDeFila.get(f);
			cols.add(c); 
			d1.add(f - c); 
			d2.add(f + c);
		});
		return cols.size() == n() && d1.size() == n() && d2.size() == n();
	}

	@Override
	public String toString() {
		if (n() > 30) return "Reinas (fila → columna): " + columnaDeFila + "\n";
		StringBuilder sb = new StringBuilder("Reinas:\n");
		for (int f = 0; f < n(); f++) {
			sb.append("  ");
			for (int c = 0; c < n(); c++) sb.append(columnaDeFila.get(f) == c ? "Q " : ". ");
			sb.append("\n");
		}
		return sb.toString();
	}
}
