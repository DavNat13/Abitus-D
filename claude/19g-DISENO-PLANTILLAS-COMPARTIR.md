# 19g - Diseño de las plantillas de compartir (v2)

Especificación para el agente que implementa. Sustituye la composición de las plantillas descritas en `19f` y corrige los defectos que reporta el autor. No cambia el código de la ruta (`ShareRoute.kt`: azul sólido, sin borde, sin contorno; no reintroducir).

Código afectado: `android/app/src/main/java/com/abitusd/app/feature/cardio/ui/summary/` (`ShareHeader`, `ShareLayouts`, `ShareLayout*`, `ShareFigures`, `ShareText`, `ShareCanvas`, `ShareCardBuilder`). Límite de 150 líneas por archivo: las primitivas de la sección 1 van en archivos propios.

## 0. Diagnóstico: por qué se ven mal hoy

| Defecto observado | Causa en el código | Corrección |
|---|---|---|
| Jerarquía plana: etiqueta (28) y valor (100) compiten y el título (84) pesa más que las cifras | Etiqueta ENCIMA del valor, con 96 px de hueco; las tres cifras con el mismo tamaño; título de actividad en la cabecera | Valor primero y grande, etiqueta DEBAJO a 36 px, la distancia es la cifra héroe, el título desaparece (sección 1.2 y 1.3) |
| Texto sobre la ruta | `StackRoute` pinta la ruta al 35 % detrás de 6 filas; `Full` coloca cifras y ruta en la misma franja | Cada elemento tiene su zona; la ruta nunca comparte rectángulo con texto (sección 1.6) |
| Cabecera ruidosa | Título de la sesión (que muestra "Carrera") + fecha + logo en alturas distintas por plantilla | Una sola cabecera: logo, fecha, ciudad (sección 2) |
| Cifras flotando sin estructura (Grid) | Baldosas de 300 px sin líneas, etiqueta a 80 px del valor, bloque centrado al azar | Banda enmarcada con filetes y divisores (sección 1.4) |
| Cápsulas desiguales (Pills) | Anchos por contenido, baselines por tanteo (`cy - size*0.1`) | Cuadrícula de dos columnas de ancho igual, pastilla héroe a todo el ancho |
| Parciales ilegibles | Barras casi iguales, sin pista, texto sin tamaño mínimo, 40 parciales no caben | Pista gris detrás de la barra, escala relativa, modo compacto (sección 17) |
| Columnas rotadas amontonadas | 6 columnas de 88 px, todas del mismo peso, la ruta se queda sin espacio | 3 columnas con ruta, 6 sin ruta, la primera más grande (secciones 18 y 19) |
| Insignias sueltas (Hora, Ubicación, Ticket) | Posiciones con números sueltos (`+210`, `+340`, `-260`) | Esqueleto único "insignia-póster" (sección 13) y ticket con posiciones fijas dentro de su marco (sección 16) |

## 1. Primitivas compartidas

Todo en px base (lienzo 1080 de ancho, `u = min(w,h)/1080`; en Landscape `u = 1` y el contenido se centra en 936 px). Valores verticales dados para Story; ver 1.7 para otros formatos.

### 1.1 Zonas y rejilla

- `P = 72` margen lateral; `CW = 936` ancho de contenido, centrado en `w/2`.
- Zona de contenido `[Z0, Z1]`:
  - `Z0 = top + (safeTop > 0 ? 0 : 72)`; en Story `Z0 = 260`.
  - `Z1 = bottom - (safeBottom > 0 ? 0 : 72)`; en Story `Z1 = 1580`. Con mapa de fondo, restar además 48 por la línea de crédito.
  - Alto `H = Z1 - Z0` (Story 1320).
- Escala de espaciado, múltiplos de 8: 8, 16, 24, 32, 48, 64, 72, 96. Hueco pequeño 24, medio 48, grande 72. Hueco entre cifras apiladas: 64.
- Ninguna plantilla pinta fuera de `[Z0, Z1]` ni fuera de `[P, w-P]` (excepto fondos, mapa y la línea de crédito).

### 1.2 Escala tipográfica

