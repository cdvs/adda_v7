param n integer > 0;   # getNumSubconjuntos()
param m integer > 0;   # getNumElementos() 

set SUBCONJUNTOS := 0..n-1;
set ITEMS := 0..m-1;

param peso {SUBCONJUNTOS} >= 0;   				# getPeso(i)
param contieneElemento {SUBCONJUNTOS, ITEMS} binary;    # contieneElemento(i,j)  

var x {SUBCONJUNTOS} binary;

minimize pesos_subconjuntos:
    sum {i in SUBCONJUNTOS} 
    	peso[i] * x[i];

subject to todos_los_items_seleccionados {j in ITEMS}:
    sum {i in SUBCONJUNTOS} 
    	contieneElemento[i, j] * x[i] >= 1;
