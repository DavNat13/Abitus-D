# 05f - UI del apartado de cardio (Fase 7, 2026-12-01)

Complemento de `05b` (tokens) y `05d` (dirección visual). Rediseño pedido por el autor: más color, gráficos y detalle al nivel de las apps de running, usando la skill ui-ux-pro-max (paleta para "Running & Cycling GPS": azul de la marca con verde para el ritmo (cambiado del naranja original por decisión del autor el 2026-12-09)), adaptada a la marca.

## Tokens nuevos (AppColors, contraste en `tools/check-contrast`)

| Token | Claro | Oscuro | Uso |
|---|---|---|---|
| cardio | #0135A8 | #8FA8F5 | Ruta, gráfico de ritmo, parcial más rápido |
| cardioContainer | #E3EAFB | #1B2A5E | Fondos suaves de cardio |
| onCardioContainer | #001667 | #D6E0FF | Texto sobre cardioContainer |
| heroStart, heroEnd | Navy, Primary | #14204F, #243A80 | Degradado de la tarjeta principal |
| onHero | Blanco | Lavender | Números sobre el degradado |
| heroAccent | #B9CBFF | #B9CBFF | Etiquetas y unidades sobre el degradado |

Todos los pares pasan AA (4,5:1) en ambos temas.

## Patrones

- Tarjeta principal (`CardioHero`): el dato principal (distancia) en `displayNumeric` con su unidad en el acento; debajo hasta tres datos en columnas. Valor y unidad separados para que la unidad no parta el número; cada dato se lee como una frase en el lector de pantalla.
- Mapa (`RouteMap`): MapLibre con el estilo `positron` de OpenFreeMap, ruta en `cardio` y punto actual. En vivo sigue la posición; en el resumen encuadra la ruta. Sin red o si el estilo falla, dibuja `RouteTrace` sin mapa. Controles en la esquina (objetivos de 48 dp): acercar, alejar y agrandar o achicar (260 a 520 dp, animado salvo con animaciones desactivadas); el pellizco y el arrastre quedan en el mapa sin desplazar la pantalla, y en vivo se respeta el zoom elegido.
- Gráficos (`LineChart` propio): ritmo por distancia (se dibuja negado para que más rápido sea más alto, como en las apps de running; la etiqueta muestra el ritmo real) y perfil de altitud en `success`. Valor exacto al tocar.
- Parciales en barras: más larga es más rápida; el más rápido en `cardio` y además con la palabra "Más rápido" (no solo color).
- Clima: estado del cielo en pastilla, viento, campos editables y el crédito "Datos del clima: Open-Meteo.com (CC BY 4.0)" con enlace junto al dato.
- Portada de la pestaña Cardio (19e, tarea C): sin flecha atrás; "Esta semana" como `CardioHero` que abre su pantalla; inicio rápido con la carrera como mosaico ancho y las otras cuatro actividades con GPS en mosaicos `cardioContainer`; tarjetas de acceso con icono propio en `cardio` sobre `cardioContainer`, nombre y un dato vivo, en dos columnas (una sola con texto por encima de 1,3x). Cada pantalla abierta desde la portada usa `FormScreen` con título y subtítulo; "Esta semana" incluye barras por día (cardio sobre cardioContainer, cifra arriba y día abajo); Historial resume actividades, distancia y tiempo total; los estados vacíos llevan icono, texto y la acción "Registrar a mano".
