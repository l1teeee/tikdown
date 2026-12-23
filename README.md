# tikdown

App de Android para descargar videos de TikTok en la galería del teléfono.

## Qué hace

- Descarga el video desde un link pegado o desde el botón Compartir de TikTok.
- Elige la mejor calidad disponible.
- Guarda los videos en `Movies/tikdown`, visibles en la galería.
- Biblioteca con miniatura, calidad y duración, con filtros por fecha (todo, hoy, 7 días, 30 días); desde ahí se abren o se borran.
- Actualiza yt-dlp por sí sola, como máximo una vez al día, y también a mano desde Ajustes.

## Uso

1. En TikTok, toca Compartir, luego Más y elige tikdown; o copia el link y pégalo en la app.
2. El video aparece en la Biblioteca y en la galería.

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

Solo pide permiso de internet. No tiene cuentas, anuncios ni analítica. Se conecta a TikTok para descargar y a GitHub para actualizar yt-dlp.

## Limitaciones

Si TikTok cambia su sitio, las descargas pueden fallar hasta que yt-dlp se actualice. No descarga videos privados.

## Tecnología

Kotlin, Jetpack Compose y Material 3. Descarga con [yt-dlp](https://github.com/yt-dlp/yt-dlp) y FFmpeg por medio de [youtubedl-android](https://github.com/JunkFood02/youtubedl-android) (GPL-3.0).

Paquetes bajo `app/src/main/java/com/personal/tiktokdl/`:

| Paquete | Contenido |
| --- | --- |
| `domain` | Links, formatos y filtros de fecha |
| `data` | Descarga, guardado en la galería y biblioteca |
| `ui` | Pantallas en Compose y su ViewModel |

## Uso responsable

Descarga solo videos tuyos o que tengas permiso para guardar, y respeta los derechos de autor y las condiciones de TikTok.

Proyecto personal, sin relación con TikTok ni ByteDance.
