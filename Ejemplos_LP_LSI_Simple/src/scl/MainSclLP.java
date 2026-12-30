package scl;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.scl.DatosScl;
import us.lsi.problemas.scl.SolucionScl;

/**
 * Subsecuencia común más larga. Si se cambian las cadenas, borrar data/scl.dat.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainSclLP {

	private static final String MOD = "Modelos/scl.mod";
	private static final String DAT = "data/scl.dat";

	public static void main(String[] args) {
		DatosScl d = DatosScl.of("affcddae", "aade2ebbdbaad");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionScl sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de scl.mod. */
	static DatosAmpl datos(DatosScl d) {
		return DatosAmpl.nuevo("scl.mod — C1 = " + d.c1() + ", C2 = " + d.c2())
				.param("T1", d.t1())
				.param("T2", d.t2())
				.param("coincide", d.t1(), d.t2(), d::coincide);
	}

	/** De AMPL al problema: cada x[i, j] = 1 empareja c1[i] con c2[j]. */
	static SolucionScl solucion(DatosScl d, Solucion s) {
		return SolucionScl.of(d, s.activos("x").stream()
				.map(k -> new SolucionScl.Par((Integer) k.get(0), (Integer) k.get(1))).toList());
	}
}
