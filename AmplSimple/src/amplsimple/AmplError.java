package amplsimple;

/** Error al cargar el modelo, leer los datos o resolver (incluye el mensaje de AMPL). */
public class AmplError extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public AmplError(String mensaje, Throwable causa) {
		super(mensaje, causa);
	}
}
