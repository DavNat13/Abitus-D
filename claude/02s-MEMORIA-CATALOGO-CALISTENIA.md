# 02s - Catalogo de calistenia (listado IA revisado)

Fecha: 2026-12-07. Fuente: listado generado por IA (198 entradas). Propuesta aprobada por el autor con las decisiones por defecto.

## Resultado

- 138 ejercicios nuevos en `database/seeds/exercises/calisthenics.jsonl` (parte 1 del listado) y `calisthenics-avanzado.jsonl` (partes 2 y 3). Los 25 existentes no se tocaron.
- 18 ya existian y 5 ejercicios de barra/suelo ya estaban en otras disciplinas (plancha, plancha lateral, dead bug, elevacion de piernas colgado, elevacion de talones): se reutilizan sus slugs.
- 26 duplicados internos descartados; 4 transiciones/flujos excluidos; 2 pendientes (`kip`, curl de talones tumbado).
- Textos `es` y `en` pendientes (`es: null`): el listado no trae ejecucion ni indicaciones, y no se han inventado.
- Relaciones de progresion (base del listado) en `relations-calisthenics.txt`. `apply-relations.mjs` acepta varias listas; hay que pasarlas todas.

## Pendiente

- Verificar indicaciones tecnicas y progresiones frente a fuentes (el propio listado admite que no se contrastaron).
- Revision humana de los textos es/en de los 138 nuevos.
- Metadatos a revisar: algunos patrones (p. ej. tuck hang, L-hang, manna, maltese) quedan como locomotion; algun musculo principal (p. ej. biceps en good morning) viene del mapeo automatico.
- Pruebas de backend con base de datos: no ejecutadas (requieren DATABASE_URL; no se toco ninguna base).
- `supine_heel_slide` y `kip`: decidir si entran.

- Revisión propia (2026-12-07): músculos recalculados desde el listado para los 138 nuevos (sin tocar los 25 originales); patrones corregidos en tuck_hang (pull), l_hang (core), manna, maltese y frog_stand (push); textos de maltese y manna corregidos (paralelas, sin geometría dudosa). Pendiente: revisión humana de técnica.
