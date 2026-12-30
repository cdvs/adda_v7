package us.lsi.problemas.academia;

import java.util.List;

import us.lsi.common.Files2;

/** Alumnos de la academia y su afinidad a cada grupo; los grupos son del mismo tamaño. */
public record DatosAcademia(List<Alumno> alumnos) {

	public static DatosAcademia of(String fichero) {
		return new DatosAcademia(Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.map(Alumno::parse)
				.toList());
	}

	public int numAlumnos() { return alumnos.size(); }

	public int numGrupos() { return alumnos.get(0).afinidades().size(); }

	public int tamGrupo() { return numAlumnos() / numGrupos(); }

	public Alumno alumno(int i) { return alumnos.get(i); }

	public int afinidad(int i, int grupo) { return alumnos.get(i).afinidad(grupo); }
}
