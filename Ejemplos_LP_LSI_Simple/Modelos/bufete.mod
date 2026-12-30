# =============================================================================
# bufete.mod  —  Asignación de casos a abogados minimizando makespan
# =============================================================================

param n integer > 0;   # número de abogados  (getNumAbogados)
param m integer > 0;   # número de casos     (getNumCasos)

set ABOGADOS := 0..n-1;
set CASOS    := 0..m-1;

param horas {ABOGADOS, CASOS} >= 0;   # getHoras(i,j)

var x {ABOGADOS, CASOS} binary;
var T >= 0;   # makespan: máximo de horas trabajadas por cualquier abogado

minimize Makespan: T;

# Cada caso es asignado a exactamente un abogado
subject to caso_asignado {j in CASOS}:
    sum {i in ABOGADOS} x[i,j] = 1;

# T >= horas trabajadas por cada abogado
subject to cota_makespan {i in ABOGADOS}:
    sum {j in CASOS} horas[i,j] * x[i,j] <= T;