| Rol | Tamaño | Estilo |
|---|---|---|
| Héroe | 192 | negrita, numerales tabulares (`tnum`) |
| Display | 128 | igual |
| Valor L / M / S / XS | 96 / 80 / 64 / 52 | igual |
| Unidad (km, /km) | 0,42 x valor, mínimo 22 | normal, 70 % de opacidad, misma línea base, a 8 px del número |
| Etiqueta | 26 (30 si el valor es 128 o más) | mayúsculas, tracking 0,18, 70 % de opacidad |
| Meta (fecha, ciudad) | 30 | mayúsculas, tracking 0,18, 70 % de opacidad |
| Título de sesión (solo Banner) | 112 | negrita, mayúsculas y minúsculas |

Reglas: ningún texto menor de 22 px tras escalar. Un solo peso de color por rol: valores a 100 % del color de texto, etiquetas, unidades y metas al 70 % (`ShareText.paint(muted = true)`). Una sola cifra héroe por tarjeta. Un solo acento: azul de ruta `colors.route`, solo en ruta, barras de parciales y la barra de acento (1.5).

### 1.3 Celda de cifra (`FigureCell`)

Un valor con su etiqueta, siempre en este orden vertical: valor y debajo etiqueta.

- Línea base del valor `vb`. Altura de mayúscula del valor `0,72 x S`.
- Etiqueta: línea base `vb + max(36, 0,25 x S)`.
- Altura del bloque (de la parte alta del valor a la línea base de la etiqueta): `0,72 x S + max(36, 0,25 x S)`.
- Valor y unidad se miden juntos (número a `S`, unidad a `0,42 S`) y se ajustan con `ShareText.fitSize` al ancho de la celda; en una fila o apilado, todos los valores del mismo nivel comparten el mismo tamaño (el menor que quepa).
- Alineación: la de la plantilla (centro salvo Banner, Ticket, Splits, columnas).

### 1.4 Banda de cifras (`FigureBand`)

Fila (o filas) de cifras enmarcada con filetes; sustituye a las baldosas de Grid y a la fila inferior de ClearFull.

- Filete horizontal 2 px, color de texto al 45 %, ancho `CW`, arriba de cada fila y debajo de la última.
- Una fila tiene `m = min(3, n)` celdas; ancho de celda `cw = min(312, CW / m)`; el grupo se centra.
- Divisores verticales entre celdas: 2 px, color de texto al 45 %, inset vertical 24 dentro de la fila.
- Celda: relleno vertical `padV` arriba y abajo, bloque de 1.3 centrado horizontalmente. Alto de fila `2 x padV + 0,72 S + 36`.
- Con 4 a 6 cifras (solo Grid6) hay dos filas con el mismo `cw`; la segunda, si tiene menos de tres, se centra y sus divisores solo van entre sus celdas. Los filetes se comparten entre filas.

### 1.5 Otros componentes

- Barra de acento: 120 x 8, radio 4, `colors.route`. Se usa en las plantillas sin ruta (StartTime, Location) como único toque de color.
- Filete discreto: 2 px, texto al 45 %.
- Disco de insignia: círculo de 168 px con el relleno de pastilla (1.8) y la insignia de 96 px dentro, teñida con el color de texto.

### 1.6 Zona de ruta (`RouteZone`)

- Es un rectángulo propio entre dos zonas de texto; la ruta se ajusta con `fitRoute` con 24 px de margen interior y se centra. Nadie más pinta ahí.
- Altura máxima 62 % de `H`; si la zona es mayor, se centra verticalmente en ella.
- Sin ruta (menos de 2 puntos): la zona desaparece y la plantilla cae a la variante indicada en su sección.
- Con fondo de mapa la ruta la dicta la proyección: el encuadre del mapa (`ShareBasemap`) debe calcularse con la `RouteZone` como caja, no con la tarjeta completa, para que no choque con el texto.

### 1.7 Otros formatos

`v = min(1, H / 1320)`. Todas las alturas, huecos y tamaños de este documento se multiplican por `v` (los tamaños de texto, con suelo de 22 px). Portrait (H 1206, v 0,91), Square y Landscape (H 936, v 0,71). Si aun así el contenido no cabe, el orden de recorte es: filas de extras de abajo arriba, nunca la cifra héroe.

### 1.8 Texto sobre fondo transparente

Texto blanco con sombra translúcida negra (`SHADOW_COLOR` actual, 50 %). Cambio: radio de sombra `max(0,12 x tamaño, 6 px)` y, para textos de 40 px o menos, alfa 60 % (`0x99000000`); sin eso la etiqueta de 26 px al 70 % se pierde sobre fotos claras. Filetes y divisores: sin sombra. Dentro de pastillas con relleno propio (Pills, disco de insignia) el texto se pinta sin sombra.

