# 02q - Memoria de la Fase 9 (ajustes, cuenta y datos)

Fase en `10d`. Empezada el 2026-12-01. Etiqueta `fase-9`. Criterios: exportar y eliminar la cuenta sin dejar nada en la base; importar un CSV sin duplicados; correos bien en clientes principales; cambiar una unidad no altera datos.

Ya existía: idioma, tema claro, oscuro o del sistema, nombres en inglés, fórmula de 1RM, dispositivos con cierre remoto, cambio de contraseña, cierre de todas las sesiones, Créditos.

## Plan

| N | Tarea | Estado |
|---|---|---|
| 1 | Cuenta: exportar todos mis datos (JSON) y eliminar la cuenta con contraseña (backend, pruebas de que no queda nada, pantalla) | Hecho |
| 2 | Pantalla Ajustes: general (idioma, tema con negro puro, unidades de peso, distancia y natación, primer día de la semana), entrenamiento (fórmula de 1RM, pantalla encendida en la sesión), notificaciones por tipo con horario de silencio, privacidad (clima, Health Connect) y almacenamiento | Hecho; libras descartadas por el autor (el grupo usa kg) |
| 3 | Seguridad local: bloqueo opcional con huella o PIN del sistema, recordar correo y medidor de fortaleza de contraseña | Hecho |
| 4 | Datos locales: exportar CSV, JSON y GPX al teléfono; importar CSV sin duplicados; respaldo local cifrado | Pendiente |
| 5 | Papelera de 30 días para sesiones y rutinas; compartir e importar rutinas por archivo | Pendiente |
| 6 | Búsqueda global de ejercicios, rutinas, sesiones y notas | Pendiente |
| 7 | Correos finales es y en, Acerca de, legal final; verificación, memoria y etiqueta | Pendiente |

## Registro

- 2026-12-01 | plan | Plan de la Fase 9 escrito | - | Tarea 1
- 2026-12-01 | cuenta | GET /v1/me/export (todas las tablas del usuario, sin secretos ni installation_id) y DELETE /v1/me con contraseña (borra códigos por correo y el usuario en cascada) | Prueba: no queda ninguna fila con user_id; 82 pruebas en verde | Pantalla Android
- 2026-12-02 | gmail | El registro solo acepta gmail.com y googlemail.com (AUTH_EMAIL_DOMAIN, texto es/en en la app); los correos de prueba usan @gmail.com | 84 pruebas en verde | -
- 2026-12-02 | seguridad | Dos auditorías (backend y Android) y un ataque en vivo al backend local con dos cuentas. Corregido: toma de cuentas pendientes (código atado al hash pendiente), adivinar códigos en paralelo (reserva atómica del intento), trustProxy de un salto, comprobación de dueño antes de tocar tablas hijas de ejercicios, logs de error sin valores de la base, exportación completa de ejercicios propios, borrado de datos locales al entrar otra cuenta, archivos compartidos borrados al cerrar sesión, release sin Log, TLS obligatorio hacia la base en producción | Inyección SQL, acceso a otras cuentas, JWT, reuso de refresh, enumeración, cabeceras, CORS, tamaño de cuerpo, contaminación de prototipo y exposición de la base: SUPERADO. Sin puertas traseras: solo las rutas documentadas; las tareas internas piden un secreto de 32 o más caracteres comparado en tiempo constante | Plan de cifrado

## Notas de seguridad

