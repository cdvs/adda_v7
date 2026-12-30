package us.lsi.problemas.alumnos;

import java.util.List;

import us.lsi.common.Files2;

/**
 * Alumnos con su afinidad a cada grupo (práctica 3, ejercicio 3). Mismo formato
 * que la academia; el modelo exige además afinidad distinta de 0.
 */
public record DatosAlumnos(List<Alumno> alumnos) {

	public static DatosAlumnos of(String fichero) {
		return new DatosAlumnos(Files2.linesFromFile(fichero).stream().map(String::trim).filter(s -> !s.isEmpty()).map(Alumno::parse).toList());
	}

	public int numAlumnos() { return alumnos.size(); }

	public int numGrupos() { return alumnos.get(0).afinidades().size(); }

	public int tamGrupo() { return numAlumnos() / numGrupos(); }

	public Alumno alumno(int i) { return alumnos.get(i); }

	public int afinidad(int i, int grupo) { return alumnos.get(i).afinidad(grupo); }
}
