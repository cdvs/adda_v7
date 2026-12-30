# =============================================================================
# estanteria.mod  —  Colocación de libros en estantes maximizando libros colocados
# Restricciones: altura y anchura de cada estante.
# =============================================================================

param n integer > 0;   # libros
param m integer > 0;   # estantes

set LIBROS   := 0..n-1;
set ESTANTES := 0..m-1;

param alturaLibro   {LIBROS}   >= 0;
param alturaEstante {ESTANTES} >= 0;
param anchuraLibro  {LIBROS}   >= 0;
param anchuraEstante >= 0;   # igual para todos los estantes

var x {LIBROS, ESTANTES} binary;

maximize LibrosColocados:
    sum {i in LIBROS, j in ESTANTES} x[i,j];

# El libro cabe en altura en el estante
subject to cabe_altura {i in LIBROS, j in ESTANTES}:
    alturaLibro[i] * x[i,j] <= alturaEstante[j];

# La anchura total de libros en un estante no supera la del estante
subject to cabe_anchura {j in ESTANTES}:
    sum {i in LIBROS} anchuraLibro[i] * x[i,j] <= anchuraEstante;

# Cada libro en lo sumo un estante
subject to libro_max_uno {i in LIBROS}:
    sum {j in ESTANTES} x[i,j] <= 1;
