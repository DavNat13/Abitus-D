# Registro de cambios

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el versionado [SemVer](https://semver.org/lang/es/). El detalle de la versión para el grupo está en [`distribution/CAMBIOS.md`](distribution/CAMBIOS.md).

## [Sin publicar]

### Cambiado

- La app consulta si hay versión nueva cada 3 horas en vez de una vez al día (irá en la 1.1.2).

### Corregido

- La tarea que envía el aviso de versión ahora falla a la vista y reintenta si no puede leer la publicación.

## [1.1.1] - 2026-12-15

### Cambiado

- Cardio: posición aproximada al instante, GPS buscando desde la pestaña, cuenta regresiva a elegir, sin letreros de señal y satélite solo en senderismo.
- Los minutos que corres sin parar se escriben a mano.

## [1.1.0] - 2026-12-14

### Añadido

- Modo gimnasio, carga sugerida, serie fallida, series cluster, negativas e isométricas.
- Objetivos con fecha, progresiones, planes de 1 km a maratón y plan de fuerza por equipo.
- Calculadoras de porcentajes, salto y nado; mapa satelital; correos rediseñados y aviso de versión.

### Añadido

- Video animado de la actividad de cardio con cifras en vivo (distancia, ritmo y tiempo), centradas en la parte inferior.
- Velocidad del video (lenta, normal y rápida) y vista previa en la hoja de compartir.
- Video visible en el detalle de cada actividad de cardio.
- Plantilla "Columna" para la imagen de la actividad.
- Imagen de la actividad en cuatro formatos y varias plantillas de mapa, con opción de fondo transparente.

### Cambiado

- La plantilla "Solo cifras" muestra las cifras apiladas en vertical.

## [1.0.0]

Primera versión para el grupo de amigos.

### Añadido

- Acceso con verificación por correo, recuperación de contraseña y sesiones por dispositivo.
- Biblioteca de ejercicios reales en español e inglés, con ejercicios propios.
- Rutinas, programas, calendario y plantillas.
- Registro de sesiones con descanso automático, discos, superseries y resumen con récords.
- Reloj con cronómetro, temporizador, intervalos, Tabata, EMOM, AMRAP y relojes especializados.
- Perfil del atleta, analítica de fuerza y volumen, hábitos, comparaciones y mapa corporal 2D.
- Running y cardio con GPS, parciales, ruta, clima, calzado y GPX; natación en piscina y aguas abiertas.
- Health Connect para pasos, frecuencia cardíaca y sesiones.
- Exportación a CSV, JSON y GPX, papelera de 30 días y eliminación de cuenta.

### Seguridad

- Base local cifrada con SQLCipher; tokens y datos de salud cifrados.
- Contraseñas con Argon2id; respaldo del sistema de Android desactivado.
