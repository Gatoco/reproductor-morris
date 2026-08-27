# Reproductor Morris

Reproductor de música local para Android, código abierto, sin red ni tracking.
Escanea el almacenamiento del dispositivo (MediaStore) y reproduce MP3, OGG, FLAC,
AAC, M4A y WAV con un servicio foreground persistente y notificación de media.

## Características

- **Biblioteca** con tabs Canciones / Álbumes / Artistas (escaneo MediaStore).
- **Permisos runtime** (Activity Result API, sin Accompanist).
- **Reproductor** con carátula (Coil), barra de progreso seekable, controles prev/play-pause/next.
- **PlaybackService** Foreground + Media3 ExoPlayer + MediaSession + notificación de media.
- **Navegación** real con Navigation Compose y bottom bar (Biblioteca, Buscar, Playlists, Ajustes).
- **Buscador** por título / artista / álbum (con debounce).
- **Playlists CRUD** con Room (crear, listar, eliminar, añadir/quitar canciones).
- **Favoritos e historial** persistidos en Room (entidades + DAOs disponibles).
- Tema oscuro Material 3, paleta `#121212` / `#03DAC6` / `#BB86FC`.

## Stack

- Kotlin + Jetpack Compose + Material 3 (dark)
- Hilt (DI), Room, Media3 ExoPlayer + MediaSession, Coil, Navigation Compose
- Coroutines + Flow + StateFlow
- minSdk 24, targetSdk 34

## Descargar e instalar

### APK de release (recomendado para testear)

1. Descarga `releases/reproductor-morris-0.1.0.apk` desde este repo.
2. Transfiérelo a tu celular.
3. En el celular: Ajustes → Seguridad → "Instalar apps de origen desconocido" (o permite
   instalar desde tu app de archivos al abrir el APK).
4. Abre el APK desde tu gestor de archivos e instala.
5. Abre "Reproductor Morris", concede permiso de audio, reproduce.

> La APK está firmada con un keystore de desarrollo auto-generado. No es para Play Store;
> es para testing local. Cualquiera puede verificar la firma con el keystore en este repo.

### Build desde código

Requisitos: JDK 17, Android SDK 34.

```bash
./gradlew assembleRelease
# APK en app/build/outputs/apk/release/app-release.apk
```

Para debug (con firma de debug de Android):

```bash
./gradlew assembleDebug
# APK en app/build/outputs/apk/debug/app-debug.apk
```

## Arquitectura

```
app/src/main/java/com/morris/player/
├─ data/
│   ├─ local/         MediaStoreDataSource, MorrisDatabase, entities/, dao/
│   └─ repository/    MusicRepository (suspend), PlaylistRepository (suspend)
├─ domain/           Track, Playlist
├─ service/           PlaybackService (MediaSessionService), PlaybackController, PlaybackState
├─ ui/
│   ├─ MainActivity, MorrisNavHost (NavHost + bottom bar)
│   ├─ library/       LibraryScreen (tabs + permisos), LibraryViewModel
│   ├─ player/        PlayerScreen (Coil + controles), PlayerViewModel
│   ├─ search/        SearchScreen, SearchViewModel
│   ├─ playlists/     PlaylistsScreen, PlaylistDetailScreen, ViewModels
│   └─ settings/      SettingsScreen (placeholder)
├─ di/                AppModule (Room, DAOs)
└─ util/              AudioFormats
```

Clean Architecture ligera (data / domain / ui) + MVVM con StateFlow.

## Estado

| Fase | Estado |
|------|--------|
| 1 — Fundación (Gradle, tema, Hilt, nav) | ✅ |
| 2 — Biblioteca (MediaStore, tabs, permisos, Room) | ✅ |
| 3 — Reproductor (PlaybackService, MediaSession, controles, notificación) | ✅ |
| 4 — Playlists y búsqueda | ✅ |
| 5 — Features locales (carátulas ID3, LRC, EQ, FFT) | 🔲 pendiente |
| 6 — Pulido (splash, icono real, F-Droid) | parcial (icono placeholder) |

> Sin tiers "premium". Es app local open-source. Features como carátulas embebidas,
> letras LRC, ecualizador y visualizador son features normales pendientes.

Ver `plan_reproductor_mp3.md` para el roadmap completo.

## Build

```bash
./gradlew assembleDebug
```

> La app no se conecta a internet ni descarga música. El usuario descarga los
> archivos manualmente; la app los escanea y reproduce.