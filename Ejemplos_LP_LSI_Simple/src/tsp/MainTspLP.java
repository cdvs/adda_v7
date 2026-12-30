package tsp;

import java.nio.file.Files;
import java.nio.file.Path;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.tsp.DatosTsp;
import us.lsi.problemas.tsp.SolucionTsp;

/**
 * Viajante (MTZ) sobre un grafo aleatorio. La instancia se genera y guarda en data/tsp.txt la primera vez; borrarla para generar otra (y borrar también data/tsp.dat).
 *
 * Los datos y la solución son los del proyecto Problemas; aquí solo están las
 * dos traducciones propias de AMPL: datos(), del problema al .dat, y
 * solucion(), de las variables de AMPL a la solución del problema.
 */
public class MainTspLP {

	private static final String MOD = "Modelos/tsp_1.mod";
	private static final String TXT = "data/tsp.txt";
	private static final String DAT = "data/tsp.dat";

	public static void main(String[] args) {
		if (!Files.exists(Path.of(TXT))) DatosTsp.aleatorio(200, 0.6).guarda(TXT);
		DatosTsp d = DatosTsp.of(TXT);
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> datos(d));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionTsp sol = solucion(d, s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida(d));
		}
	}

	/** Del problema a AMPL: parámetros de tsp_1.mod. */
	static DatosAmpl datos(DatosTsp d) {
		int n = d.n();
		var arcos = DatosAmpl.pares(n, n, (i, j) -> i != j && d.containsEdge(i, j));
		return DatosAmpl.nuevo("tsp_1.mod — grafo de " + n + " vértices")
				.param("n", n)
				.conjunto("EDGES", arcos)
				.paramPares("edgeWeight", arcos, d::peso);
	}

	/** De AMPL al problema: el ciclo que forman los arcos x[i, j] = 1, desde el vértice 0. */
	static SolucionTsp solucion(DatosTsp d, Solucion s) {
		return SolucionTsp.of(d, s.recorrido("x", 0).stream().map(v -> (Integer) v).toList());
	}
}
