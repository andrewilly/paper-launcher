# Paper Launcher

[![Android CI](https://github.com/andrewilly/paper-launcher/actions/workflows/android.yml/badge.svg)](https://github.com/andrewilly/paper-launcher/actions/workflows/android.yml)

Launcher minimale per Android in stile carta e inchiostro: sfondo color carta `#F4EFE4`,
testo grigio scuro `#2C2A26`, icone stilizzate line-art. Nasce per il Galaxy S10+ (Android 12),
funziona da Android 8 (API 26).

Licenza **GPL-3.0** (`LICENSE`). Nessun tracker, nessun permesso runtime. Rete **solo** per il
controllo aggiornamenti (api.github.com, max 1 richiesta ogni 24 ore) e il download dell'APK della release.

## Cosa fa (v0.9.0)

- **Home predefinita**: intent-filter `HOME` + `MAIN` + `DEFAULT` + `LAUNCHER`, `singleTask`.
- **Home**: data in maiuscoletto e orologio serif; griglia 3×3 o 4×4; fino a **9 app preferite in 3×3
  e 16 in 4×4** (di default le prime 6 in 3×3 e le prime 8 in 4×4, in ordine alfabetico);
  riga "Tutte le app" in basso.
- **Tocco sull'orologio** → apre le sveglie: su Samsung avvia Samsung Clock con intent esplicito
  (`getLaunchIntentForPackage`, il Clock si apre sulla lista sveglie) perché su One UI
  `AlarmClock.ACTION_SHOW_ALARMS` spesso non è gestito; per gli altri clock prova `SHOW_ALARMS`
  e poi Google Orologio / AOSP. **Tocco sulla data** → apre il calendario di sistema
  (`CATEGORY_APP_CALENDAR`, fallback su Samsung Calendar / Google Calendar via launch intent).
  Se non trova nulla mostra un avviso (prima falliva in silenzio).
- **Pressione lunga su orologio o data** → apre Aspetto.
- **Doppio tocco nell'area vuota sotto la griglia** (in home, tra le ultime icone e la riga "Tutte le app") →
  spegne lo schermo. Da Android 9 (S10+) serve attivare una volta il **servizio accessibilità** di
  Paper Launcher (Aspetto → **Servizio accessibilità** → Attiva, oppure Impostazioni → Accessibilità →
  Servizi scaricati → Paper Launcher): usa `GLOBAL_ACTION_LOCK_SCREEN`, lo stesso metodo di Olauncher.
  Se il servizio non è attivo, il doppio tocco apre la schermata Accessibilità. Su Android 8 si usa
  l'amministratore dispositivo (`force-lock`). Interruttore in Aspetto → **Doppio tocco in basso**
  (due tocchi entro 420 ms).
- **Tutte le app**: ricerca istantanea, griglia 4 colonne, indice A–Z sul bordo destro
  (tocco = scorri alla lettera), contatore, tasto Aspetto in alto a destra.
- **Pressione lunga su un'app**: Apri · Sposta a sinistra / Sposta a destra (se fissata in home) ·
  Fissa in home / Rimuovi dalla home · **Info app** (scheda di sistema dell'app) · **Disinstalla**
  (conferma di sistema) · Nascondi.
- **Aspetto**: tema Carta / Inchiostro (notte), **Sfondo di sistema** (tinge di carta lo sfondo
  di sistema, così la panoramica Samsung non mostra più il vecchio sfondo; disattivando ripristina
  quello salvato prima), dimensione testo, colonne della home,
  etichette sotto le icone, animazioni (indice A–Z), app nascoste con ripristino,
  e voce **Launcher predefinito → Apri** che porta alla schermata di sistema per scegliere l'app Home.
- **Aggiornamenti** (Aspetto → **Aggiornamenti**): controllo dell'ultima release su GitHub (all'avvio del
  launcher max una volta ogni 24 ore, oppure a mano con **Cerca**), download dell'APK con verifica della
  firma e apertura dell'installer di sistema (**Scarica e installa**). Serve il permesso
  "Installa app sconosciute" per Paper Launcher (al primo uso si apre la schermata di sistema).
  Non si installa in silenzio: Android chiede sempre la conferma dell'utente.
- **Batteria** (Aspetto → **Batteria**): livello, in carica/in uso, temperatura, salute, tensione e stato
  del Risparmio energetico di sistema; pillole verso **Risparmio energetico**, **Uso batteria**
  (Mantenimento dispositivo Samsung / Device care) e **Accesso ai dati di utilizzo**.
  Con l'accesso ai dati di utilizzo concesso a mano (Impostazioni → Accesso ai dati di utilizzo):
  **App più usate nelle ultime 24 ore** per tempo in primo piano (non mAh). Nessun servizio in
  background: letture solo a schermata aperta.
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
  Il doppio tocco è riconosciuto entro 420 ms. Se non c'è spazio vuoto (9 app fissate su schermo
  piccolo) la zona non esiste: togli un'app fissata.
- **Android 9+ (S10+) — servizio accessibilità**: attivalo una volta da Aspetto → **Servizio
  accessibilità** → **Attiva** (apre Impostazioni → Accessibilità → Servizi scaricati →
  **Paper Launcher** → Attiva). È lo stesso meccanismo di Olauncher su Android 9+:
  `AccessibilityService.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)`. Il servizio è configurato
  con `canRetrieveWindowContent="false"`, non gestisce eventi e non usa la rete: serve solo a
  spegnere lo schermo. Se il servizio non è attivo, il doppio tocco mostra un avviso e apre la
  schermata Accessibilità.
- **Android 8 (API 26–27) — amministratore dispositivo**: `lockNow()` con politica `force-lock`
  (Aspetto → Amministratore dispositivo → Attiva). Su Android 9+ questa via non è più usata: sulla
  v0.5.x su S10+ lo schermo si riaccendeva subito con la schermata impostazioni in sottofondo.
  L'amministratore eventualmente ancora attivo non dà fastidio; lo puoi togliere da Impostazioni →
  Sicurezza → Amministratori dispositivo.
- In Aspetto → **Doppio tocco in basso** si disattiva il gesto.
- Il "Doppio tocco per attivare schermo" di One UI (Impostazioni → Funzioni avanzate → Movimenti e
  gesti) può essere tenuto attivo: non è quello la causa del problema visto con la v0.5.x. Se lo
  vuoi disattivare per altri motivi, il doppio tocco di Paper Launcher funziona lo stesso.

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

## Batteria (v0.8.0)

- Aspetto → **Batteria** apre la schermata: percentuale grande, "in carica / in uso", Temperatura,
  Salute batteria, Tensione, stato del **Risparmio energetico** di sistema.
- Tre scorciatoie: **Risparmio energetico** (`ACTION_BATTERY_SAVER_SETTINGS`), **Uso batteria**
  (avvia Samsung Device care `com.samsung.android.lool`), **Accesso ai dati di utilizzo**
  (`ACTION_USAGE_ACCESS_SETTINGS`).
- **App più usate (24 h)**: serve il consenso *Accesso ai dati di utilizzo* (Impostazioni → Accesso ai
  dati di utilizzo → Paper Launcher), concesso a mano; senza consenso la schermata mostra la guida.
  Tocco su una riga = apre l'app (o l'Info app se non ha icona); **Aggiorna** ricalcola.
  È **tempo in primo piano**, non consumo in mAh (quello ce l'ha solo il sistema).
- Nessun servizio, nessun wakelock, nessun polling: il broadcast batteria è registrato solo mentre la
  schermata Batteria è aperta. L'opzione C del report (toggle via ADB) non è stata implementata.

## Aggiornamenti dell'app (v0.9.0)

- **Controllo**: `https://api.github.com/repos/andrewilly/paper-launcher/releases/latest` (ultima release
  non prerelease). Confronto numerico della versione con quella installata; l'APK è l'asset
  `paper-launcher-<versione>.apk`. Una richiesta al massimo ogni 24 ore, all'avvio del launcher; la
  pillola **Cerca** in Aspetto forza il controllo immediato.
- **Installazione**: Aspetto → Aggiornamenti → **Scarica e installa**: l'APK è scaricato in
  `cacheDir/updates`, verificata la stessa firma dell'app installata, poi si apre l'installer di
  Android (FileProvider) dove confermi l'aggiornamento. Essendo la stessa chiave di firma, si installa
  sopra la versione precedente senza perdere impostazioni.
- **Permesso**: al primo tentativo Android può chiedere di consentire "Installa app sconosciute" a
  Paper Launcher; l'app apre la schermata giusta (`ACTION_MANAGE_UNKNOWN_APP_SOURCES`) e ti dice di
  ritoccare **Installa**.
- **Limiti**: Android non permette l'installazione silenziosa da app normali (solo device owner/root):
  il download è automatico, il tocco di conferma finale è obbligatorio. La verifica delle firme evita
  di aprire l'installer con un APK non firmato dalla nostra chiave.
- **Privacy**: la rete è usata solo verso `api.github.com` e `github.com` (asset APK), con
  `User-Agent: PaperLauncher`; nessun dato personale, nessun analytics. Permessi aggiunti:
  `INTERNET` e `REQUEST_INSTALL_PACKAGES`.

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
  - `ui/battery/BatteryScreen.kt` + `BatteryState.kt` + `UsageAggregator.kt` — schermata Batteria, lettura da BatteryManager, top app 24 h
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
  - `updates/VersionCompare.kt` — confronto versioni (testato)
  - `updates/UpdateChecker.kt` — controllo GitHub Releases, download APK, verifica firma, installer
- `app/src/main/res/drawable/ic_*.xml` — 22 VectorDrawable (20 icone app + ricerca + indietro)
- `tools/svg_to_drawable.py` — converte lo sprite del mockup in VectorDrawable
- `preview/` — mockup HTML interattivo e anteprime PNG
- `wallpapers/` — sfondi pronti color carta/inchiostro per S10+ (PNG 1440×3040 e 1080×2280)
- `docs/` — report di progetto e ricerca GitHub

## Consumi e risorse (v0.8.1)

- La home non si ricompone più ogni secondo: data/ora vivono in un Composable isolato (`HomeHero`) che
  si aggiorna al **cambio di minuto** (60 tick/ora invece di 3600). Griglia, icone e gesture non vengono
  ridisegnate al cambio d'ora.
- Release con **R8 + rimozione risorse**: APK più piccolo e meno memoria a runtime.
- Zero servizi in background, zero wakelock, zero timer periodici; receiver di pacchetto e batteria
  registrati solo finché servono (Activity / schermata aperta).
- Il receiver degli eventi di pacchetto ricarica l'elenco app **fuori dal thread principale**
  (`Dispatchers.Default`), così non pesa anche con raffiche di eventi (avvio, aggiornamenti).
- Rimossa la dipendenza inutilizzata `lifecycle-runtime-ktx` (resta `lifecycle-runtime-compose`).
- Rete solo per gli aggiornamenti: max 1 richiesta HTTP ogni 24 ore all'avvio (pochi KB), più il
  download dell'APK solo su richiesta esplicita.
- Tema **Inchiostro** consigliato su OLED: la carta piena `#F4EFE4` consuma più della media
  (luminanza ~85–90% del bianco contro ~1–2% di `#1F1E1B`).

## Licenza

GPL-3.0 — vedi `LICENSE`.
