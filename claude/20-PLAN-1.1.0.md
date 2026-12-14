# Plan Abitus-D 1.1.0

Aprobado por el autor el 2026-12-14 para ejecutarse en otro chat. Este documento debe bastar sin la conversación donde nació.

## 0. Primer paso del chat ejecutor

1. Leer `CLAUDE.md`, `claude/02-MEMORIA.md`, `claude/02b`, `claude/03-REGLAS-DE-ORO.md`, `claude/12`, y la memoria persistente del proyecto.
2. Este plan es `claude/20-PLAN-1.1.0.md` (ya documentado y en el índice); marcar en la memoria cada etapa que se cierre.
3. Crear `informe-1.1.0/` y añadirlo a `.gitignore`.
4. Pedir mantener el equipo despierto si la herramienta está disponible, y empezar la etapa 1.

## 1. Contexto y pedido del autor

- Las plantillas de Entrenar se crean con solo tocarlas. Quiere ver los ejercicios y confirmar.
- En Cardio, tocar un entrenamiento o "Empezar con GPS" arranca el tiempo sin contexto ni preparación.
- Los planes de 5 y 10 km solo muestran tiempos de carrera. Quiere planes estructurados, detallados, según la meta y el perfil de atleta; si el perfil está incompleto, aviso que lleve a completarlo.
- Pantalla en vivo con mapa y debajo la tarjeta de datos (desnivel, etc.). Senderismo satelital, ciclismo con mapa apropiado, carrera y caminata con el mejor.
- Planes según materiales y lugares del perfil de atleta.
- Las fases 11, 11b, 12 y 13 salen **en la misma versión 1.1.0**.
- La app es gratuita, sin fines comerciales, con control total del autor. Costo cero. Solo Android (iPhone descartado).
- Trabajo autónomo: decidir solo, buenas prácticas y seguridad, usar skills y agentes locales, seguir reglas de oro y documentación, informe con capturas.
- **Lo que más le irrita:** cualquier cosa con aspecto predeterminado (botones, campos, notificaciones, bordes, animaciones, sombras).

Decisiones ya tomadas: satélite con Esri (imagen nítida); planes de correr y fuerza; validación con guías publicadas citadas y aviso (sin entrenador).

## 2. Estado de partida

- `main` limpio y subido (`d01190c`). Versión 1.0.0, `versionCode` 1. Room en versión 23. Última migración SQL: `030` (aplicada en local y en Neon).
- APK 1.0.0 en `C:\Users\David\Downloads\Abitus-D-1.0.0` (con LEEME.md, .html, .pdf y SHA-256). El autor lo tiene en Drive y lo está probando: **no reemplazarlo** hasta la entrega final y con su permiso.
- Recién corregido: borrado de rutinas y programas limpia el calendario; sincronización ya no queda esperando reintentos.
- Emulador `abitusd_api29`. Backend local: `npm run dev` en `backend/` (usa `.env`); el emulador llega por `10.0.2.2:3000`. La base del teléfono está cifrada (SQLCipher): verificar por la interfaz o en la base del servidor.
- Compilar: `JAVA_HOME` = `C:\Program Files\Java\jdk-22`, `./gradlew assembleDebug testDebugUnitTest`. Release: `./gradlew assembleRelease` (firma configurada en `~/.gradle/gradle.properties`).
- Comprobaciones: `node tools/check-file-length.mjs`, `node tools/check-no-emoji.mjs`, `npm test` en `backend/`, `node --env-file=.env database/scripts/migrate.mjs`.

## 3. Reglas de trabajo autónomo

**Expectativa:** el alcance es muy grande y no cabe en una sola sesión de 3 a 5 horas. Avanzar en orden, cerrar cada etapa funcionando antes de la siguiente y dejar siempre el repositorio compilando.

- Decidir solo el diseño de detalle, textos y estructura; anotar cada decisión en el informe. Si algo se traba, anotarlo y seguir con otra tarea.
- Commit convencional por tarea verificada y memoria al día (para retomar en otro chat).
- **Prohibido sin el autor:** `git push` (despliega el backend en Vercel), tocar Neon, reemplazar archivos de la carpeta de Drive, crear cuentas o aceptar condiciones, cambiar permisos, borrar datos suyos.
- Detener solo procesos que uno mismo haya iniciado.
- Comunicación siempre en español y breve.

**Diseño:**
- Solo componentes y tokens propios (`core/designsystem`, `claude/05-UI-UX.md`, `05b`, `05c`, `05d`, `05f`): tarjetas con icono, desplegables, hojas inferiores, fila de acciones circulares. Nada de botones, campos, diálogos, selectores, bordes, sombras ni animaciones de Material sin estilo.
- Lo que no exista se diseña como componente propio antes de usarlo. Movimiento con los tokens del proyecto y respetando reducir animaciones.
- Notificaciones con icono, color y textos propios (el marco es de Android).
- Cada pantalla nueva o tocada se revisa en claro, oscuro y letra grande.
- En la rutina, el volumen planificado se queda como **fila**; en el calendario, como **tarjeta destacada**. No cambiarlo.

