package us.lsi.problemas.academia;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Reparto de alumnos en grupos. Representación común: grupoDeAlumno.get(i) =
 * grupo del alumno i.
 */
public record SolucionAcademia(int afinidad, Map<Integer, List<Alumno>> alumnosPorGrupo) {

	public static SolucionAcademia of(DatosAcademia d, List<Integer> grupoDeAlumno) {
		if (grupoDeAlumno.size() != d.numAlumnos())
			throw new IllegalArgumentException("Se esperaban " 
						+ d.numAlumnos() + " grupos y hay " + grupoDeAlumno.size());
		int afinidad = 0;
		Map<Integer, List<Alumno>> grupos = new TreeMap<>();
		for (int i = 0; i < d.numAlumnos(); i++) {
			int g = grupoDeAlumno.get(i);
			grupos.computeIfAbsent(g, k -> new ArrayList<>()).add(d.alumno(i));
			afinidad += d.afinidad(i, g);
		}
		return new SolucionAcademia(afinidad, grupos);
	}

	/** Todos los grupos tienen el mismo tamaño y ningún alumno está en un grupo con afinidad 0. */
	public boolean esValida(DatosAcademia d) {
		for (int g = 0; g < d.numGrupos(); g++) {
			int grupo = g;
			List<Alumno> as = alumnosPorGrupo.getOrDefault(g, List.of());
			if (as.size() != d.tamGrupo() || as.stream().anyMatch(a -> a.afinidad(grupo) == 0)) 
				return false;
		}
		return true;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder("Academia: afinidad total " + afinidad + "\n");
		alumnosPorGrupo.forEach((g, as) -> sb.append(String.format("  Grupo %d: %s%n", g, as)));
		return sb.toString();
	}
}
