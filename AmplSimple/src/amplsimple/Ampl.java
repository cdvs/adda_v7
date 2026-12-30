package amplsimple;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

import com.ampl.AMPL;
import com.ampl.DataFrame;
import com.ampl.Environment;
import com.ampl.Objective;
import com.ampl.Parameter;
import com.ampl.Variable;

/**
 * Envoltorio mínimo sobre la API Java de AMPL.
 *
 * Supone que los datos están en ficheros .dat con la sintaxis de AMPL, de modo
 * que es el propio AMPL quien los lee y los valida contra el modelo. No hace
 * falta inspeccionar el .mod ni construir los datos en Java.
 *
 * Uso típico:
 *
 * <pre>
 * Solucion s = Ampl.resolver("Modelos/mochila.mod", "data/mochila.dat");
 * s.imprime();             // estado y objetivo
 * s.imprimeVariables();    // variables no nulas
 * </pre>
 *
 * o, como en los ejemplos, con una instancia que permite además escribir el
 * modelo instanciado (fichero LP) antes de resolver, para depurarlo:
 *
 * <pre>
 * try (Ampl ampl = new Ampl("gurobi", "mipgap=0.001 timelim=60")) {
 *     ampl.cargar("Modelos/mochila.mod", "data/mochila.dat");
 *     ampl.exportaLp("results");       // results/mochila.lp y results/mochila_expand.txt
 *     Solucion s = ampl.resolver();
 * }
 * </pre>
 */
public final class Ampl implements AutoCloseable {

	/** Opciones por defecto para Gurobi (nombres válidos en el driver de AMPL). */
	public static final String OPCIONES_GUROBI = "mipgap=0.001 timelim=60";

	/*
	 * Carga primero la biblioteca principal de la API (ampl-X.Y.Z.dll en Windows,
	 * libampl.X.Y.Z.dylib en macOS), de la que depende javaswigwrapper. En Windows,
	 * al cargar javaswigwrapper.dll no siempre se busca su dependencia en la misma
	 * carpeta; si ya está cargada, se usa esa. Se busca por patrón en
	 * java.library.path (donde Eclipse pone AmplSimple/lib/native), así que no
	 * depende de la versión de la API. Si no la encuentra, no hace nada y la
	 * API la buscará por su cuenta (PATH del sistema).
	 */
	static {
		String patron = System.getProperty("os.name").startsWith("Windows")
				? "ampl-[0-9.]+\\.dll" : "libampl\\.[0-9.]+\\.dylib";
		String rutas = System.getProperty("java.library.path", "");
		for (String dir : rutas.split(java.io.File.pathSeparator)) {
			java.io.File[] fs = new java.io.File(dir).listFiles((d, n) -> n.matches(patron));
			if (fs != null && fs.length > 0) {
				try {
					System.load(fs[0].getAbsolutePath());
				} catch (UnsatisfiedLinkError e) {
					System.err.println("Aviso: no se pudo cargar " + fs[0] + ": " + e.getMessage());
				}
				break;
			}
		}
	}

	private final AMPL ampl;
	private final String solver;
	private final String opciones;
	private String modeloCargado;

	// ── Construcción ───────────────────────────────────────────────────────

	/**
	 * @param solver   nombre del solver de AMPL: "gurobi", "highs", "cplex", ...
	 * @param opciones cadena de opciones del solver tal como se escribiría en
	 *                 AMPL, p. ej. "mipgap=0.001 timelim=60 outlev=1"
	 */
	public Ampl(String solver, String opciones) {
		String home = System.getenv("AMPL_HOME");
		this.ampl = (home == null || home.isBlank()) ? new AMPL() : new AMPL(new Environment(home));
		this.solver = solver;
		this.opciones = opciones == null ? "" : opciones;
		aplicarOpciones();
	}

	/** Igual que el anterior, con las opciones en un mapa clave → valor. */
	public Ampl(String solver, Map<String, String> opciones) {
		this(solver, unir(opciones));
	}

	/** Gurobi con las opciones por defecto. */
	public Ampl() {
		this("gurobi", OPCIONES_GUROBI);
	}

	/**
	 * Atajo de una sola línea: crea la instancia, resuelve y la cierra. La
	 * Solucion devuelta conserva variables, objetivos, parámetros y conjuntos,
	 * así que sigue siendo utilizable tras cerrar AMPL.
	 */
	public static Solucion resolver(String modelo, String... datos) {
		try (Ampl ampl = new Ampl()) {
			ampl.cargar(modelo, datos);
			return ampl.resolver();
		}
	}

	// ── API principal ──────────────────────────────────────────────────────

	/**
	 * Borra lo que hubiera cargado y lee modelo y datos sin resolver. Útil para
	 * modificar parámetros (fijar) o ejecutar sentencias (ejecutar) antes de
	 * resolver, o para resolver varias veces el mismo modelo.
	 */
	public void cargar(String modelo, String... datos) {
		protegido(() -> {
			ampl.reset();
			aplicarOpciones();
			ampl.read(modelo);
			for (String d : datos) ampl.readData(d);
		}, "cargando " + modelo + " " + String.join(" ", datos));
		modeloCargado = modelo;
	}

