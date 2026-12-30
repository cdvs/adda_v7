package us.lsi.problemas.tareas;

import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import us.lsi.common.Files2;

/** Tareas ordenadas por hora de inicio. */
public record DatosTareas(List<Tarea> tareas) {

	public static DatosTareas of(String fichero) {
		List<String> ls = Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		return new DatosTareas(IntStream.range(0, ls.size())
				.mapToObj(i -> Tarea.parse(i, ls.get(i)))
				.sorted(Comparator.comparingInt(Tarea::inicio))
				.toList());
	}

	public int n() { return tareas.size(); }

	public Tarea tarea(int i) { return tareas.get(i); }

	public int ganancia(int i) { return tareas.get(i).ganancia(); }

	public boolean solapan(int i, int j) { return tareas.get(i).solapa(tareas.get(j)); }
}
