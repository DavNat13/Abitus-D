# 19i - Plan de la etapa 1: tipo de ejercicio, medidas y peso

Diseño: `19h-DISENO-ENTRENAMIENTO.md` (aprobado el 2026-12-13, con el grupo como entidad propia).

## Decisiones técnicas

- `measures`: texto con claves separadas por comas (`reps,duration,distance,load,tempo,height,calories,speed,pace,incline,rpe,rir`). Vacío = las del tipo del catálogo, así las rutinas antiguas no cambian.
- `loadType`: vacío = según el equipamiento del catálogo. `loadCount`: 1 o 2 en mancuernas y kettlebell. `perSide`: genera una serie por lado con la columna `side` existente.
- Objetivo por serie: columna JSON `setPlan` en `routine_exercises` (sustituye a la tabla nueva del diseño: viaja en la misma fila al sincronizar). Vacía = las series salen de los objetivos comunes.
- Asistencia: `addedLoadKg` negativo en la serie (la columna ya lo admite). El volumen nunca baja de cero.
- Columnas nuevas en `sets`: `heightM`, `calories`, `speedMps`, `paceSPerKm`, `inclinePct`.
- Servidor primero: los esquemas estrictos rechazan campos nuevos, así que Neon y Vercel se actualizan antes de repartir el APK.

## Tareas (cada una con pruebas y commit)

- [x] 1. Dominio puro en `feature/workout/domain`: `Measure.kt` (`Measure`, `Measures.of(csv, metricType)`, `Measures.encode`), `LoadType.kt` (`LoadType.of(key, equipmentSlugs, usesBodyweight)`), `SetPlan.kt` (`PlannedSet`, `SetPlan.decode/encode/expand`). Pruebas `MeasureTest`, `LoadTypeTest`, `SetPlanTest`.
- [x] 2. Datos: Room 21 con `AutoMigration(20, 21)`, `database/migrations/027_measures.sql`, esquemas zod con valores por defecto y prueba de sincronización antigua y nueva.
- [x] 3. `SessionFactory` aplica medidas, carga, lado y plan por serie; `SessionStats` y las consultas de volumen no restan por asistencia. Pruebas en `SessionFactoryTest`.
- [x] 4. Editor de rutina: tarjeta que muestra solo las medidas activas, modal "Qué medir", modal "Peso" y modal de cada serie (añadir, duplicar, reordenar, quitar).
- [x] 5. Sesión en vivo: la serie muestra y edita las medidas activas; modal para cambiarlas sin tocar la rutina.
- [x] 6. Verificación: `testDebugUnitTest`, `assembleDebug`, pruebas del backend, scripts de `tools/`, emulador y memoria.

## Casos a vigilar

- Ejercicio antiguo sin `measures`: debe verse como antes, salvo que ahora los de tiempo o distancia muestran su campo.
- Cliente antiguo que sincroniza sin los campos nuevos: el servidor acepta y conserva valores por defecto.
- Editar la serie de una rutina y cambiar de medida: los valores ocultos no se borran.
- Asistencia mayor que cero con récords: no crea récord negativo.
- `setPlan` ilegible: se ignora y se usan los objetivos comunes.
