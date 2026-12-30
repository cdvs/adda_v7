package pack;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.pack.DatosPack;
import us.lsi.problemas.pack.SolucionPack;

/**
 * Bin packing (cambiar MOD por pack2.mod para la versión con implicación).
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainPackLP {

	private static final String MOD = "Modelos/pack.mod";
	private static final String DAT = "data/pack.dat";

	public static void main(String[] args) {
		DatosPack d = DatosPack.of("data/pack.txt", 12, 18);
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionPack sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de pack.mod. */
	static DatosAmpl datos(DatosPack d) {
		return DatosAmpl.nuevo("pack.mod / pack2.mod")
				.param("n", d.numObjetos())
				.param("m", d.numContenedores())
				.param("V", d.volumenContenedor())
				.param("vol", d.volumenes());
	}

	/** De AMPL al problema: x[objeto, contenedor] = 1 da el contenedor de cada objeto. */
	static SolucionPack solucion(DatosPack d, Solucion s) {
		return SolucionPack.of(d, s.asignacion("x", d.numObjetos()));
	}
}
