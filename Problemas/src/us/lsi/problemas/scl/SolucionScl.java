package us.lsi.problemas.scl;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Subsecuencia común. Representación común: pares (i, j) que emparejan
 * c1[i] con c2[j].
 */
public record SolucionScl(String subsecuencia, List<Par> pares) {

	public record Par(int i, int j) {
		@Override
		public String toString() { return "(" + i + "," + j + ")"; }
	}

	public static SolucionScl of(DatosScl d, List<Par> pares) {
		List<Par> ps = pares.stream().sorted(Comparator.comparingInt(Par::i)).toList();
		String sub = ps.stream()
				.map(p -> String.valueOf(d.c1().charAt(p.i())))
				.collect(Collectors.joining());
		return new SolucionScl(sub, ps);
	}

	/** Cada par empareja caracteres iguales y los pares no se cruzan. */
	public boolean esValida(DatosScl d) {
		for (int k = 0; k < pares.size(); k++) {
			Par p = pares.get(k);
			if (!d.coincide(p.i(), p.j())) return false;
			if (k > 0 && (p.i() <= pares.get(k - 1).i() 
					|| p.j() <= pares.get(k - 1).j())) return false;
		}
		return true;
	}

	@Override
	public String toString() {
		return "SCL: \"" + subsecuencia + "\" (longitud " + subsecuencia.length() 
			+ "), pares " + pares + "\n";
	}
}
