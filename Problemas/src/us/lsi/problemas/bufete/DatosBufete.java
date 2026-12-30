package us.lsi.problemas.bufete;

import java.util.List;

import us.lsi.common.Files2;

/** Abogados del bufete y horas de cada uno en cada caso. */
public record DatosBufete(List<Abogado> abogados) {

	public static DatosBufete of(String fichero) {
		return new DatosBufete(Files2.linesFromFile(fichero).stream()
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.map(Abogado::parse)
				.toList());
	}

	public int numAbogados() { return abogados.size(); }

	public int numCasos() { return abogados.get(0).horas().size(); }

	public Abogado abogado(int i) { return abogados.get(i); }

	public int horas(int abogado, int caso) { return abogados.get(abogado).horas(caso); }
}
