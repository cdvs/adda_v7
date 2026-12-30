package us.lsi.problemas.color;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.jgrapht.Graph;

import us.lsi.graphs.SimpleEdge;

/** Coloreado. Representación común: colorDeVertice.get(v) = color del vértice v. */
public record SolucionColor(int numColores, 
		List<Integer> colorDeVertice, Map<Integer, 
		List<Integer>> verticesPorColor) {

	public static SolucionColor of(DatosColor d, List<Integer> colorDeVertice) {
		if (colorDeVertice.size() != d.n())
			throw new IllegalArgumentException("Se esperaban " 
					+ d.n() + " colores y hay " + colorDeVertice.size());
		Map<Integer, List<Integer>> m = new TreeMap<>();
		for (int v = 0; v < d.n(); v++) 
			m.computeIfAbsent(colorDeVertice.get(v), k -> new ArrayList<>()).add(v);
		return new SolucionColor(m.size(), List.copyOf(colorDeVertice), m);
	}

	public int color(int v) { return colorDeVertice.get(v); }

	/** Vértices adyacentes con colores distintos y como mucho numColores() de los datos. */
	public boolean esValida(DatosColor d) {
		Graph<Integer, SimpleEdge<Integer>> g = d.grafo();
		return numColores <= d.numColores()
				&& g.edgeSet().stream()
					.allMatch(e -> color(g.getEdgeSource(e)) != color(g.getEdgeTarget(e)));
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder("Coloreado: " + numColores + " colores\n");
		verticesPorColor.forEach((c, vs) -> sb.append(String.format("  Color %d: %s%n", c, vs)));
		return sb.toString();
	}
}
