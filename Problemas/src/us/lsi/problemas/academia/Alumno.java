package us.lsi.problemas.academia;

import java.util.Arrays;
import java.util.List;

/** Alumno con su afinidad a cada grupo. Línea "Alumno_01: 1,2,3,4,5". */
public record Alumno(String nombre, List<Integer> afinidades) {

	public static Alumno parse(String linea) {
		String[] v = linea.split(":");
		return new Alumno(v[0].trim(), Arrays.stream(v[1].split(","))
				.map(s -> Integer.parseInt(s.trim()))
				.toList());
	}

	public int afinidad(int grupo) { return afinidades.get(grupo); }

	@Override
	public String toString() { return nombre; }
}
