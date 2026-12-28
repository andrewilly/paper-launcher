# Paper Launcher

[![Android CI](https://github.com/andrewilly/paper-launcher/actions/workflows/android.yml/badge.svg)](https://github.com/andrewilly/paper-launcher/actions/workflows/android.yml)

Launcher minimale per Android in stile carta e inchiostro: sfondo color carta `#F4EFE4`,
testo grigio scuro `#2C2A26`, icone stilizzate line-art. Nasce per il Galaxy S10+ (Android 12),
funziona da Android 8 (API 26).

Licenza **GPL-3.0** (`LICENSE`). Nessuna rete, nessun permesso runtime, nessun tracker.

## Cosa fa (v0.1.0)

- **Home predefinita**: intent-filter `HOME` + `MAIN` + `DEFAULT` + `LAUNCHER`, `singleTask`.
  Alla prima pressione del tasto Home Android chiede di scegliere Paper Launcher.
- **Home**: data in maiuscoletto e orologio serif; griglia 3×3 o 4×4; fino a 9 app preferite
  (di default le prime 6 in ordine alfabetico); riga "Tutte le app" in basso.
- **Tutte le app**: ricerca istantanea, griglia 4 colonne, indice A–Z sul bordo destro
  (tocco = scorri alla lettera), contatore, tasto Aspetto in alto a destra.
- **Pressione lunga su un'app**: Apri · Fissa in home / Rimuovi dalla home · Nascondi.
- **Pressione lunga su orologio/data**: apre Aspetto.
- **Aspetto**: tema Carta / Inchiostro (notte), dimensione testo, colonne della home,
  etichette sotto le icone, animazioni (indice A–Z), app nascoste con ripristino.
- **Icone**: 20 icone line-art proprietarie (VectorDrawable 24×24, tratto 1.45) mappate su 45 package
  Samsung/Google/comuni (`IconMap.kt`). Per tutte le altre app: icona di sistema in scala di grigi,
  oppure l'iniziale del nome se il sistema non la fornisce.

## Installazione sul Galaxy S10+

1. Apri [Actions](https://github.com/andrewilly/paper-launcher/actions) → ultimo run verde →
   artifact `paper-launcher-debug`, oppure scarica l'APK dalla [Release v0.1.0](../../releases).
2. Collega il telefono e installa:
   `adb install -r app-debug.apk` — oppure copia l'APK sul telefono e aprilo
   (consenti "Installa da origini sconosciute").
3. Premi il tasto Home → Android chiede il launcher predefinito → scegli **Paper Launcher**.

L'APK debug è firmato con la chiave di debug di CI: perfetto per l'uso personale, non per la
distribuzione. La release è prodotta senza firma (`app-release-unsigned.apk`).

## Build locale

Servono JDK 17 e Android SDK (platform 34, build-tools 34.0.0):

```bash
./gradlew testDebugUnitTest assembleDebug assembleRelease
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## CI (GitHub Actions)

`.github/workflows/android.yml`: a ogni push su `main`, su PR e su tag `v*` esegue i test unitari JVM,
compila debug e release e pubblica due artifact (`paper-launcher-debug`,
`paper-launcher-release-unsigned`). Usa l'SDK Android preinstallato sul runner `ubuntu-latest`.

## Struttura del progetto

- `app/src/main/java/it/andrerizzo/paperlauncher/`
  - `MainActivity.kt` — entry point Compose, colori delle barre di sistema
  - `ui/LauncherApp.kt` — stato schermata, ricevitore eventi pacchetti, dialog pressione lunga
  - `ui/home/HomeScreen.kt` — data, orologio, griglia, piede
  - `ui/drawer/DrawerScreen.kt` — ricerca, griglia, indice A–Z
  - `ui/settings/SettingsScreen.kt` — pannello Aspetto
  - `ui/Components.kt` — tessera app, icone, riga impostazioni
  - `ui/theme/PaperTheme.kt` — palette Carta/Inchiostro, serif
  - `data/AppRepository.kt` — elenco app da PackageManager, cache icone
  - `data/Alphabet.kt` — funzioni pure per sezioni e ricerca (testate)
  - `icons/IconMap.kt` — package → icona line-art
  - `settings/Prefs.kt` — preferenze locali (SharedPreferences)
- `app/src/main/res/drawable/ic_*.xml` — 22 VectorDrawable (20 icone app + ricerca + indietro)
- `tools/svg_to_drawable.py` — converte lo sprite del mockup in VectorDrawable
- `preview/` — mockup HTML interattivo e anteprime PNG
- `docs/` — report di progetto e ricerca GitHub

## Licenza

GPL-3.0 — vedi `LICENSE`.
