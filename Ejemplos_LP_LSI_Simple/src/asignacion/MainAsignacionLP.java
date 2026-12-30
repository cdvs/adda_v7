package asignacion;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.asignacion.DatosAsignacion;
import us.lsi.problemas.asignacion.SolucionAsignacion;

/**
 * Tareas a agentes con coste mínimo.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainAsignacionLP {

	private static final String MOD = "Modelos/asignacion.mod";
	private static final String DAT = "data/asignacionDeTareas_2.dat";

	public static void main(String[] args) {
		DatosAsignacion d = DatosAsignacion.of("data/asignacionDeTareas_2.txt");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionAsignacion sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de asignacion.mod. */
	static DatosAmpl datos(DatosAsignacion d) {
		return DatosAmpl.nuevo("asignacion.mod")
				.param("n", d.numAgentes())
				.param("m", d.numTareas())
				.param("costes", d.numAgentes(), d.numTareas(), d::coste);
	}

	/** De AMPL al problema: x[agente, tarea] = 1 da el agente de cada tarea. */
	static SolucionAsignacion solucion(DatosAsignacion d, Solucion s) {
		return SolucionAsignacion.of(d, s.asignacionInversa("x", d.numTareas()));
	}
}
