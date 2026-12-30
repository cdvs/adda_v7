package amplsimple;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Resultado de una resolución con AMPL, tal como lo devuelve Ampl.resolver().
 *
 * Es una copia inmutable: guarda el estado de la resolución, el valor de los
 * objetivos, los valores de todas las variables y los parámetros y conjuntos
 * de los datos. Se puede seguir usando después de cerrar el objeto Ampl.
 *
 * No sabe nada del problema que se ha resuelto. Para obtener la solución del
 * problema (SolucionMochila, SolucionPack...), cada Main de los ejemplos tiene
 * un método solucion(datos, s) que lee aquí las variables y las pasa a la
 * representación común de la clase solución, con estos métodos:
 *
 * <pre>
 *   x[i] entera                    entero("x", i)            unidades del elemento i
 *   x[i] binaria                   seleccionados("x")        índices con valor 1
 *   x[i,j], cada i a un j          asignacion("x", n)        j de cada i (-1 si ninguno)
 *   x[i,j], cada j a un i          asignacionInversa("x", m) i de cada j (-1 si ninguno)
 *   x[i,j] arcos de un ciclo       recorrido("x", origen)    vértices en orden de visita
 *   x[i,j] binaria, en general     activos("x")              índices (i, j) con valor ≠ 0
 * </pre>
 *
 * Un índice de AMPL se representa como List&lt;Object&gt;, con un elemento por
 * posición y los tipos de AMPL: los números enteros son Integer y los
 * símbolos String. Por ejemplo, x[3,5] tiene el índice List.of(3, 5) y
 * habitantes["Sevilla"] el índice List.of("Sevilla"). En los métodos con
 * argumentos variables basta con escribir los elementos: valor("x", 3, 5).
 */
public final class Solucion {

	/** Tolerancia para considerar que un valor es distinto de cero. */
	public static final double EPS = 1e-6;

	public enum Estado {
		OPTIMA, OPTIMA_DUDOSA, INFACTIBLE, NO_ACOTADA, LIMITE, FALLO, DESCONOCIDO;

		/** Traduce solve_result_num de AMPL (rangos estándar de 100 en 100). */
		static Estado de(int codigo) {
			if (codigo < 0) return DESCONOCIDO;
			return switch (codigo / 100) {
			case 0 -> OPTIMA;
			case 1 -> OPTIMA_DUDOSA;
			case 2 -> INFACTIBLE;
			case 3 -> NO_ACOTADA;
			case 4 -> LIMITE;
			case 5 -> FALLO;
			default -> DESCONOCIDO;
			};
		}
	}

	private final Estado estado;
	private final String mensaje;
	private final double tiempo;
	private final Map<String, Double> objetivos;
	private final Map<String, Map<List<Object>, Double>> variables;
	private final Map<String, Map<List<Object>, Object>> parametros;
	private final Map<String, List<List<Object>>> conjuntos;

	Solucion(Estado estado, String mensaje, double tiempo, Map<String, Double> objetivos,
			Map<String, Map<List<Object>, Double>> variables, Map<String, Map<List<Object>, Object>> parametros,
			Map<String, List<List<Object>>> conjuntos) {
		this.estado = estado;
		this.mensaje = mensaje;
		this.tiempo = tiempo;
		this.objetivos = Collections.unmodifiableMap(objetivos);
		this.variables = Collections.unmodifiableMap(variables);
		this.parametros = Collections.unmodifiableMap(parametros);
		this.conjuntos = Collections.unmodifiableMap(conjuntos);
	}

	// ── Estado y objetivo ──────────────────────────────────────────────────

	public Estado estado() { return estado; }

	/** Texto de solve_result de AMPL ("solved", "infeasible", "limit", ...). */
	public String mensaje() { return mensaje; }

	/** Tiempo de resolución en segundos (_solve_elapsed_time). */
	public double tiempo() { return tiempo; }

	public boolean esOptima() { return estado == Estado.OPTIMA; }

