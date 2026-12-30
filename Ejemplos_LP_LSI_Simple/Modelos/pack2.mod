# =============================================================================
# pack.mod  —  Bin packing: empaquetar objetos en contenedores
# =============================================================================

param n integer > 0;   # número de objetos      (getN)
param m integer > 0;   # número de contenedores (getM, cota superior)
param V integer > 0;   # volumen de cada contenedor (volumenContenedor)

set OBJETOS      := 0..n-1;
set CONTENEDORES := 0..m-1;

param vol {OBJETOS} integer >= 0;   # volumenObjeto(i)

var x {OBJETOS, CONTENEDORES} binary;   # x[i,j]=1 si objeto i va en contenedor j
var y {CONTENEDORES} binary;             # y[j]=1 si el contenedor j es usado

minimize ContenedoresUsados:
    sum {j in CONTENEDORES} y[j];

# Si el contenedor j no se usa, entonces no puede contener ningún objeto
subject to contenedor_no_usado {j in CONTENEDORES}:
	y[j] = 0 ==> sum {i in OBJETOS} x[i,j] = 0;

# El volumen total de un contenedor no supera su capacidad
subject to capacidad_contenedor {j in CONTENEDORES}:
    sum {i in OBJETOS} vol[i] * x[i,j] <= V;

# Cada objeto va en exactamente un contenedor
subject to objeto_asignado {i in OBJETOS}:
    sum {j in CONTENEDORES} x[i,j] = 1;
