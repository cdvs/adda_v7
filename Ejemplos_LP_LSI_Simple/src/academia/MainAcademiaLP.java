package academia;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.academia.DatosAcademia;
import us.lsi.problemas.academia.SolucionAcademia;

/**
 * Alumnos en grupos del mismo tamaño maximizando la afinidad.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainAcademiaLP {

	private static final String MOD = "Modelos/academia.mod";
	private static final String DAT = "data/academia.dat";

	public static void main(String[] args) {
		DatosAcademia d = DatosAcademia.of("data/academia.txt");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionAcademia sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de academia.mod. */
	static DatosAmpl datos(DatosAcademia d) {
		int n = d.numAlumnos(), m = d.numGrupos();
		return DatosAmpl.nuevo("academia.mod")
				.param("n", n)
				.param("m", m)
				.param("afinidad", n, m, d::afinidad);
	}

	/** De AMPL al problema: x[alumno, grupo] = 1 da el grupo de cada alumno. */
	static SolucionAcademia solucion(DatosAcademia d, Solucion s) {
		return SolucionAcademia.of(d, s.asignacion("x", d.numAlumnos()));
	}
}
