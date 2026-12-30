package us.lsi.problemas.equipo;

import java.util.List;

import us.lsi.common.Files2;

/** Jugadores disponibles y su rendimiento en cada una de las posiciones del equipo. */
public record DatosEquipo(List<Jugador> jugadores, int numPosiciones) {

	/** El número de posiciones es el de rendimientos de cada jugador. */
	public static DatosEquipo of(String fichero) {
		List<Jugador> js = Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.map(Jugador::parse)
				.toList();
		return new DatosEquipo(js, js.get(0).rendimiento().size());
	}

	public int numJugadores() { return jugadores.size(); }

	public Jugador jugador(int i) { return jugadores.get(i); }

	public double rendimiento(int jugador, int posicion) { 
		return jugadores.get(jugador).rendimiento(posicion); 
	}
}
