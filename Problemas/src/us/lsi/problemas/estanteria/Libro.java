package us.lsi.problemas.estanteria;

/** Libro con su altura y su anchura. Línea "altura,anchura". */
public record Libro(int codigo, double altura, double anchura) {

	public static Libro parse(int codigo, String linea) {
		String[] v = linea.split(",");
		return new Libro(codigo, Double.parseDouble(v[0].trim()), Double.parseDouble(v[1].trim()));
	}

	@Override
	public String toString() { return String.format("L%d(%.1f×%.1f)", codigo, altura, anchura); }
}
