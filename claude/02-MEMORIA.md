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
| 2026-12-09 | Los archivos `.md` (incluido `README.md`) quedan exentos del tope de 150 líneas; `check-file-length` los omite | Decisión del autor; regla 33 y `CLAUDE.md` actualizados |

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
- Entradas del 2026-11-22 al 2026-11-26: ver `02t-MEMORIA-REGISTRO-ANTIGUO.md`.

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
- 2026-12-09 | prompt de mejoras | Creado `19e` (ejercicio propio desde la rutina, icono para propios, Cardio en la barra, pasos en Esta semana) y tomadas las capturas del estado actual en `capturas/` (ignorada por Git); registro antiguo movido a `02t` | check-no-emoji en verde; check-file-length solo falla por README.md (761 líneas) | Aprobar el plan de `19e` y empezar la tarea A
- 2026-12-09 | cardio (19e, tarea C) | Cardio es la quinta pestaña (Inicio, Entrenar, Cardio, Progreso, Biblioteca); quitado "Cardio y GPS" de Entrenar y la ruta `CardioHubRoute` (se borran `CardioHubScreen` y `Collapsible`). Portada `feature/cardio/ui/home`: actividad en curso (GPS y piscina), avisos, inicio rápido con GPS (carrera ancha + caminata, senderismo, ciclismo, aguas abiertas), "Esta semana" como `CardioHero` y 7 tarjetas con dato vivo que abren `CardioScreenRoute(WEEK, MANUAL, TRAINING, PERFORMANCE, HEALTH, HISTORY, GEAR)`; Piscina abre la pantalla de piscina existente. Barra persistente de actividad en curso (GPS, piscina o sesión de gimnasio) encima de la barra inferior; la notificación del GPS abre la actividad en vivo (`AppShortcuts.ACTION_CARDIO_LIVE`); el regreso a Inicio tras 60 s no se aplica con GPS o piscina en vivo (`HomeReturn.shouldReset`). Etiquetas de la barra en una línea con autoajuste; `CardioHero` apila datos con texto grande (opcional). Decisión: el detalle con pasos de "Esta semana" queda para la tarea D | 174 pruebas en verde, assembleDebug, emoji, longitud y contraste en verde; ktlint y detekt solo fallan en archivos ajenos ya existentes (clima, acceso, TrackLanes, NominatimPlace); emulador: carrera en 2 toques desde Progreso, notificación abre la carrera, 65 s fuera sin perderla, 200 % y tema oscuro | Tarea D
- 2026-12-09 | cardio (19e, tarea D) | Pasos en "Esta semana": hoy, barras lunes a domingo (dias futuros vacios) y total semanal, leidos al abrir con `aggregateGroupByPeriod` y `COUNT_TOTAL` (Health Connect 1.1.0, sin guardar nada); Salud en Cardio ya no muestra pasos (`HealthCard(showSteps=false)`, Ajustes sin cambios); conectar o instalar se ofrece en ambas (`HealthOffer`); sin meta de pasos (no existe configuracion). Pruebas en `StepsWeekTest`.
- 2026-12-09 | correcciones de revision | Objetivo de sesion emparejado por id derivado (TargetMatcher.rowId, sin cambio de esquema; sesiones anteriores sin objetivo); cambio de ejercicio limpia la carga de otro tipo; deshacer de ejercicio quitado se descarta al salir del editor; pasos piden solo su permiso; Reorderable restablece el orden si el movimiento no se aplica; atajo GPS no se apila sobre piscina.
- 2026-12-09 | 19e completo (A, B, E, E2, F) | A: crear ejercicio desde el selector de rutina con borrador que sobrevive a la muerte del proceso; B: icono propio (OwnExerciseMark), seccion Mis ejercicios y filtro; E: series y ejercicios en tarjetas con 'A levantar hoy' y lastre (addedLoadKg) y RIR/RPE; E2: reordenar con arrastre y botones, confirmaciones (tabla en el informe de la sesion) y avisos con Deshacer (Notices); F: arreglos de resumen, discos, deshacer, descanso por defecto, calentamiento, notificacion | testDebugUnitTest, assembleDebug y scripts en verde; probado en emulador, sin verificar: TalkBack, sin red, tema oscuro de la sesion y objetivo tras las correcciones finales; detekt/ktlint conservan fallos previos en Weather*, Auth*, TrackLanes y NominatimPlace | Revisar a mano en el telefono y decidir los pendientes de 12 y 1.1
- 2026-12-09 | rediseño de Entrenar (como Cardio) | Portada corta: tarjeta principal (sesión en curso con Continuar, sesión de hoy con Empezar o "Esta semana" como `CardioHero` que abre el calendario), aviso de sesión perdida, "Empieza ahora" (Entrenamiento libre y Nueva rutina) y "Todo el entrenamiento" con 6 tarjetas de dato vivo (Rutinas, Programas, Calendario, Historial, Plantillas, Importar rutina). Rutinas, Programas (con el progreso del bloque), Calendario y Plantillas son pantallas propias `TrainSectionRoute(TrainSection)`; Historial sigue en `HistoryRoute`; importar abre el selector desde la tarjeta. Se quitan `SegmentedTabs` y `TodayWorkoutCard`/`TrainHubViewModel` (ahora `TrainHomeViewModel` + `TrainHomeFacts`). `TileGrid`, `AccessTile` y `QuickTile` pasan al sistema de diseño con colores por parámetro (Cardio pasa los suyos); iconos nuevos en `PlanIcons` (AppIcons está en 150 líneas) | Pruebas `TrainHomeTest`, assembleDebug y scripts en verde; ktlint/detekt solo con fallos previos; emulador: portada con sesión en curso, cada pantalla, plantilla instalada, selector de importar, Atrás, 200 % y tema oscuro | Sin verificar: tarjeta "Esta semana" en el emulador (hay sesión en curso y una planificada hoy) e importar un archivo real

