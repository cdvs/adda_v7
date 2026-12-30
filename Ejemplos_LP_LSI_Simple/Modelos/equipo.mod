# =============================================================================
# equipo.mod  —  Asignación de jugadores a posiciones maximizando rendimiento
# Solo se asignan jugadores con rendimiento > 6.
# =============================================================================

param n integer > 0;   # jugadores
param m integer > 0;   # posiciones

set JUGADORES  := 0..n-1;
set POSICIONES := 0..m-1;

param r {JUGADORES, POSICIONES} >= 0;   # rendimiento getR(i,j)

var x {JUGADORES, POSICIONES} binary;

maximize RendimientoTotal:
    sum {i in JUGADORES, j in POSICIONES} r[i,j] * x[i,j];

# Cada posición cubierta por exactamente un jugador
subject to posicion_cubierta {j in POSICIONES}:
    sum {i in JUGADORES} x[i,j] = 1;

# Cada jugador asignado a lo sumo a una posición
subject to jugador_max_una {i in JUGADORES}:
    sum {j in POSICIONES} x[i,j] <= 1;

# Solo jugadores con rendimiento > 6 pueden ser asignados
subject to rendimiento_minimo {i in JUGADORES, j in POSICIONES: r[i,j] <= 6}:
    x[i,j] = 0;
