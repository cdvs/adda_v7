package us.lsi.problemas.equipo;

import java.util.Arrays;
import java.util.List;

/** Jugador con su rendimiento en cada posición. Línea "Jugador_01: 8,5,2". */
public record Jugador(String nombre, List<Double> rendimiento) {

	public static Jugador parse(String linea) {
		String[] v = linea.split(":");
		return new Jugador(v[0].trim(), Arrays.stream(v[1].split(","))
				.map(s -> Double.parseDouble(s.trim()))
				.toList());
	}

	public double rendimiento(int posicion) { return rendimiento.get(posicion); }

	@Override
	public String toString() { return nombre; }
}