**Calidad y seguridad:** prueba antes del código en la lógica; archivos de máximo 150 líneas; textos en `values` y `values-en`; unidades SI; consultas parametrizadas; validación estricta en el servidor; sin secretos en el repositorio (es público); migraciones que solo agregan, para que la 1.0 siga sincronizando; datos de salud cifrados como hoy; ejercicios e indicaciones reales, nunca inventados.

**Skills y agentes:** diseño con `impeccable`, `ui-ux-pro-max`, `emil-design-eng` y `ui-designer`; código con TDD, depuración sistemática, verificación antes de terminar, `kotlin-specialist` y `sql-pro`; revisión por etapa con `code-review`, `security-auditor` y `accessibility-tester`. No usar las de iPhone, web o tiendas. Subagentes en Sonnet o Haiku, solo para piezas independientes, para cuidar el límite de uso.

## 4. Bloque A: cambios pedidos

Rutas bajo `android/app/src/main/java/com/abitusd/app/`.

### Etapa 1. Plantillas con vista previa
- Tocar una plantilla abre una hoja: descripción, rutinas, ejercicios (series, repeticiones, descanso), equipo necesario y días. Botones "Crear" y "Cancelar". Aviso si ya se creó.
- Archivos: `feature/train/ui/screens/TemplatesSection.kt`, `feature/train/data/TemplateInstaller.kt`, `feature/train/domain/TemplateCatalog.kt` y `TemplateModels.kt`.
- Aceptación: cancelar no crea nada; crear deja rutinas y programa como hoy.

### Etapa 2. Entrenamientos y pruebas con contexto
- Tocar intervalos, fartlek, Cooper, 5 km o una semana de plan abre su detalle: propósito, tramos en orden, duración estimada, esfuerzo, preparación. "Continuar" lleva a la pantalla previa.
- Archivos: `feature/cardio/ui/hub/WorkoutsCard.kt`, `feature/cardio/ui/screens/CardioSections.kt`, `feature/cardio/domain/WorkoutTemplates.kt` y `FieldTest.kt`.
- Aceptación: ningún camino arranca el reloj desde una lista.

### Etapa 3. Pantalla previa y en vivo
- Previa para toda actividad con GPS: mapa con la posición, estado de la señal, resumen, "Comenzar" y cuenta atrás de 3 s. Grabación y tiempo empiezan solo ahí. Cubre inicio rápido, atajos (`core/navigation/AppShortcuts.kt`) y entrenamientos.
- En vivo: mapa grande y debajo distancia, tiempo, ritmo o velocidad, desnivel acumulado y altitud; Pausar y Terminar fijos.
- Mapas (cambiables): senderismo satelital Esri, ciclismo CyclOSM, carrera y caminata OpenFreeMap claro.
- Antes: leer las condiciones oficiales de Esri y CyclOSM. Si no permiten el uso, proponer otra fuente y no usarlas. Atribución visible.
- Clave de Esri: la crea el autor (cuenta gratuita ArcGIS Developer), propiedad Gradle `abitusd.esriKey` en `~/.gradle/gradle.properties`, restringida a mapas base. Sin clave, mapa normal. Dejar todo listo aunque no exista aún.
- Archivos: `feature/cardio/ui/home/CardioStarter.kt`, `ui/live/`, `ui/map/` (MapLibre ya incluido), `data/LocationSource.kt`, `data/CardioRecorder.kt`, `data/CardioService.kt`.
- Aceptación: con ubicación simulada se ven cuenta atrás, mapa y desnivel; sin red se ve el trazo como hoy.

### Etapa 4. Planes de 5 y 10 km
- Perfil requerido (edad, nivel, días, duración, salud). Si falta: aviso propio con "Completar perfil" hacia `AthleteRoute` (`feature/onboarding/ui/AthleteScreen.kt`).
- Preguntas: meta (completar o mejorar tiempo), minutos que corre sin parar o marca reciente (usar `FieldTest` y récords si existen), días disponibles, fecha objetivo opcional.
- Plan completo visible antes de aceptar: semanas, sesiones con calentamiento, parte principal, vuelta a la calma, esfuerzo y propósito, y descansos. Cancelable.
- Guías públicas citadas y verificadas al construir, sin copiar textos; aviso de que no reemplaza a un profesional; con limitación o lesión declarada, recomendar consultar.
- Datos: migración `031` (columna de sesión de cardio en `scheduled_workouts`, sesiones generadas de forma determinista desde esa clave), Room 24 con migración automática, `backend/src/modules/sync/planning-tables.ts`. Los avisos de día incluyen estas sesiones (`core/timer/DayReminders.kt`). Marcar hecha al terminar la actividad.
- Aceptación: generador puro con pruebas (como `feature/train/domain/WeeklyPlan.kt`); las sesiones aparecen en calendario e Inicio y sincronizan.

