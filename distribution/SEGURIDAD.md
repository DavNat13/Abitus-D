# Seguridad de Abitus-D

Resumen de cómo se protegen las cuentas y los datos. El detalle técnico está en `claude/13` y en la memoria de la Fase 9 (`claude/02q`).

## En el teléfono

- La base de datos local está cifrada con AES-256 (SQLCipher); su clave vive en el almacén seguro de Android (Keystore).
- Los tokens de sesión se guardan cifrados con una clave del Keystore.
- Bloqueo opcional de la app con la huella, el rostro o el bloqueo de pantalla del teléfono.
- Los respaldos del sistema de Android están desactivados; los respaldos propios de la app van cifrados con la clave de la cuenta.

## Entre el teléfono y el servidor

- Todo el tráfico va por HTTPS; la app no acepta conexiones sin cifrar en producción.
- Los datos de salud (pulso, medidas, peso, lesiones) se cifran de extremo a extremo: el servidor solo guarda texto cifrado. La clave de datos se protege con una derivada de tu contraseña (PBKDF2, 600000 iteraciones).

## En el servidor

- Contraseñas con Argon2id; códigos de un solo uso con HMAC, vencimiento de 10 minutos e intentos limitados.
- Consultas siempre parametrizadas; cada lectura y escritura comprueba que la fila es de tu cuenta.
- Límites de intentos por IP y por cuenta; registro de auditoría sin datos personales.
- Conexión a la base de datos solo con TLS.
- Respaldos diarios del servidor cifrados con gpg (AES-256) antes de guardarse.

## Revisiones hechas

- Fase 9: auditoría del backend y de Android, y ataque en vivo con dos cuentas: inyección SQL, acceso a otras cuentas, tokens, enumeración, cabeceras, CORS y exposición de la base sin fallos abiertos.
- Fase 10: auditoría de dependencias (0 vulnerabilidades) y búsqueda de secretos en todo el historial del repositorio (ninguno).

## Informar un problema

Escribe a app.abitus.d@gmail.com con el asunto "Seguridad". No publiques el problema hasta que esté corregido.

## Ubicación y avisos

- La ubicación se lee mientras miras Cardio o la pantalla previa para que el GPS esté listo; esas posiciones no se guardan ni se envían.
- El mapa satelital lo entrega Esri, que recibe la zona que estás viendo.
- Al publicar una versión llega un correo de aviso; se puede pedir no recibirlo escribiendo a soporte.
