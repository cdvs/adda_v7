package us.lsi.problemas.scl;

/** Subsecuencia común más larga de dos cadenas. */
public record DatosScl(String c1, String c2) {

	public static DatosScl of(String c1, String c2) { return new DatosScl(c1, c2); }

	public int t1() { return c1.length(); }

	public int t2() { return c2.length(); }

	public boolean coincide(int i, int j) { return c1.charAt(i) == c2.charAt(j); }
}
