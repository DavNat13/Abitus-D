# 02p - Memoria de la Fase 7b (natación y Health Connect)

Fase en `10d`; diseño de Health Connect en `09c`. Empezada el 2026-12-01 a pedido del autor. Etiqueta `fase-7b`.

## Plan

| N | Tarea | Estado |
|---|---|---|
| 1 | Natación en piscina: largo de piscina (25 m, 50 m, yardas o propio), contador de largos con botón grande, tiempo por largo, estilo y material; ritmo por 100 m o 100 yardas; migración 024 (`swim_laps` JSON, `pool_length_m`, `equipment`) y Room | Hecha |
| 2 | Series de natación guardadas (por ejemplo 8 x 100 con salida cada 2 min) con el motor de entrenamientos | Hecha |
| 3 | Aguas abiertas con GPS (como carrera, ritmo por 100 m; distancia recta contra recorrida) | Parcial: GPS hecho; ritmo por 100 m y distancia recta frente a recorrida PENDIENTES |
| 4 | Health Connect: disponibilidad, permisos con justificación, pantalla de privacidad; sin Health Connect todo sigue funcionando | Hecha |
| 5 | Lectura: frecuencia cardíaca media y máxima de cada actividad, zonas de frecuencia, pasos diarios, sueño y frecuencia en reposo | Hecha |
| 6 | Perfil: frecuencia máxima y en reposo medidas o estimadas (fórmula con fuente y margen) | Hecha |
| 7 | Verificación, memoria, legal y etiqueta | Hecha |

## Reglas

- Swolf y brazadas solo si vienen de un reloj (09c); no se estiman.
- Metros o yardas respetados en todas las vistas; la base guarda metros.
- Datos de salud: solo resúmenes, consentimiento explícito, desactivable, nunca a terceros.

## Registro

- 2026-12-01 | plan | Plan de la 7b escrito | - | Tarea 1
- 2026-12-01 | natación | Piscina con largos por toque, estilos, material, yardas, series con salida (8x100 c/2:00, 4x200 c/4:00, 10x50 c/1:00), resumen con tabla de largos (migración 024, Room 19); aguas abiertas con GPS | Emulador: 3 largos, 75 m, 0:27 /100 m | -
- 2026-12-01 | health connect | connect-client 1.1.0, permisos de lectura (pulso, pasos, sueño, reposo), actividad de justificación y alias de Android 14, consulta del paquete; importar pulso de cada actividad con 5 zonas por % de la máxima (migración 025, Room 20); máxima medida o estimada con Tanaka 2001 (+-10); tarjeta diaria de pasos, sueño y reposo; política de privacidad | Android en verde; emulador sin Health Connect muestra instalar sin errores. PENDIENTE: probar la importación en un teléfono con Health Connect y un reloj; límites de zonas PENDIENTES de revisión | Cierre
