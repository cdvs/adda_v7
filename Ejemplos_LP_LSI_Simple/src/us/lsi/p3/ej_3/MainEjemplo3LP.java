package us.lsi.p3.ej_3;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.alumnos.DatosAlumnos;
import us.lsi.problemas.alumnos.SolucionAlumnos;

/**
 * Alumnos en grupos del mismo tamaño con afinidad no nula.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainEjemplo3LP {

	private static final String MOD = "Modelos/ejemplo3.mod";
	private static final String DAT = "ficheros/p3/ejemplo3_2.dat";

	public static void main(String[] args) {
		DatosAlumnos d = DatosAlumnos.of("ficheros/p3/ejemplo3_2.txt");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionAlumnos sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de ejemplo3.mod. */
	static DatosAmpl datos(DatosAlumnos d) {
		int n = d.numAlumnos(), m = d.numGrupos();
		return DatosAmpl.nuevo("ejemplo3.mod")
				.param("n", n)
				.param("m", m)
				.param("t", d.tamGrupo())
				.param("afinidad", n, m, d::afinidad);
	}

	/** De AMPL al problema: x[alumno, grupo] = 1 da el grupo de cada alumno. */
	static SolucionAlumnos solucion(DatosAlumnos d, Solucion s) {
		return SolucionAlumnos.of(d, s.asignacion("x", d.numAlumnos()));
	}
}
