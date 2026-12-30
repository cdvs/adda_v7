package us.lsi.problemas.tsp;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import org.jgrapht.Graph;

import us.lsi.common.Files2;
import us.lsi.graphs.Graphs2;
import us.lsi.graphs.SimpleEdge;

/**
 * Viajante sobre un grafo no dirigido y ponderado con vértices 0..n-1.
 * Una instancia aleatoria se genera con aleatorio() y se guarda
 * con guarda(). Formato: primera línea n, después "i,j,peso" por arista.
 */
public record DatosTsp(Graph<Integer, SimpleEdge<Integer>> grafo) {

	public static DatosTsp of(String fichero) {
		List<String> ls = Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		Graph<Integer, SimpleEdge<Integer>> g = Graphs2.simpleWeightedGraph();
		int n = Integer.parseInt(ls.get(0));
		for (int v = 0; v < n; v++) g.addVertex(v);
		for (String l : ls.subList(1, ls.size())) {
			String[] v = l.split(",");
			agrega(g, Integer.parseInt(v[0].trim()), 
					Integer.parseInt(v[1].trim()), 
					Double.parseDouble(v[2].trim()));
		}
		return new DatosTsp(g);
	}

	/** Grafo aleatorio: arista {i,j} con probabilidad pb y peso uniforme en [0, 100). */
	public static DatosTsp aleatorio(int n, double pb) {
		Random r = new Random();
		Graph<Integer, SimpleEdge<Integer>> g = Graphs2.simpleWeightedGraph();
		for (int v = 0; v < n; v++) g.addVertex(v);
		for (int i = 0; i < n; i++)
			for (int j = i + 1; j < n; j++)
				if (r.nextDouble() < pb) agrega(g, i, j, Math.round(r.nextDouble() * 10000) / 100.);
		return new DatosTsp(g);
	}

	private static void agrega(Graph<Integer, SimpleEdge<Integer>> g, int i, int j, double w) {
		SimpleEdge<Integer> e = SimpleEdge.of(i, j, w);
		g.addEdge(i, j, e);
		g.setEdgeWeight(e, w);
	}

	/** Guarda el grafo en el formato que lee of(). */
	public void guarda(String fichero) {
		List<String> ls = new ArrayList<>(List.of(String.valueOf(n())));
		for (SimpleEdge<Integer> e : grafo.edgeSet())
			ls.add(String.format(Locale.US, "%d,%d,%.2f", 
					grafo.getEdgeSource(e), grafo.getEdgeTarget(e), grafo.getEdgeWeight(e)));
		escribe(fichero, ls);
	}

	public int n() { return grafo.vertexSet().size(); }

	public boolean containsEdge(int i, int j) { return grafo.containsEdge(i, j); }

	public double peso(int i, int j) { return grafo.getEdgeWeight(grafo.getEdge(i, j)); }

	private static void escribe(String fichero, List<String> lineas) {
		try {
			Path p = Path.of(fichero);
			if (p.getParent() != null) Files.createDirectories(p.getParent());
			Files.write(p, lineas);
		} catch (IOException e) {
			throw new UncheckedIOException("No se pudo escribir " + fichero, e);
		}
	}
}
