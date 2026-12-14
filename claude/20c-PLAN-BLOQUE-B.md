# Bloque B: estado y orden (versión 1.1.0)

Fuente: `10e-FASES-DE-TRABAJO-5.md` y bancos `11b` a `11g`. Criterio común: cada sugerencia muestra su motivo, se puede ignorar y nunca cambia datos sin confirmación.

## Fase 11 (etapa 7)

Hecho en la 1.1.0:
- Aviso de serie atípica (`feature/workout/domain/UnusualSet.kt`): compara con la sesión anterior y las series de hoy.
- Tabla de porcentajes y calculadora de intentos (`LoadTable.kt`, Inicio > Herramientas). Porcentajes pendientes de revisión de un entrenador.
- Generador de rutinas por reglas: cubierto en parte por «Plan a tu medida» (etapa 5).

Ya existía antes, al menos en parte: calentamientos automáticos (`WarmupPlan.kt`), plantilla exprés de 20 minutos, campos de tempo y lado en la tabla de series (revisar si la interfaz los usa).

Siguiente orden propuesto, por valor y riesgo:
1. Autorregulación por RIR: sugerir la carga siguiente a partir del RIR de la serie anterior (regla pura con pruebas).
2. Marcar serie fallida y que cuente distinto en el veredicto.
3. Plan de regreso tras una pausa (cargas reducidas, con aviso).
4. Modo gimnasio sin distracciones y vista compacta.
5. Objetivos con fecha.
6. El resto de la fase.

## Fases 11b, 12, 13 y passkeys (etapas 8 a 11)

Sin empezar. Antes de cada una: revisar qué existe y ampliar este documento.
