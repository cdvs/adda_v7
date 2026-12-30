package us.lsi.problemas.multiconjunto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Multiconjunto de suma dada con el mínimo número de elementos. Representación
 * común: unidades.get(i) = veces que se usa el elemento i.
 */
public record SolucionMulticonjunto(int numElementos, int suma, Map<Integer, Integer> multiconjunto) {

	public static SolucionMulticonjunto of(DatosMulticonjunto d, List<Integer> unidades) {
		if (unidades.size() != d.numElementos())
			throw new IllegalArgumentException("Se esperaban " 
					+ d.numElementos() + " cantidades y hay " + unidades.size());
		int num = 0;
		int suma = 0;
		Map<Integer, Integer> m = new LinkedHashMap<>();
		for (int i = 0; i < d.numElementos(); i++) {
			int u = unidades.get(i);
			if (u > 0) {
				m.put(d.elemento(i), u);
				num += u;
				suma += u * d.elemento(i);
			}
		}
		return new SolucionMulticonjunto(num, suma, m);
	}

	/** La suma es exactamente la pedida. */
	public boolean esValida(DatosMulticonjunto d) { return suma == d.suma(); }

	@Override
	public String toString() {
		return "Multiconjunto: " + numElementos + " elementos, suma " + suma + "\n  " 
				+ multiconjunto + "\n";
	}
}
