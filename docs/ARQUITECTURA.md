# Arquitectura de Abitus-D

Visión general de cómo se organizan la app Android, el backend y la base de datos. Las decisiones completas están en [`claude/`](../claude/00-INDICE.md).

## Vista general

```mermaid
flowchart LR
    subgraph Phone["Teléfono Android (offline-first)"]
        UI["Jetpack Compose<br/>Navigation 3"]
        VM["ViewModels<br/>Hilt"]
        DB[("Room + SQLCipher<br/>fuente de verdad")]
        SYNC["Motor de sincronización<br/>WorkManager"]
        TIMER["Timers<br/>servicio en primer plano"]
        GPS["GPS y Health Connect"]
        UI --> VM --> DB
        VM --> TIMER
        GPS --> VM
        SYNC <--> DB
    end
    subgraph Cloud["Nube (costo cero)"]
        API["API Fastify<br/>Vercel Hobby"]
        PG[("PostgreSQL<br/>Neon, São Paulo")]
        MAIL["SMTP<br/>correos de cuenta"]
        API --> PG
        API --> MAIL
    end
    SYNC -- "HTTPS, JSON" --> API
    CAT["Catálogo de ejercicios<br/>semillas es y en"] -. "descarga incremental (ETag)" .-> API
```

## Principio offline-first

La base local del teléfono manda. Registrar una serie nunca espera a la red: el cambio se guarda en Room y el motor de sincronización lo sube después.

```mermaid
sequenceDiagram
    actor U as Usuario
    participant A as App
    participant R as Room local
    participant S as Sincronización
    participant B as API
    U->>A: Registra una serie
    A->>R: Guarda el cambio (sin red)
    A-->>U: Confirmación inmediata
    S->>B: POST /v1/sync/push (cambios)
    B-->>S: Resultado y versiones
    S->>B: GET /v1/sync/pull (desde la última marca)
    B-->>S: Cambios de otros dispositivos
    S->>R: Aplica cambios y resuelve conflictos
```

## Estructura del repositorio

```text
Abitus-D/
├── android/        app Android (Kotlin, Jetpack Compose)
│   └── app/src/main/java/com/abitusd/app/
│       ├── core/       diseño, navegación, base de datos, red, sincronización, seguridad
│       └── feature/    una carpeta por pantalla o área (auth, cardio, train, progress...)
├── backend/        API (TypeScript, Fastify, Zod, Kysely)
│   └── src/modules/    auth, account, sync, catalog, jobs
├── database/       migraciones SQL, semillas del catálogo y scripts
├── distribution/   instalación, seguridad, cambios y créditos de terceros
├── legal/          política de privacidad y términos (es y en)
├── claude/         documentación de contexto del proyecto
├── docs/           documentación pública (funciones, API, arquitectura)
├── tools/          scripts de verificación, carga y respaldo
└── .github/        flujos de trabajo y plantillas
```

## Capas de la app Android

| Capa | Responsabilidad | Ejemplos |
|---|---|---|
| `core/designsystem` | Tokens, componentes y animaciones | `AppButton`, `AppIcons`, paleta de marca |
| `core/database` | Room con SQLCipher y migraciones | Entidades de sesiones, rutinas y cardio |
| `core/network` | Retrofit y DTO | Cliente de autenticación y sincronización |
| `core/sync` | Motor de push y pull, conflictos | WorkManager y cola de cambios |
| `core/security` | Bloqueo, claves y almacenamiento cifrado | Keystore, huella |
| `core/timer` | Motor de timers por marcas de reloj | Servicio en primer plano |
| `feature/*` | Pantallas, estados y dominio de cada área | `cardio/domain`, `progress/ui` |

## Flujo del backend

```mermaid
flowchart TD
    REQ["Petición HTTPS"] --> VAL["Validación con Zod"]
    VAL --> AUTH{"Token de acceso válido?"}
    AUTH -- no --> E401["401"]
    AUTH -- sí --> MOD["Módulo: auth, account, sync o catalog"]
    MOD --> SQL["Consultas parametrizadas (Kysely)"]
    SQL --> PG[("PostgreSQL")]
    MOD --> OUT["Respuesta tipada"]
```

## Calidad y verificación

- Máximo 150 líneas por archivo; se divide por responsabilidad.
- Sin emojis en la interfaz, correos ni textos.
- Ningún texto visible escrito directamente en el código: todo en recursos localizables.
- Valores en unidades del sistema internacional en la base de datos; la conversión ocurre en la interfaz.
- Pruebas unitarias, Detekt y ktlint en Android; ESLint, Prettier y pruebas en el backend.

Más detalle: [API](API.md) y [funciones](../README.md#funciones).