### Etapa 5. Planes de fuerza según equipo y lugar
- Usa lugar, equipo, días, duración, nivel, meta y lesiones del perfil. Estructura por días disponibles. Sustituye ejercicios que requieran equipo ausente con `feature/train/domain/ExerciseSwap.kt` y `feature/library/domain/EquipmentProfile.kt`, solo con el catálogo.
- Vista previa; al aceptar crea rutinas con días. Las 4 plantillas avisan qué equipo falta y ofrecen versión adaptada.
- Aceptación: pruebas de que ningún ejercicio propuesto pide equipo no disponible.

### Etapa 6. Pendientes chicos
- Notificación del teléfono al haber versión nueva (`core/update/UpdateChecker.kt`, publicaciones de GitHub sin APK adjunto) y texto del botón indicando Drive.
- Avisar cuando el servidor rechaza un cambio (`core/sync/SyncEngine.kt`, hoy lo da por enviado).
- Superseries y AMRAP en el archivo de rutina compartida.

## 5. Bloque B: fases pendientes

Fuente: `claude/10e-FASES-DE-TRABAJO-5.md` y bancos `11b` a `11g` (todas las filas con ese número en la columna "Fase"). Antes de cada fase: revisar qué existe ya, escribir su plan detallado en `claude/` y luego construir.

### Etapa 7. Fase 11, registro y programación
Autorregulación por RIR; aviso de serie atípica; tipos de serie faltantes; tempo; series por lado; serie fallida; teclado propio; contador por toque; vista compacta; gestos; serie en pantalla de bloqueo; modos gimnasio y manos mojadas; ajustes y foto de montaje; complejos; programas por porcentajes; periodización; objetivos con fecha; calculadora de intentos; calentamientos y movilidad; rotación; superseries inteligentes; rutina express; generador por reglas (reutiliza la etapa 5); retos personales; vacaciones o lesión; plan de regreso; recordatorios inteligentes; fecha de competencia.
Criterio: cada sugerencia muestra su motivo, se puede ignorar y nunca cambia datos sin confirmación.

### Etapa 8. Fase 11b, calistenia
Árbol de progresiones con ejercicios del catálogo; habilidades con tiempo máximo y objetivos con fecha; test de máximos; lastre y bandas; series sueltas con recordatorio; contactos en pliometría.
Criterio: la progresión siguiente se sugiere solo con el dato que la justifica.

### Etapa 9. Fase 12, salud y recuperación
Recuperación y fatiga por músculo; carga aguda y crónica; lesiones y rehabilitación educativa; ánimo, hidratación, sueño manual, flexibilidad; fotos de progreso solo locales; estándares y puntajes de fuerza; altura de salto; natación avanzada; rutas repetidas; pulso por Bluetooth; VO2 orientativo; ciclo menstrual opcional y privado; bienestar y dolor muscular; pausas activas; cafeína y suplementos sin dosis.
Criterio: sin datos suficientes se dice; cifras orientativas con margen; avisar de consultar a un profesional.

### Etapa 10. Fase 13, experiencia
Voz; Wear OS básico; resumen de sesión y retos por código; video de técnica local; velocidad de barra (solo si mide fiable); informe anual, insignias, línea de tiempo, Inicio configurable, predicción de 1RM; bajo consumo, una mano, lector de pantalla; cómo agregar idiomas.
Criterio: sin conexión, nada a terceros, permisos solo al usar cada función.

### Etapa 11. Passkeys
Solo si es gratuito y estable (verificar en documentación oficial).

**Límites:** Wear OS y pulso requieren reloj y banda reales; sin ellos quedan como sin probar o pospuestos. Idiomas nuevos dependen de traducciones. Lo que no tenga fuente no entra, y se informa.

## 6. Entrega final (etapa 12)
Revisión completa (sincronización, copia de seguridad, accesibilidad, seguridad, privacidad y términos por los datos nuevos), versión 1.1.0 (`versionCode` 2), APK release. La carpeta de Drive y el push se hacen solo con permiso del autor.

## 7. Verificación por etapa
- Compilación y pruebas Android, `npm test`, controles de longitud y emojis.
- Emulador: cada pantalla en claro, oscuro y letra grande; flujos de cancelar y aceptar; ubicación simulada.
- Sincronización contra el backend local y revisión en la base.
- Migraciones: primero local. El push espera a que el autor las aplique en Neon (con la cadena directa); agruparlas por etapa.

## 8. Informe para el autor
`C:\Abitus-D\informe-1.1.0\INFORME.md`: qué se agregó, cómo se usa, capturas de cada pantalla, videos cortos de los flujos (`adb screenrecord`), decisiones tomadas, qué no se probó, qué falta, qué necesita del autor (migraciones de Neon, clave de Esri) y el último APK de prueba. Actualizarlo al cerrar cada etapa.

Comprobar en el celular del autor: GPS real, pantalla apagada, los tres mapas y los avisos.
