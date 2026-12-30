package us.lsi.problemas.estanteria;

import java.util.List;
import java.util.stream.IntStream;

import us.lsi.common.Files2;

/**
 * Libros, altura de cada estante y anchura común de los estantes. 
 * Fichero: libros ("altura,anchura"), "#", alturas de los estantes, "#", anchura.
 */
public record DatosEstanteria(List<Libro> libros, List<Double> alturaEstantes, double anchuraEstante) {

	public static DatosEstanteria of(String fichero) {
		List<String> ls = Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		int p1 = ls.indexOf("#");
		int p2 = p1 + 1 + ls.subList(p1 + 1, ls.size()).indexOf("#");
		List<Libro> libros = IntStream.range(0, p1).mapToObj(i -> Libro.parse(i, ls.get(i))).toList();
		List<Double> alturas = ls.subList(p1 + 1, p2).stream().map(Double::parseDouble).toList();
		return new DatosEstanteria(libros, alturas, Double.parseDouble(ls.get(p2 + 1)));
	}

	public int numLibros() { return libros.size(); }

	public int numEstantes() { return alturaEstantes.size(); }

	public Libro libro(int i) { return libros.get(i); }

	public double alturaEstante(int j) { return alturaEstantes.get(j); }
}
