# =============================================================================
# tareas.mod  —  Selección de tareas compatibles maximizando ganancia
# solape(i,j) → set de pares de tareas incompatibles SOLAPAN
# Condición original: j > i && solape(i,j) → solo pares (i<j) con solape
# =============================================================================

param n integer > 0;   # número de tareas (getN)

set TAREAS := 0..n-1;

# Pares de tareas que se solapan (solo pares con i < j, la restricción es simétrica)
set SOLAPAN within {i in TAREAS, j in TAREAS: i < j};

param ganancia {TAREAS} >= 0;   # ganancia(i)

var x {TAREAS} binary;

maximize GananciaTotal:
    sum {i in TAREAS} ganancia[i] * x[i];

# Dos tareas que se solapan no pueden seleccionarse simultáneamente
subject to incompatibilidad {(i,j) in SOLAPAN}:
    x[i] + x[j] <= 1;