Relleno de pastilla: si el texto es claro, negro al 40 %; si es oscuro, blanco al 55 %.

### 1.9 Datos

- Lista de cifras `F`, en este orden: distancia, ritmo, duración, y después los extras tal como llegan en `card.extra` (desnivel, altitud máxima, duración total). Se elimina la reordenación de `gridExtra` de `ShareLayouts`.
- Se descarta cualquier cifra cuyo valor sea el marcador "sin dato" (`share_value_none`). Así `n` va de 1 a 6.
- Valor y unidad: la cifra pasa de `Pair<String,String>` a `ShareFigure(label, value, unit)` en `ShareCardBuilder` (unidad vacía en duración y metros que ya llevan texto). Si no se hace el cambio, separar en el último espacio solo cuando el último token es la unidad conocida.
- `ShareCard.date` y `ShareCard.place` (puede estar vacía) alimentan la cabecera. Ningún texto de modalidad en ninguna plantilla: se elimina `card.title` de `ShareHeader` y de la plantilla Column; el título solo lo usa Banner y solo si es personalizado.
- `ShareCard.title` debe llegar vacío cuando es el nombre automático de la modalidad. En `ShareCardBuilder` pasar `title = row.title` solo si `row.title` no coincide con el nombre por defecto de `CardioLabels` para ese tipo (en cualquier idioma); si no, cadena vacía. Un test lo comprueba.

## 2. Cabecera compartida (regla 2)

Plantillas: FiguresOnly, ClearFull, StackPlain, StackRoute, Ticket, Grid3. Se extiende, por coherencia, a Grid6 y Pills. Alineación centrada.

| Elemento | Posición (relativa a Z0) | Tamaño |
|---|---|---|
| Lockup (`ShareLogo.draw`, variante por contraste) | arriba en `0`; alto 44 (ancho 244) | marca |
| Fecha (`card.date`) | línea base `Z0 + 90` | meta 30, mayúsculas, 70 % |
| Ciudad (`card.place`) | línea base `Z0 + 134`, solo si no está vacía | meta 30, mayúsculas, 70 % |

- Alto de la cabecera: `HEADER_H = 144` con ciudad, `100` sin ciudad. El cuerpo empieza en `Z0 + HEADER_H + 48`.
- Fecha y ciudad se ajustan al ancho `CW` (mínimo 22 px). Sin lockup (`card.logos == null`) se usa `card.watermark` en el mismo lugar.
- Un único objeto `ShareHeader.draw(...)` devuelve el `RectF` ocupado para que el resto calcule su cuerpo y los tests lo verifiquen. Se elimina el logo inferior de FiguresOnly, Ticket y Full transparente (el logo ya va arriba).

## 3. FiguresOnly ("Solo cifras")

Fondo transparente, sin ruta. Póster tipográfico de las tres cifras base.

| Zona | Y (Story, rel. Z0) | Contenido |
|---|---|---|
| Cabecera | 0 a 144 | sección 2 |
| Cuerpo | 192 a 1320 | bloque de cifras centrado vertical y horizontalmente, subido 24 px (centro óptico) |

- Cifras: `F[0..2]` (solo las tres base). Primera: héroe 192 con etiqueta 30; las demás: display 128 con etiqueta 26. Con una sola cifra, héroe 192.
- Bloque: 3.1 distancia (186 de alto: 138 + 48), hueco 64, ritmo (128: 92 + 36), hueco 64, duración (128). Total 570, centrado en el cuerpo.
- Alineación: centro. Sin filetes.
- Casos: 1 a 3 cifras; sin ciudad, la cabecera mide 100 y el cuerpo sube 44.

## 4. ClearFull ("Transparente"; también Completa, Clara, Colorida y Nocturna)

Cabecera, ruta y una banda de tres cifras abajo.

| Zona | Y (rel. Z0) | Contenido |
|---|---|---|
| Cabecera | 0 a 144 | sección 2 |
| Ruta | 192 a (`bandTop - 48`) | `RouteZone` (Story: 192 a 1058, 866 de alto, tope 62 % = 818) |
| Banda | `bandTop = H - 166` hasta `H` | `FigureBand` de 1 fila, `F[0..2]`, valor M 80, `padV = 36`; el filete inferior queda en `Z1` |

