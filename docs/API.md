# API de Abitus-D

API REST en JSON con prefijo `/v1`. Todas las rutas protegidas exigen un token de acceso (`Authorization: Bearer <token>`); el token de acceso dura poco y se renueva con el token de refresco, que rota en cada uso.

Base de ejemplo en local: `http://localhost:3000`. En producción la base es HTTPS.

## Estado del servicio

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/health` | El proceso responde |
| GET | `/ready` | La base de datos responde |

## Cuenta y autenticación

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/v1/auth/register` | Crea la cuenta y envía el código de verificación |
| POST | `/v1/auth/verify-email` | Confirma el correo con el código |
| POST | `/v1/auth/resend-code` | Reenvía el código de verificación |
| POST | `/v1/auth/login` | Inicia sesión y devuelve tokens |
| POST | `/v1/auth/refresh` | Rota el token de refresco |
| POST | `/v1/auth/logout` | Cierra la sesión del dispositivo actual |
| POST | `/v1/auth/logout-all` | Cierra todas las sesiones |
| POST | `/v1/auth/password/forgot` | Envía el código de recuperación |
| POST | `/v1/auth/password/reset` | Cambia la contraseña con el código |
| POST | `/v1/auth/password/change` | Cambia la contraseña estando dentro |

## Perfil y datos de la cuenta

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/v1/me` | Perfil de la cuenta |
| DELETE | `/v1/me` | Elimina la cuenta y sus datos |
| GET | `/v1/me/export` | Exporta los datos del usuario |
| GET | `/v1/me/devices` | Lista los dispositivos con sesión activa |
| DELETE | `/v1/me/devices/:id` | Cierra la sesión de un dispositivo |
| POST | `/v1/me/consents` | Registra un consentimiento |
| GET | `/v1/me/health-key` | Consulta la clave de datos de salud cifrados |
| PUT | `/v1/me/health-key` | Guarda la clave de datos de salud cifrados |

## Sincronización y catálogo

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/v1/sync/push` | Sube los cambios locales |
| GET | `/v1/sync/pull` | Descarga los cambios desde una marca de tiempo |
| GET | `/v1/catalog` | Catálogo de ejercicios, con ETag para descargas incrementales |

## Tareas internas

Estas rutas no las usa la app. Las llama el flujo programado de mantenimiento con un secreto de servicio.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/internal/jobs/process-mail-outbox` | Envía los correos pendientes de la cola |
| POST | `/internal/jobs/cleanup` | Limpieza de datos caducados |

## Errores

Las respuestas de error usan `application/problem+json` (RFC 9457) con `status`, `code` y, en validación, `fields` (ruta de cada campo no válido). Nunca incluyen datos personales ni detalles internos.

```json
{
  "status": 400,
  "code": "VALIDATION_FAILED",
  "fields": ["/email"]
}
```

## Límites

- Límites de tasa en el inicio de sesión, el registro y los códigos para frenar ataques de adivinación.
- Las contraseñas se guardan con Argon2id; nunca se devuelven en respuestas.
