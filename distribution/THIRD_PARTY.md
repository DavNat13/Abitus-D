# Licencias y atribuciones de terceros

Abitus-D incluye o usa los siguientes componentes. Lista vigente a la Fase 1 (2026-11-22).

## Recursos incluidos en la app

| Componente | Uso | Licencia | Fuente |
|---|---|---|---|
| Roboto (fuente variable) | Tipografía de la interfaz | SIL Open Font License 1.1 | github.com/google/fonts, carpeta ofl/roboto |
| Material Symbols Outlined | Iconos de la interfaz (convertidos a vectores) | Apache License 2.0 | github.com/google/material-design-icons |

## Mapa corporal: MuscleMap

Fuente: https://github.com/Jsplice/MuscleMap, revisión `170cfacda79376dd59ac0cf2f7dfab8ff9f4443a`.
Datos: `packages/assets/src/{male,female}-{front,back}.ts` (trazos de músculos y silueta) e imágenes `packages/assets/bodies/*.webp`.
Licencia: MIT. Según `ASSET_PROVENANCE.md` del proyecto, los trazos son originales y las imágenes del cuerpo se generaron con herramientas de OpenAI y se editaron a mano; todo se publica bajo MIT.
La copia íntegra de LICENSE se incluye en la app como `musclemap_license.txt`, accesible desde Créditos.
Modificaciones de Abitus-D: conversión de trazos a XML y Path de Compose, recorte a la silueta, asignación al catálogo de músculos y colores interactivos. No se incorpora la librería React.

Copyright (c) 2026 Jsplice / MuscleMap contributors

## Datos del catálogo de ejercicios (fuentes)

| Fuente | Uso | Licencia | Enlace |
|---|---|---|---|
| free-exercise-db (yuhonas), commit f00c92c | Origen de 199 ejercicios: nombre en inglés, músculos, equipo y nivel. Las indicaciones en español e inglés son texto propio, revisado para evitar consejos desactualizados | Unlicense (dominio público) | github.com/yuhonas/free-exercise-db |
| Abitus-D | 37 ejercicios escritos para el proyecto (running, natación, ciclismo, remo y estiramientos individuales) | Propio | Este repositorio |

Cada ejercicio guarda su `source` y su `license` en la base de datos. No se incluyen imágenes de la fuente.

## Librerías de la app Android

Jetpack Compose, Material 3, Activity, Fragment, Biometric, Lifecycle, Navigation 3, Room 3, SQLite, DataStore y Hilt (Apache License 2.0, Google y AndroidX); Retrofit y OkHttp (Apache License 2.0, Square); kotlinx.serialization y kotlinx.coroutines (Apache License 2.0, JetBrains).

## Mapas, ubicación y clima (Fase 7, 2026-12-01)

| Componente | Uso | Licencia | Fuente |
|---|---|---|---|
| MapLibre Native Android 13.8.0 | Mapa de la ruta | BSD 2-Clause | github.com/maplibre/maplibre-native |
| SQLCipher for Android 4.21.0 (edición comunitaria) | Cifrado de la base local (AES-256) | BSD 3-Clause | github.com/sqlcipher/sqlcipher-android |
| OpenFreeMap (estilo positron) | Mapa de fondo, sin clave | MIT (proyecto); datos © OpenMapTiles y © colaboradores de OpenStreetMap, ODbL | openfreemap.org, openstreetmap.org/copyright |
| Esri ArcGIS Basemap Styles | Vista satelital, solo con clave del autor | Servicio de Esri, capa gratuita; atribución "Powered by Esri" | developers.arcgis.com |
| Open-Meteo | Clima de Inicio y de su pantalla de detalle | Datos CC BY 4.0, API gratuita no comercial | open-meteo.com |
| OpenStreetMap Nominatim | Nombre de comuna, ciudad y región del clima (respaldo) | ODbL, sin clave | openstreetmap.org |
| Google Play services Location 21.4.0 | Ubicación (FusedLocationProvider) | Términos de Google Play services | developers.google.com/android/guides/overview |

MapLibre muestra en el mapa el botón de atribución con OpenFreeMap y OpenStreetMap; el crédito de Open-Meteo aparece junto a los datos del clima.

## Librerías del servidor

Fastify y sus plugins, fastify-type-provider-zod, Zod, Kysely, node-postgres, jose, Nodemailer (MIT No Attribution), @node-rs/argon2, uuid, React y React Email. Todas con licencias MIT o compatibles con distribución gratuita.

## Textos legales

La política de privacidad y los términos de uso son borradores propios (carpeta `legal/`); deben revisarse con un profesional si la app se comparte fuera del círculo de amigos del autor.
