package amplsimple;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Construye un fichero de datos de AMPL (.dat) desde Java sin necesidad de
 * conocer su sintaxis. Los índices numéricos van de 0 a n-1, como los conjuntos
 * {@code 0..n-1} de los modelos.
 *
 * <pre>
 * DatosAmpl.nuevo("Mochila")
 *     .param("CI", 78)
 *     .param("n", n)
 *     .param("valor", n, i -> objetos.get(i).valor())
 *     .param("peso",  n, i -> objetos.get(i).peso())
 *     .escribe("data/mochila.dat");
 * </pre>
 *
 * Tipos admitidos como valores: números (Integer, Double, ...), Boolean (1/0) y
 * String (dato simbólico). Un valor null se escribe como "." (sin dato; AMPL
 * usará el default del modelo). Los miembros de un conjunto pueden ser
 * escalares o tuplas (List).
 *
 * El formato numérico no depende del Locale de Java: siempre se usa el punto
 * decimal.
 */
public final class DatosAmpl {

	/** Función de dos índices enteros, p. ej. (i, j) -> costes[i][j]. */
	@FunctionalInterface
	public interface IntIntFunction {
		Object apply(int i, int j);
	}

	/** Predicado sobre dos índices enteros, p. ej. (i, j) -> i < j && solapan(i, j). */
	@FunctionalInterface
	public interface IntIntPredicate {
		boolean test(int i, int j);
	}

	private final List<String> lineas = new ArrayList<>();

	private DatosAmpl() {
	}

	public static DatosAmpl nuevo() {
		return new DatosAmpl();
	}

	/** Crea los datos con un comentario de cabecera (puede tener varias líneas). */
	public static DatosAmpl nuevo(String cabecera) {
		return new DatosAmpl().comentario(cabecera);
	}

	/** Añade un comentario (# ...). */
	public DatosAmpl comentario(String texto) {
		for (String l : texto.split("\\R")) lineas.add("# " + l);
		return this;
	}

	// ── Parámetros escalares ───────────────────────────────────────────────

	/** param nombre := valor; */
	public DatosAmpl param(String nombre, Object valor) {
		lineas.add("param " + nombre + " := " + valor(valor) + ";");
		return this;
	}

	// ── Parámetros con un índice ───────────────────────────────────────────

	/** Parámetro indexado en 0..n-1: param("peso", n, i -> peso(i)). */
	public DatosAmpl param(String nombre, int n, IntFunction<?> f) {
		lineas.add("param " + nombre + " :=");
		for (int i = 0; i < n; i++) lineas.add(String.format("  %4d  %s", i, valor(f.apply(i))));
		lineas.add(";");
		return this;
	}

	/** Parámetro indexado en 0..n-1 con los valores de una lista. */
	public DatosAmpl param(String nombre, List<?> valores) {
		return param(nombre, valores.size(), valores::get);
	}

	/**
	 * Parámetro con índices arbitrarios. Las claves pueden ser escalares (número
	 * o String) o tuplas (List), p. ej. Map.of(List.of(0, 3), 7.5).
	 */
	public DatosAmpl param(String nombre, Map<?, ?> valores) {
		lineas.add("param " + nombre + " :=");
		valores.forEach((k, v) -> lineas.add("  " + indice(k) + "   " + valor(v)));
		lineas.add(";");
		return this;
	}

	// ── Parámetros con dos índices ─────────────────────────────────────────

	/** Tabla completa 0..n-1 x 0..m-1: param("costes", n, m, (i, j) -> c[i][j]). */
	public DatosAmpl param(String nombre, int n, int m, IntIntFunction f) {
		String[][] celdas = new String[n][m];
		int ancho = 3;
		for (int i = 0; i < n; i++)
			for (int j = 0; j < m; j++) {
				celdas[i][j] = valor(f.apply(i, j));
				ancho = Math.max(ancho, celdas[i][j].length());
			}
		StringBuilder cab = new StringBuilder("param " + nombre + ":     ");
		for (int j = 0; j < m; j++) cab.append(String.format(" %" + ancho + "d", j));
		lineas.add(cab.append(" :=").toString());
		for (int i = 0; i < n; i++) {
			StringBuilder fila = new StringBuilder(String.format("  %4d  ", i));
			for (int j = 0; j < m; j++) fila.append(String.format(" %" + ancho + "s", celdas[i][j]));
			lineas.add(fila.toString());
		}
		lineas.add(";");
		return this;
	}

	/**
	 * Parámetro definido solo sobre ciertos pares (i, j), típicamente los de un
	 * conjunto de aristas: paramPares("edgeWeight", aristas, (i, j) -> peso(i, j)).
	 */
	public DatosAmpl paramPares(String nombre, Collection<? extends List<?>> pares, IntIntFunction f) {
		lineas.add("param " + nombre + " :=");
		for (List<?> p : pares) {
			int i = entero(p.get(0)), j = entero(p.get(1));
			lineas.add(String.format("  %4d %4d   %s", i, j, valor(f.apply(i, j))));
		}
		lineas.add(";");
		return this;
	}

