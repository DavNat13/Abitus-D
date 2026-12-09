# 02 - Memoria del proyecto

Archivo vivo. Claude Code lo lee al iniciar cada sesión y lo actualiza al terminar cualquier tarea relevante. Mantén las entradas cortas, fechadas y con el motivo.

## Estado actual

- Fecha de creación de la documentación: 2026-11-22.
- Fase actual: Fases 7, 7c, 7b, 8, 9 y 10 cerradas (la 10 el 2026-12-07, detalle en 02r). Siguiente: versión 1.1, que incluirá passkeys (decidido el 2026-12-07).
- Repositorio remoto: https://github.com/DavNat13/Abitus-D (público). Versionado: un commit convencional por tarea verificada, push tras cada tarea y etiqueta `fase-N` al cerrar cada fase. Al ser público, revisar secretos antes de cada push.
- Código: autenticación completa (backend, base de datos y app Android); detalle y decisiones de la Fase 1 en `02d-MEMORIA-FASE-1.md`. Verificaciones externas en `02c-MEMORIA-VERIFICACIONES.md`.
- Siguiente paso: registrar `com.abitusd.app` en la cuenta de distribución limitada (tarea 12 en `02r`), a cargo del autor. Pendientes parciales de 6b anotados en `02m` y en los bancos 11b, 11d y 11f.

Fase 0: tareas 1 a 7 hechas y verificadas (estructura, verificaciones, scripts, backend, database, Docker, Android en emulador API 29); tarea 8 (despliegue en Vercel) diferida al final. Detalle en el historial de Git.

Fase 1: tareas 1 a 9 hechas y verificadas (etiqueta `fase-1`); detalle en `02d-MEMORIA-FASE-1.md`.

Fase 2: tareas 1 a 9 hechas y verificadas (etiqueta `fase-2`); detalle en `02e-MEMORIA-FASE-2.md`.

Fase 3: tareas 1 a 6 hechas (etiqueta `fase-3`); plan y detalle en `02f-MEMORIA-FASE-3.md`.

Nota: la ronda 2 de decisiones (nombre Abitus-D, hosting sin tarjeta, correo, edad, unidades) está en `02b-MEMORIA-DECISIONES-2.md` y prevalece sobre lo que aquí contradiga.

## Decisiones tomadas

