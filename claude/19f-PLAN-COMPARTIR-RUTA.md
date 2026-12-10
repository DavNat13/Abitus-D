# Plan: compartir actividad (zona segura, galería, plantillas, badges y videos)

## Contexto
Al compartir una actividad en historia de Instagram, el encabezado (logo "Abitus" y la modalidad: carrera, caminata, etc.) queda en la parte superior de la imagen, donde la historia pone su barra de perfil. No se ve. Además no hay "Guardar en galería" ni acciones rápidas: hoy solo existe "Compartir" (hoja del sistema). El autor pegó una lista de unas 25 variantes de plantillas, badges, gráficos y videos, más acciones de exportación. Se implementa por fases.

## Estado actual (leído, sin cambios)
- Hoja: `feature/cardio/ui/summary/ShareImageSheet.kt` (118 líneas): vista previa, formato (`ShareFormat`), plantilla (`ShareTemplateGrid`), botón Compartir (`ShareImage.share`) y `ShareVideoSection`.
- Exportar: `ShareImage.kt` (`render`, `share`: PNG en caché, FileProvider, selector del sistema).
- Dibujo: `ShareCanvas.kt`. Constantes: `WATERMARK_Y = 56`, `TITLE_Y = 150`, `DATE_Y = 218`, `HEADER = 250`, `FOOTER = 470`, `ROUTE_MARGIN = 140`. Formatos en `ShareStyle.kt`: Story 1080x1920, Portrait 1080x1350, Square, Landscape 1440x1080.
- Plantillas: `ShareTemplate.kt` (Complete, Light, Colour, RouteOnly, FiguresOnly, Night, Column). Figuras: `ShareFigures.kt`. Fondos transparentes ya existen (`ShareBackground.Clear`).
- Video ya existe: `ShareVideo.kt`, `ShareVideoCanvas.kt`, `ShareVideoPreview.kt`, `ShareVideoSection.kt`, `ShareEncoder.kt`. Revisar antes de añadir el flyover.
- `minSdk = 29`: guardar en galería con MediaStore no necesita permiso de escritura.

## Decisiones tomadas
- "Copiar enlace": deep link `abitusd://activity/<id>`. Sin costo. Solo abre la actividad si la persona tiene la app. No hay página pública.
- Alcance: todas las fases, en orden. Cada fase se entrega y verifica antes de la siguiente.

## Fase 1: zona segura, guardar y acciones (el arreglo principal)
1. **Zona segura en Story.** En formato Story, bajar el encabezado unos 260 px (aprox. 14 % de 1920) y dejar libres unos 340 px abajo para la respuesta de la historia. La ruta y las figuras usan ese mismo recuadro. Constantes por formato en `ShareStyle.kt`. Portrait, Square y Landscape no cambian.
2. **Guardar en galería.** `ShareImage.saveToGallery(context, bitmap)` escribe PNG en `MediaStore.Images` (carpeta `Pictures/Abitus-D`). Botón "Guardar" en la hoja.
3. **Barra de acciones rápidas** en la hoja: Guardar, Copiar imagen (`ClipboardManager` con URI del FileProvider), Copiar enlace (`abitusd://`), Más (selector del sistema, ya existe). Atajos a Instagram Stories y WhatsApp con `setPackage`; se ocultan si la app no está instalada.
4. **Plantillas de grilla y ticket:** Grilla de 3 columnas (ícono, logo, Distancia, Ritmo, Duración), Grilla de 6 métricas (agrega Elevación máxima, Desnivel, Duración total), Ticket (ruta arriba; abajo logo y lista con líneas punteadas), Ruta central + 3 métricas inferiores. Cada una es un `ShareLayout` nuevo.
5. **Transparencia:** PNG con alfa al guardar y al copiar en las plantillas transparentes.

## Fase 2: badges, columnas y gráficos
1. **Badges:** Récord personal (trofeo con destellos, distancia del récord, tiempo, ritmo, logo); Hora de inicio (píldora "HORA DE INICIO" con la hora); Ubicación (ciudad grande + región en mayúsculas; reusa `ShareCity.kt`); Ticket de fecha (recuadro con borde zigzag, día de la semana y número); Nube de etiquetas (píldoras con cada dato).
2. **Gráfico de parciales por km** (barras horizontales proporcionales a la velocidad, tiempo a la derecha). Reusa `BarTable.kt` y los parciales existentes.
3. **Columnas verticales rotadas 90 grados** (logo arriba a la izquierda, métricas en el margen derecho, leídas de abajo hacia arriba), con y sin ruta al centro.
4. **Banner con título de la sesión** (fondo sólido u oscuro; ícono + nombre personalizado + 3 métricas).
5. **Columna central:** 6 métricas apiladas al centro, con ruta de fondo tenue y sin ruta.
6. **Ruta inferior + 3 métricas apiladas** (datos arriba, ruta junto al logo abajo) y **Solo ruta + logo**.

