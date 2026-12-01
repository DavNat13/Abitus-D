# 02n - Memoria de la Fase 7 (running y cardio, núcleo)

Plan aprobado el 2026-12-01 en `19d`. Fases en `10d`; diseño en `09c`.

## Decisiones del autor (2026-12-01)

- La Fase 7 se entrega en dos partes: **7** (núcleo, etiqueta `fase-7`) y **7c** (rendimiento y deportes, etiqueta `fase-7c`). Orden: 7, 7c y 7b.
- La prueba con pantalla apagada se hace con 5 minutos simulados en el emulador (el criterio pide 30). Los 30 minutos en teléfono real quedan pendientes para la Fase 10.
- Columna Fase de los bancos (`11c`, `11d`, `11f`) marcada con 7, 7c o "7 y 7c".

## Tareas

| N | Tarea | Estado |
|---|---|---|
| 1 | Documentos: división y criterio ajustado | Hecha |
| 2 | Migración 019 y sincronización en el backend | Hecha |
| 3 | Room 10 a 11, ruta y puntos crudos locales | Hecha |
| 4 | Dominio con pruebas (filtro, distancia, parciales, Douglas-Peucker, polilínea, mejores esfuerzos) | Hecha |
| 5 | GPS en servicio en primer plano | Hecha (prueba en emulador con la tarea 6) |
| 6 | Pantallas de cardio | Pendiente |
| 7 | Voz de ritmo y actividades manuales | Pendiente |
| 8 | Privacidad y legal | Pendiente |

## Registro

- 2026-12-01 | documentos | División 7 y 7c anotada en `10d`, `02`, bancos y esta memoria | Scripts en verde | Tarea 2
- 2026-12-01 | backend | Migración 019: cardio_tracks (polilínea, parciales y mejores esfuerzos en JSON) y en workout_sessions temperatura, humedad, altitud y resultado | 77 pruebas en verde | Tarea 3
- 2026-12-01 | android | Room 11: cardio_tracks sincronizada, gps_points y active_cardio locales, condiciones en workout_sessions; limpieza al cerrar sesión extraída a LocalDataCleaner | detekt, ktlint, pruebas, lint y APK en verde | Tarea 4
- 2026-12-01 | dominio | `feature/cardio/domain`: filtro (precisión peor de 25 m, saltos sobre la velocidad máxima de la actividad), haversine, tiempo en movimiento, desnivel con umbral de 3 m, ritmo suavizado en 20 s, pausa automática tras 5 s bajo la velocidad de parada, parciales por km (millas derivadas al mostrar), mejores esfuerzos 1, 5, 10 km y media, Douglas-Peucker con 5 m y polilínea 1e-5 | 12 pruebas; ruta de 30 min (1800 puntos) en menos de 4000 bytes y reconstrucción dentro de 6,5 m | Tarea 5
- 2026-12-01 | gps | play-services-location 21.4.0 verificada (`06b`); `LocationSource` (Fused o LocationManager, 1 s o 5 s en modo ahorro), `CardioRecorder` (cada punto a Room antes de mostrarlo, reconstrucción tras muerte del proceso), `CardioSaver`, `CardioService` de tipo location y notificación; semillas `outdoor_walk` y `hiking` (catálogo 7); unidad km o millas local en `CardioPrefs` hasta Ajustes de la Fase 9. Sin ubicación en segundo plano: el servicio siempre arranca con la app visible | detekt, ktlint, pruebas, lint y APK en verde | Tarea 6
