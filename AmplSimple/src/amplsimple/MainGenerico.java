package amplsimple;

/**
 * Resuelve cualquier modelo sin escribir código:
 *
 *   java amplsimple.MainGenerico Modelos/mochila.mod data/mochila.dat
 *
 * En Eclipse: Run Configurations > Arguments.
 */
public class MainGenerico {

	public static void main(String[] args) {
		if (args.length < 1) {
			System.err.println("Uso: MainGenerico modelo.mod [datos1.dat datos2.dat ...]");
			return;
		}
		String[] datos = java.util.Arrays.copyOfRange(args, 1, args.length);
		Solucion s = Ampl.resolver(args[0], datos);
		s.imprime();
		s.imprimeVariables();
	}
}