- Los límites por IP confían en un salto de proxy: en Vercel el proxy sobrescribe X-Forwarded-For. Si el backend se ejecuta sin ese proxy, fijar la confianza a la IP del proxy. Los límites por correo y por usuario no dependen de la IP.
- Compensación conocida: 10 intentos fallidos por correo en 15 min bloquean temporalmente el inicio de sesión de ese correo.
- Restablecer la contraseña sin ningún dispositivo con la clave deja ilegibles los datos de salud anteriores (se avisa en la app).
- 2026-12-02 | cifrado local | Room con SQLCipher 4.21.0 (driver oficial para Room 3, BSD 3); clave aleatoria de 32 bytes envuelta por el Keystore; migración de instalaciones previas con sqlcipher_export sin perder filas | Emulador: archivo ilegible sin clave, Progreso igual que antes | -
- 2026-12-02 | extremo a extremo | Pulso y zonas (cardio), medidas corporales, peso, limitaciones y lesiones del perfil se cifran en el teléfono (AES-256-GCM, datos asociados tabla:id) y viajan en `sealed`; clave de datos envuelta con PBKDF2-HMAC-SHA256 600000 iteraciones (OWASP) y guardada en `user_health_keys` (migración 026) solo si el servidor valida la contraseña; filas antiguas reenviadas selladas | Servidor local: 6 actividades, 1 medida y 1 perfil sellados, 0 en claro; pruebas JVM y 90 de backend en verde | Cambio de contraseña en Ajustes debe llamar a HealthKeys.rewrap
- 2026-12-02 | cuenta | Perfil > Cuenta: exportar (descarga GET /v1/me/export, abre en el teléfono los datos de salud sellados con ExportOpener y comparte el JSON) y eliminar cuenta (hoja con contraseña; al confirmar borra los datos locales y cierra la sesión) | Emulador: exportación con 311 sesiones y salud legible, sin texto cifrado; contraseña errónea rechazada con mensaje propio. El borrado real lo cubren las pruebas del backend, no se ejecutó con la cuenta de prueba | Tarea 2
- 2026-12-02 | ajustes 2a | Nueva pantalla Ajustes (Perfil > Ajustes): General (idioma, tema, nombres en inglés, movidos desde Perfil), Cuenta y seguridad (cambiar contraseña que vuelve a envolver la clave de salud con la nueva; dispositivos activos con cierre remoto y cierre en todos) y Tus datos (exportar y eliminar). El backend ya tenía las rutas | Emulador: lista de dispositivos y contraseña actual errónea rechazada. El cambio real no se ejecutó para conservar la cuenta de prueba | 2b
- 2026-12-02 | ajustes 2b | Tema negro puro (fondo negro, superficies un tono arriba). Primer día de la semana (lunes, domingo o sábado) en WeekStart global: inicio, progreso, carga, cardio, mapa de calor y calendario mensual. Los programas y la plantilla semanal siguen numerados desde el lunes para no mover datos. Distancia km o mi en Ajustes (misma preferencia que cardio). La unidad de piscina sigue atada al largo de la piscina | Emulador: negro puro y domingo aplicados y revertidos | Libras
- 2026-12-02 | ajustes 2c | Entrenamiento: pantalla encendida en la sesión (apagada por defecto) y la tarjeta de análisis de Progreso (fórmula de 1RM y umbrales) reutilizada. Notificaciones: una fila por canal que abre su página del sistema (sonido, vibración, apagar) y horario de silencio que deja los recordatorios sin sonido (QuietHours, cruza la medianoche). Privacidad: clima automático y Health Connect. Almacenamiento: tamaño de la base cifrada y de la caché, con botón para vaciar la caché. El canal de cardio se crea al arrancar | Pruebas JVM de QuietHours; emulador: secciones visibles, silencio activado y desactivado, canal "Fin del descanso" abre la página del sistema | Libras: cada pantalla formatea kg por su cuenta (unas 25); pendiente de decidir
- 2026-12-02 | decisión | El autor descarta el peso en libras: el grupo usa kg. UnitConversion conserva las funciones por si se retoma | - | -
- 2026-12-02 | seguridad local | Bloqueo de la app con huella, rostro o bloqueo de pantalla del teléfono (androidx.biometric 1.1.0, BIOMETRIC_WEAK o DEVICE_CREDENTIAL): se activa solo tras confirmar con el teléfono, bloquea al abrir y tras 30 s fuera, se apaga al cerrar sesión y se abre solo si el teléfono ya no tiene bloqueo. MainActivity pasa a FragmentActivity. Recordar correo en el inicio de sesión (marcado por defecto; se borra al eliminar la cuenta). Medidor de fortaleza compartido en registro, restablecer y cambiar contraseña | Emulador con PIN temporal: activar, bloqueo al reiniciar, desbloqueo con PIN, desactivar; PIN retirado | Tarea 4