	/** Resuelve el modelo actualmente cargado. */
	public Solucion resolver() {
		protegido(ampl::solve, "resolviendo");
		return extraerSolucion();
	}

	// ── Exportación para la docencia ───────────────────────────────────────

	/**
	 * Atajo de una sola línea: carga modelo y datos con Gurobi y escribe en la
	 * carpeta los ficheros de exportaLp(carpeta, linealizar).
	 */
	public static List<Path> exportaLp(String modelo, String datos, String carpeta, boolean linealizar) {
		try (Ampl ampl = new Ampl()) {
			ampl.cargar(modelo, datos);
			return ampl.exporta(carpeta, nombreBase(modelo), linealizar);
		}
	}

	/**
	 * Escribe el modelo cargado, instanciado con sus datos, en dos ficheros de
	 * texto para explicar la metodología, sin resolverlo:
	 *
	 * <ul>
	 * <li>carpeta/NOMBRE_expand.txt: lo que genera el comando expand de AMPL, con
	 * los nombres del modelo y los datos sustituidos. No depende del solver.</li>
	 * <li>carpeta/NOMBRE.lp (o NOMBRE_lineal.lp): el modelo en formato LP tal como
	 * lo recibe el solver tras las reformulaciones de MP. Con linealizar = true se
	 * fuerza acc:_all=0 y las implicaciones, or, abs... aparecen como restricciones
	 * lineales (big-M) en lugar de como restricciones indicadoras o generales.</li>
	 * </ul>
	 *
	 * Se desactiva el presolve de AMPL para que el fichero refleje el modelo tal
	 * como se escribió, y se usan los nombres reales de variables y restricciones
	 * (auxfiles rc). Las opciones originales se restauran al terminar, así que se
	 * puede llamar a resolver() después.
	 *
	 * @return las rutas de los dos ficheros escritos
	 */
	public List<Path> exportaLp(String carpeta) {
		return exportaLp(carpeta, false);
	}

	/** Como exportaLp(carpeta); con linealizar = true escribe NOMBRE_lineal.lp con acc:_all=0. */
	public List<Path> exportaLp(String carpeta, boolean linealizar) {
		return exporta(carpeta, modeloCargado == null ? "modelo" : nombreBase(modeloCargado), linealizar);
	}

	/** Igual que exportaLp(carpeta, linealizar), eligiendo el nombre base de los ficheros. */
	public List<Path> exportaLp(String carpeta, String nombre, boolean linealizar) {
		return exporta(carpeta, nombre, linealizar);
	}

	private static String nombreBase(String modelo) {
		return Path.of(modelo).getFileName().toString().replaceFirst("\\.mod$", "");
	}

	private List<Path> exporta(String carpeta, String base, boolean linealizar) {
		Path dir = Path.of(carpeta).toAbsolutePath();
		Path expand = dir.resolve(base + "_expand.txt");
		Path lp = dir.resolve(base + (linealizar ? "_lineal" : "") + ".lp");
		String expandAmpl = expand.toString().replace('\\', '/');
		String lpAmpl = lp.toString().replace('\\', '/');

		protegido(() -> Files.createDirectories(dir), "creando " + dir);
		String presolve = ampl.getOption("presolve");
		String auxfiles = ampl.getOption(solver + "_auxfiles");
		String mensajes = ampl.getOption("solver_msg");
		try {
			ejecutar("option presolve 0;");
			ejecutar("option " + solver + "_auxfiles rc;");
			ejecutar("option solver_msg 0;");   // sin el aviso de "time limit"
			Files.deleteIfExists(lp);           // para comprobar después que se ha escrito

			// 1. Instanciación de AMPL (">" escribe en el fichero; close lo cierra
			//    para que una segunda llamada lo sobrescriba en vez de añadir)
			Files.deleteIfExists(expand);
			ejecutar("expand > \"" + expandAmpl + "\";");
			ejecutar("close \"" + expandAmpl + "\";");

			// 2. LP escrito por el solver; timelim=0 para no resolver
			String extra = " writeprob=\"" + lpAmpl + "\" timelim=0" + (linealizar ? " acc:_all=0" : "");
			ampl.setOption(solver + "_options", (opciones + extra).trim());
			protegido(ampl::solve, "escribiendo " + lp);
		} catch (IOException e) {
			throw new AmplError("No se pudo preparar " + expand, e);
		} finally {
			aplicarOpciones();
			ampl.setOption("presolve", presolve == null ? "10" : presolve);
			ampl.setOption(solver + "_auxfiles", auxfiles == null ? "" : auxfiles);
			ampl.setOption("solver_msg", mensajes == null ? "1" : mensajes);
		}
		if (!Files.exists(lp))
			throw new AmplError("El solver " + solver + " no escribió " + lp
					+ " (¿admite la opción writeprob?)", null);
		return List.of(expand, lp);
	}

