# 19h - Diseño: cambios en Entrenar (rutinas, sesión en vivo y catálogo)

Estado: aprobado por el autor (2026-12-13). Plan de la etapa 1 en `19i-PLAN-ENTRENAMIENTO-E1.md`.

## Intención

El autor usa la app mientras entrena y encontró un error grave y una interfaz saturada. Se busca registrar y editar cada ejercicio según su tipo, con pantallas limpias y sin límites artificiales.

## Fuera de alcance

- No se cambia la biblioteca de ejercicios al personalizar una rutina.
- No se rediseñan Cardio, Progreso ni Biblioteca.

## Causas encontradas

- `RoutineRepository.newExercise` pone 3 series de 8 a 12 repeticiones a todo ejercicio; el editor no tiene campos de tiempo ni distancia.
- `SetSteps` limita el RPE a 6-10 y el RIR a 0-5.

## Etapas (una verificada y con commit antes de la siguiente)

### 1. Tipo de ejercicio y peso

- Cada ejercicio usa su tipo del catálogo: repeticiones, repeticiones con peso, tiempo, distancia y tiempo, tempo, piscina y pliometría.
- El tipo es solo el punto de partida. En la rutina se eligen en un modal los datos que se miden, en cualquier combinación: repeticiones (fijas, rango o al fallo), tiempo, distancia, peso, tempo, altura o longitud de salto, calorías, ritmo, velocidad, inclinación, RPE, RIR y descanso.
- Se puede marcar "por lado" (izquierda y derecha) con valores propios.
- Cada serie puede tener su propio objetivo (pirámides, series descendentes, calentamiento), añadirse, duplicarse, reordenarse y quitarse. Requiere guardar las series planificadas en la rutina (tabla nueva).
- Lo elegido en la rutina se respeta en la sesión en vivo, donde también se puede cambiar sin tocar la rutina.
- Interruptor "Con peso". Si está activo, tipo de carga: barra, barra Z, barra hexagonal, mancuernas, kettlebell, disco, polea, máquina, máquina Smith, balón medicinal, lastre o asistencia (resta carga).
- El valor inicial sale del equipamiento del catálogo. Mancuernas y kettlebell: se anota el peso de una unidad y se elige 1 o 2.
- El mismo dato se ve en la sesión en vivo, en el resumen y en el historial.

### 2. Serie

- Toda la información de la serie en un solo bloque: tipo de serie, repeticiones, tiempo o distancia, peso, tempo, RPE, RIR, descanso y nota.
- Los campos se escriben a mano, sin botones de más y menos.
- RPE de 1 a 10 (admite medios puntos) y RIR de 0 a 10 (0 es fallo). Sin depender de lo configurado en la rutina.

### 3. Rutinas

- Al crear o abrir una rutina: Entrenar o Editar.
- Editar un ejercicio solo para la rutina: nombre, tipo, carga, técnica y notas.
- Agrupar ejercicios en superserie o AMRAP, con rondas, tiempo límite y descanso del grupo, y objetivo propio de cada ejercicio.

### 4. Sesión en vivo

- Una sola pantalla: herramientas compactas arriba y debajo todos los ejercicios en tarjetas desplegables y reordenables.
- Modales en lugar de menús desplegables: cambiar ejercicio, molestia, tipo de serie, notas, discos y más herramientas.
- Modal de reloj al empezar: tiempo total; al completar una serie, cuenta atrás del descanso con sumar y restar segundos, pausar, reiniciar, saltar, minimizar, sonido y vibración. Minimizado queda como barra flotante.
- En los AMRAP, el mismo modal muestra el tiempo límite y el contador de rondas.

```
Pierna A            00:12:40
[Reloj] [Discos] [Calentar] [Más]
> 1  Sentadilla        2/4
v Superserie A - 3 rondas
    Pogo jumps         30 s
    Zancada con salto  12 reps
```

### 5. Catálogo

- Al menos 100 ejercicios de pliometría y 100 de running (ABC incluido), en español e inglés, con preparación, ejecución, indicaciones, errores y seguridad.
- Solo ejercicios reales con fuente y licencia. Si en running no se llega a 100 sin repetir variantes, se avisa.
- Carga en Neon: se pide confirmación antes.

## Enfoques para superseries y AMRAP

1. Grupo como entidad propia (`routine_groups` y su copia de sesión) con tipo, rondas, límite y descanso. Un solo sitio para cada dato; requiere migración en Room y PostgreSQL y sincronización. Recomendado.
2. Repetir esos datos en cada ejercicio del grupo. Menos cambios al principio; fácil que queden contradictorios.

Elegido: 1 (2026-12-13).

## A criterio de quien construye

Migraciones, nombres internos y reparto en archivos (tope de 150 líneas), siguiendo el estilo aprobado (`05c`).

## Verificación

Pruebas unitarias de las reglas, compilación, scripts del repositorio y recorrido en el emulador de cada etapa.