## Fase 3: videos
1. Revisar lo que ya hace `ShareVideo*.kt` y `ShareEncoder.kt`. Lo nuevo: **Repetición 2D** (mapa cartográfico que dibuja la ruta) y **Flyover 3D** (sobrevuelo del terreno).
2. Antes de implementar el flyover: confirmar fuente de teselas y costo cero (OpenFreeMap ya se usa en `ShareBasemap.kt`), tiempo de render y tamaño del MP4. Si no cumple, dejarlo fuera y decirlo al autor.

## Archivos críticos
- Existentes: `ShareImageSheet.kt`, `ShareImage.kt`, `ShareCanvas.kt`, `ShareStyle.kt`, `ShareTemplate.kt`, `ShareTemplateGrid.kt`, `ShareFigures.kt`, `ShareBasemap.kt`, `ShareCity.kt`, `BarTable.kt`.
- Nuevos (ejemplo; dividir para no pasar de 150 líneas): `ShareSave.kt`, `ShareQuickActions.kt`, `ShareLayoutGrid.kt`, `ShareLayoutTicket.kt`, `ShareLayoutBadges.kt`, `ShareLayoutRotated.kt`, `ShareLayoutSplits.kt`.
- Manifiesto: intent-filter `abitusd://activity` y ruta que abre el detalle.
- Textos: `res/values/strings_cardio*.xml` y `values-en`. Sin texto fijo en código. Sin emojis; iconos del sistema de iconos.

## Skills y agentes para la implementación
- **Skill `ui-ux-pro-max`:** revisar jerarquía, contraste y legibilidad de cada plantilla antes de aprobarla.
- **Skill `dataviz`:** para el gráfico de parciales por km y la columna de métricas.
- **Skill `brand`:** que los colores y la tipografía de las plantillas sigan la identidad de Abitus-D.
- **Skill `verification-before-completion`:** comprobar con evidencia (captura, prueba) antes de dar por terminada cada fase.
- **Skill `ship-local`:** commit y push al final de cada fase.
- **Agente `ui-designer`** (sonnet): diseña el boceto de cada plantilla y su recuadro seguro antes de codificar.
- **Agente `kotlin-specialist`** (haiku): implementa en Compose y Canvas, y ajusta tamaños.
- **Agente `test-automator`** (haiku): pruebas unitarias del recuadro seguro, del mapeo de plantillas y de guardar.
- **Agente `accessibility-tester`** (haiku): contraste, descripciones y textos en español e inglés.
- **Agente `code-reviewer`** (sonnet): revisión antes de cada commit.
- Modelo: haiku por defecto; sonnet para diseño y revisión; opus solo si hace falta.

## Verificación por fase
- Compilar y pruebas: `./gradlew assembleDebug testDebugUnitTest` desde `android/`. No ejecutar `ktlintFormat` (reformatea archivos ajenos); ktlint solo en los archivos tocados.
- Controles: `node tools/check-no-emoji.mjs`, `node tools/check-file-length.mjs`, `node tools/check-contrast.mjs`.
- Emulador: capturas de cada plantilla en Story, Portrait y Square; captura de la zona segura de Story (logo y modalidad bajo el recuadro); guardar y encontrarla en Pictures/Abitus-D; copiar imagen y pegarla en otra app.
- Sin verificar: Instagram real (no hay cuenta en el emulador). Se verifica con la captura del recuadro seguro.

## Prompt para otro chat
Copia el bloque en un chat nuevo:

> Implementa la Fase 1 del plan en `claude/19f-PLAN-COMPARTIR-RUTA.md`. Repo `C:\Abitus-D`, app en `android/`. Lee antes `CLAUDE.md` y `claude/02-MEMORIA.md`. Usa haiku por defecto, sonnet para diseño y revisión, y las skills y agentes de la sección "Skills y agentes". No ejecutes `ktlintFormat`. Entrega cada paso con commit y push a `main`, y actualiza `claude/02-MEMORIA.md`. Al final, di qué quedó verificado y qué no.
