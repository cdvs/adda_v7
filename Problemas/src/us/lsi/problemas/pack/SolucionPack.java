package us.lsi.problemas.pack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Objetos repartidos en contenedores, independiente de la técnica que la
 * obtiene.
 *
 * Se construye desde la representación común: contenedorDeObjeto.get(i) es el
 * contenedor del objeto i de la DatosPack o DatosPackOrdenada con la que se
 * llama a of. Como guarda los objetos de cada contenedor, y no posiciones,
 * después no depende de ningún orden.
 */
public record SolucionPack(int contenedoresUsados, Map<Integer, List<ObjetoPack>> objetosPorContenedor) {

	public static SolucionPack of(DatosPack d, List<Integer> contenedorDeObjeto) {
		if (contenedorDeObjeto.size() != d.numObjetos())
			throw new IllegalArgumentException("Se esperaban " + d.numObjetos() + " contenedores y hay " + contenedorDeObjeto.size());
		Map<Integer, List<ObjetoPack>> m = new TreeMap<>();
		for (int i = 0; i < d.numObjetos(); i++)
			m.computeIfAbsent(contenedorDeObjeto.get(i), k -> new ArrayList<>()).add(d.objeto(i));
		// Dentro de cada contenedor, en el orden del fichero, venga de la básica o de la ordenada
		m.replaceAll((c, os) -> os.stream().sorted(Comparator.comparingInt(ObjetoPack::codigo)).toList());
		return new SolucionPack(m.size(), Collections.unmodifiableMap(m));
	}

	/** Contenedor de cada objeto en el orden de d, básica u ordenada. */
	public List<Integer> contenedorDeObjeto(DatosPack d) {
		Map<ObjetoPack, Integer> c = new HashMap<>();
		objetosPorContenedor.forEach((k, os) -> os.forEach(o -> c.put(o, k)));
		return d.objetos().stream().map(c::get).toList();
	}

	/** Ningún contenedor supera su volumen. */
	public boolean esValida(DatosPack d) {
		return objetosPorContenedor.values().stream()
				.allMatch(os -> os.stream().mapToInt(ObjetoPack::volumen).sum() <= d.volumenContenedor());
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder("Pack: " + contenedoresUsados + " contenedores\n");
		objetosPorContenedor.forEach((c, os) -> sb.append(String.format("  Contenedor %d (volumen %d): objetos %s%n",
				c, os.stream().mapToInt(ObjetoPack::volumen).sum(), os.stream().map(ObjetoPack::codigo).toList())));
		return sb.toString();
	}
}
