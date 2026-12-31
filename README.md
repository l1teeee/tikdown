# tikdown

App de Android para guardar en la galería del teléfono los videos, fotos y audios de un link de Instagram, Facebook, TikTok, YouTube y muchos sitios más.

## Qué hace

- Descarga desde un link pegado o desde el botón Compartir de cualquier app.
- Tres formatos: máxima calidad, 720p o solo audio en MP3.
- Guarda todos los archivos de una publicación, hasta 20 por link. En Instagram y Pinterest también las fotos.
- Pone las descargas en cola, muestra portada, título y progreso, y sigue con la app en segundo plano.
- Convierte a MP3 un video ya guardado.
- Descargas con filtros por sitio, tipo y fecha, y el espacio que queda en el teléfono; desde ahí se abre, se convierte o se borra cada archivo.
- Inicio de sesión opcional para los sitios que no muestran su contenido sin una cuenta.
- Actualiza yt-dlp por sí sola, como máximo una vez al día, y también a mano desde Ajustes.

## Uso

1. En la app donde está el video, toca Compartir y elige tikdown; o copia el link y pégalo en Inicio.
2. Si el sitio pide una cuenta, la tarjeta de la descarga muestra Iniciar sesión. Al entrar, la descarga se reintenta sola.
3. El archivo aparece en Descargas y en la galería.

Cada sitio tiene su carpeta:

| Tipo | Carpeta |
| --- | --- |
| Videos | `Movies/tikdown/<sitio>` |
| Audio | `Music/tikdown/<sitio>` |
| Fotos | `Pictures/tikdown/<sitio>` |

## Sitios

Probado con yt-dlp en diciembre de 2026, con links públicos:

| Resultado | Sitios |
| --- | --- |
| Funciona sin cuenta | Instagram, Facebook, TikTok, YouTube, X (videos y GIF), Pinterest, SoundCloud, Twitch (clips y videos grabados), Bluesky, Streamable |
| Pide iniciar sesión | Reddit, Vimeo, historias de Instagram y todo contenido privado o con límite de edad |
| No funciona | Threads, Snapchat, Dailymotion, Tumblr, 9GAG, publicaciones de Facebook o X solo con fotos, carruseles de fotos de TikTok |

yt-dlp admite [muchos sitios más](https://github.com/yt-dlp/yt-dlp/blob/master/supportedsites.md), que la app intenta descargar igual.

## Requisitos

- Android 10 o superior con procesador arm64 (arm64-v8a).
- Para compilar: JDK 21 y Android SDK con la plataforma 37.2.

## Compilar e instalar

```bash
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

La versión release se firma con la clave de depuración de tu equipo, pensada para uso personal y no para Google Play.

## Privacidad

No tiene anuncios ni analítica. Se conecta al sitio de cada link y a GitHub para actualizar yt-dlp.

Si inicias sesión en un sitio, la sesión se guarda solo en el teléfono. La app prueba primero sin ella y la usa únicamente cuando el contenido no es público. Se borra desde Ajustes, en Cuentas.

| Permiso | Para qué |
| --- | --- |
| Internet | Descargar y actualizar yt-dlp |
| Notificaciones | Mostrar el progreso y el resultado; es opcional |
| Servicio en primer plano y mantener activo | Terminar las descargas con la pantalla apagada |

## Limitaciones

- Si un sitio cambia, sus descargas pueden fallar hasta que yt-dlp se actualice.
- No descarga directos ni contenido con DRM, como Netflix o Spotify.
- Se puede iniciar sesión en Instagram, Facebook, X, Reddit, TikTok y Vimeo, siempre con usuario y contraseña: entrar con Google no funciona dentro de la app.
- Un sitio puede limitar o bloquear una cuenta que descarga mucho.

## Tecnología

Kotlin, Jetpack Compose y Material 3. Descarga con [yt-dlp](https://github.com/yt-dlp/yt-dlp) y FFmpeg por medio de [youtubedl-android](https://github.com/JunkFood02/youtubedl-android) (GPL-3.0). Tipografía [Geist](https://github.com/vercel/geist-font) (OFL 1.1, licencia en `app/src/main/assets/licenses`).

Paquetes bajo `app/src/main/java/com/personal/tiktokdl/`:

| Paquete | Contenido |
| --- | --- |
| `domain` | Links, sitios, formatos, motivos de error y filtros de fecha |
| `data` | Motor yt-dlp, sesiones, cola de tareas, guardado en la galería y biblioteca |
| `ui` | Pantallas en Compose y su ViewModel |

## Uso responsable

Descarga solo contenido tuyo o que tengas permiso para guardar, y respeta los derechos de autor y las condiciones de cada sitio.

Proyecto personal, sin relación con ninguna de las plataformas mencionadas.
