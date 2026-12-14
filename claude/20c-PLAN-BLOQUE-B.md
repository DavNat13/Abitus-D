# Bloque B: estado y orden (versión 1.1.0)

Fuente: `10e-FASES-DE-TRABAJO-5.md` y bancos `11b` a `11g`. Criterio común: cada sugerencia muestra su motivo, se puede ignorar y nunca cambia datos sin confirmación.

## Fase 11 (etapa 7)

Hecho en la 1.1.0:
- Aviso de serie atípica (`feature/workout/domain/UnusualSet.kt`): compara con la sesión anterior y las series de hoy.
- Tabla de porcentajes y calculadora de intentos (`LoadTable.kt`, Inicio > Herramientas). Porcentajes pendientes de revisión de un entrenador.
- Generador de rutinas por reglas: cubierto en parte por «Plan a tu medida» (etapa 5).

Hecho el 2026-12-14 (segunda tanda):
- Carga sugerida según RIR y repeticiones que faltaron (`LoadSuggestion.kt`; 4 % por punto según Helms y otros 2018, tope 10 % propio). No cambia nada sin pulsar «Usar».
- Serie fallida (completada con 0 repeticiones, `FailedSet.kt`): no cuenta como récord.
- Plan de regreso (`ReturnPlan.kt`): desde 21 días propone 10 % menos y desde 56 días 20 % (criterio propio); interruptor apagado por defecto.
- Modo gimnasio (`GymScreen.kt`, `GymMode.kt`): solo la serie actual con botones grandes, descanso y lo que sigue; pantalla encendida e ignora el segundo toque rápido. Cubre la vista compacta y gran parte del modo manos mojadas.

Ya existía antes, al menos en parte: calentamientos automáticos (`WarmupPlan.kt`), plantilla exprés de 20 minutos, campos de tempo y lado en la tabla de series (revisar si la interfaz los usa).

Siguiente orden propuesto, por valor y riesgo:
1. Objetivos con fecha.
2. El resto de la fase.

## Fases 11b, 12, 13 y passkeys (etapas 8 a 11)

Sin empezar. Antes de cada una: revisar qué existe y ampliar este documento.
