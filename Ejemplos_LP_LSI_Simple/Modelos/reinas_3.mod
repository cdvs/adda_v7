# =============================================================================
# reinas_3.mod  —  N-reinas (formulación con permutaciones)
# x[i] = columna de la reina en la fila i
# =============================================================================

param n integer > 0;

set FILAS := 0..n-1;

# x[i] = columna de la reina en la fila i
var x {i in FILAS} integer >= 0 <= n-1;

# Columnas distintas
subject to ColumnasDistintas {i in FILAS, j in FILAS: i < j}:
    x[i] != x[j];

# Diagonales distintas
subject to Diagonales {i in FILAS, j in FILAS: i < j}:
    abs(x[i] - x[j]) != abs(i - j);

minimize Dummy:
    0;
