package us.lsi.problemas.mochila;

import java.util.List;
import java.util.stream.IntStream;

import us.lsi.common.Files2;

/**
 * Datos de una instancia de la mochila, con los objetos en el orden del
 * fichero. Es inmutable: se puede compartir entre algoritmos.
 *
 * Los objetos se consultan por índice 0..n-1. Los datos de cada objeto se
 * guardan ya calculados (arrays de int), así que valor(i), peso(i)... son un
 * acceso directo.
 *
 * Para las técnicas que necesitan los objetos en otro orden (por ejemplo, de
 * mayor a menor valor/peso para una cota voraz) está la subclase
 * DatosMochilaOrdenada, que se crea a partir de esta.
 */
public class DatosMochila {

	private final List<ObjetoMochila> objetos;
	private final int capacidad;
	private final int[] valor, peso, numMax;

	/** Los objetos en el orden dado; lo usan of y la subclase. */
	protected DatosMochila(List<ObjetoMochila> objetos, int capacidad) {
		this.objetos = List.copyOf(objetos);
		this.capacidad = capacidad;
		int n = this.objetos.size();
		this.valor = new int[n];
		this.peso = new int[n];
		this.numMax = new int[n];
		for (int i = 0; i < n; i++) {
			ObjetoMochila o = this.objetos.get(i);
			valor[i] = o.valor();
			peso[i] = o.peso();
			numMax[i] = o.numMaxDeUnidades();
		}
	}

	/** Lee un fichero con una línea "valor,peso,unidades" por objeto. */
	public static DatosMochila of(String fichero, int capacidad) {
		List<String> lineas = Files2.linesFromFile(fichero).stream()
				.map(String::trim).filter(s -> !s.isEmpty()).toList();
		return of(IntStream.range(0, lineas.size())
				.mapToObj(i -> ObjetoMochila.parse(i, lineas.get(i)))
				.toList(), capacidad);
	}

	/** Instancia con los objetos dados, en ese orden. */
	public static DatosMochila of(List<ObjetoMochila> objetos, int capacidad) {
		return new DatosMochila(objetos, capacidad);
	}

	public final int n() { return objetos.size(); }

	public final int capacidad() { return capacidad; }

	public final ObjetoMochila objeto(int i) { return objetos.get(i); }

	public final int valor(int i) { return valor[i]; }

	public final int peso(int i) { return peso[i]; }

	public final int numMaxDeUnidades(int i) { return numMax[i]; }

	/** Objetos en el orden de esta instancia (lista no modificable). */
	public final List<ObjetoMochila> objetos() { return objetos; }

	@Override
	public String toString() {
		return String.format("Mochila: capacidad %d, %d objetos%n%s", capacidad, n(), objetos);
	}
}
