# 19b - Prompt para cerrar las Fases 6 y 6b con Claude Code

Se pega en una sesión nueva de Claude Code abierta en `C:\Abitus-D`. Termina la Fase 6 (rediseño de Progreso y pendientes de `18b`) e implementa la Fase 6b completa (`02l`). Usa las skills, los agentes y el plugin instalados a nivel de usuario el 2026-11-28 que aplican a Kotlin y Compose.

Diferencias con el prompt de opencode de `18b`:
- Puntos de visto bueno visual (mapa, navegación de 6b, primera pantalla de cada bloque) para no repetir el rechazo del 2026-11-26.
- Mapa de navegación de 6b antes de construir la interfaz, para no saturar Progreso.
- Flags de Gradle para poca RAM desde el inicio (caídas documentadas en `02k`).

## Prompt

```
Fases 6 y 6b de Abitus-D (Analítica): termina la Fase 6 con el rediseño de Progreso y luego implementa la Fase 6b completa, con el mejor diseño posible.

PASO 1 - LEE ANTES DE ACTUAR
CLAUDE.md, claude/02-MEMORIA.md, claude/02b-MEMORIA-DECISIONES-2.md, claude/03-REGLAS-DE-ORO.md, claude/12-DECISIONES-PENDIENTES.md, claude/10c-FASES-DE-TRABAJO-3.md (Fases 6 y 6b), claude/18b-OPENCODE-FASE-6.md (estado, rediseño obligatorio, pendientes en orden y revisión de Claude), claude/02k-MEMORIA-FASE-6.md, claude/02l-MEMORIA-FASE-6B.md, claude/09d-FRONTEND-ANALITICA-3D.md (fórmulas) y claude/05b, 05c y 05d (tokens, componentes y dirección visual). Revisa el código existente en feature/progress y core/designsystem/chart antes de crear nada. La documentación del proyecto manda sobre cualquier skill, agente o plugin, incluido superpowers.

PASO 2 - SKILLS (criterio de diseño; el código es Kotlin + Compose)
- ui-ux-pro-max: stack jetpack-compose, guías de dashboards, gráficos y visualización de datos.
- frontend-design: solo criterio estético, no código web.
- design-system: verificar que no quede ningún color, tamaño ni forma fuera de los tokens de 05b.
- superpowers: usa writing-plans, systematic-debugging, test-driven-development (dominio puro con cifras exactas) y verification-before-completion. Si su flujo choca con las fases o reglas del proyecto, gana el proyecto.
- NO uses skills de React, React Native, Next.js, Vercel, Tailwind ni shadcn.

PASO 3 - AGENTES
- ui-designer: propuesta visual de cada pantalla y consistencia con Inicio, Entrenar y Reloj.
- kotlin-specialist: implementación en Compose y Room.
- sql-pro y database-administrator: migración 018, índices de Room y búsqueda en menos de 300 ms.
- backend-developer: sincronización de las tablas nuevas (tags, assessments, pausas).
- accessibility-tester: contraste AA en claro y oscuro, 48 dp, texto al 200 %, TalkBack y paleta para daltonismo.
- performance-engineer: fluidez con 2 años de datos y tiempos en logcat (AbitusProgress).
- code-reviewer: al cerrar cada tarea, revisión contra las reglas de oro.

PASO 4 - FASE 6: TERMINAR (orden de 18b)
0. Mapa corporal: corrige la escala de BodyShapes contra los trazos importados (hoy sale recortado y con huecos) y acorta las etiquetas Frente/Espalda. Muéstrame capturas en claro y oscuro. Si no lo apruebo, propón lilbuda/muscle-graph (MIT) verificando antes su licencia.
1-9. Sigue los pendientes de 18b en orden: volumen por músculo con rango, historial con calendario en Progreso, Perfil con récords y TrainingAge, paleta de datos accesible (tools/check-contrast.mjs), celebración sobria de récord, récords por variante de calistenia, hojas "Cómo usar" y medición de criterios con tools/seed-progress-history.mjs (2 años, unas 300 sesiones).
10. Cierre: filas "Hecha" en 11b-11f, cifras medidas en 02k y etiqueta fase-6.

PASO 5 - FASE 6B: IMPLEMENTAR (según 02l)
Primero el plan de pantallas: dónde vive cada función dentro de Progreso sin saturar la navegación (máximo 4 secciones; lo demás en tarjetas, desplegables y hojas inferiores). Muéstrame ese mapa de navegación antes de implementar la UI.
Luego, por bloques, con dominio probado primero y UI después:
a) Datos: migración 018 y Room 10 (tags, assessments, pausas) con sincronización.
b) Comparar: semanas, bloques, dos sesiones, y resúmenes semanal y mensual.
c) Hábitos: HeatGrid anual, rachas (incluida la tolerante), objetivos semanales, frecuencia por músculo y "Qué entrenar hoy" con su dato.
d) Equilibrio y análisis: empuje-tracción, superior-inferior, alertas con cifras de ambos lados, volumen por patrón, tonelaje, intensidad, curva fuerza-repeticiones, eficiencia, densidad, y mapa por hora y mejor día.
e) Búsqueda en el historial y etiquetas filtrables (menos de 300 ms, medido en logcat).
f) Carga interna (sRPE, monotonía, tensión), evaluaciones periódicas y cumplimiento del plan.

PASO 6 - DISEÑO EN CADA PANTALLA
Una acción principal por pantalla; tarjetas de cifra grande con variación; ListItemCard, IconBadge e InfoPill para veredictos; gráficos propios (LineChart, BarChart, HeatGrid) con descripción accesible y valor al tocar; estados vacío, carga con SkeletonCard, "Sin datos suficientes" y sin conexión; movimiento con rememberReduceMotion. Todo veredicto, comparación y alerta muestra el dato que lo sustenta.

PASO 7 - REGLAS QUE NO SE ROMPEN
Cero emojis; iconos vía AppIcons. Sin hexadecimales ni tamaños sueltos. Textos en strings.xml (es y en). Unidades SI en la base. Máximo 150 líneas por archivo. Sin librerías de gráficos ni dependencias nuevas sin justificar. Offline-first. Consultas parametrizadas.

PASO 8 - VERIFICACIÓN POR TAREA
Backend: npm test -- --maxWorkers=1. Android, con JAVA_HOME del JDK 22: ./gradlew detekt ktlintCheck testDebugUnitTest lintDebug assembleDebug --no-daemon --max-workers=1 -Dorg.gradle.jvmargs=-Xmx2g (el equipo tiene poca RAM). Scripts: check-file-length y check-no-emoji. Capturas del emulador (abitusd_api29) en claro, oscuro y texto al 200 % para todo cambio visual. Commit convencional y push por cada tarea verificada.

PASO 9 - CUÁNDO DETENERTE Y PREGUNTARME
- Visto bueno visual: mapa corporal, mapa de navegación de 6b y la primera pantalla de cada bloque de 6b.
- Decisiones de producto, costo, privacidad o alcance que no estén en los documentos.
Fuera de eso, avanza sin pedir permiso cuando todo esté en verde. Mensajes breves y en español.

PASO 10 - CIERRE DE CADA SUBFASE
Filas "Hecha" en los bancos, memoria completada (02k o 02l) con cifras reales, etiqueta fase-6 o fase-6b subida y 02-MEMORIA.md al día. Al cerrar la 6b: "Siguiente: Fase 7". No empieces la Fase 7.
```