- 2026-12-10 | compartir actividad (19f, fase 1) | Zona segura en Story (260 px arriba y 340 px abajo; Portrait, Square y Landscape sin cambios, `ShareFormat.safeTop/safeBottom`); guardar en galería con MediaStore en `Pictures/Abitus-D` (`ShareSave`); barra de acciones (Guardar, Copiar imagen, Copiar enlace `abitusd://activity/<id>`, Instagram y WhatsApp solo si están instalados, Más); plantillas Cuadrícula 3, Cuadrícula 6, Ticket y Transparente (Completa sin fondo). "Ruta central + 3 métricas" ya era la plantilla Completa: no se duplicó. Iconos de guardar y enlace en `ShareIcons` porque `AppIcons` está en 150 líneas. `rememberShareCard` pasa a `ShareCardBuilder.kt` | compilación debug en verde (JDK 22 por la variable JAVA_HOME inválida); check-file-length, check-no-emoji y check-contrast en verde. Sin verificar: emulador (capturas y zona segura), Instagram y WhatsApp reales, pegar la imagen en otra app, y el enlace (no hay intent-filter ni pantalla de destino todavía) | Fase 1 pendiente: intent-filter `abitusd://activity` y abrir el detalle; capturas en emulador `abitusd_api29`
- 2026-12-10 | diseño de plantillas de compartir (19f, fase 1, pulido) | Dos colores: ruta azul `#0135A8` con casing blanco y texto blanco, negro en mapas claros (Mapa claro, Colorido, Columna); etiquetas al 70 %. Logo abajo en Solo ruta, Solo cifras, Ticket y Ruta central (ClearFull); Columna sin fecha ni ciudad; Ticket con seis filas; Cuadrícula 6 con la segunda fila Altitud máxima, Desnivel, Duración total. Banda suave detrás de las cifras de Columna. Tablero de transparencia solo en la vista previa. Cabecera en `ShareHeader.kt`. Mapas: se mantiene OpenFreeMap (gratis, sin tarjeta); Mapbox tiene plan gratuito pero exige tarjeta, decisión del autor pendiente. | Verificado en emulador `abitusd_api29`: Colorido, Solo ruta, Solo cifras, Nocturna, Columna, Transparente, Cuadrícula 3, Cuadrícula 6, Ticket; 4:5 de Completa. Sin verificar: 9:16, 1:1 y 4:3 en todas las plantillas, Mapa claro en grande, y el ícono de actividad que pide la especificación (no implementado). Pendiente: intent-filter `abitusd://activity`, banda de Columna en emulador