- La ciudad ya no va debajo de las cifras (la cabecera la lleva): se elimina `ShareFigures.place`.
- Sin ruta: cae a la composición de Grid3 (sección 7). Sin ciudad: la ruta gana 44 px.
- En mapas (Completa, Clara, Colorida, Nocturna) se mantiene el velo `ShareScrim` solo detrás de la banda y de la cabecera.

## 5. StackPlain ("Cifras centradas")

Todas las cifras en una columna central, sin ruta.

| Zona | Y (rel. Z0) | Contenido |
|---|---|---|
| Cabecera | 0 a 144 | sección 2 |
| Cuerpo | 192 a 1320 | columna de cifras centrada (centro óptico menos 24) |

- Cifras: `F` completo (1 a 6). Primera: display 128; las demás: valor M 80 si `n >= 4`, valor L 96 si `n <= 3`.
- Hueco entre bloques: 64. Alto con seis cifras: 128 + 5 x 94 + 5 x 64 = 918 (cabe en 1128; margen de 105 por arriba y abajo).
- Si el bloque no cabe (formatos bajos), primero se reduce el hueco hasta 40, luego el tamaño de 8 en 8.
- Alineación: centro.

## 6. StackRoute ("Cifras con ruta")

Ruta arriba, tres cifras abajo, sin superposición (antes la ruta iba detrás de seis filas).

| Zona | Y (rel. Z0) | Contenido |
|---|---|---|
| Cabecera | 0 a 144 | sección 2 |
| Ruta | 192 a `figTop - 56` | `RouteZone`; en Story 192 a 863 (671 de alto) |
| Cifras | `figTop` a `H` | pila centrada de `F[0..2]` |

- Pila: primera valor héroe reducido 112 (etiqueta 36), las demás valor M 80; hueco 48. Alto con tres cifras 117 + 48 + 94 + 48 + 94 = 401; `figTop = H - 401`.
- Solo cifras base; los extras no se muestran aquí (para eso está StackPlain).
- Sin ruta: se comporta como FiguresOnly (sección 3). Con 1 o 2 cifras la pila baja de alto y la ruta crece hasta el tope de 62 %.

## 7. Grid3 ("Cuadrícula 3")

Fondo transparente, sin ruta.

| Zona | Y (rel. Z0) | Contenido |
|---|---|---|
| Cabecera | 0 a 144 | sección 2 |
| Cuerpo | 192 a 1320 | una `FigureBand` centrada verticalmente (centro menos 24) |

- Banda: `F[0..2]`, valor L 96, `padV = 48`, alto 201 (96 + 69 + 36). `cw = 312`.
- Con 2 cifras la banda mide 624 y se centra; con 1, una celda con valor héroe 128 (alto 96 + 92 + 36 = 224).
- Los tres valores comparten tamaño (el menor que quepa en 0,9 x `cw`).

## 8. Grid6 ("Cuadrícula 6")

Fondo oscuro sólido (`ShareBackground.Dark`). Misma banda que Grid3, con dos filas.

| Zona | Y (rel. Z0) | Contenido |
|---|---|---|
| Cabecera | 0 a 144 | sección 2 |
| Cuerpo | 192 a 1320 | `FigureBand` de dos filas centrada |

- Fila 1: `F[0..2]`, valor 88, `padV = 48` (alto 195). Fila 2: `F[3..5]`, valor 72, `padV = 48` (alto 184). Alto total con tres filetes: 195 + 184 + 6 = 385.
- Orden: distancia, ritmo, duración / desnivel, altitud máxima, duración total.
- Con 3 cifras o menos: es Grid3. Con 4 o 5, la fila 2 tiene 1 o 2 celdas centradas.

## 9. Ticket

Ruta arriba, lista tipo ticket abajo. Fondo transparente.

| Zona | Y (rel. Z0) | Contenido |
|---|---|---|
| Cabecera | 0 a 144 | sección 2 |
| Ruta | 192 a `listTop - 48` | `RouteZone`; con 6 filas: 192 a 744 (552 de alto) |
| Lista | `listTop = H - n x 88` a `H` | una fila por cifra de `F` (1 a 6) |

- Fila de 88: etiqueta (26, a la izquierda, `P`) y valor (valor XS 52 + unidad, alineado a la derecha en `w - P`) comparten línea base `rowTop + 62`.
- Filete superior (perforación): discontinuo 14/10, 3 px, texto al 45 %. Entre filas, discontinuo 2 px al 45 %. Sin filete tras la última fila.
- Etiquetas con ancho máximo 45 % de `CW`; valor con ancho máximo 50 %.
- Sin ruta: sin `RouteZone`; el paso de fila sube a 120 y la lista se centra en el cuerpo.

