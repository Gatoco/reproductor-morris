# Reproductor Morris — Plan de Desarrollo

## 1. Visión general

Reproductor de música para Android, orientado a archivos MP3 (y otros formatos) que el usuario descarga manualmente (por ejemplo vía SoulSeek en PC). La app escanea el almacenamiento del dispositivo, organiza la biblioteca, reproduce con fondo persistente y ofrece una UI premium en tema oscuro.

- **Plataforma**: Android nativo (Kotlin + Jetpack Compose)
- **Tema**: Dark mode Material 3 por defecto
- **Distribución**: APK / F-Droid (sin Google Play obligatorio)
- **Auth SoulSeek**: No aplica (descarga manual; la app no se conecta a SoulSeek)

## 2. Decisiones de diseño

| Aspecto | Decisión |
|---------|----------|
| Origen de música | Descarga manual + escaneo completo del almacenamiento |
| Background playback | Esencial (Foreground Service + notificación) |
| Formatos soportados | MP3, OGG, FLAC, AAC, WAV |
| Stack | Kotlin + Jetpack Compose + Coroutines/Flow |
| Playlists | CRUD desde el MVP |
| UI | Premium: carátulas, ecualizador, visualizador, letras |
| Carátulas | Descarga automática desde el MVP |
| Distribución | APK lateral / F-Droid |

## 3. Arquitectura

```
app/
 ├─ data/              # Fuentes de datos (MediaStore, Room, archivos)
 │   ├─ local/         # DAOs Room, escaneo MediaStore
 │   └─ repository/   # Repositorios (MusicRepository, PlaylistRepository)
 ├─ domain/            # Modelos, use cases, reglas de negocio
 ├─ ui/                # Compose: pantallas, componentes, tema
 │   ├─ theme/         # Colores dark, tipografía, shapes
 │   ├─ player/        # Pantalla reproductor, visualizador
 │   ├─ library/       # Lista de canciones, álbumes, artistas
 │   └─ playlists/     # Gestión de playlists
 ├─ service/           # PlaybackService (Foreground, MediaSession)
 ├─ di/                # Hilt modules
 └─ util/              # Extensiones, helpers
```

- **Clean Architecture** ligera (data/domain/ui).
- **MVVM** con ViewModels + StateFlow.
- **Hilt** para DI.
- **Room** para playlists, favoritos, historial.
- **MediaStore** para escaneo de audio del dispositivo.
- **Media3 (ExoPlayer)** para reproducción + MediaSession.

## 4. Stack tecnológico

| Herramienta | Uso |
|-------------|-----|
| Kotlin 1.9+ | Lenguaje |
| Jetpack Compose + Material 3 | UI |
| Coroutines + Flow | Asincronía |
| Hilt | DI |
| Room | Persistencia local (playlists, favoritos) |
| Media3 ExoPlayer | Reproductor de audio |
| Coil | Carga de carátulas |
| Navigation Compose | Navegación |
| Accompanist Permissions | Permisos runtime |

## 5. Formatos de audio soportados

| Formato | Extensión | Soporte ExoPlayer | Notas |
|---------|-----------|-------------------|-------|
| MP3 | .mp3 | Sí | Formato principal |
| OGG/Vorbis | .ogg | Sí | |
| FLAC | .flac | Sí | Lossless |
| AAC/M4A | .aac, .m4a | Sí | |
| WAV | .wav | Sí | PCM |

Filtros de MediaStore:
```
MIME types: audio/mpeg, audio/ogg, audio/flac, audio/aac, audio/x-wav
```

## 6. Permisos

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_MEDIA_AUDIO" />   <!-- API 33+ -->
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" /> <!-- API 33+ -->
```

## 7. UI / UX (Tema oscuro premium)

**Paleta**:
- Fondo primario: `#121212`
- Superficie: `#1E1E1E`
- Acento: `#03DAC6` (cyan) / `#BB86FC` (morado)
- Texto primario: `#EEEEEE`
- Texto secundario: `#A0A0A0`

**Pantallas**:
1. **Biblioteca** — Tabs: Canciones / Álbumes / Artistas / Carpetas
2. **Reproductor** — Carátula grande, barra de progreso, controles, cola, letras, visualizador
3. **Playlists** — Lista + crear/editar/eliminar
4. **Buscador** — Busca por título/artista/álbum
5. **Ajustes** — Tema, calidad, carpeta de música, ecualizador

**Features locales** (open-source, sin tiers, sin red):
- Carátulas embebidas (ID3 artwork, sin descarga de red)
- Letras sincronizadas (LRC local, archivo lado a lado)
- Ecualizador (AudioEffect EQ)
- Transiciones y animaciones

## 8. Roadmap

### Fase 1 — Fundación (actual)
- [ ] Inicializar proyecto Android (Gradle, manifest, paquetes)
- [ ] Configurar tema oscuro Material 3 con Compose
- [ ] Navegación básica (Navigation Compose)
- [ ] Hilt configurado

### Fase 2 — Biblioteca
- [ ] Escaneo de almacenamiento (MediaStore)
- [ ] Pantalla de lista de canciones
- [ ] Modelos de dominio y repositorio
- [ ] Room para favoritos/playlists

### Fase 3 — Reproductor
- [ ] PlaybackService (Foreground + MediaSession)
- [ ] Controles de reproducción (play/pausa/siguiente/anterior)
- [ ] Pantalla reproductor con carátula y progreso
- [ ] Notificación de reproducción

### Fase 4 — Playlists y búsqueda
- [ ] CRUD de playlists
- [ ] Pantalla de búsqueda
- [ ] Cola de reproducción

### Fase 5 — Features locales
- [ ] Carátulas embebidas (ID3 artwork local, sin descarga)
- [ ] Letras (LRC local, archivo lado a lado)
- [ ] Ecualizador
- [ ] Visualizador de audio (FFT)

### Fase 6 — Pulido y distribución
- [ ] Icono, splash, branding
- [ ] Build F-Droid / APK release
- [ ] README y documentación

## 9. Estructura de carpetas (proyecto)

```
reproductor-morris/
 ├─ plan_reproductor_mp3.md
 ├─ app/
 │   ├─ build.gradle.kts
 │   └─ src/main/
 │       ├─ AndroidManifest.xml
 │       ├─ java/com/morris/player/
 │       │   ├─ MorrisApp.kt
 │       │   ├─ data/
 │       │   ├─ domain/
 │       │   ├─ ui/
 │       │   ├─ service/
 │       │   ├─ di/
 │       │   └─ util/
 │       └─ res/
 │           ├─ values/
 │           ├─ drawable/
 │           └─ mipmap/
 ├─ build.gradle.kts
 ├─ settings.gradle.kts
 └─ gradle/
```

## 10. Convenciones

- Kotlin, sin comentarios a menos que se pidan.
- Nombres en inglés para código, español para documentación.
- Commits en español, formato: `feat: ...`, `fix: ...`, `docs: ...`.
- minSdk 24, targetSdk 34.