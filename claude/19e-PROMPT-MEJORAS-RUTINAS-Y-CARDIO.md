# 19e - Prompt: ejercicios propios, Cardio en la barra y sesión activa

Pegar en una sesión nueva. Rutas relativas a `android/app/src/main/java/com/abitusd/app/`, verificadas en el commit `eb05af3`; las líneas pueden moverse.

## Prompt

Actúa como orquestador del proyecto Abitus-D. Lee `CLAUDE.md`, `claude/02`, `02b`, `03`, `12`, `05`, `05c`, `05f` y `17`. Todo en español, sin emojis, textos en es y en, máximo 150 líneas por archivo, solo tokens y `AppIcons`, offline-first. Sigue el estilo aprobado: tarjetas con icono, desplegables y hojas inferiores.

### Puerta 0: capturas y plan (sin tocar código de la app)

0. `check-file-length` ya falla antes de empezar (`02-MEMORIA.md` y `README.md`): dividir la memoria y proponerme qué hacer con el README (dividirlo o registrar una excepción).
1. Capturar el estado actual de la sesión de entrenamiento activa en el emulador `abitusd_api29` (`adb exec-out screencap -p`), con backend local, PostgreSQL y Mailpit (`.env` puede apuntar a Gmail: pasar las variables de Mailpit al arrancar el proceso, sin editar `.env`) y la cuenta `DEV_TEST_ACCOUNT_*` sin mostrar sus valores. Estados: hub con sesión en curso; previa (y con sesión anterior abierta); sesión vacía; ejercicio con series pendientes y hechas; editar serie; descanso; herramientas y molestia; sustitución con y sin alternativas; discos; mapa de sesión; menú deshacer y rehacer; reloj y vueltas; resumen con y sin récords y diálogo de descartar; resumen desde Historial. Repetir los principales en tema oscuro.
2. Capturar también el "antes" de: editor de rutina, selector, biblioteca con un ejercicio propio, Entrenar y el hub de Cardio completo.
3. Guardar en `capturas/` (añadir a `.gitignore`), enviármelas con un nombre por estado y una lista de problemas de diseño observados. La sesión activa NO se rediseña sin que yo lo pida.
4. Presentar el plan de las tareas A a D, con un boceto del mapa de pantallas de Cardio y de la marca de ejercicio propio. Esperar mi visto bueno una sola vez; después avanzar sin preguntar.

### Tarea A: crear un ejercicio sin salir de la rutina

- Desde el selector de `RoutineEditorScreen` (incluido el que se abre desde un día de programa), botón "Crear ejercicio". Al guardar, vuelve al editor con el ejercicio ya añadido y con su nombre.
- No perder el borrador (nombre, series, orden) en ningún camino, incluidos Atrás y cancelar.
- Trampas conocidas: `names` solo se carga en `init` (`RoutineEditorViewModel.kt:46`); reutilizar el ViewModel del formulario con `key="new"` repite UUID y estado (`OwnExerciseFormViewModel.kt:43,89-93`), así que usar una ruta apilada que devuelva el id; `onSaved` y "abrir existente" hoy abren el detalle (`MainEntries.kt:56-60`) y aquí deben añadirlo; el selector no tiene `BackHandler`.
- El selector de la sesión activa (`ActiveSessionScreen.kt:45-48`) no entra salvo que lo apruebe en la Puerta 0.
- Tras 60 s fuera, `ReturnHomeEffect` (`MainNavigation.kt`) vacía la pila: con un editor con cambios sin guardar no debe hacerlo, y el borrador debe sobrevivir a la muerte del proceso.
- Aceptación: crear y añadir sin red; Atrás cierra primero el formulario y luego el selector; descartar la rutina conserva el ejercicio en la biblioteca.

### Tarea B: destacar los ejercicios propios

- Pedido del autor: la distinción principal es un icono propio (nombre semántico en `AppIcons`), visible de un vistazo en cada fila.

