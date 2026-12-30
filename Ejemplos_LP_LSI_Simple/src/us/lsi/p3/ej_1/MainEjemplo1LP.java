package us.lsi.p3.ej_1;

import java.util.stream.IntStream;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.multiconjunto.DatosMulticonjunto;
import us.lsi.problemas.multiconjunto.SolucionMulticonjunto;

/**
 * Multiconjunto de suma dada con el mínimo número de elementos.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainEjemplo1LP {

	private static final String MOD = "Modelos/ejemplo1.mod";
	private static final String DAT = "ficheros/p3/ejemplo1_1.dat";

	public static void main(String[] args) {
		DatosMulticonjunto d = DatosMulticonjunto.of("ficheros/p3/ejemplo1_1.txt");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionMulticonjunto sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de ejemplo1.mod. */
	static DatosAmpl datos(DatosMulticonjunto d) {
		int m = d.numElementos();
		return DatosAmpl.nuevo("ejemplo1.mod")
				.param("n", d.suma())
				.param("m", m)
				.param("elem", d.numeros())
				.param("nmu", m, d::multiplicidad);
	}

	/** De AMPL al problema: x[i] son las veces que se usa el elemento i. */
	static SolucionMulticonjunto solucion(DatosMulticonjunto d, Solucion s) {
		return SolucionMulticonjunto.of(d, IntStream.range(0, d.numElementos()).mapToObj(i -> s.entero("x", i)).toList());
	}
}
