# =============================================================================
# reinas_2.mod  —  N-reinas (formulación por permutación)
# x[i] = columna en la que está la reina de la fila i.
# allDifferent y permutation no existen en AMPL MIP estándar:
# se reformulan con variables auxiliares binarias z[i,j]=1 si x[i]=j.
#
# La formulación resultante es equivalente a reinas_1.mod pero más compacta
# en variables enteras originales, a costa de añadir z[i,j].
# =============================================================================

param n integer > 0 default 20;

set FILAS    := 0..n-1;
set COLUMNAS := 0..n-1;

# Variable original del .lsi: columna de la reina en la fila i
var x {FILAS} integer >= 0, <= n-1;

# Variable auxiliar para linealizar allDifferent y permutation
var z {FILAS, COLUMNAS} binary;   # z[i,j] = 1 si x[i] = j

minimize Dummy: x[0];   # objetivo trivial (feasibility)

# Relación entre x e z
subject to def_z_lb {i in FILAS, j in COLUMNAS}:
    x[i] >= j - (n-1) * (1 - z[i,j]);

subject to def_z_ub {i in FILAS, j in COLUMNAS}:
    x[i] <= j + (n-1) * (1 - z[i,j]);

# Cada fila tiene exactamente una columna asignada
subject to una_columna_por_fila {i in FILAS}:
    sum {j in COLUMNAS} z[i,j] = 1;

# Permutación: cada columna es usada por exactamente una fila (allDifferent fuerte)
subject to permutacion {j in COLUMNAS}:
    sum {i in FILAS} z[i,j] = 1;

# allDifferent(x[i] + i): diagonales principales
# x[i]+i != x[j]+j para i!=j → modelado con z
subject to diag_principal {i in FILAS, j in FILAS: i < j}:
    sum {ki in COLUMNAS, kj in COLUMNAS: ki + i = kj + j} (z[i,ki] + z[j,kj]) <= 1;

# allDifferent(x[i] - i): diagonales secundarias
subject to diag_secundaria {i in FILAS, j in FILAS: i < j}:
    sum {ki in COLUMNAS, kj in COLUMNAS: ki - i = kj - j} (z[i,ki] + z[j,kj]) <= 1;
