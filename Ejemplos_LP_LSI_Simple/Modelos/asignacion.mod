# =============================================================================
# asignacion.mod  —  Asignación de tareas a agentes minimizando costes
# =============================================================================

param n integer > 0;   # número de agentes  (getN)
param m integer > 0;   # número de tareas   (getM)

set AGENTES := 0..n-1;
set TAREAS  := 0..m-1;

param costes {AGENTES, TAREAS} >= 0;

var x {AGENTES, TAREAS} binary;

minimize CosteTotal:
    sum {i in AGENTES, j in TAREAS} costes[i,j] * x[i,j];

# Cada tarea es asignada a exactamente un agente
subject to tarea_asignada {j in TAREAS}:
    sum {i in AGENTES} x[i,j] = 1;

# Cada agente recibe como mucho una tarea
subject to agente_max_una {i in AGENTES}:
    sum {j in TAREAS} x[i,j] <= 1;
