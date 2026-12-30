package us.lsi.problemas.pack;

import java.util.List;
import java.util.stream.IntStream;

import us.lsi.common.Files2;

/**
 * Bin packing: volumen de cada objeto, volumen de los contenedores y número de
 * contenedores disponibles, con los objetos en el orden del fichero. Es
 * inmutable: se puede compartir entre algoritmos.
 *
 * Los volúmenes se guardan ya calculados (array de int), así que volumen(i)
 * es un acceso directo.
 *
 * Para las técnicas que necesitan los objetos en otro orden (por ejemplo, de
 * mayor a menor volumen, como first fit decreasing) está la subclase
 * DatosPackOrdenada, que se crea a partir de esta.
 */
public class DatosPack {

	private final List<ObjetoPack> objetos;
	private final int volumenContenedor;
	private final int numContenedores;
	private final int[] volumen;

	/** Los objetos en el orden dado; lo usan of y la subclase. */
	protected DatosPack(List<ObjetoPack> objetos, int volumenContenedor, int numContenedores) {
		this.objetos = List.copyOf(objetos);
		this.volumenContenedor = volumenContenedor;
		this.numContenedores = numContenedores;
		this.volumen = this.objetos.stream().mapToInt(ObjetoPack::volumen).toArray();
	}

	/** Lee un fichero con el volumen de un objeto por línea. */
	public static DatosPack of(String fichero, int volumenContenedor, int numContenedores) {
		List<String> lineas = Files2.linesFromFile(fichero).stream()
				.map(String::trim).filter(s -> !s.isEmpty()).toList();
		return of(IntStream.range(0, lineas.size())
				.mapToObj(i -> ObjetoPack.parse(i, lineas.get(i)))
				.toList(), volumenContenedor, numContenedores);
	}

	/** Instancia con los objetos dados, en ese orden. */
	public static DatosPack of(List<ObjetoPack> objetos, int volumenContenedor, int numContenedores) {
		return new DatosPack(objetos, volumenContenedor, numContenedores);
	}

	public final int numObjetos() { return objetos.size(); }

	public final int volumenContenedor() { return volumenContenedor; }

	public final int numContenedores() { return numContenedores; }

	public final ObjetoPack objeto(int i) { return objetos.get(i); }

	public final int volumen(int i) { return volumen[i]; }

	/** Volúmenes en el orden de esta instancia. */
	public final List<Integer> volumenes() { return IntStream.of(volumen).boxed().toList(); }

	/** Objetos en el orden de esta instancia (lista no modificable). */
	public final List<ObjetoPack> objetos() { return objetos; }

	@Override
	public String toString() {
		return String.format("Pack: %d objetos, contenedores de volumen %d (hasta %d)%n%s",
				numObjetos(), volumenContenedor, numContenedores, objetos);
	}
}
