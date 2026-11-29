# 05e - Auditoría global de la interfaz (rediseño 19c)

Fecha: 2026-11-29. Fuente: 47 capturas del emulador `abitusd_api29` (oscuro, claro y texto al 200 %), revisión del código de acceso y de la sesión activa, e informes de los agentes `ui-designer` y `ux-researcher`. Prioridad: Alta (rompe uso o regla), Media (jerarquía o consistencia), Baja (pulido).

Sin captura: pantallas de acceso y sesión activa. No se cerró sesión ni se inició un entrenamiento, para no tocar los datos locales sin sincronizar; se auditaron por código.

## Transversales

| Prioridad | Problema | Dónde |
|---|---|---|
| Alta | Al 200 % la barra inferior corta etiquetas ("Progre...", "Bibliot...") y los botones lado a lado parten palabras ("Historia / l") | MainShell, botones en fila |
| Alta | Varias pantallas muestran dos botones primarios a la vez (Entrenar: "Hacerla hoy" y "Nueva rutina"; Biblioteca: FAB relleno; Reloj: tres acciones) | AppButton, pantallas |
| Media | En tema oscuro la ventana destella en claro al abrir la app y en las transiciones (fondo de ventana no sigue el tema) | Tema XML de la actividad |
| Media | El encabezado de tarjeta con icono en círculo se usa para todo, incluso para una sola fila o un estado vacío; títulos repetidos (Perfil: "Tu perfil de atleta" dos veces) | SectionCard |
| Media | Cuatro formas distintas de estado vacío (EmptyState, tarjeta con título, texto suelto, frase en tarjeta) | EmptyState, pantallas |
| Media | Dos estilos de campo en la misma fila: etiqueta flotante con valor y marcador sin etiqueta cuando está vacío | NumberField, AppTextField |
| Media | Icono idéntico repetido en cada fila de lista (Historial, Biblioteca, detalle) sin aportar información | ListItemCard |
| Media | Indicador de pestaña y de barra inferior con poco contraste en oscuro (primaryContainer sobre surface) | SegmentedTabs, MainShell |
| Media | Fechas con formatos distintos ("Martes 24 noviembre 2026", "sábado 28", "Martes 1 diciembre") y plural incorrecto ("1 series") | Strings y formateo |
| Baja | Botón "Qué hay en esta pantalla" con el mismo icono de alerta en todas las pantallas; se confunde con un aviso | InfoButton |

## Por pantalla

### Inicio (l_home, f_home)
- Media: en día de descanso el estado vacío domina; el próximo entrenamiento y la semana quedan abajo y sobra ~45 % de pantalla.
- Media: "Esta semana" son dos píldoras sueltas; falta una barra de avance.
- Baja: "Planificar" con borde y ancho distinto al resto de tarjetas.

### Entrenar (d_train_routines, f_train, l_train)
- Alta: la parte fija (pendiente, semana, accesos, pestañas, botones) ocupa ~85 % del alto; la lista de rutinas queda en una franja mínima y al 200 % desaparece.
- Alta: "Mover todo el plan" está al mismo nivel que "Hacerla hoy" pese a su impacto.
- Media: "Semana 2 de 5" usa tarjeta con icono para una barra de cinco segmentos sin etiquetas.

### Editores de rutina y programa (d_routine_editor, d_program_editor)
- Media: el editor de programa titula su sección "Datos de la rutina".
- Media: cada ejercicio muestra ocho campos iguales; ocupa más de una pantalla.
- Baja: "Ejercicios" como etiqueta gris pequeña; jerarquía débil.

### Biblioteca y detalle (d_library, d_exercise_detail)
- Media: el FAB tapa la última tarjeta visible; falta hueco inferior.
- Media: "Filtros" no muestra cuántos filtros hay activos.
- Baja: detalle con mucho encabezado (título, píldoras, favoritos) antes del contenido; mismo icono en cada sección.

