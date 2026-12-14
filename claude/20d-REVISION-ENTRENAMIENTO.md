# 20d - Hoja de revisión de entrenamiento (para un entrenador)

Fecha: 2026-12-14. El plan 1.1.0 decidió validar con guías publicadas y aviso, sin entrenador; esta hoja permite que uno lo revise después. Marcar cada fila con "bien" o con el cambio propuesto.

## Planes de carrera

| Regla de la app | Apoyo | Revisión |
|---|---|---|
| Ritmos sobre el ritmo de 5 km: suave 1,28x, larga 1,30x, sostenido 1,07x, intervalos 0,98x, caminata 11:00/km | Criterio propio | |
| Sin marca: 5 km a 5:15 (avanzado), 6:15 (intermedio) o 7:30/km | Criterio propio | |
| Tiempo de carrera con Riegel; sobre media maratón, exponente 1,08 | Riegel 1981; Vickers y Vertosick 2016 (el 1,08 es propio) | |
| Salida más larga (completar / mejorar), km: 1: 3/4; 2: 4/5; 3: 5/6; 5: 7/9; 6: 8/10; 7: 9/11; 8: 10/12; 10: 11/14; 12: 13/16; 15: 16/19; 18: 18/21; 21: 19/22; 42: 32/32 | Criterio propio | |
| Tope de tiempo de la larga: 90 min (hasta 10 km), 135, 150 y 180 (maratón) | Criterio propio | |
| La larga sube 10 % por semana, entre 0,75 y 1,5 km; semana al 75 % cada cuarta; plan suave sube 25 % menos | Criterio propio. Ver hallazgo 1 | |
| Salidas suaves: 55 % de la larga (1,5 a 10 km) | Seiler 2010: la mayoría a baja intensidad | |
| Máximo una salida intensa por semana, solo para mejorar | Seiler 2010 | |
| Intervalos: 400 m (hasta 3 km), 800 m (hasta 10 km) o 1 km; sostenido 35 % de la distancia, hasta 10 km | Criterio propio | |
| Reducción previa: ninguna hasta 10 km (salvo la semana de carrera), 60 % hasta 21 km, 65 y 50 % en maratón | Bosquet 2007 (orientativo) | |
| Desde 15 km: no se ofrece si la larga queda bajo el 50 % de la distancia; avisa bajo el 70 % | Criterio propio | |

## Fuerza

| Regla de la app | Apoyo | Revisión |
|---|---|---|
| Cuerpo completo (2 y 3 días), torso y pierna (4 y 5), empuje, tracción y pierna (6) | Cada grupo muscular al menos 2 veces por semana: ACSM 2026 (resumen de prensa); no verificado rutina por rutina | |
| Fuerza, básicos: 3 a 6 repeticiones (principiante 5 a 8), descanso 3 min | Cargas altas para fuerza: ACSM 2026 (cerca del 80 % del máximo) | |
| Hipertrofia, básicos: 6 a 10, descanso 2 min; accesorios 10 a 12, 1 min | Criterio propio | |
| Series: 3 (principiante) o 4 en básicos de fuerza e hipertrofia | ACSM 2026 cita 2 a 3 para fuerza; con 4 queda por encima | |
| Ejercicios por sesión según minutos: 4, 5, 6 o 7 | Criterio propio | |
| Ejercicios por patrón, en orden de preferencia: `StrengthSlots.kt` | Criterio propio | |

## Intentos y porcentajes

| Regla de la app | Apoyo | Revisión |
|---|---|---|
| Máximo estimado con Epley, de 1 a 10 repeticiones; redondeo a 2,5 kg | Fórmula publicada | |
| Intentos: 91, 96 y 102 % | Dentro de los rangos de Elitefts (88-93, 94-98, 99-102 o más); es guía de entrenadores, no estudio | |

## Hallazgos para decidir

1. Bajo 7,5 km de salida larga, el paso mínimo de 0,75 km supera el 10 % (de 2 a 2,75 km es 37 %). Una cohorte de unas 5200 personas (BJSM 2025) asoció más lesiones a una salida que supera en más de 10 % la más larga de los últimos 30 días. Propuesta: bajar el paso mínimo a 0,5 km en los planes suaves o en todos; alarga algunos planes.
2. Cambiar números de los planes ya publicados exige una versión nueva del generador (`p2`). Antes de publicar la 1.1.0 se puede ajustar `p1` sin ese costo.

## Fuentes consultadas el 2026-12-14

- https://acsm.org/resistance-training-guidelines-update-2026/
- https://blogs.bmj.com/bjsm/?p=11751
- https://www.elitefts.com/education/training/a-case-for-sanity-and-powerlifting-part-2/
- Las de los planes de carrera están en `20b-PLAN-RUNNING.md`.
