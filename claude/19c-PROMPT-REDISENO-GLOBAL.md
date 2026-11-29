# 19c - Prompt de rediseño global de la app (antes de seguir las Fases 6 y 6b)

Se pega en una sesión nueva de Claude Code abierta en `C:\Abitus-D`. Decisión del autor (2026-11-29): rediseñar toda la app antes de seguir con los pendientes de la Fase 6 y con la 6b, para que las pantallas nuevas nazcan con el diseño final. Alcance: evolución del estilo aprobado, no una dirección visual nueva. Al terminar se retoma `19b`.

## Prompt

```
Rediseño global de Abitus-D: evoluciona el diseño de TODAS las pantallas de la app para que sea más bonita, ordenada y detallada, antes de seguir con las Fases 6 y 6b.

ALCANCE Y LÍMITES
- Evolución del estilo aprobado, no una dirección nueva: se mantienen la paleta, Roboto y el estilo de tarjetas con icono, desplegables y hojas inferiores (05b, 05c, 05d). Se pulen jerarquía, espaciado, componentes, detalle, estados, movimiento y consistencia.
- Solo la capa de presentación: no cambies modelos, repositorios, sincronización, navegación lógica ni cálculos. La sesión activa (ActiveSession) debe seguir registrando igual, sin conexión.
- El mapa corporal MuscleMap está aprobado (02k): integra su pantalla al estilo nuevo, pero no cambies la ilustración.
- Si encuentras cambios sin commit de otra tarea, no los toques: avísame.

PASO 1 - LEE ANTES DE ACTUAR
CLAUDE.md, claude/02-MEMORIA.md, claude/02b-MEMORIA-DECISIONES-2.md, claude/03-REGLAS-DE-ORO.md, claude/12-DECISIONES-PENDIENTES.md, claude/05-UI-UX.md, claude/05b-UI-TOKENS.md, claude/05c-UI-COMPONENTES-Y-MOVIMIENTO.md, claude/05d-UI-DIRECCION-VISUAL.md, claude/09-FRONTEND-ANDROID.md, claude/17-CALIDAD-Y-PRUEBAS.md, claude/19-PROMPT-REDISENO.md (rediseño anterior) y claude/02k-MEMORIA-FASE-6.md. Revisa core/designsystem completo antes de crear nada. La documentación del proyecto manda sobre cualquier skill, agente o plugin, incluido superpowers.
Registra en 02-MEMORIA.md la decisión del autor (2026-11-29): rediseño global antes de seguir 6 y 6b.

PASO 2 - SKILLS (criterio de diseño; el código es Kotlin + Compose)
- ui-ux-pro-max: stack jetpack-compose y guías UX (jerarquía, formularios, listas, dashboards, estados).
- frontend-design: solo criterio estético para que no se vea genérica; no código web.
- design-system: que no quede ningún color, tamaño ni forma fuera de los tokens.
- superpowers: writing-plans y verification-before-completion. Si su flujo choca con el proyecto, gana el proyecto.
- NO uses skills de React, React Native, Next.js, Vercel, Tailwind ni shadcn.

PASO 3 - AGENTES
- ux-researcher y ui-designer: auditoría, jerarquía de cada pantalla y consistencia entre pantallas.
- kotlin-specialist: implementación en Compose.
- accessibility-tester: contraste AA en claro y oscuro, 48 dp, texto al 200 % (la barra inferior hoy corta sus etiquetas) y TalkBack.
- performance-engineer: fluidez de listas, animaciones y gráficos.
- code-reviewer: revisión de cada grupo contra las reglas de oro.

PASO 4 - PANTALLAS (todas)
1. Acceso: Welcome, Register, Verify, Login y recuperación.
2. Onboarding y perfil del atleta: Athlete.
3. Inicio: Home, y la barra inferior y la superior.
4. Entrenar: Train, RoutineEditor, ProgramEditor y calendario.
5. Biblioteca: Library, ExerciseDetail y OwnExerciseForm.
6. Sesión: PreSession, ActiveSession, Summary e History.
7. Reloj: Clock y Glossary.
8. Progreso: ProgressScreen y sus pestañas, con el mapa MuscleMap.
9. Perfil, ajustes, legal y créditos: Profile y LegalDocument.

PASO 5 - MÉTODO
1. Auditoría: capturas del emulador de cada pantalla en claro y oscuro; lista de problemas por pantalla y prioridad en un archivo nuevo claude/05e-UI-AUDITORIA-GLOBAL.md (máximo 150 líneas).
2. Propuesta de evolución: qué cambia en tokens, tipografía, componentes y patrones, como actualización de 05c y 05d. ESPERA MI VISTO BUENO.
3. Sistema de componentes: mejora los de core/designsystem (tarjetas, botones, campos, chips, listas, encabezados, barras, hojas, diálogos, esqueletos, estados vacíos y de error, gráficos) sin duplicar ninguno.
4. Pantalla piloto: Inicio, con capturas antes y después. ESPERA MI VISTO BUENO.
5. Resto de pantallas, un grupo del PASO 4 por vez: implementa, verifica, saca capturas antes y después, haz el commit y sigue. Detente solo si un grupo cambia algo que no estaba en la propuesta aprobada.
6. Pasada final: accessibility-tester, performance-engineer y code-reviewer sobre toda la app, y corrige lo que encuentren.

PASO 6 - REGLAS QUE NO SE ROMPEN
Cero emojis; iconos vía AppIcons. Sin hexadecimales ni tamaños sueltos. Textos en strings.xml (es y en). Máximo 150 líneas por archivo. Sin dependencias nuevas sin justificarlas. Movimiento con rememberReduceMotion. Nada depende solo del color.

PASO 7 - VERIFICACIÓN POR GRUPO
Backend sin cambios esperados. Android, con JAVA_HOME del JDK 22: ./gradlew detekt ktlintCheck testDebugUnitTest lintDebug assembleDebug --no-daemon --max-workers=1 -Dorg.gradle.jvmargs=-Xmx2g (el equipo tiene poca RAM). Scripts: check-file-length y check-no-emoji. Capturas del emulador (abitusd_api29) en claro, oscuro y texto al 200 %. Commit convencional y push por grupo verificado.

PASO 8 - CRITERIOS DE ACEPTACIÓN
- Todas las pantallas usan los componentes y tokens, sin valores sueltos.
- Pruebas, linters y scripts en verde; sin regresiones de comportamiento ni del modo sin conexión.
- Contraste AA en ambos temas, objetivos táctiles correctos y nada cortado al 200 %.
- Fluidez aceptable en el emulador.

PASO 9 - CIERRE
Actualiza 02-MEMORIA.md y 05e con lo hecho y las cifras verificadas, etiqueta Git rediseno-global y entrégame un informe corto: qué cambió, capturas antes y después, decisiones y pendientes. Después NO sigas solo: dime que el siguiente paso es claude/19b-PROMPT-FASE-6-Y-6B.md desde el pendiente que indique la memoria (el PASO 4.0 de 19b, sobre el mapa, ya está resuelto con MuscleMap).
```