| Fecha | Decisión | Motivo |
|---|---|---|
| 2026-12-01 | Fase 8 cerrada con el mapa 2D (MuscleMap); sin cuerpo 3D por ahora. Opciones estudiadas: BodyParts3D (CC BY 4.0, OBJ de 62 MB, cláusula de contacto con el licenciante) y Z-Anatomy (CC BY-SA 4.0, Blender) | Decisión del autor; criterio de la Fase 8 en `10d` |
| 2026-12-01 | Mapa MapLibre + OpenFreeMap (aprobado, se queda por ahora; con zoom y agrandar) y clima Open-Meteo con ubicación redondeada, desactivable; rediseño de cardio con tokens `cardio` (`05f`) | Pedido del autor; Google Maps exige tarjeta (`06b`, `02n`) |
| 2026-12-01 | Fase 7 en dos partes (7 núcleo y 7c rendimiento); prueba con pantalla apagada de 5 min simulados en emulador, 30 min en teléfono real pendiente | Decisión del autor (`19d`, `02n`) |
| 2026-11-25 | Salud: pregunta propia sí/no, aviso profesional y enlace al PAR-Q+ oficial si responde sí; paso omitible y lista de molestias o lesiones | Decisión del autor; no integrar ni adaptar PAR-Q+ |
| 2026-11-29 | Rediseño global de la app (`19c`) antes de seguir con 6 y 6b: evolución del estilo aprobado, solo capa de presentación | Decisión del autor, para que las pantallas nuevas nazcan con el diseño final |
| 2026-11-29 | Mapa 2D con `Jsplice/MuscleMap` (MIT): cuerpo realista en gris con músculos encima, hombre o mujer según el sexo del perfil; sustituye a body-muscles, muscle-graph y Wikimedia, rechazados por el autor | El autor rechazó los estilos por facetas, robotizado y poco realista; aprobó MuscleMap con frente y espalda de ambos sexos |
| 2026-11-26 | (Sustituida el 2026-11-29) Mapa 2D con `vulovix/body-muscles` (Apache-2.0, LICENSE y NOTICE incluidos), no dibujo propio; 3D de Fase 8 con écorché de muscleBurn (CC BY-SA) | Decisión más reciente del autor: sustituye muscle-svg, que no publica el arte; detalle en `02k` y `18b` |
| 2026-11-24 | Uso personal: sin modo entrenador con alumnos; onboarding y perfil del atleta al inicio de la Fase 5 | Pedido del autor; las ideas de preparador se aplican al propio atleta (banco 11f) |
| 2026-11-22 | Android nativo (Kotlin, Jetpack Compose) como producto principal | Timers en segundo plano, GPS, Health Connect y calidad de interfaz |
| 2026-11-22 | Versión mínima de Android 10 (API 29) | Decisión del autor |
| 2026-11-22 | Offline-first con Room y sincronización incremental | Uso en gimnasio con mala señal; varios dispositivos |
| 2026-11-22 | Backend monolítico modular en TypeScript con Fastify | Simplicidad, buen ecosistema de validación y plantillas de correo |
| 2026-11-22 | PostgreSQL como base de datos | Relacional, índices y consultas analíticas |
| 2026-11-22 | Hosting: Vercel Hobby con base de datos en Neon (São Paulo). Reemplaza a Cloud Run | Sin tarjeta; ver `14-INFRAESTRUCTURA.md` |
| 2026-11-22 | Correos por SMTP configurable (Nodemailer) con Gmail y app.abitus.d@gmail.com | Sin dominio ni tarjeta; Brevo diferido |
| 2026-11-22 | Backend portable: contenedor Docker y PostgreSQL estándar | Poder migrar de proveedor sin reescribir |
| 2026-11-22 | Solo Android. Sin iPhone, sin PWA | Decisión del autor; foco en calidad nativa |
| 2026-11-22 | Cuerpo 3D: primero mapa corporal 2D como base y respaldo; luego 3D con Three.js en WebView | Riesgo de conseguir un modelo con músculos separados y licencia adecuada |
| 2026-11-22 | Estimación de 1RM por defecto: Epley, configurable (Brzycki) | Fórmulas estándar |
| 2026-11-22 | Paleta de marca del autor: #101632, #001667, #0135A8, #547F43, #F7F4FF. Fondo blanco, tema claro por defecto, tema oscuro opcional derivado | Decisión del autor; contrastes calculados (green sobre lavender no pasa AA para texto: se usa greenText #456B35). Error y warning se añaden por necesidad semántica |
| 2026-11-22 | Tipografía: Roboto (400, 500, 700), incluida en la app | Nativa de Android, legible y sobria; elegida por el autor |
| 2026-11-22 | Estilo visual: tarjetas modernas con borde fino y sombras tintadas con ink, botones con estados, animaciones breves que respetan la configuración de accesibilidad | Decisión del autor; detalle en `05c` |
| 2026-11-22 | Máximo 150 líneas por archivo (código y documentación); dividir por responsabilidad, sin duplicar | Decisión del autor; facilita que Claude Code no se pierda y mantiene el código legible |
| 2026-11-22 | Analítica calculada en el dispositivo con consultas sobre Room | Funciona sin conexión y es rápida; el servidor replica las consultas para la futura PWA |
| 2026-11-22 | Gestor de paquetes: npm (incluido con Node), un proyecto por capa | Sin herramientas extra; Vercel lo detecta sin configuración |
| 2026-11-22 | Node 22.x en local y Vercel; subir a 24 LTS antes de la Fase 10 | Es el instalado; 22 termina soporte en abril de 2027 |
| 2026-11-22 | Vercel con Fastify sin configuración (`src/server.ts` con `listen`); sin adaptador en `src/adapters/vercel` | Lo indica la guía oficial; el mismo archivo sirve en local y en Docker. Ajusta `14` |
| 2026-11-22 | Migraciones con script propio `database/scripts/migrate.mjs` (orden, transacción, checksum, candado) | Requisitos mínimos; evita una dependencia más |
| 2026-11-22 | TypeScript 6.0 y no 7.0 | typescript-eslint 8.73 no soporta 7.0 |
| 2026-11-22 | Detekt 2.0.0-alpha.6 (herramienta, no va en el APK) | La estable 1.23.8 no soporta Kotlin 2.4 ni AGP 9; cambiar a 2.0 estable al salir |
| 2026-11-22 | PostgreSQL 17 en local | Igualar con Neon al crear el proyecto |
| 2026-11-22 | Autorización del autor: al cerrar una fase con todo en verde se pasa a la siguiente sin pedir aprobación. Claude configura el `.env` local; `SMTP_USER` y `SMTP_PASSWORD` (contraseña de aplicación de Gmail) los completa el autor a mano | Avance continuo; las credenciales de Gmail no pasan por el chat |
| 2026-11-22 | `.env` local apunta a Gmail SMTP (smtp.gmail.com, puerto 465, SSL); Mailpit queda comentado como alternativa | Probar el envío real cuando el autor ponga la contraseña |
| 2026-11-22 | Copia de seguridad del sistema desactivada (`allowBackup=false`, reglas de extracción excluyen todo) | Tokens y datos de salud no salen del dispositivo; el respaldo es la sincronización y la exportación |
| 2026-12-07 | Inicio: al volver tras 60 s fuera de la app se muestra Inicio; una ausencia más corta conserva la pantalla. Al salir desde Inicio se pide confirmación (las pestañas vuelven a Inicio antes) | Pedido del autor; el umbral evita perder la pantalla al volver de la hoja de compartir o Health Connect. Ajustable en `HomeReturn.AWAY_MS`. El clima de Inicio usa el interruptor de clima de cardio |

