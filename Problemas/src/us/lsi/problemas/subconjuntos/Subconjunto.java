package us.lsi.problemas.subconjuntos;

import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Subconjunto con su peso. Línea "{3,4,17}:3". */
public record Subconjunto(int codigo, Set<Integer> elementos, double peso) {

	public static Subconjunto parse(int codigo, String linea) {
		String[] v = linea.split(":");
		Set<Integer> es = Arrays.stream(v[0].trim().replaceAll("[{}]", "").split(","))
				.map(s -> Integer.parseInt(s.trim()))
				.collect(Collectors.toCollection(TreeSet::new));
		return new Subconjunto(codigo, es, Double.parseDouble(v[1].trim()));
	}

	@Override
	public String toString() { return String.format("S%d%s (%.1f)", codigo, elementos, peso); }
}
