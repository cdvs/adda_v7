package us.lsi.p3.ej_2;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.subconjuntos.DatosSubconjuntos;
import us.lsi.problemas.subconjuntos.SolucionSubconjuntos;

/**
 * Recubrimiento de conjuntos de peso mínimo.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainEjemplo2LP {

	private static final String MOD = "Modelos/ejemplo2.mod";
	private static final String DAT = "ficheros/p3/ejemplo2_2.dat";

	public static void main(String[] args) {
		DatosSubconjuntos d = DatosSubconjuntos.of("ficheros/p3/ejemplo2_2.txt");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionSubconjuntos sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de ejemplo2.mod. */
	static DatosAmpl datos(DatosSubconjuntos d) {
		int n = d.numSubconjuntos(), m = d.numElementos();
		return DatosAmpl.nuevo("ejemplo2.mod")
				.param("n", n)
				.param("m", m)
				.param("peso", n, d::peso)
				.param("contieneElemento", n, m, d::contiene);
	}

	/** De AMPL al problema: los subconjuntos con x[i] = 1. */
	static SolucionSubconjuntos solucion(DatosSubconjuntos d, Solucion s) {
		return SolucionSubconjuntos.of(d, s.seleccionados("x").stream().map(i -> (Integer) i).toList());
	}
}
