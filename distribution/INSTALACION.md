# Instalar Abitus-D en Android

Abitus-D se distribuye como un archivo APK firmado, fuera de Google Play, para el autor y su grupo de amigos.

## Requisitos

- Android 10 o superior.
- Una cuenta de Gmail para registrarte.
- Unos 60 MB libres.

## Pasos

1. Abre la página de versiones del proyecto en GitHub (Releases) desde el teléfono y descarga el archivo `abitus-d-<versión>.apk` de la versión más reciente.
2. Comprueba que el archivo es el original (opcional, recomendado): compara su suma SHA-256 con la publicada junto al APK en la misma página. En un computador con Windows:

```powershell
Get-FileHash .\abitus-d-<versión>.apk -Algorithm SHA256
```

3. Abre el archivo en el teléfono. Android pedirá permiso para instalar apps de esa fuente (el navegador o el gestor de archivos): concédelo solo para esta instalación y quítalo después en Ajustes del teléfono, Apps, Acceso especial, Instalar apps desconocidas.
4. Si Play Protect muestra un aviso, elige "Más detalles" e "Instalar de todas formas": la app no está en Play, por eso Google no la conoce.
5. Abre Abitus-D, crea tu cuenta con tu correo de Gmail y escribe el código que te llega.

## Actualizar

Cuando haya una versión nueva, la app lo avisa en Inicio y en Perfil, Acerca de. Descarga el APK nuevo e instálalo encima: tus datos se conservan porque la firma es la misma. Nunca desinstales antes de actualizar si tienes datos sin sincronizar.

## Si algo falla

- Tus datos están en tu cuenta: al iniciar sesión en otro teléfono vuelven solos.
- Si la app se cierra sola, en Perfil, Acerca de aparece un informe del error que puedes enviar a soporte; no contiene tus datos.
- Soporte: app.abitus.d@gmail.com