## Decisiones descartadas y por qué

| Opción | Motivo del descarte |
|---|---|
| Usar la app sin cuenta y crearla después | No le gusta al autor (2026-11-24); la cuenta sigue siendo obligatoria desde el registro |
| Ficha de emergencia en el cardio | Riesgo de bromas o mal uso que perjudique al proyecto (decisión del autor, 2026-11-24) |
| Render (plan gratuito) | Se apaga tras 15 minutos sin tráfico y tarda hasta un minuto en reactivarse |
| Oracle Cloud Always Free | El autor lo rechazó; además redujo sus límites sin aviso en 2026 |
| Supabase (plan gratuito) | Se pausa tras una semana de inactividad; 500 MB; sin respaldos automáticos |
| Fly.io | Ya no tiene plan gratuito para usuarios nuevos |
| Resend como proveedor inicial | Tope de 100 correos por día en plan gratuito |
| Servidor SMTP propio | Puerto 25 bloqueado en la nube, IPs sin reputación y mala entrega; ver `15-CORREOS.md` |
| App única multiplataforma (Flutter, Capacitor, React Native) | Se prioriza calidad nativa en Android |

## Hechos verificados (2026-11-22)

Estos datos cambian. Antes de depender de ellos, VERIFICAR otra vez en la fuente.

- 2026-11-25: PAR-Q+ exige autorización escrita para integrarlo o adaptarlo; https://eparmedx.com/about/terms-and-conditions. Página oficial de formularios: https://eparmedx.com/print-versions-of-par-q/.
- Oracle redujo los límites de las instancias Ampere A1 en cuentas gratuitas a 2 OCPU y 12 GB (InfoQ, julio 2026).
- Render gratuito: se apaga a los 15 minutos sin tráfico; reactivación de hasta un minuto; sistema de archivos efímero (docs de Render).
- Supabase gratuito: 500 MB por proyecto, proyectos se pausan tras una semana de inactividad, 50.000 usuarios activos mensuales (supabase.com/pricing).
- Neon gratuito: 100 proyectos, 1 GB de almacenamiento y 100 horas de cómputo por proyecto al mes, el cómputo se apaga a los 5 minutos de inactividad (neon.com/faqs/free-plan-limits-and-quotas).
- Cloud Run: descartado por exigir cuenta de facturación con tarjeta.
- Resend gratuito: 100 correos por día y 3.000 al mes, un dominio (resend.com/pricing).
- Brevo gratuito: 300 correos por día, sin tarjeta, pero requiere autenticar un dominio; diferido.
- Health Connect Jetpack: versión estable 1.1.0; hay 1.2.0 en alfa (developer.android.com/jetpack/androidx/releases/health-connect).
- 2026-12-07: Open-Meteo (open-meteo.com/en/docs y /en/docs/air-quality-api). En `current` están apparent_temperature, precipitation, wind_gusts_10m y weather_code; precipitation_probability y uv_index van en `hourly` (la documentación no las excluye de `current`, pero la lista no las incluye). Calidad del aire: air-quality-api.open-meteo.com, variable european_aqi; la atribución exige citar CAMS y Open-Meteo.

