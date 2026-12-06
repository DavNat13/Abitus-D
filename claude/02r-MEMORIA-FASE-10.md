# 02r - Memoria de la Fase 10 (endurecimiento y distribución, versión 1.0)

Fase en `10d`. Empezada el 2026-12-06. Etiqueta `fase-10` y versión `v1.0.0`. Criterios: la app firmada se instala en un teléfono real y funciona contra el backend desplegado; 500 usuarios simultáneos sin errores en la prueba de carga; sin vulnerabilidades altas ni secretos en el repositorio; respaldo del servidor restaurado con éxito al menos una vez.

## Plan

| N | Tarea | Necesita al autor | Estado |
|---|---|---|---|
| 1 | Auditoría de dependencias (npm audit en backend y database, versiones de Gradle), búsqueda de secretos en todo el historial y aviso de lint PropertyEscape | No | Hecho |
| 2 | `tools/export-db` y restauración probada en local; tarea programada de GitHub Actions (respaldo diario y limpieza) | Secretos en GitHub | Hecho |
| 3 | Aviso de nueva versión (última versión publicada en GitHub) e informe de errores sin datos personales | No | Hecho |
| 4 | Prueba de carga con k6 en local (500 usuarios), ajustes de pool y límites | Instalar k6 (gratis) | Hecho en local |
| 5 | Despliegue: Neon São Paulo y Vercel Hobby, migraciones, variables de entorno, correo real | Crear cuentas y poner claves | Hecho (falta probar correo real y GitHub) |
| 6 | Medir límites reales de Vercel y Neon con el uso | Despliegue hecho | Pendiente |
| 7 | Keystore de release, APK firmado, suma SHA-256, prueba en teléfono real | Contraseña del keystore y teléfono | Pendiente |
| 8 | Accesibilidad, tiempo de arranque y batería medidos en el teléfono | Teléfono | Pendiente |
| 9 | `distribution/`: README de instalación, SECURITY, CHANGELOG, política, términos y créditos | No | Hecho (falta keystore y suma al publicar) |
| 10 | Pruebas pendientes de la Fase 9 en teléfono real (recordar correo, cambio y borrado real, compartir rutina, búsqueda, Acerca de, correos en Gmail, segundo dispositivo con datos cifrados) | Teléfono | Pendiente |
| 11 | Llaves de acceso (passkeys): solo si son gratuitas y estables (VERIFICAR) | Decisión | Pendiente |
| 12 | Verificación de desarrolladores (`12`): registrar `com.abitusd.app` en cuenta gratuita de distribución limitada | Decisión | Pendiente |

Orden: primero lo que no necesita al autor (1, 3, 9 y la parte local de 2 y 4); después despliegue, firma y teléfono.

## Registro

- 2026-12-06 | plan | Plan de la Fase 10 escrito | - | Tarea 1
- 2026-12-06 | auditoría | npm audit: 0 en producción; 2 de desarrollo (cross-spawn crítica, minimatch) corregidas. Búsqueda de secretos en todo el historial: ninguno. Lint: PropertyEscape ya no aparece; fullBackupContent=false explícito; Gradle 9.9.3, AGP 9.5.3, Compose BOM 2026.12.00 y biometric 1.4.0 verificados en Maven de Google | Compila, detekt, lint y pruebas en verde | -
- 2026-12-06 | respaldo servidor | tools/export-db.sh (pg_dump custom + gpg AES-256, s2k SHA512) y restore-db.sh. Workflow scheduled.yml diario: limpieza y correo pendiente (si existe la variable API_BASE_URL) y respaldo como artefacto de 14 días (si BACKUP_ENABLED). Artefactos cifrados porque el repo es público | Local: restauración idéntica (5 usuarios, 2749 series, 315 sesiones); contraseña errónea no restaura | Secretos en GitHub
- 2026-12-06 | versión y errores | UpdateChecker: última release de GitHub una vez al día, fila en Inicio y Acerca de que abre la página del APK. CrashLog: tipos y marcos de pila sin mensajes, versión y API; se comparte por correo desde Acerca de o se borra. Política es/en con GitHub. Guías INSTALACION, SEGURIDAD y CAMBIOS en distribution/ | Pruebas JVM de Versions y de que el informe no lleva mensajes | Cuentas Neon y Vercel, k6
- 2026-12-06 | despliegue | Neon São Paulo (Postgres 17): 26 migraciones y 238 ejercicios cargados por el autor con la cadena directa. Vercel Hobby en gru1: https://abitus-d-six.vercel.app. Lecciones: la detección automática de Fastify en Vercel falla con nuestro proyecto (pide importar fastify en la entrada, ejecuta .js como CommonJS y no incluye node_modules); se usa la función api/index.mjs sobre dist/ con vercel.json (framework null, outputDirectory public con robots.txt, rewrite de todo a /api). Release de Android apunta a esa URL. Claves de producción generadas por el autor con RandomNumberGenerator (Get-Random descartado por no ser criptográfico) | /ready con base arriba, /health, 401 sin sesión y en jobs sin secreto, 404, AUTH_EMAIL_DOMAIN con correo no Gmail, HSTS, CSP y nosniff presentes; latencia 0,35 a 1,2 s desde Chile | Secretos de GitHub y registro real
- 2026-12-06 | tareas en GitHub | Workflow scheduled en verde (maintenance y backup). El 401 venía de claves distintas entre Vercel y GitHub con caracteres colados al copiar; ahora el backend recorta las claves al leerlas y el workflow recorta JOBS_SECRET. Claves de producción regeneradas en hexadecimal (64 caracteres, sin + / =) tras quedar expuestas en el chat; diagnóstico con huella SHA-256 retirado | Clave nueva aceptada (200) y workflow en verde | Borrar respaldos viejos del 2026-12-06 hechos con la clave expuesta (pendiente de confirmación del autor); prueba de carga
- 2026-12-06 | carga | k6 2.4.0 en local (tools/load: create-users.mjs crea cuentas con el registro real leyendo el código en Mailpit; load.js inicia sesión de las 500 en setup y cada una hace perfil, pull y push con pausas de 1 a 3 s y su propia IP en X-Forwarded-For). Resultado con 500 usuarios: 0 % de errores (57504 comprobaciones, 58004 peticiones, 222 por segundo), p95 1,54 s y máximo 2,28 s en un solo proceso local compartiendo la máquina con k6 y Postgres. Ajuste: DB_POOL_MAX opcional (3 por defecto para Vercel; 20 en la prueba local). Lecciones: compartir cuentas entre usuarios virtuales dispara el límite de sync por cuenta (120/min) y tokens de más de 15 min caducan; el tope diario de correo (300) frena crear muchas cuentas en local. No se hace carga contra producción (plan gratuito). Cuentas de prueba borradas de la base local | 0 % errores; p95 sobre los 800 ms objetivo solo en local | Keystore y APK
