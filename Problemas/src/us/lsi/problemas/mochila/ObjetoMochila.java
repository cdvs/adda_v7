package us.lsi.problemas.mochila;

/**
 * Un tipo de objeto: valor y peso de cada unidad y número máximo de unidades.
 * El código es la línea del fichero (0, 1, ...), sin contadores estáticos.
 */
public record ObjetoMochila(int codigo, int valor, int peso, int numMaxDeUnidades) {

	/** Línea "valor,peso,unidades" (también admite espacios como separador). */
	public static ObjetoMochila parse(int codigo, String linea) {
		String[] v = linea.trim().split("[ ,]+");
		if (v.length != 3) throw new IllegalArgumentException("Formato no adecuado en la línea: " + linea);
		return new ObjetoMochila(codigo, Integer.parseInt(v[0]), Integer.parseInt(v[1]), Integer.parseInt(v[2]));
	}

	public double ratioValorPeso() {
		return (double) valor / peso;
	}

	@Override
	public String toString() {
		return String.format("Objeto %d (valor %d, peso %d)", codigo, valor, peso);
	}
}