Verificaciones de la Fase 0 (Android fuera de Play, Vercel, Neon, Gmail y versiones): ver `02c-MEMORIA-VERIFICACIONES.md`; prevalecen sobre esta lista.

## Riesgos abiertos

1. Cambios en los límites gratuitos de Vercel o Neon. Mitigación: código portable y PostgreSQL estándar.
2. Correos de Gmail en spam o cuenta bloqueada por envío masivo. Mitigación: cola con topes y aviso a los amigos.
3. Modelo 3D con músculos separados y licencia adecuada. Mitigación: mapa 2D primero.
4. Tope de 1 GB en Neon gratuito. Mitigación: rutas GPS simplificadas y codificadas; derivados en caché mínimos.
5. Verificación de desarrolladores de Android: llega a todos los países durante 2027. Mitigación: cuenta gratuita de distribución limitada (50 dispositivos) antes de la Fase 10.
6. Detekt en alfa. Mitigación: solo afecta al análisis; pasar a 2.0 estable cuando salga.
7. Correos dentro de la solicitud alargan registro y login con dispositivo nuevo si el SMTP es lento. Mitigación: tiempo máximo de 8 s y cola; medir con Gmail real.
8. El relleno de 1,5 s contra enumeración no cubre un SMTP más lento que eso. Mitigación: medir con Gmail y ajustar en la Fase 10.

## Registro de progreso

Formato de cada entrada: `AAAA-MM-DD | área | qué se hizo | resultado de la verificación | siguiente paso`.

