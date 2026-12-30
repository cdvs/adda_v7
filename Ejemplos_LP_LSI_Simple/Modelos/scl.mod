# =============================================================================
# scl.mod  —  Sequence Comparison (alineamiento de secuencias sin cruces)
# Maximiza emparejamientos entre elementos de dos secuencias T1 y T2
# respetando el orden (sin cruces: si (i1,j1) y (i2,j2) con i2<i1 entonces j2<j1).
# =============================================================================

param T1 integer > 0;   # longitud secuencia 1
param T2 integer > 0;   # longitud secuencia 2

set S1 := 0..T1-1;
set S2 := 0..T2-1;

param coincide {S1, S2} integer >= 0;   # 1 si los elementos son compatibles

var x {S1, S2} binary;

maximize Emparejamientos:
    sum {i in S1, j in S2} x[i,j];

# Solo se puede emparejar si coinciden
subject to solo_si_coincide {i in S1, j in S2}:
    x[i,j] <= coincide[i,j];

# Cada elemento de S2 emparejado con lo sumo uno de S1
subject to max_uno_s2 {j in S2}:
    sum {i in S1} x[i,j] <= 1;

# Cada elemento de S1 emparejado con lo sumo uno de S2
subject to max_uno_s1 {i in S1}:
    sum {j in S2} x[i,j] <= 1;

# Sin cruces: si i2 < i1 y j2 > j1 no pueden estar ambos emparejados
subject to sin_cruces {i1 in S1, j1 in S2, i2 in S1, j2 in S2:
                        i2 < i1 and j2 > j1}:
    x[i1,j1] + x[i2,j2] <= 1;
