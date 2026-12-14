# Días de entrenamiento y rediseño del editor de rutina

Estado: aprobado por el autor (2026-12-13), con el modal de series añadido.

## Intención

Saber qué rutina toca cada día sin programarla a mano, y un editor limpio en la línea del diseño aprobado (tarjetas con icono, hojas inferiores).

## Fuera de alcance

- No cambian los Programas ni la sesión en vivo.
- No se rediseñan otras pantallas.

## Editor (de arriba abajo)

1. Barra superior con tres puntos; dentro, solo **Eliminar**.
2. Tarjeta de la rutina: nombre y resumen; carpeta y notas se editan desde el lápiz.
3. Tarjeta **Días de entrenamiento**: L M X J V S D, texto "Se repite cada semana" y "Programar una fecha suelta".
4. Ejercicios en tarjetas y "Agregar ejercicio".
5. Fila **Volumen planificado** (total de series) que abre un modal.
6. **Acciones** (solo en rutinas guardadas): Guardar archivo, Compartir, Duplicar, Archivar en círculos.
7. Barra fija inferior: **Guardar** y **Entrenar** (guarda y entrena).

El círculo que exporta se llama "Guardar archivo" para no confundirlo con Guardar.

## Modal de volumen

Descripción breve ("Series que suma esta rutina por músculo; los músculos secundarios cuentan la mitad"), figura de frente y espalda coloreada según las series (figuras musclemap que ya trae la app) y lista por zonas (Torso, Brazos, Piernas, Core) con barras. El texto de la mitad se verifica contra el cálculo real antes de escribirlo.

## Modal de la serie

Todo en una hoja, sin filas que escondan opciones. De arriba abajo:

1. Selector de serie (1, 2, 3 y añadir).
2. Campos agrupados: Trabajo, Carga (con tipo de peso y "Por lado"), Esfuerzo y Otros.
3. Descanso con campo y atajos (30, 60, 90, 120, 180 s).
4. Tipo de serie: todos los tipos a la vista.
5. Qué se mide: todas las medidas como chips; al activar una aparece su campo arriba.
6. Acciones en círculos: Duplicar, Copiar a todas, Subir, Bajar, Eliminar.
7. Listo, fijo al final.

"Qué se mide", tipo de peso y "Por lado" valen para todo el ejercicio y la hoja lo indica.

## Días

- Se guardan en la rutina; se repiten hasta quitarlos o archivar o eliminar la rutina.
- La app genera las sesiones de las próximas 8 semanas en el calendario y las rellena al abrirse, con identificador derivado de rutina y fecha para no duplicar entre dispositivos.
- Quitar un día borra solo las sesiones futuras pendientes que no se hayan movido.

## Avisos

- 8:00, los días que toca.
- 15:00, solo si a esa hora la sesión sigue pendiente (no hecha ni omitida).
- Criterio de quien construye: una sola notificación por momento aunque toquen varias rutinas; interruptor para apagarlos en Ajustes; alarma inexacta (puede variar unos minutos), sin permiso nuevo de alarma exacta; se reprograman al abrir la app y tras reiniciar el teléfono.
- El aviso a la hora planificada a mano desde el calendario sigue igual.

## Enfoques para los días

1. Días en la rutina (elegido): calendario, Inicio y avisos siguen leyendo las sesiones programadas. Requiere migración en Room y PostgreSQL.
2. Programa oculto: sin migración, pero se mezcla con los programas del usuario y es frágil al editar.

## Orden de trabajo

1. Datos y migración. El autor migra Neon **antes** de cualquier push (cada push despliega en Vercel).
2. Generación de sesiones, con pruebas.
3. Avisos.
4. Editor y modal de volumen.
5. Verificación en emulador (claro, oscuro, letra grande) y APK.

## Verificación

Pruebas de generación (sin duplicados, quitar día, archivar) y de la regla del aviso de las 15:00; recorrido en emulador con capturas.
