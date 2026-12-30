/**
 * Problemas y sus soluciones, independientes de la técnica que los resuelve.
 *
 * Cada paquete us.lsi.problemas.X contiene DatosX (lectura de la instancia, sin
 * estado estático) y SolucionX (construida desde una representación común a
 * todas las técnicas, con esValida para comprobar cualquier resultado).
 */
module problemas {
	exports us.lsi.problemas.academia;
	exports us.lsi.problemas.alumnos;
	exports us.lsi.problemas.asignacion;
	exports us.lsi.problemas.bufete;
	exports us.lsi.problemas.color;
	exports us.lsi.problemas.equipo;
	exports us.lsi.problemas.estanteria;
	exports us.lsi.problemas.mochila;
	exports us.lsi.problemas.multiconjunto;
	exports us.lsi.problemas.pack;
	exports us.lsi.problemas.reinas;
	exports us.lsi.problemas.scl;
	exports us.lsi.problemas.subconjuntos;
	exports us.lsi.problemas.tareas;
	exports us.lsi.problemas.tsp;

	requires transitive grafos;   // jgrapht, partecomun (Files2) y datos_compartidos (Ciudad, Carretera)
}
