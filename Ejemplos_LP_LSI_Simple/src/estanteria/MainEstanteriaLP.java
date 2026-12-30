package estanteria;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.estanteria.DatosEstanteria;
import us.lsi.problemas.estanteria.SolucionEstanteria;

/**
 * Libros en estantes maximizando los colocados.
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainEstanteriaLP {

	private static final String MOD = "Modelos/estanteria.mod";
	private static final String DAT = "data/estanteria.dat";

	public static void main(String[] args) {
		DatosEstanteria d = DatosEstanteria.of("data/estanteria.txt");
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionEstanteria sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de estanteria.mod. */
	static DatosAmpl datos(DatosEstanteria d) {
		int n = d.numLibros(), m = d.numEstantes();
		return DatosAmpl.nuevo("estanteria.mod")
				.param("n", n)
				.param("m", m)
				.param("anchuraEstante", d.anchuraEstante())
				.param("alturaLibro", n, i -> d.libro(i).altura())
				.param("anchuraLibro", n, i -> d.libro(i).anchura())
				.param("alturaEstante", m, d::alturaEstante);
	}

	/** De AMPL al problema: x[libro, estante] = 1 da el estante de cada libro (-1 si no se coloca). */
	static SolucionEstanteria solucion(DatosEstanteria d, Solucion s) {
		return SolucionEstanteria.of(d, s.asignacion("x", d.numLibros()));
	}
}
