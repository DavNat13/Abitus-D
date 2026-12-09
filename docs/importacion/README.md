# Formatos de importación de Abitus-D

Esta guía describe los dos archivos que la app sabe importar y coincide con lo que explica el botón de información de cada pantalla. Los ejemplos de esta carpeta son válidos y se probaron con el importador real.

| Archivo de ejemplo | Dónde se importa | Qué trae |
|---|---|---|
| `ejemplo-rutina.abitus-rutina.json` | Entrenar > Importar rutina | Una rutina con sus ejercicios y objetivos |
| `ejemplo-series.csv` | Ajustes > Tus datos > Importar series (CSV) | Series ya realizadas, agrupadas en sesiones |

Los ejercicios se identifican siempre por su identificador (UUID de 36 caracteres), nunca por su nombre. Los identificadores del catálogo son iguales en todos los teléfonos; los de ejercicios propios solo existen en la cuenta de quien los creó.

## 1. Rutina (JSON)

- Texto JSON en UTF-8. La app exporta `nombre.abitus-rutina.json`, pero la extensión no se comprueba.
- Tamaño máximo: 256 KB. Un archivo mayor se rechaza como "no es una rutina".
- JSON puro: comillas dobles, comas entre campos y ninguna tras el último. Los números van sin comillas.
- Lo más fácil: compartir una rutina desde la app (editor de rutina > Compartir rutina) y cambiar solo los valores.

### Campos de la rutina

| Campo | Obligatorio | Valor |
|---|---|---|
| `format` | Sí | El texto exacto `abitus-d-routine` |
| `version` | Sí | Número entero; hoy `1` (no se valida el valor) |
| `name` | Sí | Hasta 80 caracteres, no vacío |
| `exercises` | Sí | Lista; se leen los primeros 60 |
| `notes` | No | Hasta 500 caracteres |

### Campos de cada ejercicio

| Campo | Obligatorio | Valor y unidad |
|---|---|---|
| `exerciseId` | Sí | UUID del ejercicio; es lo único con que se encuentra |
| `exerciseName` | No | Solo informativo |
| `groupId` | No | Letra de superserie; misma letra, mismo grupo |
| `targetSets` | No | Series, entero de 1 a 1000 |
| `targetRepsMin`, `targetRepsMax` | No | Repeticiones, enteros de 0 a 1000 |
| `targetLoadKg` | No | Carga en kg, de 0 a 1000 |
| `targetRpe` | No | De 0 a 10 |
| `targetRir` | No | Entero de 0 a 1000 |
| `targetDurationS` | No | Segundos, desde 0 |
| `targetDistanceM` | No | Metros, desde 0 |
| `restSeconds` | No | Descanso en segundos, entero de 0 a 3600 |
| `notes` | No | Hasta 500 caracteres |

### Qué pasa al importar

- Los ejercicios que la biblioteca del teléfono no conoce se omiten y el aviso dice cuántos.
- Un valor fuera de rango se ignora (el campo queda vacío) y el resto se importa.
- Los campos desconocidos se ignoran y el orden del archivo se conserva.
- Si ya existe una rutina con el mismo nombre y los mismos ejercicios en el mismo orden, no se duplica.

### Errores típicos

- "Ese archivo no es una rutina de Abitus-D": falta `format`, `name` o `exercises`, el JSON está mal escrito, un número va entre comillas o el archivo pesa más de 256 KB.
- Ejercicios omitidos: el `exerciseId` no existe en la biblioteca. Copia el identificador de un archivo exportado desde la app.
- "Ya tienes la rutina": no se duplica. Cambia `name` si quieres otra copia.

## 2. Series (CSV)

- Texto separado por comas, UTF-8, una línea por serie y encabezado en la primera. Un campo con comas va entre comillas dobles; una comilla dentro se escribe doble.
- Tamaño máximo: unos 20 millones de caracteres.
- Lo más fácil: exportar con Ajustes > Tus datos > Exportar series (CSV) y editar ese archivo.
- El encabezado debe tener las 23 columnas con estos nombres exactos (el orden da igual; las columnas de más se ignoran):

`session_id, session_title, started_at, ended_at, session_exercise_id, exercise_id, position, exercise_name, set_id, set_index, set_type, side, reps, load_kg, added_load_kg, duration_s, distance_m, rpe, rir, rest_s, performed_at, completed_at, notes`

| Columna | Obligatoria | Valor y unidad |
|---|---|---|
| `session_id`, `session_exercise_id`, `exercise_id`, `set_id` | Sí | UUID de 36 caracteres |
| `started_at` | Sí | UTC ISO 8601, por ejemplo `2026-01-15T10:00:00Z` |
| `session_title` | No | Hasta 500 caracteres |
| `ended_at`, `performed_at`, `completed_at` | No | UTC ISO 8601 |
| `position`, `set_index` | No | Enteros |
| `exercise_name` | No | Solo informativo |
| `set_type` | No | `normal`, `warmup`, `drop`, `amrap`, `failure` o `rest_pause`; otro valor cuenta como `normal` |
| `side` | No | `both` si va vacío; hasta 10 caracteres |
| `reps`, `rir` | No | Enteros de 0 a 1000 |
| `load_kg` | No | De 0 a 1000 |
| `added_load_kg` | No | De -1000 a 1000 |
| `rpe` | No | De 0 a 10 |
| `duration_s`, `rest_s` | No | Segundos, desde 0 |
| `distance_m` | No | Metros, desde 0 |
| `notes` | No | Hasta 500 caracteres |

### Qué pasa al importar

- Solo entran series de ejercicios que el teléfono conoce por `exercise_id`.
- Lo que ya existe (mismos identificadores) no se duplica: importar dos veces es seguro.
- Las líneas con un identificador mal escrito o sin `started_at` se omiten y se cuentan en el resumen.
- Los valores fuera de rango quedan vacíos.

### Errores típicos

- "Ese archivo no es un CSV de series de Abitus-D": falta alguna de las 23 columnas o el archivo es demasiado grande.
- Muchas series omitidas: identificadores que no son UUID o `started_at` con otro formato.
- Ninguna serie nueva: ya estaban en el teléfono o su `exercise_id` no está en la biblioteca.