## 10. Grid y bandas: reglas comunes a 4, 7 y 8

- Los filetes y divisores se dibujan antes que el texto; el texto nunca los cruza (cada celda mide al menos 0,9 x `cw` de ancho útil).
- Unidad pequeña pegada al número en la misma línea base; si no cabe a ese tamaño, baja el tamaño de toda la fila.

## 11. Banner

Fondo: azul de ruta sólido (`colors.route`, cuyo contraste con blanco es 10,1 a 1); texto blanco; lockup variante clara. Es la plantilla de marca. (Antes el fondo era `ink`; el azul de ruta sobre `ink` da 1,7 a 1.) Si el autor prefiere conservar el fondo oscuro, no usar acento azul en esta plantilla.

| Zona | Y (rel. Z0) | Contenido |
|---|---|---|
| Barra superior | 0 a 72 | lockup a la izquierda (alto 40); fecha a la derecha (meta 28, alineada al centro del lockup) |
| Filete | 72 | 2 px blanco al 35 %, ancho `CW` |
| Titular | 144 a ~600 | con título: título 112 negrita, hasta 3 líneas (interlineado 1,08, ajusta hasta 72); ciudad debajo a 32 px (meta 30). Sin título: distancia como héroe 224 con su etiqueta |
| Banda de cifras | `H - 142` a `H` | filete superior 2 px; hasta 3 celdas alineadas a la izquierda, ancho `CW / m`, valor M 80, etiqueta debajo |

- Con título: la banda lleva `F[0..2]`. Sin título: el héroe es `F[0]` y la banda lleva `F[1..3]`.
- Alineación: izquierda, margen `P`. Sin divisores verticales.
- Casos: 1 cifra = solo el titular; sin ciudad ni título = héroe y banda.

## 12. Pills ("Etiquetas")

Pastillas de ancho igual en una cuadrícula de dos columnas.

| Zona | Y (rel. Z0) | Contenido |
|---|---|---|
| Cabecera | 0 a 144 | sección 2 (se retira la pastilla de fecha y la del logo) |
| Cuerpo | 192 a 1320 | pastillas centradas verticalmente (centro menos 24) |

- Pastilla héroe: `F[0]`, ancho 936, alto 200, valor L 96 (etiqueta 26). Bloque centrado verticalmente: línea base del valor `top + 117`, de la etiqueta `top + 153`.
- Resto (`F[1..]`): ancho 456, alto 136, hueco 24 en ambos ejes, columna izquierda en `P` y derecha en `P + 480`. Valor S 64; línea base del valor `top + 73`, etiqueta `top + 109`. Si queda una sola pastilla en la última fila, ocupa los 936 de ancho.
- Radio = alto / 2. Relleno según 1.8. Texto alineado a la izquierda con 40 px de relleno interior (ancho útil 376 en las medias). Sin borde.
- Alto con seis cifras: 200 + 24 + 3 x 136 + 2 x 24 = 680.

## 13. Esqueleto "insignia-póster" (StartTime y Location)

Mismo orden vertical en ambas; bloque centrado verticalmente en `[Z0, Z1 - 108]` y subido un 8 % del alto de esa zona.

| Elemento | Alto |
|---|---|
| Disco de insignia (1.5) | 168 |
| hueco | 40 |
| Eyebrow (solo StartTime: `card.startLabel` en meta 30) | cap 22 |
| hueco | 24 |
| Titular | StartTime: hora 240 negrita tabular; Location: ciudad |
| hueco | 48 |
| Barra de acento | 8 |
| hueco | 40 |
| Fecha (meta 30) y, si hay, ciudad (meta 30, +44) | |
| Lockup centrado abajo | alto 36, base en `Z1`, reservando 108 (`Z1 - 108` es el límite del bloque) |

## 14. StartTime ("Hora de inicio")

- Insignia `ShareBadge.StartTime` en su disco, eyebrow, hora (`card.startTime`, 240 px; con cinco caracteres mide unos 700 px), barra de acento, fecha, ciudad si existe, lockup abajo.
- Sin ciudad: se omite la línea; sin `startTime` la plantilla se oculta en el selector.
- Alto aproximado del bloque: 168 + 40 + 22 + 24 + 173 + 48 + 8 + 40 + 22 + 44 = 589.