- 2026-11-29 | diseño | Rediseño 19c completo (todas las pantallas, incluidas acceso y sesión activa), selectores en hoja inferior, días del programa con nombre propio, cierre de sesión que ya no se cancela; cuenta de prueba local en `.env` (DEV_TEST_ACCOUNT_*, backend local con Mailpit) | Android completo, contraste y scripts en verde; antes y después por grupo | Retomar 19b
- 2026-12-01 | natación y salud | Fase 7b cerrada: piscina, series, aguas abiertas, Health Connect con zonas, sueño, pasos y reposo (`02p`) | Android en verde, emulador | Fase 8
- 2026-12-01 | cardio | Plan pro `11g` hecho (análisis tipo Strava gratis: intensidad, forma y fatiga, mapa por ritmo, progreso, mismo recorrido, imagen) | Android en verde, emulador | Fase 7b
- 2026-12-01 | cardio | Fase 7c cerrada: récords, mapa por estilos, pruebas, Riegel, GPX, calzado, entrenamientos y planes, cadencia, pendiente, remo y brick; distancia con desvío 0,0 % (`02o`) | Android y backend en verde | Fase 7b
- 2026-12-01 | cardio | Fase 7 cerrada: GPS con servicio de ubicación, pantallas, mapa, clima, gráficos, voz y registro manual (`02n`) | Backend 77, Android y scripts en verde; 5 min con pantalla apagada (-3,4 % de distancia, pendiente teléfono real) | Fase 7c
- 2026-12-01 | documentación | Fase 7 dividida en 7 y 7c en `10d`, bancos y `02n` | Scripts en verde | Migración 019
- 2026-11-30 | progreso | Fase 6b cerrada: Actividad (búsqueda, etiquetas, calendario anual, horario), carga interna, cumplimiento, evaluaciones, volumen por patrón, densidad y eficiencia (`02m`) | Android completo, búsqueda 45-113 ms, scripts en verde | Fase 7
- 2026-11-30 | progreso | Fase 6 cerrada: historial con calendario, nivel y récords en Perfil, récords de peso corporal, paleta para daltonismo, celebración de récord, hojas de ayuda; criterios medidos con 2 años de datos (`02m`) | Android completo, contraste y scripts en verde | Fase 6b
- 2026-11-26 | progreso | Importación body-muscles Apache-2.0, atribución y licencia en Créditos; rediseño inicial de mapa y tarjetas | Backend 69/69 y Android completo en verde ejecutados con menos concurrencia; scripts OK | Capturas pendientes por caídas del emulador; cobertura 20/21 (sin romboides), detalle en `02k`; fases sin cerrar
- 2026-11-22 | documentación | Creada la carpeta `claude/` y el archivo `CLAUDE.md` | Sin código aún | Cerrar decisiones pendientes y arrancar Fase 0
- 2026-11-22 | entorno | SDK de Android por línea de comandos (licencias aceptadas con autorización del autor), AVD `abitusd_api29` | Paquetes instalados | -
- 2026-11-22 | tools | check-no-emoji y check-file-length | Probados con casos positivos y negativos; pasan | -
- 2026-11-22 | backend y database | Fastify `/health` y `/ready`, migrador y 001 | tsc, ESLint, Prettier, 4 pruebas en verde; `/health` y `/ready` 200 contra PostgreSQL en Docker; imagen Docker responde `/health` | Desplegar en Vercel
- 2026-11-22 | android | Proyecto vacío AGP 9.5.1, Compose, Room 3, Navigation 3 | assembleDebug, prueba unitaria, Detekt y ktlint en verde; instalada y abierta en emulador Android 10 (API 29) | Fase 1 tras aprobación
- 2026-11-22 | database | Migraciones 002 a 006 de identidad y seguridad | Aplicadas sobre base limpia en cada corrida de pruebas | -
- 2026-11-22 | backend | Auth, sesiones, cuenta, correo, límites, trabajos programados | 41 pruebas en verde contra PostgreSQL; ESLint, Prettier, tsc; npm audit sin vulnerabilidades; correo real a Mailpit | -
- 2026-11-22 | android | Sistema de diseño, sesión cifrada, pantallas de acceso, barra inferior, política | 13 pruebas unitarias, Detekt y ktlint en verde; recorrido real en emulador API 29 (registro, código, verificación, reinicio con sesión, cierre, login, aviso de dispositivo nuevo) | Fase 2 tras aprobación
- 2026-11-22 | planificación | Fase 3 completa (backend, Room v3, pestaña Entrenar, perfiles de equipo) | 56 pruebas de backend y pruebas unitarias Android en verde; Detekt, ktlint, longitudes y emojis OK; en emulador sin red: plantilla, programa activado, reprogramación; al volver la red el servidor tiene 3 rutinas, 12 ejercicios, 1 programa, 12 días y 12 programados | Fase 4
- 2026-11-22 | diseño | tools/check-contrast sobre los tokens | 32 pares AA en ambos temas tras ajustar inputBorder oscuro a #777A8C | -
- 2026-11-23 | acceso | Bienvenida, registro, verificación, login y recuperación en tarjetas con icono (iniciado con Codex, cerrado por Claude) | Detekt, ktlint, pruebas unitarias y APK en verde; scripts OK | Inicio y Perfil
- 2026-11-23 | diseño | Inicio, Perfil, selector de tema y auditoría final de la Fase 3b | Detekt, ktlint, pruebas, APK, contraste, longitudes y emojis OK; texto al 200 % y tema oscuro revisados en emulador | Fase 4 con aprobación
- 2026-11-24 | registro | Fase 4 completa: sesiones con sincronización, sesión activa, descanso por alarma exacta, resumen, historial, descanso activo, sesión perdida, herramientas | 59 pruebas de servidor y pruebas Android en verde; confirmar serie 3 a 15 ms; sesión sin conexión llega sin duplicados; descanso suena con pantalla apagada | Fase 4b
- 2026-11-24 | planificación | Fase 4b completa: bloques y fases, progresión automática, descarga sugerida, semana de prueba, modo viaje, sustituciones por bloque, disponibilidad semanal, hora con recordatorio, plantillas de semana y objetivos por músculo | 61 pruebas de servidor y pruebas Android en verde; criterios medidos en emulador | Fase 5
- 2026-11-24 | documentación | Fases 5 a 13 alineadas con los bancos de ideas: columna Fase en 11b a 11e, subfases 5b, 6b, 7b y 11b, reglas comunes de diseño en 10, ideas nuevas y ejercicios favoritos (pedido del autor) en la Fase 5 | check-file-length y check-no-emoji en verde | Fase 5
- 2026-11-24 | documentación | Ronda 2 de ideas en 11f: glosario, estado de sincronización y calculadora de discos gráfica (5 y 5b), cumplimiento del plan (6b), condiciones de sesión (7), búsqueda global (9), pausas activas y cafeína (12); ficha de emergencia descartada | check-file-length y check-no-emoji en verde | Fase 5
- 2026-11-25 | herramientas | AGENTS.md al día (fases 10 a 10f, bancos 11b a 11f, acuerdos del autor) y opencode.json que carga CLAUDE.md, 02, 02b, 03 y 12 para trabajar con opencode | check-file-length y check-no-emoji en verde | Fase 5
- 2026-11-24 | documentación | Banco 11f (onboarding, perfil, acceso, ajustes, diseño y criterio deportivo) repartido en las fases 5 a 12 | check-file-length y check-no-emoji en verde | Fase 5
- 2026-11-25 | planificación | Orden de 5 y 5b registrado; sin implementación ni criterios medidos | Backend 61 pruebas, Android y scripts OK; SDK reparado | Comenzar onboarding
- 2026-11-25 | onboarding | Onboarding de cinco pasos, perfil del atleta editable, Room 6 y migración 015 con sincronización, paso de salud con enlace oficial y sugerencia de plantilla (trabajo de opencode, estilo corregido por Claude) | Backend 65 pruebas; Android detekt, ktlint, pruebas y APK en verde; recorrido completo en emulador pendiente | Probar onboarding en emulador y seguir con glosario
- 2026-11-26 | reloj | Fase 5 completa: favoritos, glosario, estado de sincronización, reloj con 14 modos, perfiles sincronizados, voz y señales, recuperación tras reinicio y corrección de notificaciones en Android 10 a 12 | Backend 67 pruebas, Android en verde; criterios medidos en emulador (`02j`) | Fase 5b
- 2026-11-26 | reloj | Fase 5b completa con todas sus ideas: relojes especiales, secuencias y repeticiones, multitemporizador, rutina como secuencia, vueltas en la sesión, test de campo, isométricos, guiados, voz y pausa por llamada, QR con ZXing, estilos, widget, atajos, mosaico y calculadora de discos gráfica; servicio en primer plano y estado en Room 8 | Android con lint en verde; 60 min con desvío máximo de 712 ms (`02j`) | Fase 6