- 2026-12-10 | badges de compartir (19f, fase 2, parte 1) | Cuatro badges vectoriales en `design/badges/` (fuente SVG) con sus VectorDrawable en `res/drawable/ic_share_badge_*.xml`: trofeo de récord (ámbar `#A15C00` y azul `#0135A8`), hora de inicio (reloj), ubicación (pin) y ticket de fecha (borde en zigzag). Run y walk se reutilizan de `ic_directions_run` e `ic_directions_walk`. Solo primitivas (path, polygon, rect, circle), sin texto, filtros ni máscaras; trazos con cap y join redondeados. `design/badges/preview.html` muestra cada badge sobre fondo claro, oscuro y transparencia a 1x, 2x y 4x | assembleDebug y testDebugUnitTest en verde con JDK 22 (JAVA_HOME apunta a un JDK 17 inexistente); check-no-emoji, check-file-length y check-contrast en verde. Sin verificar: los badges dentro de la hoja de compartir (aún no se usan en `ShareCanvas`) y el render en emulador | Ajuste de contraste: reloj y pin en blanco base para tint dinámico (el pin con hueco evenOdd), boleto con relleno blanco y borde azul; el trofeo no cambia. Fase 2 pendiente: integrar los badges en `ShareCanvas` (récord, hora, ubicación, ticket), gráfico de parciales, columnas y banner
- 2026-12-10 | compartir actividad (19f, fase 2, marca y plantillas) | Marca de agua unica: lockup vectorial `ic_share_lockup` (texto blanco) y `ic_share_lockup_dark` (variante transparente) generados con `tools/convert-share-lockup.mjs` y elegidos por contraste del texto (`ShareLogo.kt`); reemplaza el texto Abitus-D en todas las plantillas. Nuevas plantillas (11): Cifras con ruta, Cifras centradas, Ruta y 3 cifras, Banner (fondo oscuro solido), Etiquetas, Parciales por km (barras por velocidad), Columna con ruta y Columna de cifras (rotadas 90 grados, en el margen derecho), Hora de inicio, Ubicacion y Ticket de fecha (badges de `design/badges`). Fondo transparente en todas excepto Banner. Sin texto de modalidad (ya no existia en el codigo de compartir). Sin PR: la plantilla de record personal queda pendiente (no hay datos de records por actividad en la hoja). Reglas en `ShareTemplateRulesTest` | assembleDebug, testDebugUnitTest, check-file-length, check-no-emoji y check-contrast en verde. Sin verificar en emulador: las capturas de cada plantilla (no se llego a la pantalla de compartir; la app sigue en carga en el emulador `abitusd_api29`), zona segura en Story con el lockup, y la columna rotada (decision de diseno: 6 columnas de 88 px en el margen derecho, lectura de abajo a arriba) | Capturas de las 21 plantillas en Story, Portrait y Square; plantilla de record personal; region o pais junto al lockup en Ubicacion (solo hay ciudad)
- 2026-12-10 | compartir actividad, correccion de diseño | La ruta azul ya no lleva borde blanco (ShareRoute: solo trazo azul y puntos sin aro). Texto sobre fondos transparentes con sombra translucida negra en vez de color tinta (ShareText). Verificado con tests unitarios, assembleDebug y controles del repo; capturas en emulador pendientes.

## Modales de información renovados (2026-12-09)

- Un solo componente `InfoSheet` (hoja inferior con cabecera con icono, cierre, secciones en tarjetas, avisos y ejemplo desplegable con copiar) y un modelo `ScreenInfo` (`core/designsystem/component/InfoModel.kt`). Contenido en objetos `*Info` por feature y cadenas `strings_info_*.xml` (es y en); `InfoCatalog` lista las 36 pantallas con info y `InfoContentTest` guarda el contenido y valida los ejemplos con los importadores reales.
- Formatos de importación documentados en `docs/importacion/README.md` con ejemplos válidos (rutina JSON y series CSV). Los identificadores del catálogo son UUID v5 deterministas por slug.
- Pendiente: pantalla de detalle del clima sin botón de info propio (usa `AuthTrackBand`); no hay botón para compartir el archivo de ejemplo.
- 2026-12-09 | distribución 1.0.0 | Corregida la portada de Progreso en blanco al cargar (esqueleto de tarjetas mientras carga, c1f6220). APK de release generado y firmado con la misma clave (SHA-256 del certificado igual a la versión anterior); copiado a Downloads\Abitus-D-1.0.0 con LEEME.md (hash y secciones de Entrenar, Cardio, Progreso, importación y pasos actualizados) y LEEME.pdf regenerado | APK SHA-256 8be3d3b6858cff2812f5fef884cf51aba3f0e7fa7f18585f8288784479ebfcdb; firma verificada; PDF revisado en páginas 1 y 5 | Probar el APK en el teléfono real; la carga de Progreso tarda varios segundos en el emulador
- 2026-12-09 | objetivos del ejercicio en rutinas (tarjeta compacta) | Objetivo es un `SectionCard` con icono; filas de 40 dp sin divisores, todos los campos de valor con el mismo ancho (96 dp) y repeticiones en un solo campo (`TargetEdits.repsSingle` escribe min y max igual; el modelo no cambia). Iconos: Series `AppIcons.Steps`, Repeticiones `SetIcons.Reps`, Carga `SetIcons.Load`, RIR `RoutineIcons.Rir` (escudo), RPE `RoutineIcons.Rpe` (tendencia), Descanso `RoutineIcons.Rest` (reloj de arena), Superserie `RoutineIcons.Group` (cadena); los cuatro nuevos son Material Symbols convertidos con `tools/convert-material-symbol.mjs`. A escala de fuente 1.3 o mayor el valor baja bajo su etiqueta (sin cortes). Campo `BasicTextField` (el `OutlinedTextField` recortaba el texto a 36 dp). Se quitan `routine_reps_min` y `routine_reps_max` | testDebugUnitTest TargetEditsTest, assembleDebug, check-no-emoji y check-file-length en verde; ktlint sin fallos en estos archivos; emulador 100 % y 200 % | Pendiente: `ProgressIcons.Load` (ic_speed) lo usa la pestaña Carga de Progreso; revisar si debe ser `SetIcons.Load`. Sin verificar: TalkBack