	/**
	 * true si tiene sentido leer los valores de las variables. Con LIMITE puede
	 * haber o no una solución factible (depende del solver): conviene comprobar
	 * el valor del objetivo.
	 */
	public boolean hayValores() {
		return estado == Estado.OPTIMA || estado == Estado.OPTIMA_DUDOSA || estado == Estado.LIMITE;
	}

	/** Valor del primer (normalmente único) objetivo; NaN si el modelo no tiene objetivo. */
	public double objetivo() {
		return objetivos.isEmpty() ? Double.NaN : objetivos.values().iterator().next();
	}

	public double objetivo(String nombre) {
		return objetivos.getOrDefault(nombre, Double.NaN);
	}

	public Map<String, Double> objetivos() { return objetivos; }

	// ── Variables ──────────────────────────────────────────────────────────

	/** Todos los valores de una variable: índice → valor (incluidos los ceros). */
	public Map<List<Object>, Double> valores(String var) {
		Map<List<Object>, Double> v = variables.get(var);
		if (v == null) throw new IllegalArgumentException("El modelo no tiene la variable " + var);
		return v;
	}

	/** Valor de una instancia concreta: valor("x", 2, 5). 0 si no existe. */
	public double valor(String var, Object... indice) {
		return valores(var).getOrDefault(clave(indice), 0.0);
	}

	/** Valor de una variable escalar (sin índices). */
	public double valor(String var) {
		return valor(var, new Object[0]);
	}

	/** Valor redondeado al entero más cercano (variables enteras). */
	public int entero(String var, Object... indice) {
		return (int) Math.round(valor(var, indice));
	}

	/** Índices cuyo valor es distinto de cero, en el orden de AMPL. */
	public List<List<Object>> activos(String var) {
		List<List<Object>> r = new ArrayList<>();
		valores(var).forEach((k, v) -> { if (Math.abs(v) > EPS) r.add(k); });
		return r;
	}

	/** Para variables de un índice: elementos con valor distinto de cero. */
	public List<Object> seleccionados(String var) {
		return activos(var).stream().map(k -> k.get(0)).toList();
	}

	/** Para variables de un índice: índice → valor entero, solo los no nulos. */
	public Map<Object, Integer> cantidades(String var) {
		Map<Object, Integer> r = new LinkedHashMap<>();
		valores(var).forEach((k, v) -> { if (Math.abs(v) > EPS) r.put(k.get(0), (int) Math.round(v)); });
		return r;
	}

	/** Para variables de un índice: índice → valor entero, incluidos los ceros. */
	public Map<Object, Integer> enteros(String var) {
		Map<Object, Integer> r = new LinkedHashMap<>();
		valores(var).forEach((k, v) -> r.put(k.get(0), (int) Math.round(v)));
		return r;
	}

	/** Para variables de dos índices x[i,j]: i → lista de j con x[i,j] ≠ 0. */
	public Map<Object, List<Object>> porPrimero(String var) {
		Map<Object, List<Object>> r = new LinkedHashMap<>();
		for (List<Object> k : activos(var)) r.computeIfAbsent(k.get(0), z -> new ArrayList<>()).add(k.get(1));
		return r;
	}

	/** Para variables de dos índices x[i,j]: j → lista de i con x[i,j] ≠ 0. */
	public Map<Object, List<Object>> porSegundo(String var) {
		Map<Object, List<Object>> r = new LinkedHashMap<>();
		for (List<Object> k : activos(var)) r.computeIfAbsent(k.get(1), z -> new ArrayList<>()).add(k.get(0));
		return r;
	}

	/**
	 * Para variables binarias de asignación x[i,j] (cada i asignado a un j como
	 * mucho): lista de tamaño n con el j de cada i = 0..n-1, o -1 si i no está
	 * asignado. Es la representación común que usan las clases solución.
	 */
	public List<Integer> asignacion(String var, int n) {
		List<Integer> r = new ArrayList<>(Collections.nCopies(n, -1));
		for (List<Object> k : activos(var)) r.set(((Number) k.get(0)).intValue(), ((Number) k.get(1)).intValue());
		return r;
	}

