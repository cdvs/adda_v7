package mochila;

import java.util.stream.IntStream;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.mochila.DatosMochila;
import us.lsi.problemas.mochila.SolucionMochila;

/**
 * Mochila entera.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainMochilaLP {

	private static final String MOD = "Modelos/mochila.mod";
	private static final String DAT = "data/objetosMochila.dat";

	public static void main(String[] args) {
		DatosMochila d = DatosMochila.of("data/objetosMochila.txt", 78);
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionMochila sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de mochila.mod. */
	static DatosAmpl datos(DatosMochila d) {
		int n = d.n();
		return DatosAmpl.nuevo("mochila.mod")
				.param("n", n)
				.param("CI", d.capacidad())
				.param("valor", n, d::valor)
				.param("peso", n, d::peso)
				.param("nmu", n, d::numMaxDeUnidades);
	}

	/** De AMPL al problema: x[i] son las unidades del objeto i. */
	static SolucionMochila solucion(DatosMochila d, Solucion s) {
		return SolucionMochila.of(d, IntStream.range(0, d.n()).mapToObj(i -> s.entero("x", i)).toList());
	}
}
