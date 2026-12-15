<div align="center">

<img src="docs/assets/banner.svg" alt="Abitus-D: registra, planifica y analiza tus entrenamientos" width="100%">

**Gratis, sin conexión y con tus datos bajo tu control.**

![Plataforma](https://img.shields.io/badge/Android-API%2029%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Backend](https://img.shields.io/badge/API-Fastify%20%2B%20TypeScript-000000?logo=fastify&logoColor=white)
![Versión](https://img.shields.io/badge/versi%C3%B3n-1.1.1-0135A8)
![Licencia](https://img.shields.io/badge/licencia-todos%20los%20derechos%20reservados-101632)


<p align="center">
  <img src="docs/assets/icons/strength.svg" width="34" alt="Fuerza" title="Fuerza">&nbsp;
  <img src="docs/assets/icons/calendar.svg" width="34" alt="Planificación" title="Planificación">&nbsp;
  <img src="docs/assets/icons/timer.svg" width="34" alt="Reloj" title="Reloj">&nbsp;
  <img src="docs/assets/icons/running.svg" width="34" alt="Running" title="Running">&nbsp;
  <img src="docs/assets/icons/swimming.svg" width="34" alt="Natación" title="Natación">&nbsp;
  <img src="docs/assets/icons/chart.svg" width="34" alt="Análisis" title="Análisis">&nbsp;
  <img src="docs/assets/icons/heart.svg" width="34" alt="Salud" title="Salud">&nbsp;
  <img src="docs/assets/icons/lock.svg" width="34" alt="Privacidad" title="Privacidad">&nbsp;
  <img src="docs/assets/icons/sync.svg" width="34" alt="Sincronización" title="Sincronización">&nbsp;
  <img src="docs/assets/icons/phone.svg" width="34" alt="Sin conexión" title="Sin conexión">
</p>

</div>

---

## Tabla de contenidos

1. [Qué es Abitus-D](#qué-es-abitus-d)
2. [Características destacadas](#características-destacadas)
3. [Arquitectura](#arquitectura)
4. [Stack tecnológico](#stack-tecnológico)
5. [Estructura del repositorio](#estructura-del-repositorio)
6. [Inicio rápido para desarrollo](#inicio-rápido-para-desarrollo)
7. [Verificación de calidad](#verificación-de-calidad)
8. [Funciones](#funciones)
9. [API](#api)
10. [Seguridad y privacidad](#seguridad-y-privacidad)
11. [Instalación del APK](#instalación-del-apk)
12. [Documentación](#documentación)
13. [Contribuir](#contribuir)
14. [Licencia y contacto](#licencia-y-contacto)

---

## Qué es Abitus-D

Abitus-D es una aplicación nativa para Android pensada para entrenar en serio: fuerza, calistenia, pliometría, running, natación y más. Registrar una serie en el gimnasio o una salida de running debe ser rápido, funcionar sin señal y responder a una pregunta concreta: **¿estoy progresando o no?**

- **Uso personal y de un grupo de amigos.** Se distribuye como APK firmado, no por tiendas.
- **Offline-first.** La base de datos del teléfono es la fuente de verdad; la red nunca bloquea el registro.
- **Costo cero.** Todos los servicios usados tienen plan gratuito permanente y no piden tarjeta.
- **Español e inglés** en la app y en el catálogo de ejercicios.
- **Sin emojis.** La interfaz usa un sistema de iconos propio y coherente.

## Características destacadas

| | Área | Qué resuelve |
|:-:|---|---|
| <img src="docs/assets/icons/strength.svg" width="36" alt=""> | **Registro activo** | Series con carga, repeticiones, RPE o RIR, descanso automático, modo gimnasio y carga sugerida |
| <img src="docs/assets/icons/calendar.svg" width="36" alt=""> | **Planificación** | Rutinas, programas, planes de carrera de 1 km a maratón, calendario y previsión de carga |
| <img src="docs/assets/icons/timer.svg" width="36" alt=""> | **Reloj** | Cronómetro, intervalos, Tabata, EMOM, AMRAP y relojes especializados con voz y notificación viva |
| <img src="docs/assets/icons/running.svg" width="36" alt=""> | **Cardio** | Running y natación con GPS, parciales, ruta, clima y video animado de la actividad |
| <img src="docs/assets/icons/chart.svg" width="36" alt=""> | **Analítica** | Veredicto de progreso, 1RM estimado, objetivos con fecha, progresiones, volumen y mapa corporal 2D |
| <img src="docs/assets/icons/lock.svg" width="36" alt=""> | **Datos** | Exportación a CSV, JSON y GPX, respaldo cifrado, papelera y eliminación de cuenta |

## Arquitectura

```mermaid
flowchart LR
    subgraph Phone["Teléfono Android (offline-first)"]
        UI["Jetpack Compose"] --> VM["ViewModels (Hilt)"]
        VM --> DB[("Room + SQLCipher")]
        VM --> TIMER["Timers en primer plano"]
        SYNC["Sincronización (WorkManager)"] <--> DB
    end
    subgraph Cloud["Nube de costo cero"]
        API["API Fastify (Vercel)"] --> PG[("PostgreSQL (Neon)")]
        API --> MAIL["Correo SMTP"]
    end
    SYNC -- "HTTPS / JSON" --> API
```

El detalle de capas, flujos y secuencias está en [`docs/ARQUITECTURA.md`](docs/ARQUITECTURA.md).

## Stack tecnológico

| Capa | Tecnología | Versión o nota |
|---|---|---|
| App | Kotlin, Jetpack Compose, Material 3 | Kotlin 2.4, AGP 9.5 |
| Navegación | Navigation 3 | 1.2.2 |
| Inyección | Hilt | 2.60.1 |
| Base local | Room con SQLCipher | SQLCipher 4.21 |
| Red | Retrofit, OkHttp, kotlinx.serialization | Retrofit 3.0 |
| Mapas | MapLibre y OpenFreeMap | MapLibre 13.8 |
| Salud | Health Connect | 1.1.0 |
| Backend | TypeScript, Fastify, Zod, Kysely | Fastify 5, TypeScript 6 |
| Seguridad | Argon2id, JWT de acceso corto, refresco rotativo | `@node-rs/argon2`, `jose` |
| Base de datos | PostgreSQL | Neon en la nube, PostgreSQL 17 local |
| Correo | Nodemailer sobre SMTP | Plantillas con logotipo en es y en, y aviso automático de versión nueva |
| Calidad | Detekt, ktlint, ESLint, Prettier, k6 | Pruebas de carga para 500 usuarios |

## Estructura del repositorio

```text
Abitus-D/
├── android/        App Android (Kotlin, Jetpack Compose)
│   └── app/src/main/java/com/abitusd/app/
│       ├── core/       diseño, navegación, base de datos, red, sincronización, seguridad
│       └── feature/    una carpeta por área (auth, cardio, train, progress, clock...)
├── backend/        API (TypeScript, Fastify) con módulos auth, account, sync, catalog, jobs
├── database/       migraciones SQL, semillas del catálogo y scripts de migración
├── distribution/   instalación, seguridad, cambios y créditos de terceros
├── legal/          política de privacidad y términos (es y en)
├── docs/           documentación pública: arquitectura, API y funciones
├── claude/         documentación de contexto y memoria del proyecto
├── tools/          verificaciones, pruebas de carga, respaldo y restauración
└── .github/        flujo de mantenimiento programado y plantillas
```

## Inicio rápido para desarrollo

Requisitos: Node.js 22 LTS, Docker, JDK 17 o superior (probado con JDK 22) y el SDK de Android (platform 37, build-tools 36.0.0).

Las órdenes siguen la sintaxis de `bash` (Linux, macOS o WSL). En Windows con PowerShell, cada bloque tiene su equivalente más abajo.

```bash
# 1. Clonar y preparar la configuración local (nunca se sube al repositorio)
git clone https://github.com/DavNat13/Abitus-D.git
cd Abitus-D
cp .env.example .env

# 2. Base de datos local
docker compose up -d postgres
(cd database && npm install && npm run migrate)

# 3. Backend en http://localhost:3000 (/health y /ready)
(cd backend && npm install && npm run dev)

# 4. App Android (requiere JAVA_HOME apuntando a un JDK 17 o superior)
(cd android && ./gradlew assembleDebug testDebugUnitTest detekt ktlintCheck)
```

<details>
<summary>Equivalente en PowerShell (Windows)</summary>

```powershell
Copy-Item .env.example .env
docker compose up -d postgres
Push-Location database; npm install; npm run migrate; Pop-Location
Push-Location backend; npm install; npm run dev; Pop-Location
Push-Location android; .\gradlew.bat assembleDebug testDebugUnitTest detekt ktlintCheck; Pop-Location
```

</details>

Las variables del correo (`SMTP_USER` y `SMTP_PASSWORD`) las completa cada desarrollador en su `.env` local. Nunca se guardan en el repositorio.

## Verificación de calidad

```bash
# Sin emojis en textos, correos ni interfaz
./tools/check-no-emoji.ps1        # en Windows: powershell -File tools/check-no-emoji.ps1

# Ningún archivo de código supera el límite de líneas acordado
./tools/check-file-length.ps1

# Backend: tipos, lint, formato y pruebas
(cd backend && npm run typecheck && npm run lint && npm run format:check && npm test)
```

Los scripts de verificación de Windows están en PowerShell porque el entorno de desarrollo principal es Windows.

## Funciones

Listado completo de lo que hace la app hoy. Cada punto está implementado salvo que aparezca en la sección [Pendientes](#pendientes-y-fuera-de-alcance).

### 01. Acceso y cuenta


#### Bienvenida y primer uso

- Pantalla de bienvenida con tres tarjetas que explican la app.
- Onboarding omitible de unos 5 pasos: datos corporales, experiencia y disciplinas, objetivo y disponibilidad, salud previa y tests iniciales opcionales.
- Programa sugerido por reglas a partir de las respuestas del onboarding.
- Cuestionario de salud previo (sí/no), aviso profesional y enlace al PAR-Q+ oficial.
- Ayudas contextuales la primera vez en cada apartado.

#### Registro, verificación y acceso

- Registro con confirmación de mayoría de edad (18 años).
- Verificación de correo con código enviado por SMTP.
- Reenvío del código de verificación.
- Inicio de sesión con correo y contraseña.
- Recuperación de contraseña por código.
- Cambio de contraseña desde la cuenta.
- Medidor de fortaleza de la contraseña.
- Recordar correo en el dispositivo.
- Bloqueo opcional de la app con huella, rostro o bloqueo de pantalla.

#### Sesiones y dispositivos

- Sesiones por dispositivo con tokens de refresco rotativos.
- Cierre de sesión en el dispositivo actual.
- Cierre de sesión en todos los dispositivos.
- Lista de dispositivos activos con cierre remoto de cada uno.
- Aviso por correo cuando se inicia sesión desde un dispositivo nuevo.

#### Consentimientos y legal

- Política de privacidad y términos visibles en la app, en español e inglés.
- Registro de consentimientos del usuario en el servidor.
- Pantalla de documentos legales dentro de la app.

#### Sincronización de cuenta

- Sincronización incremental con el servidor (subida y bajada).
- Estado de sincronización visible en Perfil: cambios pendientes, última sincronización y botón "Sincronizar ahora".
- Reintento automático cuando vuelve la red; la app funciona sin conexión.

#### Perfil del atleta

- Ficha editable: datos corporales, experiencia, disciplinas, objetivo y disponibilidad.
- Foto de perfil guardada en el dispositivo.
- Nivel y edad de entrenamiento mostrados en el perfil.
- Datos del perfil sincronizados entre dispositivos.

#### Exportación y eliminación de la cuenta

- Exportación de todos los datos del usuario desde la app.
- Eliminación de la cuenta desde la app; el servidor no conserva filas del usuario.
- Pantalla "Acerca de" con versión, créditos y enlaces legales.
- Registro de errores local: se puede revisar y compartir por correo, o borrar.
- Comprobación de nueva versión: cada pocas horas consulta la última publicación y abre la carpeta de descarga.
- Aviso por correo de cada versión nueva, una sola vez por versión; se puede pedir no recibirlo.

### 02. Biblioteca de ejercicios


#### Catálogo

- Biblioteca de ejercicios reales organizada por disciplina.
- Disciplinas iniciales: calistenia, powerlifting, hipertrofia, halterofilia, pliometría, running, natación, ciclismo, remo, core, movilidad y estiramientos, y funcional.
- Ejercicios en español e inglés; cambiar el idioma cambia también los nombres y textos del catálogo.
- Descarga incremental del catálogo con control de versiones (ETag); se guarda en el dispositivo y funciona sin conexión.
- Fuentes y atribución de cada ejercicio en `distribution/THIRD_PARTY.md`.

#### Búsqueda y filtros

- Búsqueda por nombre dentro de la biblioteca.
- Búsqueda global de ejercicios, rutinas, sesiones y notas desde Inicio.
- Filtros por disciplina, músculo, equipamiento y dificultad.
- Filtro "Favoritos" y favoritos primero al elegir un ejercicio.
- Estrella de favorito en el detalle; se sincroniza entre dispositivos.

#### Detalle del ejercicio

- Explicación técnica en texto, paso a paso.
- Músculos principales y secundarios.
- Equipamiento necesario.
- Nivel de dificultad.
- Alternativas, progresiones y regresiones entre ejercicios.
- Historial propio del ejercicio: mejores series y últimas sesiones.
- Glosario "Aprende" enlazado desde cada término.

#### Ejercicios propios

- Crear un ejercicio propio con nombre, disciplina, músculos y equipamiento.
- Editar y borrar ejercicios propios; el borrado pasa por la papelera de 30 días.
- Detección de duplicados al crear un ejercicio, con aviso antes de guardar.

#### Equipamiento y contexto

- Perfiles de equipo (gimnasio, casa, parque) que filtran el catálogo.
- Ejercicios sin equipo para entrenar en casa.
- Sustitución de un ejercicio por una alternativa durante la sesión.

### 03. Planificación


#### Rutinas

- Crear y editar rutinas: series, rango de repeticiones, carga objetivo, RPE o RIR y descanso por ejercicio.
- Superseries y circuitos dentro de una rutina.
- Duplicar una rutina.
- Guardar una sesión registrada como plantilla de rutina.
- Carpetas para organizar rutinas y archivar las que ya no se usan.
- Historial de versiones de una rutina, con vuelta a una versión anterior.
- Compartir una rutina como archivo e importar las de amigos.
- Rutina express de 20 minutos.
- Rutina en casa sin equipo.
- Convertir una rutina en una secuencia de timers del Reloj.

#### Programas

- Programas por semanas y días, con bloques de entrenamiento.
- Editor de programas: bloques, días y ejercicios.
- Programas básicos de plantilla: 3 días y empuje-tracción-pierna.
- Planes de carrera de 1 km a maratón según el perfil, con distancias, tiempos y ritmos (orientativos).
- Plan de fuerza según equipo y lugar, y vista previa de las plantillas.
- Plan de regreso: propone bajar cargas tras tres semanas o más de pausa.
- Cumplimiento del plan: sesiones y series planificadas contra las realizadas, por semana y por bloque.

#### Calendario

- Vista mensual y semanal de entrenamientos planificados.
- Arrastrar una sesión para reorganizar la semana.
- Reprogramar una sesión perdida.
- Objetivos semanales de sesiones.
- Exportar el calendario al formato ICS para otras aplicaciones.
- Recordatorios de entrenamiento.

#### Previsión de carga

- Carga estimada del día según lo planificado.
- Volumen planificado por músculo.
- Equilibrio empuje-tracción y superior-inferior en lo planificado, con alertas.

#### Papelera y orden

- Papelera de 30 días para rutinas, programas y ejercicios propios borrados.
- Restaurar elementos desde la papelera.

### 04. Registro de entrenamiento


#### Iniciar una sesión

- Iniciar desde una rutina, desde el programa del día o en modo libre.
- Lista previa a la sesión con los ejercicios, el tiempo estimado y la sesión anterior.
- "Última vez": carga y repeticiones de la sesión anterior del mismo ejercicio.
- Copiar la sesión anterior con un toque.
- Pantalla encendida durante la sesión (opcional en Ajustes).

#### Series

- Registro de carga, repeticiones, RPE o RIR, notas y tiempo.
- Series por lado (unilateral).
- Registro de tempo y de equipo utilizado.
- Tipos de serie: calentamiento, drop set, AMRAP, al fallo, rest-pause, cluster, negativa e isométrica; y serie fallida.
- Carga sugerida para la serie siguiente, con su motivo.
- Modo gimnasio: solo la serie actual, el descanso y lo que sigue.
- Aviso de serie atípica (por encima o por debajo de lo habitual).
- Deshacer la última serie.
- Ajustes recordados por ejercicio (carga, incremento, barra).

#### Ejercicios en la sesión

- Agregar, quitar y reordenar ejercicios durante la sesión.
- Superseries durante la sesión.
- Sustituir un ejercicio por una alternativa al vuelo.
- Notas con etiquetas por ejercicio.
- Marcar molestias por zona del cuerpo.

#### Descanso

- Descanso automático al terminar una serie, con tiempo según el tipo de ejercicio.
- Timer de descanso en primer plano, incluso con la pantalla apagada.
- Notificación de descanso con controles (sumar, saltar).
- Aviso 10 segundos antes de que termine el descanso.
- Pantalla de bloqueo con la serie actual.

#### Herramientas de carga

- Calculadora de discos: qué discos poner por lado para una carga dada.
- Calculadora gráfica de discos con colores y tamaños según el peso.
- Series de aproximación sugeridas hasta la carga objetivo.
- Redondeo de carga y barra por defecto configurables.

#### Resumen de la sesión

- Volumen total, duración y series efectivas.
- Récords personales (PR) detectados en la sesión.
- Mejores series de la sesión por ejercicio.
- Comparación con la sesión anterior.
- Sesión guardada como plantilla de rutina.

#### Historial de sesiones

- Lista de sesiones con fecha, duración y volumen.
- Vista de calendario con los días entrenados.
- Editar una sesión ya guardada: series, notas, etiquetas y fecha.
- Borrar una sesión (pasa por la papelera de 30 días).
- Búsqueda en el historial y filtros por etiqueta.
- Etiquetas y notas rápidas, filtrables.

#### Recuperación y robustez

- Recuperación de la sesión en curso si la app se cierra o el teléfono se reinicia.
- Registro completo sin conexión; la sincronización sube los cambios después.
- Conflictos de sincronización resueltos sin perder series.

### 05. Reloj y timers


#### Modos de tiempo

- Cronómetro con vueltas y parciales.
- Temporizador y multitemporizador.
- Intervalos con fases de trabajo y descanso.
- Tabata, EMOM y E2MOM.
- AMRAP y for time.
- Pirámides y secuencias personalizadas.
- Fases por tiempo o por repeticiones.
- Cuenta regresiva antes de una serie cronometrada.

#### Relojes especializados

- Reloj de piscina con salida cada X segundos.
- Reloj de pared y de respiración guiada.
- Metrónomo y reloj de cadencia.
- Vueltas de pista.
- Combate (asaltos) y reloj de frío y sauna.
- Cuenta regresiva a una fecha.
- Test de campo: course navette, sprint de 30 m y Yo-Yo.
- Registro de isométricos con récord personal.
- Práctica de habilidad, calentamiento y movilidad guiados.

#### Perfiles de reloj

- Perfiles guardados y sincronizados entre dispositivos.
- Biblioteca base de perfiles: Tabata, EMOM, boxeo, movilidad, piscina, pomodoro y cocina.
- Compartir perfiles por archivo y por código QR.
- Unir un timer a un ejercicio o a una rutina.
- Historial de vueltas con mejor, peor y promedio; exportar las vueltas a CSV.

#### Control durante el entrenamiento

- Notificación viva con pausa, vuelta, sumar 15 segundos y saltar fase.
- Ajuste del tiempo con el timer en marcha.
- Señales por color y forma en cada fase, háptica distinta por fase y sonidos que no cortan la música.
- Voz con la fase y el próximo ejercicio; anuncio de mitad y de los últimos segundos.
- Modo silencioso.
- Control por botones de volumen.
- Pausa automática al entrar una llamada.
- Pantalla completa legible a 3 metros; pantalla encendida opcional.
- Anillo de progreso que respeta "reducir movimiento".

#### Precisión y accesibilidad

- Motor por marcas de reloj: el tiempo no se pierde aunque la app esté en segundo plano.
- Estado guardado: el timer se recupera al cerrar la app o al reiniciar el teléfono.
- Autotest de precisión del reloj.
- Alarmas exactas en cada cambio de fase.

#### Accesos rápidos

- Pantalla Reloj desde Inicio y desde la sesión activa.
- Widget de Android con el último timer y el entrenamiento de hoy.
- Accesos directos de Android.
- Mosaico de ajustes rápidos.
- Modo horizontal y temas del reloj.

#### Pendiente o no incluido

- Control por voz: pendiente de verificar un reconocimiento sin conexión y gratuito.

### 06. Cardio, natación y salud


#### Running con GPS

- Pantalla previa con posición al instante y cuenta regresiva a elegir.
- Vista satelital (Esri) solo en senderismo; ciclovías en ciclismo.
- Registro de carrera con GPS, con la pantalla apagada.
- Métricas en vivo: distancia, ritmo, tiempo en movimiento y desnivel.
- Parciales automáticos por kilómetro o milla.
- Pausa automática al detenerse.
- Modo ahorro de GPS.
- Ritmo suavizado y filtro de puntos imprecisos.
- Ruta en vivo sobre mapa (MapLibre con OpenFreeMap); mapa oscuro automático.
- Ruta coloreada por ritmo y gráficos de ritmo y altitud.
- Clima de la sesión (Open-Meteo) con ubicación redondeada; desactivable.
- Condiciones anotadas a mano: temperatura, humedad y altitud.
- Avisos por voz de ritmo, parciales y récords (1, 5 y 10 km, media maratón).
- Calzado con kilómetros acumulados por par.

#### Otras actividades de cardio

- Ciclismo y remo en ergómetro.
- Caminata y senderismo.
- Actividad libre.
- Brick (combinación de dos disciplinas en una sesión).
- Partidos y competencias: resultado, minutos y sensación.
- Registro manual de cardio con datos sin GPS.
- Podómetro y cadencia con el contador del teléfono.

#### Análisis de cardio

- Resumen de cada actividad: distancia, tiempo, ritmo medio, desnivel y esfuerzo.
- Parciales en barras horizontales, con la mejora o el empeoramiento de cada uno.
- Intensidad por tramos.
- Mejores esfuerzos por distancia.
- Consistencia de ritmo.
- Ritmo ajustado por pendiente.
- Forma y fatiga con el modelo de Banister.
- Esta semana con meta y racha de cardio.
- Zonas de ritmo calculadas con una marca reciente.
- Predictor de tiempos (Riegel) y pruebas de Cooper y de 5 km.
- Calculadoras de porcentajes, altura de salto y velocidad crítica de nado (en Inicio).
- Entrenamientos de intervalos: 6x400 m, 5x1 km, 8x1 min y fartlek.
- Planes de 1 km a maratón con voz por paso.
- Actividades similares por ruta ("misma ruta").

#### Mapa y ruta

- Trazado de la ruta sin mapa base para compartir.
- Ruta guardada de forma compacta (polilínea) y reconstruida al abrirla.
- Exportar la ruta en GPX.
- Compartir la actividad como imagen (cuatro formatos y varias plantillas).
- Video animado de la ruta, exportable y visible en el detalle de la actividad.

#### Natación

- Natación en piscina: largos, tiempos, estilos, ritmo por 100 m o por 100 yardas.
- Series de natación guardadas y material usado.
- Swolf cuando viene de un reloj.
- Aguas abiertas con GPS (ritmo, distancia y ruta).

#### Salud y Health Connect

- Lectura de Health Connect: sesiones de ejercicio, pasos, frecuencia cardíaca, sueño y frecuencia en reposo.
- Permisos con justificación; sin permisos, el resto de la app funciona igual.
- Importar el pulso de cada actividad con cinco zonas por porcentaje de la frecuencia máxima.
- Frecuencia máxima y en reposo medidas o estimadas, con su margen en el perfil.
- Datos de salud cifrados de extremo a extremo antes de subir al servidor.
- Molestias y lesiones: lista por zona del cuerpo y evolución en el tiempo.
- Pregunta de salud previa con aviso profesional.
- Mapa corporal 2D con mapa de calor de series por semana, mes o año.

#### Pendiente o parcial

- Aguas abiertas: ritmo por 100 m y distancia recta frente a la recorrida, pendientes.
- Zonas de ritmo: pendiente de fuente verificada.
- Pruebas en teléfono real de 30 minutos con pantalla apagada: pendientes (Fase 10).

### 07. Analítica y progreso


Todo el cálculo se hace en el dispositivo sobre la base local, así que funciona sin conexión.

#### Panel de progreso

- Panel principal con el veredicto de progreso y su explicación.
- Umbrales del veredicto ajustables en Ajustes.
- Evolución por ejercicio con gráfico temporal.
- Historial con calendario de días entrenados.
- Periodos: semana, mes y año.

#### Fuerza

- Estimación de una repetición máxima (1RM / e1RM) con Epley o Brzycki; con peso corporal y lastre en calistenia.
- Récords personales (PR) por ejercicio y por variante de calistenia.
- Mejores series por ejercicio.
- Ejercicios estancados sin progreso en el periodo.
- Fuerza relativa y fuerza frente al peso corporal.
- Carga por repeticiones y tonelaje.
- Curva fuerza-repeticiones.

#### Volumen

- Volumen por músculo y por patrón de movimiento.
- Volumen con series efectivas (1,0) y con series de apoyo (0,5).
- Frecuencia de entrenamiento por músculo.
- Distribución de intensidad (RPE o RIR).
- Carga interna de la sesión (sRPE por minutos), carga semanal, monotonía y tensión.

#### Comparaciones

- Comparar dos semanas o dos bloques de un programa.
- Comparar dos sesiones, o las dos últimas de un ejercicio.
- Resumen semanal y mensual.
- Evaluaciones periódicas cada 4 a 8 semanas, comparadas con la anterior.

#### Hábitos

- Rachas de entrenamiento, con racha tolerante.
- Objetivos semanales de sesiones.
- Calendario anual de actividad.
- Mejor día y hora para entrenar, según el historial.
- Mapa de actividad por hora.
- Densidad de entrenamiento (volumen por minuto).
- Eficiencia de la sesión.
- "Qué entrenar hoy" según lo más descuidado.
- Alerta por desequilibrio empuje-tracción y superior-inferior.

#### Medidas corporales

- Peso con tendencia y objetivo.
- Perímetros corporales.
- Índices opcionales con aviso de sus límites.
- Registro de medidas con fecha y gráfico.

#### Cuerpo y molestias

- Mapa corporal 2D: músculos trabajados por periodo, con escala de color accesible para daltonismo.
- Tocar un músculo muestra sus series y ejercicios.
- Comparación de un músculo con el periodo anterior.
- Lista de molestias por zona y su evolución.

#### Presentación

- Paleta de datos accesible para daltonismo en gráficos, zonas y RPE.
- Celebración sobria al batir un récord.
- Cada métrica explica la pregunta que responde; si no responde ninguna, no se muestra.
- Glosario "Aprende" enlazado desde cada término.

#### Parcial o pendiente

- Cumplimiento del plan: solo por sesiones, no por series.
- Evaluaciones sin test de campo ni isométricos.
- Comparar dos sesiones: solo las dos últimas de un ejercicio.
- Etiquetas: solo en sesiones.

### 08. Perfil, ajustes y datos


#### Ajustes generales

- Idioma: español e inglés (la app y el catálogo).
- Tema claro, oscuro y negro puro.
- Acento de color a elegir.
- Unidades completas: kilogramos o libras, kilómetros o millas, metros o yardas.
- Conversor rápido de unidades.
- Fuentes grandes y alto contraste.
- Ayudas contextuales la primera vez.

#### Ajustes de entrenamiento

- Descanso por tipo de ejercicio.
- Incremento de carga por tipo de equipo.
- Barra por defecto y redondeo de cargas.
- RPE o RIR como escala de esfuerzo.
- Series de calentamiento sugeridas.
- Primer día de la semana.
- Pantalla encendida durante la sesión.
- Fórmula de 1RM y umbrales del veredicto.
- Contribución muscular del volumen.

#### Notificaciones

- Una fila por canal, que abre la página del sistema: sonido, vibración y desactivar.
- Notificaciones por tipo: descanso, timers, recordatorios y avisos.
- Horario de silencio.

#### Seguridad y privacidad

- Bloqueo opcional con huella, rostro o bloqueo de pantalla.
- Cambio de contraseña y medidor de fortaleza.
- Lista de dispositivos y cierre remoto.
- Copia de seguridad del sistema de Android desactivada: los datos no salen del teléfono por esa vía.
- Datos de salud cifrados de extremo a extremo.
- Base de datos local cifrada con SQLCipher.

#### Datos: exportar e importar

- Exportar a CSV, JSON y GPX.
- Importar desde CSV y desde otras aplicaciones comunes.
- Detección de duplicados al importar.
- Respaldo local cifrado con la clave de la cuenta.
- Respaldo automático semanal.
- Compartir rutinas e importar las de amigos por archivo.

#### Papelera

- Papelera de 30 días para sesiones, rutinas, programas y ejercicios propios.
- Restaurar o borrar definitivamente desde la papelera.

#### Acerca de

- Versión de la app y comprobación de nueva versión.
- Créditos de las fuentes de ejercicios, mapas y librerías.
- Políticas de privacidad y términos.
- Registro de errores local, para compartir o borrar.

### Pendientes y fuera de alcance


Esta lista muestra lo que todavía no está terminado o no se va a hacer por ahora. Así no se confunde con lo que ya funciona.

#### En curso (Fase 10: endurecimiento y distribución)

- Medir límites reales de Vercel y Neon con el uso.
- Accesibilidad, tiempo de arranque y batería medidos en un teléfono real.
- Pruebas en teléfono real pendientes de la Fase 9: recordar correo, cambio y borrado real de cuenta, compartir rutina, búsqueda, correos en Gmail y segundo dispositivo con datos cifrados.
- Registro de la app como desarrollador verificado para distribución limitada.
- Llaves de acceso (passkeys), solo si son gratuitas y estables.

#### Parcial

- Cuerpo humano 3D: no incluido por ahora; se usa el mapa corporal 2D.
- Aguas abiertas: ritmo por 100 m y distancia recta frente a la recorrida.
- Zonas de ritmo: pendiente de una fuente verificada.
- Planes de carrera y porcentajes: orientativos, sin revisión de un entrenador.
- Recuperación, lesiones, voz, reloj inteligente, video de técnica y llaves de acceso: para una 1.2.0.
- Comparar sesiones y evaluaciones: ver la sección correspondiente en 07.

#### Fuera de alcance por ahora

- Nutrición.
- Red social o feed.
- Planes generados por inteligencia artificial.
- Pagos y suscripciones.
- Publicación en Google Play u otras tiendas.
- Versión para iPhone y PWA.
- Integración con relojes Wear OS.

#### Ideas en banco

Las ideas que no tienen fecha están en [`claude/11-IDEAS-Y-FUTURO.md`](claude/11-IDEAS-Y-FUTURO.md) y en sus bancos temáticos.

## API

La API REST usa JSON con prefijo `/v1`, autenticación por token de acceso y refresco rotativo, y errores en formato `application/problem+json`. Tabla completa de rutas en [`docs/API.md`](docs/API.md).

| Grupo | Rutas principales |
|---|---|
| Autenticación | `/v1/auth/register`, `verify-email`, `login`, `refresh`, `logout`, `password/*` |
| Cuenta | `/v1/me`, `/v1/me/devices`, `/v1/me/export`, `/v1/me/health-key`, `/v1/me/consents` |
| Sincronización | `/v1/sync/push`, `/v1/sync/pull` |
| Catálogo | `/v1/catalog` (descarga incremental con ETag) |

## Seguridad y privacidad

- Contraseñas con **Argon2id**; tokens de sesión cifrados en el teléfono con una clave del Keystore.
- Base local con **SQLCipher** (AES-256); la clave vive en el almacén seguro de Android.
- Datos de salud cifrados de **extremo a extremo**: el servidor solo guarda texto cifrado.
- Copia de seguridad del sistema de Android **desactivada**; los datos no salen del teléfono por esa vía.
- Consultas parametrizadas, validación estricta de entrada y límites de tasa en el acceso.
- Exportación y eliminación de la cuenta desde la propia app.

Detalle completo en [`distribution/SEGURIDAD.md`](distribution/SEGURIDAD.md) y en [`SECURITY.md`](SECURITY.md). Para reportar una vulnerabilidad, sigue las instrucciones de `SECURITY.md` y no abras un issue público.

Políticas vigentes: [privacidad (es)](legal/PRIVACY_POLICY.es.md) · [privacy (en)](legal/PRIVACY_POLICY.en.md) · [términos (es)](legal/TERMS.es.md) · [terms (en)](legal/TERMS.en.md).

## Instalación del APK

1. Descarga el APK firmado desde el enlace que comparte el autor.
2. Verifica la suma SHA-256 publicada en la guía de instalación.
3. Permite la instalación desde la fuente de confianza y abre el archivo.

Guía paso a paso, requisitos (Android 10 o superior) y solución de problemas: [`distribution/INSTALACION.md`](distribution/INSTALACION.md).

## Documentación

| Documento | Contenido |
|---|---|
| [`docs/ARQUITECTURA.md`](docs/ARQUITECTURA.md) | Capas, flujos, sincronización y estructura |
| [`docs/API.md`](docs/API.md) | Rutas, autenticación y formato de errores |
| [`distribution/`](distribution) | Instalación, seguridad, cambios y créditos de terceros |
| [`legal/`](legal) | Política de privacidad y términos |
| [`CHANGELOG.md`](CHANGELOG.md) | Historial de versiones |
| [`claude/`](claude/00-INDICE.md) | Contexto de diseño, fases, decisiones y memoria del proyecto |

## Contribuir

Las contribuciones son bienvenidas dentro de las reglas del proyecto. Lee [`CONTRIBUTING.md`](CONTRIBUTING.md) antes de abrir un cambio y respeta el [código de conducta](CODE_OF_CONDUCT.md).

## Licencia y contacto

Copyright (c) 2026 David Nahuelcar Tecas. Todos los derechos reservados. Solo el titular distribuye el proyecto; el código se publica para lectura y revisión. Detalle en [`LICENSE.md`](LICENSE.md).

Contacto del proyecto: **app.abitus.d@gmail.com**.