- Hoy solo existe `OwnTag` (`ExerciseItem.kt:51`). Crear una marca visual claramente distinta (tarjeta con borde o contenedor de color, icono y etiqueta, no solo color) y una sección "Mis ejercicios" arriba de la lista, más un filtro "Propios".
- Aplicarla en biblioteca, selectores, búsqueda global (`SearchQueries.kt:21-25`: añadir `isOwn` a `SearchHit` y ordenar antes del `LIMIT`) y progreso. Un solo componente compartido, con variante compacta para desplegables. Alternativas y sustituciones salen de relaciones del catálogo, donde un propio no aparece: quedan fuera.
- Definir el orden con favoritos: propios, luego favoritos del catálogo, luego el resto; sin duplicar filas.
- Aceptación: AA en ambos temas, texto al 200 % legible, anunciado por TalkBack.

### Tarea C: Cardio en la barra de navegación y repartido en pantallas

- Quinta pestaña: Inicio, Entrenar, Cardio, Progreso, Biblioteca. Quitar el botón "Cardio y GPS" de Entrenar y actualizar `05-UI-UX.md` y `02-MEMORIA.md`.
- Revisar: `MainShell.kt` (rama nueva y etiquetas con cinco pestañas), quitar la flecha atrás y evitar doble margen inferior, regreso a Inicio tras 60 s con actividad en vivo y que la notificación abra directamente la actividad en vivo y que haya barra persistente (la describe `05`). Incluir la sesión de piscina en curso (`PoolSession`) en la portada y en ese regreso.
- El hub actual apila 15 bloques (`CardioHubScreen.kt:92-128`). Dejar en la portada solo: actividad en curso, avisos, inicio rápido GPS (carrera, caminata, senderismo, bici, aguas abiertas) y tarjetas que abren pantallas.
- Pantallas: Esta semana; Piscina; Registro manual (incluye remo, libre y partido); Entrenamientos y pruebas; Rendimiento (forma, periodos, récords, predicción); Salud (sueño y reposo); Historial; Equipo y ajustes. Brick sigue en el resumen. El botón de información (`CardioInfo.hub`) queda en la portada y el registro manual conserva las ocho actividades.
- Ninguna función actual puede desaparecer: entregar una tabla de dónde quedó cada bloque.
- Diseño, dentro de `05f`: portada con tarjeta principal; cada tarjeta de acceso con icono propio, color `cardio` y un dato vivo; cada pantalla con cabecera, al menos un resumen visual o gráfico donde haya series de datos, y estado vacío con icono, texto y acción.
- Aceptación: con permiso concedido y sin actividad en curso, iniciar una carrera en 2 toques desde cualquier pestaña.

### Tarea D: pasos dentro del detalle de "Esta semana"

- La tarjeta "Esta semana" (`WeekCards.kt:35-78`) abre una pantalla de detalle: distancia, meta (editable), actividades, tiempo, racha y pasos de hoy, por día y total semanal con gráfico.
- En Cardio, los pasos diarios y semanales viven solo en esa pantalla (hoy en `HealthCard.kt:67`). `HealthCard` también se usa en Ajustes (`PrivacyStorage.kt:85`): parametrizarla para que Ajustes no cambie. Conectar o instalar Health Connect se ofrece en Salud y en Esta semana. Los pasos por actividad del resumen se quedan.
- Hoy solo se leen los de hoy (`HealthRepository.kt:74-79`): el agregado por día es nuevo. Verificar la API en la documentación oficial de Health Connect. Semana de lunes a domingo, igual que la tarjeta.
- Aceptación: estados sin permiso, sin Health Connect y sin datos; usar solo el agregado `COUNT_TOTAL` de Health Connect, nunca sumarle `cardio_tracks.steps`.

### Tarea E: sesión activa con tarjetas (pedido del autor, 2026-12-09)

