# Paper Launcher

[![Android CI](https://github.com/andrewilly/paper-launcher/actions/workflows/android.yml/badge.svg)](https://github.com/andrewilly/paper-launcher/actions/workflows/android.yml)

Launcher minimale per Android in stile carta e inchiostro: sfondo color carta `#F4EFE4`,
testo grigio scuro `#2C2A26`, icone stilizzate line-art. Nasce per il Galaxy S10+ (Android 12),
funziona da Android 8 (API 26).

Licenza **GPL-3.0** (`LICENSE`). Nessuna rete, nessun permesso runtime, nessun tracker.

## Cosa fa (v0.5.0)

- **Home predefinita**: intent-filter `HOME` + `MAIN` + `DEFAULT` + `LAUNCHER`, `singleTask`.
- **Home**: data in maiuscoletto e orologio serif; griglia 3×3 o 4×4; fino a 9 app preferite
  (di default le prime 6 in ordine alfabetico); riga "Tutte le app" in basso.
- **Tocco sull'orologio** → apre le sveglie del clock di sistema (`AlarmClock.ACTION_SHOW_ALARMS`,
  fallback su Samsung Clock / Google Orologio). **Tocco sulla data** → apre il calendario di sistema
  (`CATEGORY_APP_CALENDAR`, fallback su Samsung Calendar / Google Calendar).
- **Pressione lunga su orologio o data** → apre Aspetto.
- **Doppio tocco nell'area vuota sotto la griglia** (in home, tra le ultime icone e la riga "Tutte le app") →
  spegne lo schermo. Richiede una volta sola l'attivazione di Paper Launcher come **amministratore
  dispositivo**: Android apre la schermata di sistema e spiega che il permesso (`force-lock`) serve
  solo a bloccare lo schermo (nessun dato, nessuna password). Si gestisce da Aspetto →
  **Doppio tocco in basso** (interruttore) e **Amministratore dispositivo** (Attiva / Disattiva).
  La zona del doppio tocco è quella libera sotto l'ultima fila di icone: due tocchi entro 420 ms;
  se l'amministratore non è attivo si apre la schermata di attivazione.
- **Tutte le app**: ricerca istantanea, griglia 4 colonne, indice A–Z sul bordo destro
  (tocco = scorri alla lettera), contatore, tasto Aspetto in alto a destra.
- **Pressione lunga su un'app**: Apri · Sposta a sinistra / Sposta a destra (se fissata in home) ·
  Fissa in home / Rimuovi dalla home · Nascondi.
- **Aspetto**: tema Carta / Inchiostro (notte), **Sfondo di sistema** (tinge di carta lo sfondo
  di sistema, così la panoramica Samsung non mostra più il vecchio sfondo; disattivando ripristina
  quello salvato prima), dimensione testo, colonne della home,
  etichette sotto le icone, animazioni (indice A–Z), app nascoste con ripristino,
  e voce **Launcher predefinito → Apri** che porta alla schermata di sistema per scegliere l'app Home.
- **Icone**: 20 icone line-art proprietarie (VectorDrawable 24×24, tratto 1.45) mappate su 45 package
  Samsung/Google/comuni (`IconMap.kt`). Per tutte le altre app: icona di sistema in scala di grigi,
  oppure l'iniziale del nome se il sistema non la fornisce.

## Come impostare Paper Launcher come launcher predefinito

Android non lascia che un'app si dichiari da sola predefinita: la scelta la fa l'utente.
Tre strade, tutte equivalenti:

1. **Dall'app** (v0.2.0): cassetto → icona slider in alto a destra → **Aspetto** → riga
   **Launcher predefinito** → **Apri**. Si apre la schermata di sistema: scegli **Paper Launcher**.
2. **Dai tasti**: premi il tasto **Home** → Android chiede "Completa azione usando" →
   scegli **Paper Launcher** → **Sempre**.
3. **Dalle impostazioni Samsung (One UI 4.1)**: Impostazioni → **App** → **Scegli app predefinite** →
   **App Home** (o **Home screen**) → **Paper Launcher**.

Per tornare indietro: stessa schermata → scegli l'altro launcher (es. "One UI Home").
Se dopo l'installazione il tasto Home apre ancora One UI, manca solo questo passaggio.

## Installazione sul Galaxy S10+

1. Scarica `paper-launcher-<versione>.apk` dall'ultima
   [Release](https://github.com/andrewilly/paper-launcher/releases) (APK **firmato**), oppure
   prendi l'artifact `paper-launcher-release` dall'ultimo run verde di
   [Actions](https://github.com/andrewilly/paper-launcher/actions).
2. Copia l'APK sul telefono e aprilo (consenti "Installa da origini sconosciute"), oppure
   `adb install -r paper-launcher-<versione>.apk`.
3. Scegli Paper Launcher come home predefinita (vedi sezione sopra).

L'APK debug (`paper-launcher-debug`, firmato dalla chiave debug di CI) serve solo per una
prova pulita: ha una firma diversa dalla release e non si aggiorna sopra di essa.

## Doppio tocco per spegnere lo schermo

- In home: **due tocchi rapidi nell'area vuota sotto la griglia**, cioè sotto le righe di icone e
  sopra la riga "Tutte le app". Sulle tessere app il doppio tocco non spegne nulla (apre l'app).
  Il doppio tocco è riconosciuto entro 420 ms (più permissivo dei 300 ms di sistema).
  Se in home non c'è spazio vuoto (9 app fissate su schermo piccolo) la zona non esiste: togli un'app
  fissata o disattiva schermo dai tasti laterali.
- Prima volta: Android apre la schermata **Attiva amministratore dispositivo**; premi **Attiva**.
  Il permesso richiesto è solo `force-lock` (blocco schermo): niente wipe, niente password, niente altro.
  La stessa schermata è raggiungibile da Aspetto → **Amministratore dispositivo** → **Attiva**.
- In Aspetto → **Doppio tocco in basso** si disattiva il gesto; **Amministratore dispositivo → Disattiva**
  rimuove il permesso. Se l'amministratore non è attivo, il doppio tocco riapre la richiesta di sistema.
- **Se lo schermo si spegne e si riaccende subito (lampo)**: è il gesto di sistema di One UI
  **"Doppio tocco per attivare schermo"** (Impostazioni → Funzioni avanzate → Movimenti e gesti) che
  reagisce agli stessi due tocchi. Dalla v0.5.2 lo spegnimento parte 350 ms dopo il secondo tocco per
  lasciar scadere quella finestra; se il lampo dovesse ancora comparire, disattiva quel gesto di sistema.
- **Cosa fare se il doppio tocco non risponde**: Aspetto → **Amministratore dispositivo** deve dire
  **attivo** (se dice "non attivo" premi Attiva e conferma nella schermata di sistema);
  **Doppio tocco in basso** deve essere acceso; il doppio tocco va fatto nell'area vuota (non su
  un'icona). Se lo stato è attivo ma non spegne, e compare un avviso "Blocco schermo non disponibile",
  manca solo l'attivazione dell'amministratore.
- Su Android 12 un'app normale non può spegnere lo schermo: l'amministratore dispositivo (o un
  servizio di accessibilità) è l'unica via. Il "Doppio tocco per spegnere lo schermo" di One UI
  vale solo con One UI Home, non con launcher di terze parti.

## Sfondi pronti (impostazione manuale)

Se preferisci impostare lo sfondo a mano, in `wallpapers/` ci sono PNG a piena risoluzione
dello schermo del S10+ (rapporto 19:9, nessun ritaglio):

- [wallpapers/carta-1440x3040.png](wallpapers/carta-1440x3040.png) — carta `#F4EFE4`, risoluzione nativa
- [wallpapers/carta-1080x2280.png](wallpapers/carta-1080x2280.png) — carta `#F4EFE4`, FHD+ (impostazione predefinita S10+)
- [wallpapers/inchiostro-1440x3040.png](wallpapers/inchiostro-1440x3040.png) — inchiostro `#1F1E1B`
- [wallpapers/inchiostro-1080x2280.png](wallpapers/inchiostro-1080x2280.png) — inchiostro `#1F1E1B`, FHD+

Link diretto al file (da aprire o salvare):
`https://raw.githubusercontent.com/andrewilly/paper-launcher/main/wallpapers/carta-1080x2280.png`

**Impostazione su Samsung S10+ (One UI 4.1)**

1. Copia il PNG sul telefono (o salvalo dal link sopra con il browser).
2. Galleria → apri l'immagine → menu ⋮ → **Imposta come sfondo** → **Schermata Home**.
   In alternativa: Impostazioni → **Sfondo e stile** → **Sfondi** → **Dalla Galleria** → scegli il PNG.
3. Prima di farlo, **disattiva** in Paper Launcher → Aspetto → **Sfondo di sistema**: se resta
   attivo, alla prossima apertura o cambio tema l'app riscrive lo sfondo col suo (e disattivandolo
   ripristina quello che aveva salvato).

Con l'aggiornamento v0.4.0 l'opzione in-app usa un bitmap a piena risoluzione dello schermo
(prima era 64×64, e One UI lo applicava solo a una porzione di schermo).

## Aggiornamenti (perché prima dava errore e come è risolto)

Fino alla v0.2.0 l'APK era firmato con la chiave debug generata al volo a ogni run di CI:
due build avevano firme diverse, quindi Android rifiutava l'installazione sopra la versione
precedente (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`, "App non installata").

Dalla v0.3.0 la release è firmata con una chiave stabile del progetto, custodita nei GitHub
Secrets del repository (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`):

- la release `paper-launcher-<versione>.apk` si installa sopra la precedente senza disinstallare;
- un push del tag `v*` compila, firma, verifica la firma con `apksigner` e pubblica la release
  con l'APK allegato: nessun passaggio manuale;
- passaggio una tantum: se sul telefono c'è la v0.2.0 (o precedente, firmata debug), disinstallala
  una volta e installa la v0.3.0 release; da lì in avanti gli aggiornamenti sono automatici.

Backup della chiave (fuori dal repo, non condividerla): `~/Documents/Projects/paper-launcher-signing/`.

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
  - `data/PinnedOrder.kt` — spostamento/toggle ordinato delle app fissate (testate)
  - `data/Alphabet.kt` — funzioni pure per sezioni e ricerca (testate)
  - `icons/IconMap.kt` — package → icona line-art
  - `settings/Prefs.kt` — preferenze locali (SharedPreferences)
  - `ui/SystemIntents.kt` — intent di sistema: avvio app, sveglie, calendario, impostazioni Home
  - `admin/ScreenLock.kt` + `admin/PaperDeviceAdminReceiver.kt` — blocco schermo via amministratore dispositivo
  - `wallpaper/SystemWallpaper.kt` — sfondo di sistema color carta con backup/ripristino
- `app/src/main/res/drawable/ic_*.xml` — 22 VectorDrawable (20 icone app + ricerca + indietro)
- `tools/svg_to_drawable.py` — converte lo sprite del mockup in VectorDrawable
- `preview/` — mockup HTML interattivo e anteprime PNG
- `wallpapers/` — sfondi pronti color carta/inchiostro per S10+ (PNG 1440×3040 e 1080×2280)
- `docs/` — report di progetto e ricerca GitHub

## Licenza

GPL-3.0 — vedi `LICENSE`.
