package us.lsi.problemas.color;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.jgrapht.Graph;

import us.lsi.common.Files2;
import us.lsi.graphs.Graphs2;
import us.lsi.graphs.SimpleEdge;

/**
 * Coloreado de un grafo no dirigido con vértices 0..n-1 y como mucho m colores.
 *
 * Una instancia aleatoria se genera con aleatorio() y se guarda con guarda();
 * a partir de ahí es un fichero de datos como cualquier otro, que todas las
 * técnicas leen con of(). 
 * Formato: primera línea n, después "i,j" por arista.
 */
public record DatosColor(Graph<Integer, SimpleEdge<Integer>> grafo, int numColores) {

	public static DatosColor of(String fichero, int numColores) {
		List<String> ls = Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		Graph<Integer, SimpleEdge<Integer>> g = Graphs2.simpleGraph();
		Integer n = Integer.parseInt(ls.get(0));
		for (int v = 0; v < n; v++) g.addVertex(v);
		for (String l : ls.subList(1, ls.size())) {
			String[] v = l.split(",");
			int i = Integer.parseInt(v[0].trim());
			int j = Integer.parseInt(v[1].trim());
			g.addEdge(i, j, SimpleEdge.of(i, j));
		}
		return new DatosColor(g, numColores);
	}

	/** Grafo aleatorio: cada arista {i,j} aparece con probabilidad pb. */
	public static DatosColor aleatorio(int n, int numColores, double pb) {
		Random r = new Random();
		Graph<Integer, SimpleEdge<Integer>> g = Graphs2.simpleGraph();
		for (int v = 0; v < n; v++) g.addVertex(v);
		for (int i = 0; i < n; i++)
			for (int j = i + 1; j < n; j++)
				if (r.nextDouble() < pb) g.addEdge(i, j, SimpleEdge.of(i, j));
		return new DatosColor(g, numColores);
	}

	/** Guarda el grafo en el formato que lee of(). */
	public void guarda(String fichero) {
		List<String> ls = new ArrayList<>(List.of(String.valueOf(n())));
		for (SimpleEdge<Integer> e : grafo.edgeSet())
			ls.add(grafo.getEdgeSource(e) + "," + grafo.getEdgeTarget(e));
		escribe(fichero, ls);
	}

	public int n() { return grafo.vertexSet().size(); }

	public boolean containsEdge(int i, int j) { return grafo.containsEdge(i, j); }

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
