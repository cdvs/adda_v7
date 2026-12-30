package us.lsi.problemas.subconjuntos;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;

import us.lsi.common.Files2;

/** Subconjuntos con peso; el universo es la unión de todos ellos, ordenada. */
public record DatosSubconjuntos(List<Subconjunto> subconjuntos, List<Integer> universo) {

	public static DatosSubconjuntos of(String fichero) {
		List<String> ls = Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		List<Subconjunto> ss = IntStream.range(0, ls.size())
				.mapToObj(i -> Subconjunto.parse(i, ls.get(i)))
				.toList();
		Set<Integer> u = new TreeSet<>();
		ss.forEach(s -> u.addAll(s.elementos()));
		return new DatosSubconjuntos(ss, List.copyOf(u));
	}

	public int numSubconjuntos() { return subconjuntos.size(); }

	public int numElementos() { return universo.size(); }

	public Subconjunto subconjunto(int i) { return subconjuntos.get(i); }

	public double peso(int i) { return subconjuntos.get(i).peso(); }

	/** El subconjunto i contiene el j-ésimo elemento del universo. */
	public boolean contiene(int i, int j) { 
		return subconjuntos.get(i).elementos().contains(universo.get(j)); 
	}
}