- Series como tarjetas modernas con icono: cada serie permite fijar repeticiones, carga o lastre, RPE y RIR, tipo y nota sin abrir una hoja para lo básico. El estado terminado debe verse claro (marca, color y texto, no solo color), no la fila verde actual.
- Cada ejercicio es una tarjeta con todas sus configuraciones (series, descanso, notas, molestia, calentamiento, cambiar ejercicio, calculadora de discos, reloj) y una franja "A levantar hoy" con el objetivo de la rutina, por ejemplo "A levantar hoy: 30 kg en lastre", más rango de repeticiones y RPE o RIR objetivo si existen.
- Datos: el objetivo hoy se pierde (`SessionFactory.plannedSet` lo mezcla con lo realizado). Preferir SIN cambio de esquema: leerlo de la rutina (`session.routineId` y el ejercicio) y de `SessionPlanner.adjust` para la progresión; si hace falta una columna, migración de Room con esquema exportado, y backend con migración y pruebas. `addedLoadKg` (lastre) y `rir` existen en `SetEntity` pero ninguna pantalla los edita. Para ejercicios con `usesBodyweight`, la carga objetivo es lastre; mantener coherentes volumen y analítica.
- Reordenar: en la sesión (mapa de ejercicios) y en el editor de rutina, con arrastre y con botones subir y bajar para accesibilidad; se guarda en `position` con sincronización.
- Iconos nuevos en `AppIcons` (repeticiones, RPE, RIR, lastre, arrastrar), un solo peso de trazo.

### Tarea E2: confirmaciones donde evitan malentendidos

Hoy confirman: salir de la app, editores con cambios, borrar, descartar, cardio en vivo, cerrar sesión. Faltan y se añaden con `ConfirmDialog` (texto claro, acción destructiva en rojo, texto del botón con el verbo): salir de la sesión activa con Atrás; terminar con series sin completar (decir cuántas); quitar serie con datos; cambiar ejercicio cuando ya hay series hechas; quitar ejercicio de la sesión (acción nueva); quitar ejercicio o bloque en editores; archivar rutina; Atrás en cardio en vivo; añadir calentamiento. Si la acción es reversible, preferir aviso con "Deshacer" en vez de diálogo. Entregar la tabla acción, confirmación, texto.

### Tarea F: arreglos observados en las capturas

Resumen final: títulos de las tarjetas partidos ("Minuto s", "Volume n"). Calculadora de discos: coma decimal como el resto, ayuda clara y estado vacío. Menú deshacer tapa el campo Molestia. Sesión libre sin descanso al confirmar una serie (decidir descanso por defecto y mostrarlo). El botón Calentamiento no muestra efecto. Carga "Peso corporal" por defecto en ejercicios con barra: usarla solo si `usesBodyweight`.

## Orquestación

- Orden: Puerta 0, A, B, C, D. Un solo agente escribe a la vez y una sola compilación Gradle a la vez.
- Por tarea, bucle: (1) explorar con un agente de solo lectura (modelo económico); (2) plan corto; (3) implementar con `kotlin-specialist` y pruebas primero en la lógica; (4) verificar; (5) revisar con un agente distinto (`code-reviewer`, y `ui-designer` o `accessibility-tester` si hay pantalla); (6) corregir y volver a 4.
- Salida del bucle: todos los criterios cumplidos y sin hallazgos importantes. Tras 3 vueltas sin lograrlo, parar y explicarme el bloqueo. No declarar terminado nada no ejecutado.
- Modelos: económico para buscar, intermedio para implementar, el más capaz para diseño de navegación y revisión final. Respuestas de agentes breves (ahorro de tokens).
- Skills: `superpowers:writing-plans`, `subagent-driven-development`, `test-driven-development`, `systematic-debugging`, `verification-before-completion`.

## Verificación y cierre de cada tarea

En `android/`: `./gradlew detekt ktlintCheck testDebugUnitTest assembleDebug`. En la raíz: `node tools/check-no-emoji.mjs`, `node tools/check-file-length.mjs`, `node tools/check-contrast.mjs`. Probar en emulador con y sin red, enviarme antes y después, actualizar `02-MEMORIA.md` (dividirlo si supera 150 líneas), un commit convencional por tarea y push (repositorio público: revisar secretos).
