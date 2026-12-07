# Cómo contribuir a Abitus-D

Gracias por tu interés. Abitus-D es un proyecto personal de uso cercano al grupo del autor, así que las contribuciones se revisan con cuidado para mantener la calidad y la coherencia del producto.

## Antes de empezar

1. Lee el [README](README.md), la [arquitectura](docs/ARQUITECTURA.md) y la [política de seguridad](SECURITY.md).
2. Revisa la [documentación de contexto](claude/00-INDICE.md): en particular las reglas de oro (`claude/03-REGLAS-DE-ORO.md`) y las decisiones pendientes (`claude/12-DECISIONES-PENDIENTES.md`).
3. Para cambios grandes, abre primero un issue de propuesta y espera confirmación antes de escribir código.

## Reglas que no se negocian

- **Sin emojis** en la interfaz, correos, notificaciones, textos y datos semilla.
- **Ningún texto visible escrito directamente en el código**: todo va en recursos localizables (español por defecto, inglés incluido).
- **Offline-first**: la red nunca bloquea el registro de un entrenamiento.
- **Costo cero**: no se agregan servicios de pago ni dependencias que pidan tarjeta sin confirmación.
- **Seguridad**: consultas parametrizadas, validación estricta de entrada, Argon2id para contraseñas y ningún secreto en el repositorio.
- **Unidades del sistema internacional** en la base de datos; la conversión ocurre solo en la interfaz.
- **Ejercicios reales y correctos**: no se inventan ejercicios ni indicaciones técnicas.

## Flujo de trabajo

```bash
# 1. Crea una rama desde main con un nombre descriptivo
git checkout -b feat/nombre-corto

# 2. Haz cambios pequeños y verificables; un commit convencional por tarea
git commit -m "feat(cardio): muestra el ritmo en vivo en el video"

# 3. Ejecuta las verificaciones antes de abrir el PR
(cd android && ./gradlew assembleDebug testDebugUnitTest detekt ktlintCheck)
(cd backend && npm run typecheck && npm run lint && npm test)

# 4. Empuja la rama y abre un Pull Request usando la plantilla
git push -u origin feat/nombre-corto
```

En Windows (PowerShell) usa `.\gradlew.bat` en lugar de `./gradlew`.

## Convenciones

- **Commits**: [Conventional Commits](https://www.conventionalcommits.org/es/v1.0.0/) en inglés (`feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `build`).
- **Ramas**: `feat/`, `fix/`, `docs/` seguido de un nombre corto en minúsculas con guiones.
- **Código e identificadores**: inglés. **Documentación y comunicación**: español.
- **Tamaño de archivos**: se divide por responsabilidad cuando un archivo de código supera las 150 líneas.
- **Pruebas**: cada cambio de lógica viene con pruebas; las pruebas de seguridad no se omiten.

## Revisión

- El autor revisa cada PR. Puede pedir cambios o decidir no incorporar una propuesta aunque funcione.
- Los PR deben pasar todas las verificaciones antes de revisarse.
- Al aceptar una contribución, aceptas que pase a formar parte del proyecto bajo la [licencia](LICENSE.md).

Al participar, aceptas también el [código de conducta](CODE_OF_CONDUCT.md).
