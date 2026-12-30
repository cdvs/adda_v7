# =============================================================================
# color.mod  —  Coloración de grafos minimizando número de colores
# containsEdge(i,j) → set de pares de nodos adyacentes EDGES
# =============================================================================

param n integer > 0;   # número de nodos   (getN)
param m integer > 0;   # número de colores (getM, cota superior)

set NODOS  := 0..n-1;
set COLORES := 0..m-1;

# Pares de nodos adyacentes: containsEdge(i,j) = true
set EDGES within {NODOS, NODOS};

var x {NODOS, COLORES} binary;   # x[i,k]=1 si nodo i recibe color k
var y {COLORES} binary;           # y[k]=1 si el color k es usado

minimize ColoresUsados:
    sum {k in COLORES} y[k];

# Cada nodo recibe exactamente un color
subject to un_color {i in NODOS}:
    sum {k in COLORES} x[i,k] = 1;

# Si el nodo i usa el color k, ese color está activo
subject to color_activo {i in NODOS, k in COLORES}:
     x[i,k] = 1 ==> y[k] = 1;

# Nodos adyacentes no pueden compartir color
subject to adyacentes {(i,j) in EDGES, k in COLORES}:
    x[i,k] = 1 ==> x[j,k] = 0;
