package us.lsi.problemas.asignacion;

import java.util.List;

import us.lsi.common.Files2;

/**
 * Coste de que cada agente haga cada tarea. 
 * Fichero: n, m y después líneas "agente,tarea,coste".
 */
public record DatosAsignacion(int numAgentes, int numTareas, double[][] costes) {

	public static DatosAsignacion of(String fichero) {
		List<String> ls = Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		int n = Integer.parseInt(ls.get(0));
		int m = Integer.parseInt(ls.get(1));
		double[][] c = new double[n][m];
		for (String l : ls.subList(2, ls.size())) {
			String[] v = l.split(",");
			c[Integer.parseInt(v[0].trim())][Integer.parseInt(v[1].trim())] = 
					Double.parseDouble(v[2].trim());
		}
		return new DatosAsignacion(n, m, c);
	}

	public double coste(int agente, int tarea) { return costes[agente][tarea]; }
}
