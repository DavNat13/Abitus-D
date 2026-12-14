# 20b - Planes de carrera de 1 km a maratón (ampliación de la etapa 4)

Pedido del autor (2026-12-14): planes para 1, 2, 3, 5, 6, 7, 8, 10, 12, 15, 18 km, media maratón y maratón, con distancias y tiempos, lo más completos y deportivos posible, apoyados en datos publicados.

## Diseño

- Datos de entrada: distancia, meta (completar o mejorar), marca reciente opcional (distancia y tiempo), minutos corriendo sin parar, días (2 a 5; desde 15 km, mínimo 3), fecha opcional.
- Ritmos: desde la marca se estima el ritmo de 5 km (Riegel). Sin marca se usa un valor por nivel y se avisa que es estimado. Suave 1,28x, larga 1,30x, ritmo sostenido 1,07x, intervalos 0,98x del ritmo de 5 km.
- Fases: base de correr y caminar (solo si hace falta), construcción (la larga sube poco a poco, semana más liviana cada cuarta, tope 3 horas), reducción previa (1, 2 o 3 semanas) y la carrera.
- Cada salida muestra kilómetros, tiempo y ritmo aproximados; el plan muestra kilómetros por semana en un gráfico, tabla de ritmos y tiempo estimado de carrera.
- Máximo una salida intensa por semana y solo si la meta es mejorar.
- La clave de la sesión (`p1.…`) lleva todo lo necesario, incluido el ritmo de referencia.

## Fuentes (consultadas el 2026-12-14; la progresión es propia)

- Riegel, P. S. (1981). Athletic records and human endurance.
- Vickers y Vertosick (2016): la fórmula ajusta bien hasta media maratón y se queda corta en maratón. https://link.springer.com/article/10.1186/s13102-016-0052-y (en maratón usamos exponente 1,08).
- Seiler (2010): cerca del 80 % del entrenamiento a baja intensidad. https://pubmed.ncbi.nlm.nih.gov/20861519/
- Bosquet y otros (2007): reducir 41 a 60 % del volumen durante unas 2 semanas. https://pubmed.ncbi.nlm.nih.gov/17762369/
- NHS Couch to 5K (correr y caminar, descansos) y OMS (actividad semanal y fuerza).

Los factores de ritmo y las distancias pico son criterio propio: **pendientes de revisión de un entrenador** (regla 16).

## Límites de seguridad (revisión del 2026-12-14)

- Desde 15 km: si la salida más larga queda bajo el 50 % de la distancia, el plan no se ofrece; bajo el 70 % avisa (`PlanReach.kt`).
- Nunca dos semanas seguidas en la salida más larga.
- La carrera se mueve a la fecha objetivo cuando hay margen.
- Criterio propio, pendiente de revisión de un entrenador.
