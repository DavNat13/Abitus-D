# 02n - Memoria de la Fase 7 (running y cardio, núcleo)

Plan aprobado el 2026-12-01 en `19d`. Fases en `10d`; diseño en `09c`.

## Decisiones del autor (2026-12-01)

- La Fase 7 se entrega en dos partes: **7** (núcleo, etiqueta `fase-7`) y **7c** (rendimiento y deportes, etiqueta `fase-7c`). Orden: 7, 7c y 7b.
- La prueba con pantalla apagada se hace con 5 minutos simulados en el emulador (el criterio pide 30). Los 30 minutos en teléfono real quedan pendientes para la Fase 10.
- Columna Fase de los bancos (`11c`, `11d`, `11f`) marcada con 7, 7c o "7 y 7c".

## Decisiones del autor durante la fase (2026-12-01)

- Ruta visible en vivo, como en Strava.
- Mapa de fondo: MapLibre 13.8.0 con OpenFreeMap (gratis, sin clave ni tarjeta, se actualiza solo), aprobado por el autor el 2026-12-01 (se queda por ahora). Google Maps descartado por exigir facturación con tarjeta. Sin red, trazado sin mapa.
- Clima en tiempo real con Open-Meteo (sustituye "sin servicio de clima externo" de 11f): una consulta al iniciar con la ubicación redondeada a 0,01 grados, desactivable, crédito CC BY 4.0 junto al dato.
- Rediseño visual del apartado con más color y gráficos (skill ui-ux-pro-max): tokens `cardio` y tarjeta principal con degradado de marca, diseño en `05f`.
- Migración 020: `profile` en cardio_tracks y `wind_mps`, `weather_code` en workout_sessions. El calzado de la 7c pasa a la migración 021.

## Tareas

| N | Tarea | Estado |
|---|---|---|
| 1 | Documentos: división y criterio ajustado | Hecha |
| 2 | Migración 019 y sincronización en el backend | Hecha |
| 3 | Room 10 a 11, ruta y puntos crudos locales | Hecha |
| 4 | Dominio con pruebas (filtro, distancia, parciales, Douglas-Peucker, polilínea, mejores esfuerzos) | Hecha |
| 5 | GPS en servicio en primer plano | Hecha |
| 6 | Pantallas de cardio | Hecha |
| 7 | Voz de ritmo y actividades manuales | Hecha |
| 8 | Privacidad y legal | Hecha |

## Registro

- 2026-12-01 | documentos | División 7 y 7c anotada en `10d`, `02`, bancos y esta memoria | Scripts en verde | Tarea 2
- 2026-12-01 | backend | Migración 019: cardio_tracks (polilínea, parciales y mejores esfuerzos en JSON) y en workout_sessions temperatura, humedad, altitud y resultado | 77 pruebas en verde | Tarea 3
- 2026-12-01 | android | Room 11: cardio_tracks sincronizada, gps_points y active_cardio locales, condiciones en workout_sessions; limpieza al cerrar sesión extraída a LocalDataCleaner | detekt, ktlint, pruebas, lint y APK en verde | Tarea 4
- 2026-12-01 | dominio | `feature/cardio/domain`: filtro (precisión peor de 25 m, saltos sobre la velocidad máxima de la actividad), haversine, tiempo en movimiento, desnivel con umbral de 3 m, ritmo suavizado en 20 s, pausa automática tras 5 s bajo la velocidad de parada, parciales por km (millas derivadas al mostrar), mejores esfuerzos 1, 5, 10 km y media, Douglas-Peucker con 5 m y polilínea 1e-5 | 12 pruebas; ruta de 30 min (1800 puntos) en menos de 4000 bytes y reconstrucción dentro de 6,5 m | Tarea 5
- 2026-12-01 | gps | play-services-location 21.4.0 verificada (`06b`); `LocationSource` (Fused o LocationManager, 1 s o 5 s en modo ahorro), `CardioRecorder` (cada punto a Room antes de mostrarlo, reconstrucción tras muerte del proceso), `CardioSaver`, `CardioService` de tipo location y notificación; semillas `outdoor_walk` y `hiking` (catálogo 7); unidad km o millas local en `CardioPrefs` hasta Ajustes de la Fase 9. Sin ubicación en segundo plano: el servicio siempre arranca con la app visible | detekt, ktlint, pruebas, lint y APK en verde | Tarea 6
- 2026-12-01 | cardio | Pantallas (centro desde Entrenar, en vivo, resumen, historial, registro manual de actividad libre, partidos, caminata, ciclismo y remo), permiso con explicación previa y alternativa manual si se rechaza | Recorrido en emulador | Rediseño
- 2026-12-01 | cardio | Rediseño: ruta en vivo, mapa MapLibre + OpenFreeMap, tarjeta principal, gráficos de ritmo y altitud, parciales en barras, clima Open-Meteo, voz por km o milla desde el servicio, Room 12 y migración 020; privacidad 2026-12 y créditos | Backend 77, Android completo y scripts en verde; contraste AA de los tokens nuevos | Cierre
- 2026-12-01 | verificación | Ruta simulada de 5 min con pantalla apagada (`adb emu geo fix`, 301 puntos, 840 m): la app registró 811 a 814 m (-3,4 %) con la pausa de 20 s excluida; ruta guardada en 7 puntos y 28 bytes, perfil 315 bytes; permiso rechazado sin errores; sincronización hasta PostgreSQL con clima. PENDIENTE: medir el desvío de distancia y los 30 min en teléfono real (Fase 10) | Ver capturas antes y después | fase-7
- 2026-12-01 | mapa | Pedido del autor: acercar, alejar y agrandar o achicar el mapa (`MapControls`) | detekt, ktlint, lint y APK en verde; probado en emulador | -
