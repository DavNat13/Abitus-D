# Política de seguridad

Tomamos en serio la seguridad de Abitus-D, sobre todo porque la app guarda datos de salud y de rendimiento. Gracias por ayudar a mantenerla segura.

## Versiones con soporte

| Versión | Soporte de seguridad |
|---|---|
| 1.1.x | Sí |
| 1.0.x | No: actualiza a la última |
| Anteriores a 1.0.0 | No (desarrollo interno) |

## Cómo reportar una vulnerabilidad

**No abras un issue público** para una vulnerabilidad. En su lugar:

1. Escribe a **app.abitus.d@gmail.com** con el asunto `[SEGURIDAD] Abitus-D`.
2. Describe el problema, los pasos para reproducirlo y el impacto que crees que tiene.
3. Indica la versión de la app o el commit del backend.
4. No incluyas datos personales reales de terceros ni accedas a cuentas que no sean tuyas.

Intentaremos responder en un plazo de 5 días hábiles, confirmar el problema y acordar un plazo razonable para corregirlo antes de cualquier divulgación pública.

## Alcance

Dentro del alcance:

- La aplicación Android y su almacenamiento local (base cifrada, claves y tokens).
- La API del backend y su base de datos.
- Los flujos de acceso, recuperación de contraseña, sincronización y exportación.
- Los scripts de respaldo y restauración de `tools/`.

Fuera del alcance:

- Ataques de denegación de servicio o pruebas de carga contra la infraestructura de terceros.
- Ingeniería social dirigida a personas.
- Problemas en servicios de terceros (Vercel, Neon, Google, OpenFreeMap) que debas reportar a ellos.
- Hallazgos sin impacto demostrable.

## Buenas prácticas para quien investiga

- Prueba solo contra tu propia instalación local (`localhost`) o con cuentas de prueba creadas para ello.
- No automatices pruebas que generen tráfico masivo contra el servicio público.
- Si accedes sin querer a datos de otra persona, deja de hacerlo y repórtalo de inmediato.

## Reconocimiento

Con tu permiso, daremos crédito a quien reporte una vulnerabilidad válida en el [CHANGELOG](CHANGELOG.md).

## Más información

El detalle técnico de cómo se protegen las cuentas y los datos está en [`distribution/SEGURIDAD.md`](distribution/SEGURIDAD.md).
