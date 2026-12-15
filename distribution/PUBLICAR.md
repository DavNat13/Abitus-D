# Publicar una versión

La app (cada pocas horas) consulta la última publicación de GitHub. Avisa solo si su etiqueta (`v1.1.0`) es mayor que la versión instalada. Un borrador no cuenta.

## Antes

1. Versión final cerrada: `versionName` y `versionCode` en `android/app/build.gradle.kts`, y la sección de la versión en `CAMBIOS.md`.
2. Neon migrado (`tools/migrate-neon.ps1`) antes de subir a `main`. La 1.1.0 necesita hasta la migración 033, y cargar la semilla (`npm run seed`) para la corrección del catálogo.
3. APK de publicación firmado, probado sobre una instalación anterior sin perder datos.

## Publicar

1. Fusionar la rama en `main` y subirla (despliega el backend).
2. Calcular la suma del APK:

```powershell
Get-FileHash .\abitus-d-1.1.0.apk -Algorithm SHA256
```

3. Crear la publicación con el APK adjunto y la suma en las notas (es público: cualquiera puede descargarlo):

```powershell
gh release create v1.1.0 .\abitus-d-1.1.0.apk --target main --title "Abitus-D 1.1.0" --notes-file .\notas-1.1.0.md
```

4. Copiar el mismo APK a la carpeta de Drive. La app 1.1.0 abre Drive al avisar de versiones siguientes; la 1.0.0 abre la publicación de GitHub, por eso el APK va adjunto.

## Aviso por correo

La tarea diaria (`scheduled.yml`) mira la última publicación y, una vez por versión, manda el correo a las cuentas verificadas. Requiere `DOWNLOAD_URL` (el enlace de Drive) en las variables de Vercel. Las líneas que empiezan con `- ` en las notas de la publicación son las novedades del correo. Solo anuncia publicaciones de los últimos 7 días. Para que alguien no reciba avisos: `update users set mail_news = false where email = '...'`.