	/** Ejecuta cualquier sentencia AMPL, p. ej. "let n := 10;" o "fix x[0] := 1;". */
	public void ejecutar(String sentencia) {
		protegido(() -> ampl.eval(sentencia), sentencia);
	}

	/** Cambia el valor de un parámetro escalar (equivale a "let p := v;"). */
	public void fijar(String parametro, double valor) {
		protegido(() -> ampl.getParameter(parametro).set(valor), "fijando " + parametro);
	}

	/** Evalúa una expresión escalar de AMPL, p. ej. "sum {i in ITEMS} peso[i]". */
	public Object evaluar(String expresion) {
		Object[] r = new Object[1];
		protegido(() -> r[0] = ampl.getValue(expresion), expresion);
		return Solucion.normaliza(r[0]);
	}

	/** Acceso a la API original por si se necesita algo no cubierto aquí. */
	public AMPL api() {
		return ampl;
	}

	@Override
	public void close() {
		ampl.close();
	}

	// ── Extracción de la solución ──────────────────────────────────────────

	private Solucion extraerSolucion() {
		int codigo = ((Number) ampl.getValue("solve_result_num")).intValue();
		String texto = String.valueOf(ampl.getValue("solve_result"));
		double tiempo = ((Number) ampl.getValue("_solve_elapsed_time")).doubleValue();

		Map<String, Double> objetivos = new LinkedHashMap<>();
		for (Objective o : ampl.getObjectives())
			objetivos.put(o.name(), o.value());

		Map<String, Map<List<Object>, Double>> variables = new LinkedHashMap<>();
		for (Variable v : ampl.getVariables()) {
			Map<List<Object>, Double> valores = new LinkedHashMap<>();
			if (v.indexarity() == 0) {
				valores.put(List.of(), v.value());
			} else {
				tabla(v.getValues(), v.indexarity())
						.forEach((k, val) -> valores.put(k, ((Number) val).doubleValue()));
			}
			variables.put(v.name(), valores);
		}

		Map<String, Map<List<Object>, Object>> parametros = new LinkedHashMap<>();
		for (Parameter p : ampl.getParameters()) {
			try {
				if (p.indexarity() == 0)
					parametros.put(p.name(), Map.of(List.of(), Solucion.normaliza(ampl.getValue(p.name()))));
				else
					parametros.put(p.name(), tabla(p.getValues(), p.indexarity()));
			} catch (Exception e) {
				// parámetro sin datos (no usado) o no evaluable: se omite
			}
		}

		Map<String, List<List<Object>>> conjuntos = new LinkedHashMap<>();
		for (com.ampl.Set s : ampl.getSets()) {
			if (s.indexarity() > 0) continue; // conjuntos indexados: no se copian
			try {
				conjuntos.put(s.name(), miembros(s.getValues()));
			} catch (Exception e) {
				// conjunto no evaluable: se omite
			}
		}

		return new Solucion(Solucion.Estado.de(codigo), texto, tiempo, objetivos, variables, parametros,
				conjuntos);
	}

	/** Convierte un DataFrame indexado en un mapa índice → valor (última columna). */
	private static Map<List<Object>, Object> tabla(DataFrame df, int nIndices) {
		Map<List<Object>, Object> r = new LinkedHashMap<>();
		for (int f = 0; f < df.getNumRows(); f++) {
			Object[] fila = df.getRowByIndex(f);
			List<Object> clave = new ArrayList<>(nIndices);
			for (int k = 0; k < nIndices; k++) clave.add(Solucion.normaliza(fila[k]));
			r.put(List.copyOf(clave), Solucion.normaliza(fila[fila.length - 1]));
		}
		return r;
	}

	/** Convierte el DataFrame de un conjunto en una lista de tuplas. */
	private static List<List<Object>> miembros(DataFrame df) {
		List<List<Object>> r = new ArrayList<>();
		for (int f = 0; f < df.getNumRows(); f++) {
			Object[] fila = df.getRowByIndex(f);
			List<Object> t = new ArrayList<>(fila.length);
			for (Object o : fila) t.add(Solucion.normaliza(o));
			r.add(List.copyOf(t));
		}
		return r;
	}

	// ── Utilidades internas ────────────────────────────────────────────────

	private void aplicarOpciones() {
		ampl.setOption("solver", solver);
		if (!opciones.isBlank()) ampl.setOption(solver + "_options", opciones);
	}

	private static String unir(Map<String, String> opciones) {
		if (opciones == null) return "";
		StringJoiner sj = new StringJoiner(" ");
		opciones.forEach((k, v) -> sj.add(k + "=" + v));
		return sj.toString();
	}

	@FunctionalInterface
	private interface Accion {
		void run() throws Exception;
	}

	/** Ejecuta una acción de AMPL y traduce cualquier fallo a AmplError con contexto. */
	private static void protegido(Accion a, String contexto) {
		try {
			a.run();
		} catch (AmplError e) {
			throw e;
		} catch (Exception e) {
			throw new AmplError("Error de AMPL " + contexto + ": " + e.getMessage(), e);
		}
	}
}
