# 19d - Prompt y plan de la Fase 7

## Prompt para el chat nuevo
Lee `CLAUDE.md`, `claude/02-MEMORIA.md`, `02b`, `03`, `12` y este archivo, y ejecuta el plan aprobado de abajo empezando por la Fase 7, paso 1. Trabaja una tarea a la vez, verifica, haz commit y push de cada una y no empieces la 7c sin cerrar la 7. Responde en español y con mensajes breves.

## Entorno local
- Gradle: `JAVA_HOME` de JDK 22 y `--no-daemon --max-workers=1 -Dorg.gradle.jvmargs=-Xmx2g` (poca memoria).
- Backend: `docker compose start postgres mailpit`; en `backend`, `npm run dev` con `SMTP_HOST=127.0.0.1 SMTP_PORT=1025 SMTP_SECURE=false` y `SMTP_USER` y `SMTP_PASSWORD` vacíos. Pruebas: `npm test -- --maxWorkers=1`.
- Emulador `abitusd_api29`. La cuenta de prueba está en `.env` (no mostrarla ni cargar `.env` con `source`).

## Plan aprobado (2026-12-01)

### Contexto
Las fases 6 y 6b están cerradas. Sigue la Fase 7 (`claude/10d-FASES-DE-TRABAJO-4.md`, diseño en `09c`, ideas con "7" en `11c`, `11d`, `11f`). Decisiones del autor (2026-12-01):
- Se entrega en dos partes: **7** (núcleo) y **7c** (rendimiento y deportes). Orden: 7, 7c y luego 7b (natación y Health Connect, fuera de este plan).
- La prueba con pantalla apagada será de **5 minutos simulados en el emulador** (el documento pide 30). Se anota como verificación pendiente en teléfono real.

### Fase 7: núcleo (etiqueta `fase-7`)
1. **Documentos:** anotar la división y el criterio ajustado en `10d`, `02-MEMORIA.md` y una memoria nueva `02n`; columna Fase de los bancos con 7 o 7c.
2. **Base y backend:** migración `019` con `cardio_tracks` (`08b`) más parciales, mejores esfuerzos y condiciones de la sesión (temperatura, humedad, altitud); sincronización y pruebas en `backend/src/modules/sync/` siguiendo `progress-tables.ts`.
3. **Room 10 a 11:** entidad de ruta y tabla local de puntos crudos (no se sincroniza); adaptador como en `core/sync/ProgressSyncAdapters.kt`; limpiar al cerrar sesión.
4. **Dominio con pruebas:** filtro de precisión y saltos, distancia, tiempo en movimiento, ritmo suavizado, pausa automática, parciales por km o milla, desnivel, Douglas-Peucker, polilínea y mejores esfuerzos (1, 5, 10 km, media). Se calculan al terminar porque los puntos crudos se borran.
5. **GPS:** FusedLocationProvider con respaldo `LocationManager`; servicio en primer plano de tipo ubicación (patrón de `feature/clock/data/ClockService.kt`); pantalla explicativa antes del permiso y alternativa manual si se rechaza; recuperación si muere el proceso; modo ahorro. Verificar en documentación oficial versión de la librería, permisos y si hace falta ubicación en segundo plano.
6. **Pantallas** (estilo aprobado, `feature/cardio/`): iniciar desde Entrenar, métricas en vivo, resumen, ruta dibujada en Canvas sin mapa base, historial.
7. **Voz de ritmo** (reutilizar `ClockVoice.kt`) y **actividades manuales:** actividad libre, partidos y competencias, caminata, ciclismo y remo en registro manual.
8. **Privacidad:** la ruta es dato sensible; actualizar `legal/`, y revisar que no se registren coordenadas en logs.

### Fase 7c: rendimiento y deportes (etiqueta `fase-7c`)
- Récords de running y consistencia de ritmo (con lo guardado en 7).
- Calzado con kilómetros (tabla nueva, migración `022`; la 020 y la 021 las usaron el perfil y el clima de la Fase 7).
- Zonas de ritmo, predictor de tiempos, pruebas de Cooper y 5 km (fórmulas citadas con su fuente).
- Intervalos y fartlek (reutilizar el motor `feature/clock/domain/ClockEngine.kt`), plan de 5 o 10 km.
- Podómetro y cadencia, métricas propias de ciclismo y remo, brick, ritmo ajustado por pendiente.
- Exportar y compartir GPX. La polilínea no guarda hora por punto; el perfil de la Fase 7 guarda tiempo y altitud cada 100 m, útil para estimar tiempos del GPX. Se decide al empezar 7c.

### Reutilización
- Unidades y ritmo: `core/i18n/UnitConversion.kt` (km, millas).
- `sets.distanceM` y `durationS` ya existen; ejercicios en `database/seeds/exercises/` (running, cycling, rowing).
- Componentes del sistema de diseño (StatTile, GroupList, hojas inferiores).

### Reglas
Textos es y en, sin emojis, tokens, máximo 150 líneas por archivo, sin servicios de pago ni mapas de terceros. Play Services Location es la única dependencia nueva prevista (ya listada en `06`). Los pendientes parciales de 6b no entran.

### Verificación
- Por tarea: detekt, ktlintCheck, testDebugUnitTest, lintDebug, assembleDebug; `npm test` del backend; `check-file-length` y `check-no-emoji`; commit y push.
- Emulador: ruta simulada de 5 minutos con `adb emu geo fix` y pantalla apagada; comparar puntos y distancia con la ruta enviada.
- Ruta guardada: medir bytes y comprobar que la reconstrucción queda dentro de la tolerancia de simplificación.
- Cambiar km a millas sin alterar datos guardados; sincronización hasta PostgreSQL; permiso rechazado sin errores.