	// ── Conjuntos ──────────────────────────────────────────────────────────

	/**
	 * set nombre := ...; Los miembros pueden ser escalares (números, String) o
	 * tuplas (List): conjunto("EDGES", List.of(List.of(0, 1), List.of(1, 2))).
	 */
	public DatosAmpl conjunto(String nombre, Collection<?> miembros) {
		lineas.add("set " + nombre + " :=");
		List<String> txt = miembros.stream().map(DatosAmpl::miembro).toList();
		for (int k = 0; k < txt.size(); k += 10)
			lineas.add("  " + String.join(" ", txt.subList(k, Math.min(k + 10, txt.size()))));
		lineas.add(";");
		return this;
	}

	/** Conjunto de pares (i, j), i en 0..n-1, j en 0..m-1, que cumplen el predicado. */
	public DatosAmpl conjunto(String nombre, int n, int m, IntIntPredicate p) {
		return conjunto(nombre, pares(n, m, p));
	}

	/** Lista de pares (i, j) que cumplen el predicado; útil para conjunto() y paramPares(). */
	public static List<List<Integer>> pares(int n, int m, IntIntPredicate p) {
		List<List<Integer>> r = new ArrayList<>();
		for (int i = 0; i < n; i++)
			for (int j = 0; j < m; j++)
				if (p.test(i, j)) r.add(List.of(i, j));
		return r;
	}

	// ── Generación solo la primera vez ────────────────────────────────────

	/**
	 * Escribe el .dat solo si no existe (o está vacío) y devuelve su ruta para
	 * pasarla a Ampl.cargar. Los datos solo se construyen cuando hay que
	 * escribir el fichero: si ya existe, no se leen los ficheros de origen y, en
	 * los problemas aleatorios, se sigue resolviendo la instancia generada la
	 * primera vez. Para regenerarlo, basta con borrar el fichero.
	 *
	 * <pre>
	 * String dat = DatosAmpl.generaSiNoExiste("data/academia.dat",
	 *         () -> datos(AcademiaData.iniDatos("data/academia.txt")));
	 * </pre>
	 */
	public static String generaSiNoExiste(String fichero, Supplier<DatosAmpl> datos) {
		if (existe(fichero)) {
			System.out.println("Datos: " + fichero + " (ya generado; bórralo para regenerarlo)");
		} else {
			datos.get().escribe(fichero);
			System.out.println("Datos: " + fichero + " (generado ahora)");
		}
		return fichero;
	}

	private static boolean existe(String fichero) {
		Path p = Path.of(fichero);
		try {
			return Files.isRegularFile(p) && Files.size(p) > 0;
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	// ── Salida ─────────────────────────────────────────────────────────────

	/** Línea en blanco (solo estética). */
	public DatosAmpl blanco() {
		lineas.add("");
		return this;
	}

	/**
	 * Escribe el fichero (creando las carpetas si hace falta) y devuelve su ruta,
	 * de modo que se puede encadenar: Ampl.resolver(modelo, datos.escribe("data/x.dat")).
	 */
	public String escribe(String fichero) {
		try {
			Path p = Path.of(fichero);
			if (p.getParent() != null) Files.createDirectories(p.getParent());
			Files.writeString(p, toString());
			return fichero;
		} catch (IOException e) {
			throw new UncheckedIOException("No se pudo escribir " + fichero, e);
		}
	}

	@Override
	public String toString() {
		return String.join("\n", lineas) + "\n";
	}

	// ── Formato ────────────────────────────────────────────────────────────

	static String valor(Object v) {
		if (v == null) return ".";
		if (v instanceof Boolean b) return b ? "1" : "0";
		if (v instanceof Double || v instanceof Float) {
			double d = ((Number) v).doubleValue();
			if (Double.isNaN(d) || Double.isInfinite(d))
				throw new IllegalArgumentException("Valor no representable en AMPL: " + d);
			return BigDecimal.valueOf(d).stripTrailingZeros().toPlainString();
		}
		if (v instanceof Number n) return new BigDecimal(n.toString()).stripTrailingZeros().toPlainString();
		return "\"" + v.toString().replace("\"", "\"\"") + "\"";
	}

	private static String miembro(Object o) {
		if (o instanceof List<?> t) return t.stream().map(DatosAmpl::valor).collect(Collectors.joining(",", "(", ")"));
		return valor(o);
	}

	private static String indice(Object k) {
		if (k instanceof List<?> t) return t.stream().map(DatosAmpl::valor).collect(Collectors.joining(" "));
		return valor(k);
	}

	private static int entero(Object o) {
		if (o instanceof Number n) return n.intValue();
		throw new IllegalArgumentException("Se esperaba un índice entero: " + o);
	}
}
