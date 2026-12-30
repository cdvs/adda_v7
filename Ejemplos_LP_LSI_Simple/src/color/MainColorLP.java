package color;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.colors.GraphColors;
import us.lsi.colors.GraphColors.Style;
import us.lsi.problemas.color.DatosColor;
import us.lsi.problemas.color.SolucionColor;

/**
 * Coloración de un grafo aleatorio (cambiar MOD por color2.mod para la versión con implicaciones). La instancia se genera y guarda en data/color.txt la primera vez; borrarla para generar otra (y borrar también data/color.dat).
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainColorLP {

	private static final String MOD = "Modelos/color.mod";
	private static final String TXT = "data/color.txt";
	private static final String DAT = "data/color.dat";

	public static void main(String[] args) {
		if (!Files.exists(Path.of(TXT))) DatosColor.aleatorio(30, 10, 0.3).guarda(TXT);
		DatosColor d = DatosColor.of(TXT, 10);
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionColor sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
			// Cada vértice relleno con su color (8 colores de GraphColors, sin negro ni blanco)
			GraphColors.toDot(d.grafo(), "results/color.gv", v -> v.toString(), e -> "",
					v -> GraphColors.all(GraphColors.color(sol.color(v) % 8), GraphColors.style(Style.filled)),
					e -> Map.of());
		}
	}

	/** Del problema a AMPL: parámetros de color.mod. */
	static DatosAmpl datos(DatosColor d) {
		int n = d.n();
		return DatosAmpl.nuevo("color.mod / color2.mod — grafo de " + n + " vértices")
				.param("n", n)
				.param("m", d.numColores())
				.conjunto("EDGES", n, n, (i, j) -> i < j && d.containsEdge(i, j));
	}

	/** De AMPL al problema: x[vertice, color] = 1 da el color de cada vértice. */
	static SolucionColor solucion(DatosColor d, Solucion s) {
		return SolucionColor.of(d, s.asignacion("x", d.n()));
	}
}
