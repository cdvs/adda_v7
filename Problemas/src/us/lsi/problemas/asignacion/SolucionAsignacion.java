package us.lsi.problemas.asignacion;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cada tarea la hace un agente distinto. 
 * Representación común: agenteDeTarea.get(j) = agente que hace la tarea j.
 */
public record SolucionAsignacion(double coste, Map<Integer, Integer> agenteDeTarea) {

	public static SolucionAsignacion of(DatosAsignacion d, List<Integer> agenteDeTarea) {
		if (agenteDeTarea.size() != d.numTareas())
			throw new IllegalArgumentException("Se esperaban " 
					+ d.numTareas() + " agentes y hay " + agenteDeTarea.size());
		double coste = 0;
		Map<Integer, Integer> m = new LinkedHashMap<>();
		for (int j = 0; j < d.numTareas(); j++) {
			m.put(j, agenteDeTarea.get(j));
			coste += d.coste(agenteDeTarea.get(j), j);
		}
		return new SolucionAsignacion(coste, m);
	}

	/** Ningún agente hace más de una tarea. */
	public boolean esValida(DatosAsignacion d) {
		return new HashSet<>(agenteDeTarea.values()).size() == agenteDeTarea.size();
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder(String.format("Asignación: coste total %.2f%n", coste));
		agenteDeTarea.forEach((t, a) -> sb.append(String.format("  Tarea %d → agente %d%n", t, a)));
		return sb.toString();
	}
}
