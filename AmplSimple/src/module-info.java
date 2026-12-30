/**
 * Biblioteca mínima para resolver modelos AMPL (.mod + .dat) desde Java:
 * Ampl (cargar, exportaLp, resolver), Solucion y DatosAmpl (generaSiNoExiste).
 *
 * No depende del repositorio de la asignatura: los grafos y demás tipos del
 * repositorio se usan directamente en los proyectos de ejemplos.
 */
module AmplSimple {
	requires transitive ampl.java;
	exports amplsimple;
}
