param n integer > 0;   # getSuma()
param m integer > 0;   # getNumElementos() 

set ITEMS := 0..m-1;

param elem {ITEMS} integer >= 0;   # getElemento(i)
param nmu  {ITEMS} integer >= 1;   # getMultiplicidad(i): unidades máximas por ítem

var x {i in ITEMS} integer >= 0, <= nmu[i];

minimize numero_elementos:
    sum {i in ITEMS} x[i];

subject to suma_exacta:
    sum {i in ITEMS} elem[i] * x[i] = n;
