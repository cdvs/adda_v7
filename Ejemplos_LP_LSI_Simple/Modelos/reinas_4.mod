# =============================================================================
# reinas_4.mod  —  N-reinas (formulación con permutaciones)
# Row[j] = fila de la reina de la columna j
# =============================================================================

param n integer > 0; # N-queens
var Row {0..n-1} integer >= 0 <= n-1;
s.t. row_attacks: alldiff ({j in 0..n-1} Row[j]);
s.t. diag_attacks: alldiff ({j in 0..n-1} Row[j]+j);
s.t. rdiag_attacks: alldiff ({j in 0..n-1} Row[j]-j);

