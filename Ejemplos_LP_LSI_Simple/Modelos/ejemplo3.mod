param n integer > 0;   # getNumAlumnos()
param m integer > 0;   # getNumGrupos()
param t integer > 0;   # getTamGrupo()

set ALUMNOS := 0..n-1;
set GRUPOS := 0..m-1;

param afinidad {ALUMNOS, GRUPOS} >= 0;  

var x {ALUMNOS, GRUPOS} binary;

maximize afinidad_total :
	sum {i in ALUMNOS, j in GRUPOS}
		afinidad[i, j] * x[i, j];

subject to grupos_completos {j in GRUPOS}:
	sum {i in ALUMNOS} x[i, j] = t;

subject to afinidad_respetada {j in GRUPOS}:
	sum {i in ALUMNOS: afinidad[i, j] = 0} x[i, j] = 0;
		
subject to alumno_en_un_grupo {i in ALUMNOS}:
	sum {j in GRUPOS} x[i, j] = 1;
