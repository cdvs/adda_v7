package us.lsi.problemas.subconjuntos;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Recubrimiento del universo con peso mínimo. Representación común: índices de
 * los subconjuntos elegidos.
 */
public record SolucionSubconjuntos(double peso, List<Subconjunto> elegidos) {

	public static SolucionSubconjuntos of(DatosSubconjuntos d, List<Integer> indices) {
		List<Subconjunto> ss = indices.stream().sorted().map(d::subconjunto).toList();
		return new SolucionSubconjuntos(ss.stream().mapToDouble(Subconjunto::peso).sum(), ss);
	}

	/** Los subconjuntos elegidos cubren todo el universo. */
	public boolean esValida(DatosSubconjuntos d) {
		Set<Integer> cubiertos = new HashSet<>();
		elegidos.forEach(s -> cubiertos.addAll(s.elementos()));
		return cubiertos.containsAll(d.universo());
	}

	@Override
	public String toString() {
		return String.format("Subconjuntos: peso %.1f%n  %s%n", peso, elegidos);
	}
}