### Sesión (d_presession, d_summary, d_history, código de ActiveSession)
- Alta: en la sesión activa, "Finalizar" convive con deshacer, rehacer y mapa en la barra inferior; riesgo de toque accidental.
- Media: el resumen muestra "0 min" y "0 kg" como cifras principales sin contexto; métricas en píldoras pequeñas.
- Media: pre-sesión con estado vacío sin acción y un bloque opcional ("Cómo llegas hoy") tan grande como el contenido.
- Media: historial sin agrupar por semana ni mes; fecha y recuento en la misma línea gris.

### Reloj (d_clock, l_clock)
- Media: tres filas de más y menos ocupan casi toda la pantalla; "Iniciar", "Guardar perfil" y otra fila de botones compiten.
- Baja: la etiqueta "Cuenta regresiva de 10 s antes de empezar" describe un valor, no el campo.

### Progreso (d_progress_*, l_progress_*, f_progress)
- Alta: tarjetas de cifra con la variación en tres líneas ("3 más que la semana anterior") y cifras a distinta altura; sin semana anterior el comparativo no aporta.
- Media: en Ejercicios, tres tarjetas seguidas con estados vacíos; se preselecciona un ejercicio sin datos.
- Media: Medidas con rejilla irregular de campos y botón Guardar deshabilitado de bajo contraste.
- Media: al 200 % las pestañas pasan a un desplegable; patrón distinto según la escala.
- Nota: el mapa MuscleMap está aprobado y no se toca; solo su tarjeta se adapta al estilo nuevo.

### Perfil, créditos y glosario (d_profile, d_credits, d_glossary)
- Alta: Créditos muestra la tabla Markdown como texto crudo ("Componente - Uso - Licencia - Fuente").
- Media: Perfil apila tarjetas de una sola fila con título repetido; mejor una lista agrupada.
- Media: "Última sincronización: Hace 3 días" junto a "Todo tu progreso está guardado" se contradicen.

### Acceso (código: WelcomeScreen, RegisterScreen)
- Media: la bienvenida pone tres tarjetas explicativas antes de las dos acciones; al 200 % los botones quedan fuera de la pantalla.
- Media: registro con dos botones de texto para términos y privacidad separados de la casilla; indicador de fortaleza solo en texto.

## Fuera del alcance de 19c (anotado para su fase)

Contenido semilla en inglés en Biblioteca y rutinas (decisión de datos), edición de la serie en línea en la sesión activa (cambia la interacción, no solo la presentación) y agrupar el historial por semana (lógica). Se proponen al autor por separado.

## Estado (cierre 2026-11-29)

- Hecho: tokens y componentes (`StatTile`, `GroupList`, `InlineEmpty`, `ButtonRow`, `SectionTitle`, `dayLabel`, selectores en hoja inferior) y los grupos Inicio, Entrenar, Perfil y legal, Biblioteca, Progreso, Sesión, Reloj, bienvenida y atleta. Capturas antes y después enviadas por grupo.
- Arreglos de fondo: color de contenido por defecto del tema (texto negro en oscuro), destello claro en transiciones, días del programa con nombre propio (pedido del autor).
- Pasada final: accesibilidad, rendimiento y código revisados; corregidos los hallazgos de impacto (estado del calendario en palabras, plegado accesible, errores anunciados, mapa cargado fuera del hilo principal, claves estables).
- Verificado: Detekt, ktlint, pruebas unitarias, lint, APK, contraste, longitudes y emojis en verde.
- Completado después (2026-11-29, pedido del autor): sesión activa (cifras de carga y repeticiones) y acceso (inicio de sesión, registro, verificación y recuperación sin tarjetas redundantes, barra de fortaleza), con capturas antes y después. Arreglado el cierre de sesión, que se cancelaba al redirigir la interfaz y dejaba la sesión abierta sin datos.
- Pendiente: fondo de ventana en el tema XML para el arranque en frío; excepción documentada: las etiquetas de la barra inferior crecen hasta 1,3 para caber completas.
