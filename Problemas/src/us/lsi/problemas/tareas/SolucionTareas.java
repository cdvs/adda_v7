package us.lsi.problemas.tareas;

import java.util.List;

/** Tareas seleccionadas. Representación común: índices de las tareas elegidas. */
public record SolucionTareas(int ganancia, List<Tarea> seleccionadas) {

	public static SolucionTareas of(DatosTareas d, List<Integer> indices) {
		List<Tarea> ts = indices.stream().sorted().map(d::tarea).toList();
		return new SolucionTareas(ts.stream().mapToInt(Tarea::ganancia).sum(), ts);
	}

	/** Ninguna pareja de tareas elegidas se solapa. */
	public boolean esValida(DatosTareas d) {
		for (int a = 0; a < seleccionadas.size(); a++)
			for (int b = a + 1; b < seleccionadas.size(); b++)
				if (seleccionadas.get(a).solapa(seleccionadas.get(b))) return false;
		return true;
	}

	@Override
	public String toString() {
		return "Tareas: ganancia " + ganancia + "\n  " + seleccionadas + "\n";
	}
}
