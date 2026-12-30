package us.lsi.problemas.tareas;

/** Tarea con inicio y duración en minutos y su ganancia. Línea "hh:mm,hh:mm,ganancia". */
public record Tarea(int codigo, int inicio, int duracion, int ganancia) {

	public static Tarea parse(int codigo, String linea) {
		String[] v = linea.split(",");
		return new Tarea(codigo, minutos(v[0]), minutos(v[1]), Integer.parseInt(v[2].trim()));
	}

	private static int minutos(String hhmm) {
		String[] p = hhmm.trim().split(":");
		return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
	}

	public int fin() { return inicio + duracion; }

	public boolean solapa(Tarea t) { return Math.min(fin(), t.fin()) > Math.max(inicio, t.inicio); }

	@Override
	public String toString() {
		return String.format("T%d %02d:%02d-%02d:%02d (%d)", codigo, inicio / 60, inicio % 60, fin() / 60, fin() % 60, ganancia);
	}
}
