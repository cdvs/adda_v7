package us.lsi.problemas.bufete;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reparto de casos entre abogados; se minimiza el máximo de horas (makespan).
 * Representación común: abogadoDeCaso.get(j) = abogado del caso j.
 */
public record SolucionBufete(int makespan, 
		Map<Abogado, List<Integer>> casos, 
		Map<Abogado, Integer> horas) {

	public static SolucionBufete of(DatosBufete d, List<Integer> abogadoDeCaso) {
		if (abogadoDeCaso.size() != d.numCasos())
			throw new IllegalArgumentException("Se esperaban " 
					+ d.numCasos() + " abogados y hay " + abogadoDeCaso.size());
		Map<Abogado, List<Integer>> casos = new LinkedHashMap<>();
		Map<Abogado, Integer> horas = new LinkedHashMap<>();
		for (int j = 0; j < d.numCasos(); j++) {
			int i = abogadoDeCaso.get(j);
			Abogado a = d.abogado(i);
			casos.computeIfAbsent(a, k -> new ArrayList<>()).add(j);
			horas.merge(a, d.horas(i, j), Integer::sum);
		}
		int makespan = horas.values().stream()
				.mapToInt(Integer::intValue).max().orElse(0);
		return new SolucionBufete(makespan, casos, horas);
	}

	/** Cada caso está asignado a un único abogado. */
	public boolean esValida(DatosBufete d) {
		return casos.values().stream().mapToInt(List::size).sum() == d.numCasos();
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder("Bufete: makespan " + makespan + " horas\n");
		casos.forEach((a, cs) -> sb.append(String.format("  %s (%d h): casos %s%n", a, horas.get(a), cs)));
		return sb.toString();
	}
}
