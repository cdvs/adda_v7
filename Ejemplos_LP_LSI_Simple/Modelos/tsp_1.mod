# =============================================================================
# tsp_1.mod  —  Problema del Viajante (TSP) con eliminación de subciclos MTZ
# Formulación Miller-Tucker-Zemlin (MTZ).
# =============================================================================

param n integer > 0;

set NODES := 0..n-1;
set EDGES within {i in NODES, j in NODES: i != j};

param edgeWeight {EDGES} >= 0;

var x {EDGES} binary;            # x[i,j]=1 si se recorre el arco (i,j)
var y {NODES} integer >= 0, <= n-1;   # orden de visita (MTZ)
# Las cotas van en la declaración (antes eran la restricción y_bound) para que
# MP pueda calcular una M ajustada al linealizar la implicación ==>.

minimize TotalDistance:
    sum {(i,j) in EDGES} edgeWeight[i,j] * x[i,j];

# Cada nodo visitado exactamente una vez (entrante)
subject to one_in {j in NODES}:
    sum {(i,j) in EDGES} x[i,j] = 1;

# Cada nodo visitado exactamente una vez (saliente)
subject to one_out {i in NODES}:
    sum {(i,j) in EDGES} x[i,j] = 1;

# Eliminación de subciclos MTZ: y[j] >= y[i] + 1 si x[i,j] = 1 (j != 0)
# subject to subtour {i in NODES, j in NODES: j != 0 and (i,j) in EDGES}:
#     y[j] - y[i] >= 1 - n * (1 - x[i,j]);

# Eliminación de subciclos MTZ: y[j] >= y[i] + 1 si x[i,j] = 1 (j != 0)
subject to subtour {i in NODES, j in NODES: j != 0 and (i,j) in EDGES}:
    x[i,j] = 1 ==> y[j] - y[i] >= 1;

# Fijar nodo inicial
subject to root:
    y[0] = 0;