## 15. Location ("Ubicación")

- Insignia `ShareBadge.Location`, sin eyebrow (el pin ya lo es), ciudad como titular: tamaño 128 negrita que se ajusta hasta 72 y parte en hasta dos líneas (interlineado 1,1) por palabras, ancho `CW`; barra de acento; fecha; lockup abajo.
- Sin ciudad (`place` vacío): se muestra la fecha como titular con el mismo estilo (sin pin) y se omite la línea de fecha inferior. Preferible: ocultar la plantilla en el selector cuando no hay ciudad.

## 16. DateTicket ("Ticket de fecha")

Marco de ticket (`ShareBadge.DateTicket`, proporción 3:4) centrado. Se dibuja a 600 x 800 y se escala `f = min(1, 0,7 x H / 800)`. Todas las posiciones son del marco (coordenadas 600 x 800, multiplicadas por `f`), texto en tinta de marca `#101632`, sin sombra (el marco es blanco).

| Elemento | Posición dentro del marco | Tamaño |
|---|---|---|
| Lockup oscuro | centrado, parte alta en y 72 | alto 36 |
| Filete | y 140, 360 de ancho centrado | 2 px, azul de ruta al 40 % |
| Día de la semana (`card.weekday`) | línea base y 250, centrado | 52 negrita, mayúsculas, tracking 0,12 |
| Número de día (`card.dayNumber`) | línea base y 560, centrado | 300 negrita tabular |
| Fecha (`card.date`) | línea base y 650, centrado, ajustada a 480 de ancho | meta 30, tinta al 70 % |
| Dientes del marco | desde y 740 | no escribir en esa franja |

- Centro del marco: `Z0 + 0,46 x H`. No hay lockup externo (ya va dentro).
- La ciudad no se muestra aquí.

## 17. Splits ("Parciales por km")

| Zona | Y (rel. Z0) | Contenido |
|---|---|---|
| Cabecera | 0 a 164 | lockup centrado (alto 44), título `card.splitsTitle` (56 negrita, línea base `Z0 + 108`), fecha (meta 30, línea base `Z0 + 152`) |
| Gráfico | 220 a 1320 | filas de parciales, centradas verticalmente (centro menos 24) |

- Columnas: índice a la izquierda en `P` (32, muted, tabular); barra desde `P + 72`; ritmo alineado a la derecha en `w - P` (44 negrita, tabular, sin unidad: el título la da). Ancho máximo de barra `CW - 72 - 176 - 24 = 664`.
- Fila: paso `pitch = clamp(zoneH / n, 52, 88)`. Barra de alto `min(44, 0,56 x pitch)`, radio 6. Línea base de textos: `cy + 0,36 x tamaño`.
- Pista: detrás de cada barra, rectángulo del ancho máximo y mismo alto en texto al 14 %. Da la escala y hace visible la barra azul sobre fondos oscuros.
- Longitud de barra relativa: `len = max * (0,25 + 0,75 x (s - smin) / (smax - smin))`, y `max` si `smax == smin`. Es una escala relativa (como la de Strava), no desde cero; declararlo en la descripción accesible.
- Modo compacto con más de 14 parciales: paso `zoneH / n` (mínimo 24), índice solo cada 5, ritmo solo en el más rápido y el más lento (negrita), barras sin texto en el resto.
- Menos de 2 parciales: ocultar la plantilla en el selector.
- Aviso de contraste: el azul `#0135A8` sobre fondo oscuro da 1,7 a 1 (sobre blanco 10,1 a 1). Con foto de fondo la pista y los valores en blanco sostienen la lectura; la barra sola no. Ver decisiones pendientes en la sección 21.

## 18. RotatedRoute ("Columna con ruta")

| Zona | Posición | Contenido |
|---|---|---|
| Cabecera izquierda | x `P`, y `Z0` a `Z0 + 144` | lockup (alto 40), fecha y ciudad apilados a la izquierda (meta 28), ancho máximo `bandX - P - 48` |
| Ruta | x `P` a `bandX - 48`, y `Z0 + 192` a `Z1` | `RouteZone` |
| Banda de columnas | `bandX` a `w - P`, y `Z0` a `Z1` | tres columnas rotadas |