	/**
	 * Como asignacion, pero por el segundo índice: lista de tamaño m con el i de
	 * cada j = 0..m-1 (x[i,j] ≠ 0), o -1 si ningún i tiene ese j.
	 */
	public List<Integer> asignacionInversa(String var, int m) {
		List<Integer> r = new ArrayList<>(Collections.nCopies(m, -1));
		for (List<Object> k : activos(var)) r.set(((Number) k.get(1)).intValue(), ((Number) k.get(0)).intValue());
		return r;
	}

	/**
	 * Para variables de dos índices x[i,j] que forman un camino o un ciclo (TSP,
	 * rutas): los vértices en orden, desde origen, siguiendo x[i,j] ≠ 0 hasta
	 * volver a origen (que se repite al final) o hasta que no hay sucesor.
	 */
	public List<Object> recorrido(String var, Object origen) {
		Map<Object, Object> sig = new LinkedHashMap<>();
		for (List<Object> k : activos(var)) sig.put(k.get(0), k.get(1));
		Object o = normaliza(origen);
		List<Object> r = new ArrayList<>(List.of(o));
		for (Object v = sig.get(o); v != null && r.size() <= sig.size(); v = sig.get(v)) {
			r.add(v);
			if (v.equals(o)) break;
		}
		return r;
	}

	public boolean tieneVariable(String var) { return variables.containsKey(var); }

	/** Número de índices de una variable (0 si escalar). */
	public int dimension(String var) {
		return valores(var).keySet().stream().findFirst().map(List::size).orElse(0);
	}

	// ── Datos del problema (copiados de AMPL) ──────────────────────────────

	/** Valor de un parámetro: param("n") o param("peso", 3). */
	public Object param(String nombre, Object... indice) {
		Map<List<Object>, Object> p = parametros.get(nombre);
		if (p == null) throw new IllegalArgumentException("Parámetro desconocido o sin datos: " + nombre);
		return p.get(clave(indice));
	}

	/** Igual que param, pero como número (NaN si no existe). */
	public double num(String nombre, Object... indice) {
		Object o = param(nombre, indice);
		return o instanceof Number n ? n.doubleValue() : Double.NaN;
	}

	/** Todos los valores de un parámetro indexado. */
	public Map<List<Object>, Object> params(String nombre) {
		return parametros.getOrDefault(nombre, Map.of());
	}

	/** Miembros de un conjunto (no indexado). Cada miembro es una tupla. */
	public List<List<Object>> conjunto(String nombre) {
		return conjuntos.getOrDefault(nombre, List.of());
	}

	// ── Presentación ───────────────────────────────────────────────────────

	/** Estado, tiempo y valor de los objetivos. */
	public void imprime() {
		System.out.printf("Estado   : %s (%s), %.2f s%n", estado, mensaje, tiempo);
		objetivos.forEach((n, v) -> System.out.printf("Objetivo : %s = %s%n", n, formato(v)));
	}

	/** Todas las variables con valor distinto de cero (útil para depurar un modelo). */
	public void imprimeVariables() {
		if (!hayValores()) {
			System.out.println("(sin valores: " + estado + ")");
			return;
		}
		variables.forEach((n, vals) -> vals.forEach((k, v) -> {
			if (Math.abs(v) > EPS) System.out.printf("  %s%s = %s%n", n, k.isEmpty() ? "" : k, formato(v));
		}));
	}

	@Override
	public String toString() {
		return "Solucion[" + estado + ", objetivos=" + objetivos + "]";
	}

	// ── Utilidades ─────────────────────────────────────────────────────────

	/** AMPL devuelve todos los números como Double; los enteros se pasan a Integer. */
	static Object normaliza(Object o) {
		if (o instanceof Number n) {
			double d = n.doubleValue();
			if (d == Math.rint(d) && Math.abs(d) < Integer.MAX_VALUE) return (int) d;
			return d;
		}
		return o;
	}

	private static List<Object> clave(Object... indice) {
		List<Object> k = new ArrayList<>(indice.length);
		for (Object o : indice) k.add(normaliza(o));
		return k;
	}

	private static String formato(double v) {
		return v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.4f", v);
	}
}
