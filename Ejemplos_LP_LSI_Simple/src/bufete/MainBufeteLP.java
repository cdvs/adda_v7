package bufete;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.bufete.DatosBufete;
import us.lsi.problemas.bufete.SolucionBufete;

/**
 * Casos a abogados minimizando el makespan.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainBufeteLP {

	private static final String MOD = "Modelos/bufete.mod";
	private static final String DAT = "data/bufete.dat";

	public static void main(String[] args) {
		DatosBufete d = DatosBufete.of("data/bufete.txt");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionBufete sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de bufete.mod. */
	static DatosAmpl datos(DatosBufete d) {
		return DatosAmpl.nuevo("bufete.mod")
				.param("n", d.numAbogados())
				.param("m", d.numCasos())
				.param("horas", d.numAbogados(), d.numCasos(), d::horas);
	}

	/** De AMPL al problema: x[abogado, caso] = 1 da el abogado de cada caso (T se recalcula en la solución). */
	static SolucionBufete solucion(DatosBufete d, Solucion s) {
		return SolucionBufete.of(d, s.asignacionInversa("x", d.numCasos()));
	}
}
