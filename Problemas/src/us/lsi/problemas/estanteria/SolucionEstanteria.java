package us.lsi.problemas.estanteria;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Libros colocados en estantes. 
 * Representación común: estanteDeLibro.get(i) = estante del libro i, o -1 si no se coloca.
 */
public record SolucionEstanteria(int colocados, 
		Map<Integer, List<Libro>> librosPorEstante, 
		List<Libro> sinColocar) {

	public static final int SIN_COLOCAR = -1;

	public static SolucionEstanteria of(DatosEstanteria d, List<Integer> estanteDeLibro) {
		if (estanteDeLibro.size() != d.numLibros())
			throw new IllegalArgumentException("Se esperaban " 
					+ d.numLibros() + " estantes y hay " + estanteDeLibro.size());
		Map<Integer, List<Libro>> porEstante = new TreeMap<>();
		List<Libro> sin = new ArrayList<>();
		for (int i = 0; i < d.numLibros(); i++) {
			int e = estanteDeLibro.get(i);
			if (e == SIN_COLOCAR) sin.add(d.libro(i));
			else porEstante.computeIfAbsent(e, k -> new ArrayList<>()).add(d.libro(i));
		}
		return new SolucionEstanteria(d.numLibros() - sin.size(), porEstante, sin);
	}

	/** Cada libro cabe en altura en su estante y ningún estante supera la anchura. */
	public boolean esValida(DatosEstanteria d) {
		return librosPorEstante.entrySet().stream().allMatch(e ->
				e.getValue().stream().allMatch(l -> l.altura() <= d.alturaEstante(e.getKey()))
				&& e.getValue().stream().mapToDouble(Libro::anchura).sum() <= d.anchuraEstante());
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder("Estantería: " + colocados + " libros colocados\n");
		librosPorEstante.forEach((e, ls) -> sb.append(String.format("  Estante %d: %s%n", e, ls)));
		sb.append("  Sin colocar: ").append(sinColocar).append("\n");
		return sb.toString();
	}
}
