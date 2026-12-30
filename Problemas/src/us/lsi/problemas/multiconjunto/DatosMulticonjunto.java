package us.lsi.problemas.multiconjunto;

import java.util.Arrays;
import java.util.List;

import us.lsi.common.Files2;

/** Números disponibles y suma objetivo. Fichero: "3,5,7,9:36". */
public record DatosMulticonjunto(List<Integer> numeros, int suma) {

	public static DatosMulticonjunto of(String fichero) {
		String[] v = Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList()
				.get(0).split(":");
		return new DatosMulticonjunto(Arrays.stream(v[0].split(","))
				.map(s -> Integer.parseInt(s.trim())).toList(),
				Integer.parseInt(v[1].trim()));
	}

	public int numElementos() { return numeros.size(); }

	public int elemento(int i) { return numeros.get(i); }

	/** Máximo de veces que puede usarse el elemento i sin pasarse de la suma. */
	public int multiplicidad(int i) { return suma / numeros.get(i); }
}
