# =============================================================================
# academia.mod  —  Asignación de alumnos a grupos maximizando afinidad
# =============================================================================
# Nota: En AMPL los índices van de 0..n-1 con n = número de alumnos/grupos.
# =============================================================================

param n integer > 0;   # número de alumnos  (getNumeroAlumnos)
param m integer > 0;   # número de grupos   (getNumeroGrupos)

set ALUMNOS  := 0..n-1;
set GRUPOS   := 0..m-1;

param afinidad {ALUMNOS, GRUPOS} integer >= 0;

var x {ALUMNOS, GRUPOS} binary;

maximize TotalAfinidad:
    sum {i in ALUMNOS, j in GRUPOS} afinidad[i,j] * x[i,j];

# Cada grupo recibe exactamente n/m alumnos (entre los que tienen afinidad > 0)
subject to tamano_grupo {j in GRUPOS}:
    sum {i in ALUMNOS: afinidad[i,j] > 0} x[i,j] = n / m;

# Cada alumno va a exactamente un grupo
subject to un_grupo_por_alumno {i in ALUMNOS}:
    sum {j in GRUPOS} x[i,j] = 1;
