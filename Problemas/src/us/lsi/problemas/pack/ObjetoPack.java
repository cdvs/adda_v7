package us.lsi.problemas.pack;

/**
 * Un objeto a empaquetar. El código es su línea en el fichero (0, 1, ...) y lo
 * identifica aunque haya varios objetos con el mismo volumen.
 */
public record ObjetoPack(int codigo, int volumen) {

	public static ObjetoPack parse(int codigo, String linea) {
		return new ObjetoPack(codigo, Integer.parseInt(linea.trim()));
	}

	@Override
	public String toString() {
		return String.format("Objeto %d (volumen %d)", codigo, volumen);
	}
}
