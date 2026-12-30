package us.lsi.problemas.mochila;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Solución de la mochila, independiente de la técnica que la obtiene.
 *
 * Se construye desde la representación común a todas las técnicas: las
 * unidades de cada objeto (unidades.get(i) para el objeto i de la
 * DatosMochila o DatosMochilaOrdenada con la que se llama a of). Como guarda las
 * unidades por objeto y no por posición, después no depende de ningún orden.
 * Son las variables x[i] del modelo PLE, las acciones del camino en BT/PD/A* y
 * los genes del cromosoma en AG.
 */
public record SolucionMochila(int valor, int peso, Map<ObjetoMochila, Integer> unidades) {

	public static SolucionMochila of(DatosMochila d, List<Integer> unidades) {
		if (unidades.size() != d.n())
			throw new IllegalArgumentException("Se esperaban " + d.n() + " cantidades y hay " + unidades.size());
		int valor = 0, peso = 0;
		Map<ObjetoMochila, Integer> elegidos = new LinkedHashMap<>();
		for (int i = 0; i < d.n(); i++) {
			int u = unidades.get(i);
			if (u > 0) {
				elegidos.put(d.objeto(i), u);
				valor += u * d.valor(i);
				peso += u * d.peso(i);
			}
		}
		return new SolucionMochila(valor, peso, elegidos);
	}

	/** Unidades de cada objeto en el orden de d, básica u ordenada (0 si no se ha elegido). */
	public List<Integer> unidades(DatosMochila d) {
		return d.objetos().stream().map(o -> unidades.getOrDefault(o, 0)).toList();
	}

	/** Cumple la capacidad y el número máximo de unidades de cada objeto. */
	public boolean esValida(DatosMochila d) {
		return peso <= d.capacidad()
				&& unidades.entrySet().stream().allMatch(e -> e.getValue() <= e.getKey().numMaxDeUnidades());
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder(String.format("Mochila: valor %d, peso %d%n", valor, peso));
		// Siempre en el orden del fichero (codigo), venga de la básica o de la ordenada
		unidades.entrySet().stream()
				.sorted(Comparator.comparingInt(e -> e.getKey().codigo()))
				.forEach(e -> sb.append(String.format("  %s × %d%n", e.getKey(), e.getValue())));
		return sb.toString();
	}
}
