package reinas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import amplsimple.Ampl;
import amplsimple.DatosAmpl;
import amplsimple.Solucion;

import us.lsi.problemas.reinas.SolucionReinas;

/**
 * N reinas con cualquiera de las cuatro formulaciones (cambiar MOD). El único
 * dato es N, así que no hay clase de datos.
 */
public class MainReinasLP {

	private static final int N = 100;
	private static final String MOD = "Modelos/reinas_4.mod";
	private static final String DAT = "data/reinas_" + N + ".dat";

	public static void main(String[] args) {
		String dat = DatosAmpl.generaSiNoExiste(DAT, () -> DatosAmpl.nuevo("N reinas").param("n", N));
		try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
			ampl.cargar(MOD, dat);
			ampl.exportaLp("results");
			Solucion s = ampl.resolver();
			s.imprime();
			if (!s.hayValores()) return;
			SolucionReinas sol = solucion(s);
			System.out.print(sol);
			System.out.println("Válida: " + sol.esValida());
		}
	}

	/**
	 * De AMPL al problema, según la formulación: reinas_1 x[fila, columna]
	 * binaria; reinas_2 y reinas_3 x[fila] = columna; reinas_4 Row[columna] = fila.
	 */
	static SolucionReinas solucion(Solucion s) {
		if (s.tieneVariable("Row")) {
			List<Integer> col = new ArrayList<>(Collections.nCopies(N, -1));
			s.enteros("Row").forEach((c, f) -> col.set(f, (Integer) c));
			return SolucionReinas.of(col);
		}
		if (s.dimension("x") == 2) return SolucionReinas.of(s.asignacion("x", N));
		return SolucionReinas.of(new ArrayList<>(s.enteros("x").values()));   // incluye la columna 0
	}
}
