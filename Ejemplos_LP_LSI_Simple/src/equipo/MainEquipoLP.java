package equipo;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.equipo.DatosEquipo;
import us.lsi.problemas.equipo.SolucionEquipo;

/**
 * Jugadores a posiciones maximizando el rendimiento.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainEquipoLP {

	private static final String MOD = "Modelos/equipo.mod";
	private static final String DAT = "data/equipo1.dat";

	public static void main(String[] args) {
		DatosEquipo d = DatosEquipo.of("data/equipo1.txt");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionEquipo sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de equipo.mod. */
	static DatosAmpl datos(DatosEquipo d) {
		int n = d.numJugadores(), m = d.numPosiciones();
		return DatosAmpl.nuevo("equipo.mod")
				.param("n", n)
				.param("m", m)
				.param("r", n, m, d::rendimiento);
	}

	/** De AMPL al problema: x[jugador, posicion] = 1 da el jugador de cada posición. */
	static SolucionEquipo solucion(DatosEquipo d, Solucion s) {
		return SolucionEquipo.of(d, s.asignacionInversa("x", d.numPosiciones()));
	}
}
