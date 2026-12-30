package us.lsi.problemas.bufete;

import java.util.Arrays;
import java.util.List;

/** Abogado con las horas que dedicaría a cada caso. Línea "Abogado_00: 1,2,3". */
public record Abogado(String nombre, List<Integer> horas) {

	public static Abogado parse(String linea) {
		String[] v = linea.split(":");
		return new Abogado(v[0].trim(), Arrays.stream(v[1].split(","))
				.map(s -> Integer.parseInt(s.trim()))
				.toList());
	}

	public int horas(int caso) { return horas.get(caso); }

	@Override
	public String toString() { return nombre; }
}
