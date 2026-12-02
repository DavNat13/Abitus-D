# 02q - Memoria de la Fase 9 (ajustes, cuenta y datos)

Fase en `10d`. Empezada el 2026-12-01. Etiqueta `fase-9`. Criterios: exportar y eliminar la cuenta sin dejar nada en la base; importar un CSV sin duplicados; correos bien en clientes principales; cambiar una unidad no altera datos.

Ya existía: idioma, tema claro, oscuro o del sistema, nombres en inglés, fórmula de 1RM, dispositivos con cierre remoto, cambio de contraseña, cierre de todas las sesiones, Créditos.

## Plan

| N | Tarea | Estado |
|---|---|---|
| 1 | Cuenta: exportar todos mis datos (JSON) y eliminar la cuenta con contraseña (backend, pruebas de que no queda nada, pantalla) | Backend hecho; pantalla pendiente |
| 2 | Pantalla Ajustes: general (idioma, tema con negro puro, unidades de peso, distancia y natación, primer día de la semana), entrenamiento (fórmula de 1RM, pantalla encendida en la sesión), notificaciones por tipo con horario de silencio, privacidad (clima, Health Connect) y almacenamiento | Pendiente |
| 3 | Seguridad local: bloqueo opcional con huella o PIN del sistema, recordar correo y medidor de fortaleza de contraseña | Pendiente |
| 4 | Datos locales: exportar CSV, JSON y GPX al teléfono; importar CSV sin duplicados; respaldo local cifrado | Pendiente |
| 5 | Papelera de 30 días para sesiones y rutinas; compartir e importar rutinas por archivo | Pendiente |
| 6 | Búsqueda global de ejercicios, rutinas, sesiones y notas | Pendiente |
| 7 | Correos finales es y en, Acerca de, legal final; verificación, memoria y etiqueta | Pendiente |

## Registro

- 2026-12-01 | plan | Plan de la Fase 9 escrito | - | Tarea 1
- 2026-12-01 | cuenta | GET /v1/me/export (todas las tablas del usuario, sin secretos ni installation_id) y DELETE /v1/me con contraseña (borra códigos por correo y el usuario en cascada) | Prueba: no queda ninguna fila con user_id; 82 pruebas en verde | Pantalla Android
- 2026-12-02 | gmail | Registration accepts only gmail.com and googlemail.com (AUTH_EMAIL_DOMAIN, es/en text in the app); test emails now use @gmail.com | 84 tests green | -
- 2026-12-02 | security | Two audits (backend and Android) plus a live attack on the local backend with two accounts. Fixed: pending-registration takeover (code tied to the pending hash), parallel code guessing (atomic attempt reservation), trustProxy limited to one hop, exercise upsert with owner check before child tables, error logs without DB values, full export of own exercises, local data wiped when another account signs in, shared files removed on sign-out, release builds without Log, TLS required to the DB in production | SQL injection, IDOR, JWT, refresh reuse, enumeration, headers, CORS, body size, prototype pollution and DB exposure: PASS. No backdoors: only documented routes; internal jobs with a 32+ char secret compared in constant time | Encryption plan

## Security notes

- Per-IP limits trust one proxy hop: on Vercel the proxy overwrites X-Forwarded-For. If the backend ever runs without that proxy, pin trust to the proxy IP. Per-email and per-user limits do not depend on the IP.
- Known trade-off: 10 failed logins per email in 15 min temporarily block that email's login.
- Room is not encrypted yet (pending plan); backups are off and the app sandbox protects it.
