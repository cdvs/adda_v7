# =============================================================================
# mochila.mod  —  Mochila entera (bounded knapsack)
# getNMU(i) = número máximo de unidades del ítem i (cota superior de x[i])
# =============================================================================

param CI integer > 0;   # capacidad de la mochila (getCI)
param n  integer > 0;   # número de ítems         (getN)

set ITEMS := 0..n-1;

param valor {ITEMS} integer > 0;   # getValor(i)
param peso  {ITEMS} integer > 0;   # getPeso(i)
param nmu   {ITEMS} integer >= 1;   # getNMU(i): unidades máximas por ítem

var x {i in ITEMS} integer >= 0, <= nmu[i];

maximize ValorTotal:
    sum {i in ITEMS} valor[i] * x[i];

subject to capacidad:
    sum {i in ITEMS} peso[i] * x[i] <= CI;
