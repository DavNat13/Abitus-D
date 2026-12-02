# 02o - Memoria de la Fase 7c (rendimiento y deportes)

Plan base en `19d`; el autor pidió empezarla el 2026-12-01. Etiqueta `fase-7c`.

## Decisiones

- GPX con tiempos aproximados a partir del perfil (una muestra cada 100 m); la ruta sale de la polilínea simplificada. Sin plataforma intermedia: se comparte el archivo.
- Selector de tipo de mapa (pedido del autor): estilos gratuitos de OpenFreeMap verificados el 2026-12-01: Positron, Liberty, Bright, Dark y Fiord. Sin satelital (no hay opción gratuita sin clave).
- Calzado en la migración 022.

## Tareas

| N | Tarea | Estado |
|---|---|---|
| 1 | Récords de running en el historial y consistencia de ritmo | Hecha |
| 2 | Selector de tipo de mapa | Hecha |
| 3 | Calzado con kilómetros (migración 022) | Hecha |
| 4 | Predictor (Riegel 1981) y pruebas de Cooper (1968) y 5 km que terminan solas; zonas de ritmo PENDIENTE de fuente | Hecha |
| 5 | Intervalos, fartlek y plan de 5 o 10 km con el motor del reloj | Hecha |
| 6 | Podómetro y cadencia, ciclismo y remo, brick, ritmo ajustado por pendiente | Hecha |
| 7 | Exportar y compartir GPX | Hecha |
| 8 | Verificación, memoria y etiqueta | Hecha |

## Registro

- 2026-12-01 | plan | Plan de la 7c escrito | - | Tarea 1
- 2026-12-01 | distancia | Desvío corregido de -3,4 % a 0,0 % (840,0 m de 840, pantalla apagada): acumulador con ancla (umbral por precisión, recorrido acotado a 1,5 veces la recta) y GPS directo antes que el proveedor fusionado, que suavizaba y recortaba esquinas | Pruebas DistanceTest y emulador | -
- 2026-12-01 | robustez | El servicio GPS se reanuda al abrir la app si el sistema la cerró (antes solo al abrir la pantalla en vivo) | Emulador | -
- 2026-12-01 | clima | Muestras de Open-Meteo al iniciar, cada 15 min y al terminar (migración 021, tabla local active_weather, Room 14); tarjeta de condiciones automática con gráfico de temperatura | WeatherScheduleTest | -
- 2026-12-01 | 7c | Récords y consistencia, selector de mapa (5 estilos), Cooper y 5 km, predicción Riegel, GPX con tiempos del perfil, calzado (migración 022, Room 16), botón de información en las 4 pantallas | Android y backend en verde | Tareas 5 y 6
- 2026-12-01 | verificación | El autor pidió no hacer la carrera de 30 min y usar pruebas cortas; queda para teléfono real (Fase 10) | - | -
- 2026-12-01 | 7c | Entrenamientos (6x400 m, 5x1 km, 8x1 min, fartlek) y planes de 5 y 10 km de 8 semanas (progresión genérica, PENDIENTE de revisión humana) que siguen la carrera GPS con voz por paso (Room 17); cadencia y pasos con el contador del teléfono (migración 023, Room 18, permiso de actividad física con el de ubicación); ritmo ajustado por pendiente (Minetti 2002); ritmo por 500 m en remo; brick con pestaña por disciplina | Android y backend en verde; pruebas WorkoutTest, GradePaceTest, PredictorTest, GpxTest, RecordsTest | -
- 2026-12-01 | cierre | Fase 7c cerrada (`fase-7c`). En emulador se vieron el centro con récords, entrenamientos y pruebas, el mapa y la distancia exacta. PENDIENTE: ver una serie en curso y el brick en el emulador o en teléfono real; zonas de ritmo sin fuente citable | - | Fase 7b
- 2026-12-01 | pro | Plan `11g` completo: intensidad por tramos y parciales en barras horizontales, ritmo sobre altitud, ruta coloreada por ritmo, mapa oscuro automático, esfuerzo por actividad, forma y fatiga (Banister), esta semana con meta y racha, progreso por periodo, secciones plegables, más mejores esfuerzos, mismo recorrido, evolución de la predicción, tiempo por intensidad, repetición de la ruta e imagen para compartir | Android en verde; resumen y centro vistos en emulador | Fase 7b
