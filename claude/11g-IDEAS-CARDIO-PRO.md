# 11g - Ideas de cardio tipo "pro" (aprobado y hecho el 2026-12-01)

Pedido del autor: analizar actividades como Strava, Garmin, adidas o Nike, incluir gratis lo que esas apps cobran y mejorar el diseño de cardio antes de la Fase 7b. Fuentes leídas el 2026-12-01: strava.com/subscribe (5 USD/mes o 59,99/año, "análisis avanzado"), artículo de Strava "Pace/Speed", nike.com/nrc-app y runna.com (19,99 USD/mes, planes). Garmin y adidas no se pudieron leer (404 y 403): sus funciones no están verificadas.

Restricción: sin pulsómetro (solo GPS, pasos, altitud, clima y el esfuerzo percibido de 1 a 10). Sin servicios de pago.

## Grupo A - Análisis de una actividad

| N | Idea | Cómo se hace aquí | En otras apps |
|---|---|---|---|
| A1 | Gráfico de intensidad por tramos (lo que pidió el autor) | Barras por tramo (cada 200 m en salidas cortas, cada 500 m o 1 km en largas): la altura es la velocidad del tramo; color y palabra según el tramo frente a tu ritmo medio ("más rápido", "en tu ritmo", "más lento"; paleta para daltonismo). Altitud como área de fondo. Tocar una barra muestra distancia, ritmo, desnivel y cadencia del tramo. Sale del perfil que ya guardamos cada 100 m | Strava "Workout Analysis" (barras de ritmo por vuelta); análisis avanzado pagado |
| A2 | Ritmo sobre la altitud | Línea de ritmo encima del perfil de altitud en un solo gráfico | Strava |
| A3 | Ruta coloreada por ritmo | Cada tramo del mapa con el color de su ritmo (del perfil por distancia) | Strava: mapas de estadísticas solo para suscriptores |
| A4 | Tiempo por intensidad | Porcentaje del tiempo más rápido, en tu ritmo o más lento que tu media habitual | Strava "Pace Zones" (zonas propias: PENDIENTE de fuente, por eso relativo a ti) |
| A5 | Esfuerzo de la sesión sin pulso | Pedir esfuerzo percibido 1 a 10 al terminar; carga = esfuerzo por minutos (Foster et al. 2001, sRPE) | Strava Relative Effort con esfuerzo percibido |
| A6 | Repetición animada de la ruta | Punto que recorre la ruta en el mapa con el tiempo del perfil | Strava Activity Replay |
| A7 | Tabla de parciales completa | Distancia, tiempo, ritmo, desnivel y cadencia por parcial, con la barra al lado | Strava, Nike |
| A8 | Compartir imagen | Tarjeta con mapa, distancia, tiempo y ritmo para compartir como imagen | Strava, Nike |

## Grupo B - Progreso en el tiempo

| N | Idea | Cómo se hace aquí | En otras apps |
|---|---|---|---|
| B1 | Forma, fatiga y estado | Carga crónica (42 días) y aguda (7 días) con media móvil exponencial sobre la carga sRPE; forma = crónica menos aguda (modelo de Banister, 1975) | Strava "Fitness & Freshness" (suscripción) |
| B2 | Resumen por semana, mes y año | Barras de distancia, tiempo y desnivel por periodo y deporte | Strava Progress Summary |
| B3 | Mismo recorrido | Agrupar salidas con inicio, fin y distancia parecidos y mostrar la tendencia de tiempo | Strava Matched Activities |
| B4 | Más mejores esfuerzos | 400 m, 1 milla, 2 millas, 15 km, 20 km, maratón | Strava Best Efforts (400 m a 50 km) |
| B5 | Metas y rachas | Meta semanal o mensual de distancia, racha de semanas activas, logros sobrios (sin emojis) | Strava Goals y Streaks, Nike Achievements |
| B6 | Predicciones que evolucionan | Gráfico de la predicción de 5 y 10 km a lo largo de los meses | Strava Performance Predictions (en el paquete pagado con Runna) |

## Grupo C - Diseño del apartado (con la skill ui-ux-pro-max)

- Resumen ordenado como las apps de running: mapa coloreado, tarjeta principal, gráfico de intensidad a todo el ancho, tabla de parciales, ritmo y altitud, mejores esfuerzos, condiciones y calzado.
- Centro de cardio con una tarjeta "Esta semana" (distancia, tiempo, salidas y meta) arriba, y secciones plegables para no hacer la pantalla larga.
- Mapa oscuro automático en tema oscuro (estilo Dark de OpenFreeMap).
- Colores: naranja de cardio para la actividad y la paleta para daltonismo para más rápido o más lento, siempre con su palabra.

## Orden propuesto

1. A1 gráfico de intensidad + A7 tabla de parciales + A2 ritmo sobre altitud.
2. A3 ruta coloreada por ritmo + C diseño del resumen.
3. A5 esfuerzo al terminar + B1 forma y fatiga.
4. B2 resumen por periodo + B5 metas y rachas + C centro de cardio.
5. B3 mismo recorrido + B4 más esfuerzos + B6 predicciones.
6. A4, A6 y A8.

Cada bloque: pruebas unitarias, prueba corta en emulador, commit y memoria. Sin migraciones para A1, A2, A3, A6, A7 y B (salen de los datos guardados); A5 usa el esfuerzo de la sesión que ya existe; B5 necesita guardar la meta (preferencia local o tabla nueva).

## Estado (2026-12-01)

Hecho todo el plan: A1 a A8, B1 a B6 y C. Cambio pedido por el autor durante la ejecución: intensidad y parciales como tabla de barras horizontales (Km, Ritmo, barra, Altitud) al estilo de Strava. Lectura de la forma relativa a la condición (+5 % descansado, -30 % fatiga alta): orientativa, PENDIENTE de revisión. Planes de 5 y 10 km: progresión genérica PENDIENTE de revisión.
