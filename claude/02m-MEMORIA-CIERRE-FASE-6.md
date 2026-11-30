# 02m - Cierre de la Fase 6 (Analítica, núcleo)

Complemento de `02k`. Fecha de cierre: 2026-11-30. Etiqueta Git: `fase-6`.

## Entregado

- Dominio probado con cifras exactas: `OneRepMax` (Epley y Brzycki), `VerdictEngine`, `ExerciseProgress` (récords, top 10, estancados), `BodyTrends` y `TrainingAgeCalc` (pruebas `ProgressDomainTest`, `BodyTrendsTest`, `TrainingAgeTest`).
- Progreso: Resumen (cifras de la semana, progresando, estancados, historial con calendario), Ejercicios (gráfico, veredicto con su dato, récords, top 10), Cuerpo (mapa MuscleMap, volumen por músculo con rango) y Medidas.
- Perfil: nivel y edad de entrenamiento con su dato, récords destacados de 1RM estimado y récords con el peso corporal por disciplina.
- Paleta de datos para daltonismo (`dataLow`, `dataInRange`, `dataHigh`, en `05b`) y celebración sobria de récord.
- Rediseño global previo (`19c`, `05e`) aplicado a todas las pantallas.

## Criterios medidos en el emulador (abitusd_api29)

| Criterio | Resultado |
|---|---|
| Cifras exactas | Récords de 1RM en Perfil con datos conocidos: peso de 152,5, 122,5 y 87,5 kg a 5 repeticiones dan 177,9, 142,9 y 102,1 kg (Epley), iguales al cálculo manual |
| Cambiar la fórmula recalcula | Con Brzycki las mismas series dan 171,6, 137,8 y 98,4 kg, iguales al cálculo manual; al volver a Epley vuelven a 177,9, 142,9 y 102,1 |
| Fluidez con 2 años de datos | `tools/seed-progress-history.mjs`: 300 sesiones en 730 días (900 ejercicios, 2.700 series). Logcat `AbitusProgress`: análisis por ejercicio de 33 a 51 ms con 450 series y 221 ms con 903 (pico, ya fuera del hilo principal) |
| Veredicto con su dato | Siempre con la explicación o "Sin datos suficientes" (estado vacío único en Ejercicios) |
| Sincronización sin conexión | Medida de 77,4 kg guardada en modo avión con `dirty=1`; al volver la red y sincronizar, `dirty=0` en Room y `77.40` en PostgreSQL |

## Hallazgos y arreglos durante el cierre

- El análisis se hacía en el hilo principal: ahora corre en `Dispatchers.Default`.
- El renovador de tokens cerraba la sesión ante cualquier error del servidor (por ejemplo la base caída): ahora solo con `AUTH_REFRESH_INVALID`.
- El cierre de sesión se cancelaba al borrar los datos: ahora termina siempre.
- Base local: la migración 016 estaba aplicada sin registrar y la 017 faltaba; se registró la 016 (mismo checksum) y se aplicó la 017.

## Pendiente para la Fase 6b

Según `02l`: migración 018 y Room 10, comparar, hábitos, equilibrio, búsqueda, carga interna, evaluaciones y cumplimiento del plan.

## Cierre de la Fase 6b (2026-11-30, etiqueta `fase-6b`)

- Datos: migración 018 (etiquetas en sesiones, `assessments`, `training_pauses`), Room 10 con AutoMigration 9 a 10, sincronización probada contra PostgreSQL.
- Resumen: semana o mes, Comparar semanas, meses y bloques, hábitos (racha estricta y tolerante, pausas, objetivo semanal, Qué entrenar hoy), densidad (kg/min), carga interna (sRPE, monotonía y tensión de Foster) y cumplimiento del plan por semana y por bloque.
- Ejercicios: curva fuerza-repeticiones, intensidad por RPE y RIR, última sesión contra la anterior y eficiencia (progreso por hora entrenada).
- Cuerpo: equilibrio empuje-tracción y superior-inferior con alertas de ambos lados, volumen por patrón contra la semana anterior.
- Medidas: evaluaciones periódicas (peso, perímetros, 1RM estimado), comparación con la anterior y recordatorio a las 6 semanas (aviso desde la 4).
- Actividad (desde "Ver todo"): búsqueda en títulos, notas, etiquetas, ejercicios y molestias; filtro por etiquetas; calendario anual; día y franja más frecuentes. Etiquetas al guardar la sesión.
- Criterios: cada comparación muestra ambos lados; búsqueda 45 a 113 ms en logcat (`AbitusProgress`) con el historial semilla de 2 años (menos de 300 ms).
- Parcial, anotado en los bancos: cumplimiento solo por sesiones (no series), evaluaciones sin test de campo ni isométricos (no se guardan aún), comparar dos sesiones solo las dos últimas de un ejercicio, etiquetas solo en sesiones.
