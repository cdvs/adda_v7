# =============================================================================
# reinas_1.mod  —  N-reinas (formulación matricial binaria)
# x[i,j] = 1 si hay una reina en la fila i, columna j
# El objetivo min x[0,0] es trivial (feasibility); se mantiene por fidelidad.
# =============================================================================

param n integer > 0 default 100;   # tamaño del tablero

set FILAS    := 0..n-1;
set COLUMNAS := 0..n-1;

var x {FILAS, COLUMNAS} binary;

minimize Dummy: 0;   # objetivo trivial (problema de factibilidad)

# Una reina por columna
subject to una_por_columna {j in COLUMNAS}:
    sum {i in FILAS} x[i,j] = 1;

# Una reina por fila
subject to una_por_fila {i in FILAS}:
    sum {j in COLUMNAS} x[i,j] = 1;

# Como mucho una reina por diagonal principal (j - i = k)
subject to diagonal_principal {k in -(n-1)..n-1}:
    sum {i in FILAS, j in COLUMNAS: j - i = k} x[i,j] <= 1;

# Como mucho una reina por diagonal secundaria (j + i = k)
subject to diagonal_secundaria {k in 0..2*(n-1)}:
    sum {i in FILAS, j in COLUMNAS: j + i = k} x[i,j] <= 1;