- Columnas: `F[0..2]`; primera valor 88, las demás 64; etiqueta debajo en el sentido del texto rotado (a la derecha en pantalla).
- Rotación -90 grados (se lee de abajo arriba). Cada columna: valor con línea base en `xv`, caja entre `xv - 0,72 S` y `xv`; etiqueta con línea base en `xv + 36`. Ancho de columna `0,72 S + 36 + 6` y hueco entre columnas 40: pasos de 145 (primera) y 128 (resto); ancho total de la banda 361.
- Todas las columnas arrancan en `Z1` (el inicio del texto abajo) y crecen hacia arriba; el alto máximo es `Z1 - Z0`.
- `bandX = w - P - ancho de banda`. Ancho que queda a la ruta: 936 - 361 - 48 = 527.
- Sin ruta: se comporta como RotatedText.

## 19. RotatedText ("Columna de cifras")

- Misma cabecera izquierda y mismo método de columnas, sin ruta.
- Cifras: `F` completo (1 a 6). Primera valor 104 (paso 157), las demás 72 (paso 134); banda alineada a la derecha, ancho máximo 787 con seis.
- Debajo de la cabecera, a la izquierda de la banda, no se dibuja nada más (el vacío es intencional).

## 20. Verificación

Sin capturas de emulador, todo lo siguiente se puede comprobar con pruebas unitarias. Para medir texto sin Android, inyectar una interfaz `TextMeasurer` (por defecto `Paint.measureText`; en pruebas, 0,6 x tamaño x caracteres). Cada plantilla expone una lista de `Placed(kind, RectF)` (texto, ruta, insignia, barra, filete) antes de pintar; la pintura la consume.

1. Límites: para cada plantilla x `ShareFormat` (Story, Portrait, Square, Landscape) x `n` de 1 a 6 x con y sin ciudad, con y sin ruta, con y sin título: todo `Placed` queda dentro de `[P, w - P] x [Z0, Z1]`; en Story, `top >= 260` y `bottom <= 1580`.
2. Sin solapes: ningún rectángulo de texto cruza otro de texto, ni el de la ruta (`RouteZone`), ni el de una barra. Excepciones declaradas: texto dentro de su pastilla o disco; texto sobre su propio filete (no cruzado).
3. Sin texto de actividad: ningún texto pintado coincide con los nombres de modalidad de `CardioLabels` (es y en); `ShareCardBuilder` entrega `title` vacío si es el automático.
4. Orden de cifras: `F` empieza por distancia, ritmo, duración, y los extras siguen el orden de `card.extra`; se descartan los valores "sin dato".
5. Cabecera: en las seis plantillas de la regla 2 el lockup está más arriba que la fecha y la fecha más arriba que la ciudad; con `place` vacío la ciudad no se emite y el cuerpo sube 44.
6. Presupuesto vertical: la suma de alturas de cada plantilla con seis cifras y ciudad cabe en `H x v` (la tabla de cada sección es el presupuesto).
7. Tipografía: ningún tamaño efectivo menor de 22; etiquetas y unidades con alfa `0xB3`.
8. Ruta: `ShareRoute` sin contorno ni borde (una prueba que cuente las llamadas a `drawPath` de la ruta: una sola).
9. Contraste (`tools/check-contrast.mjs`): blanco sobre azul de ruta (Banner), tinta `#101632` sobre blanco (DateTicket), texto de la pastilla sobre su relleno, y la advertencia documentada de azul sobre oscuro.
10. Splits: longitud de barra monótona con la velocidad, entre 25 % y 100 % del máximo; modo compacto a partir de 15; 1 parcial oculta la plantilla.
11. Ticket y bandas: los filetes no se cruzan con texto (rectángulos de texto fuera de la banda de 2 px).

No se puede comprobar sin pantalla: el aspecto de la sombra sobre fotos reales, el render del VectorDrawable teñido, la lectura de texto rotado. Dejar capturas en emulador `abitusd_api29` para las 15 plantillas en Story y Square, con 1, 3 y 6 cifras.

## 21. Decisiones para el autor

- Banner con fondo azul de ruta en lugar de oscuro (recomendado, 10,1 a 1 con blanco).
- Barras de Splits y ruta en azul `#0135A8` sobre fondos oscuros: 1,7 a 1, por debajo del 3 a 1 que se pide a gráficos. La pista (14 %) mitiga; si se quiere más, una variante clara del azul solo para fondos oscuros (rompe la regla de un solo azul).
- Ocultar Location y StartTime cuando falta el dato, o mostrar el sustituto de la sección 15 (Location).
