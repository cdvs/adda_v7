package tareas;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.tareas.DatosTareas;
import us.lsi.problemas.tareas.SolucionTareas;

/**
 * Selección de tareas compatibles con ganancia máxima.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainTareasLP {

	private static final String MOD = "Modelos/tareas.mod";
	private static final String DAT = "data/tareas.dat";

	public static void main(String[] args) {
		DatosTareas d = DatosTareas.of("data/tareas.txt");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionTareas sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de tareas.mod. */
	static DatosAmpl datos(DatosTareas d) {
		int n = d.n();
		return DatosAmpl.nuevo("tareas.mod")
				.param("n", n)
				.conjunto("SOLAPAN", n, n, (i, j) -> i < j && d.solapan(i, j))
				.param("ganancia", n, d::ganancia);
	}

	/** De AMPL al problema: las tareas con x[i] = 1. */
	static SolucionTareas solucion(DatosTareas d, Solucion s) {
		return SolucionTareas.of(d, s.seleccionados("x").stream().map(i -> (Integer) i).toList());
	}
}