## Cómo actualizar este archivo

1. Al iniciar: leer "Estado actual" y "Registro de progreso".
2. Al terminar una tarea: agregar una línea al registro; si cambió el estado, actualizar "Estado actual".
3. Al decidir algo de arquitectura, producto o infraestructura: agregarlo a "Decisiones tomadas" con fecha y motivo.
4. Al descartar algo: moverlo a "Decisiones descartadas" con el motivo.
5. Al verificar un dato externo: agregarlo a "Hechos verificados" con fecha y fuente.
- 2026-12-06 (arreglos del autor, sin commit): repetir semana 1 en todas las semanas y editar ejercicios desde el dia del programa; transiciones de pantalla con tokens de AppMotion; imagen de actividad con formatos 9:16/4:5/1:1/4:3, fondos de tokens y marca Abitus-D (ShareImageSheet). Pendiente: verificar animaciones en movimiento y relieve real (no hay altitud en el trazado).
- 2026-12-07 | pedido del autor (tres correcciones): confirmación al salir sin guardar en rutinas, programas, ejercicio propio, perfil de atleta, cardio manual y resumen de sesión; salida de la app con confirmación desde Inicio y regreso a Inicio tras 60 s fuera; clima en Inicio (temperatura, sensación, lluvia, viento y rachas, UV y calidad del aire) con Open-Meteo y iconos nuevos | Build, ktlint y detekt en verde; 153 pruebas unitarias en verde; emulador API 29: clima real, diálogos de salida y de cambios sin guardar, regreso a Inicio; lint con 1 error preexistente en ShareImageSheet (HEAD) | Pendiente: hojas inferiores con texto (no cubiertas por la confirmación); revisar texto de atribución CAMS
- 2026-12-07: catalogo de calistenia del listado IA incorporado (138 ejercicios nuevos, relaciones de progresion); ver [02s](02s-MEMORIA-CATALOGO-CALISTENIA.md).
- 2026-12-09 | cierre de pendientes: clima con actualizacion cada 15 min, boton de refrescar y hora de la ultima lectura; pantalla de detalle del clima (horas, 7 dias, detalles); politicas: Open-Meteo corregido y Nominatim declarado; fuentes de ring_handstand, side_lever y single_leg_bench_dip (fuente parcial, sin cues de anillas contrastados); muesca de campos resuelta con fondo de pantalla (verificada en login); seeds de calistenia cargados en base local (376 ejercicios, catalogo v10); limite de 200 caracteres en `source` respetado | seed idempotente; check-no-emoji y check-contrast en verde; emulador: login con muesca limpia | Neon: migraciones 001-026 aplicadas y seeds cargados (376 ejercicios, 3 cambiados, catalogo v4 en Neon). Pendiente: rotar credenciales expuestas en el chat
