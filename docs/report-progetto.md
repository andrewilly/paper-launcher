# Report — launcher minimale "carta e inchiostro" per Galaxy S10+

Data: 28/12/2026 · Stato: **approvata e implementata — v0.1.0 pubblicata su GitHub** (vedi §11)

---

## 1. Obiettivo

Sostituire la home di Samsung con un launcher che si comporti e si veda come un e-reader:
sfondo color carta, testo grigio scuro, icone stilizzate a tratto sottile per ogni app.
Niente colori, niente animazioni decorative, niente rete, niente tracker.

## 2. Vincoli misurati (non ipotizzati)

**Telefono** — Galaxy S10+ (serie SM-G975):

- Ultima versione ufficiale: Android 12 / One UI 4.1 → **API 31**. È il tetto reale di target runtime.
- Schermo 6.4" Dynamic AMOLED, 1440×3040, 19:9, 522 ppi; risoluzione di sistema impostabile a FHD+ 1080×2280.
- Non è un pannello e-ink: la resa "carta" è una scelta grafica, non un vincolo hardware.
  Il tema "inchiostro" scuro ha anche un vantaggio reale: meno pixel accesi su AMOLED.

**Macchina di sviluppo** (verificato ora in questa cartella):

- `java` presente solo come stub di macOS → **nessun JDK installato**.
- `gradle` assente, `ANDROID_HOME` vuoto, `adb` assente, `gh` assente.
- `node`, `python3`, `git` presenti. La cartella non è ancora un repository git.
- Firefox è installabile da riga di comando in headless: è così che ho generato le anteprime PNG del mockup.

⇒ **Fase 0 obbligatoria**: installare JDK 17 + Android SDK Command-line Tools (o Android Studio completo), poi `adb`.
Il Gradle wrapper (`./gradlew`) evita di installare Gradle a parte. Peso stimato SDK: ~1.5 GB.

## 3. Ricerca GitHub — sintesi operativa

Dettaglio completo in `docs/ricerca-github.md`. Il quadrato:

- **gezimos/inkOS** (582★, Kotlin + Compose Material 3, GPL-3.0, minSdk 26, target 36): il riferimento moderno
  per un launcher e-ink. Multipagina, orologio configurabile, drawer con indice A–Z, ricerca. Usa `QUERY_ALL_PACKAGES`.
- **tanujnotes/Olauncher** (4.103★, Kotlin, Views, GPL-3.0, minSdk 24, target 36): il riferimento di minimalismo e UX.
- **Modificator/E-Ink-Launcher** (265★, Java, Apache-2.0, minSdk 14, target 28): la prova che un launcher e-ink
  sta in una sola Activity e pochissime dipendenze.
- **jrpie/launcher** (535★, Kotlin, Views, minSdk 21, target 36): documentazione esemplare su build CLI e scope.
- Minori: **readblio** (21★, e-ink + lettura), **kolauncher** (18★), **zanjie1999/Eink-Launcher** (29★), **ThinkLauncher** (94★).

Cosa fanno tutti allo stesso modo:

1. `MAIN` + `HOME` + `DEFAULT` + `LAUNCHER` sull'Activity, `singleTask`, `excludeFromRecents`.
2. `QUERY_ALL_PACKAGES` (obbligatorio su Android 11+ per vedere le altre app). Nessun permesso runtime.
3. Nessun set di icone disegnate a mano: mostrano testo o icone di sistema desaturate.
   **Il nostro punto di differenza è proprio lì.**
4. Build via Gradle wrapper + JDK 17 + Android SDK.

## 4. Design: "Carta e inchiostro"

Guarda prima `preview/mockup.html` (interattivo, si apre nel browser) e i due PNG affiancati
`preview/mockup-carta.png` e `preview/mockup-inchiostro.png`. Tre schermate simulate:

1. **Home** — data in maiuscoletto spaziato, orologio grande in serif con numeri "old-style",
   filetto corto al centro, 6 app su griglia 3×3 con anello hairline, riga in basso "Tutte le app".
   Barra di stato ridotta a orario + segnale/wifi/batteria a tratto fine.
2. **Tutte le app** — ricerca con sottolineatura, griglia 4 colonne su 20 icone, indice alfabetico
   A–Z sul bordo destro (lettera corrente in inchiostro pieno, le altre sbiadite).
3. **Aspetto** — impostazioni: tema Carta/Inchiostro, carattere, dimensione testo, colonne home,
   icone stilizzate on/off, etichette on/off, animazioni off.

**Palette**

- Carta `#F4EFE4` · Carta 2 `#ECE6D7` · Inchiostro `#2C2A26` · Inchiostro soft `#5A564D` · Inchiostro faint `#8F8A7C`
- Filetti a `rgba(44,42,38,.16)`, forte `.42`.
- Tema notte: fondo `#1F1E1B`, inchiostro `#D9D3C4`.

**Tipografia**

- Serif da libro: Iowan Old Style / Palatino in mockup; nell'app **Literata** (OFL, Google Fonts) includendo il file
  nel pacchetto — nessuna chiamata di rete.
- Numeri old-style per orologio e contatori; etichette 11 e 9.5, tracking largo sui maiuscoletti.

**Icone**

- Line-art su griglia 24×24, tratto 1.45, terminali arrotondati, unico colore ereditato (`currentColor`).
- 20 icone disegnate a mano per il mockup: telefono, messaggi, fotocamera, galleria, browser/globo,
  impostazioni/slider, calendario, orologio, musica, note, file, contatti, meteo, calcolatrice, mappa, posta,
  negozio, registratore, podcast, libro.
- Nell'app: gli stessi disegni diventano **VectorDrawable** in `res/drawable` (o `ImageVector` in Compose),
  mappati per `packageName` (es. `com.samsung.android.dialer` → `ic_phone`).
- **Fallback per le app non mappate**: icona reale dell'app passata in scala di grigi e contrastata,
  dentro lo stesso cerchio hairline. Su Android 12 non esiste l'API `monochrome` (arriva con Android 13),
  quindi la conversione la facciamo noi con `ColorMatrixSaturation = 0` + soglia.
  Nessuna icona di terzi viene ridistribuita: i fallback sono generati a runtime dal telefono.

**Stati**

- Normale: anello `rule`. Hover/pressione: anello `rule-soft`; `:active` inverte (fondo inchiostro, icona carta).
- Nessuna animazione oltre 150 ms; opzione per disattivarle del tutto (già prevista in Impostazioni).

## 5. Architettura proposta

- **Linguaggio/UI**: Kotlin + Jetpack Compose (come inkOS, l'approccio più rapido per un layout tipografico
  così curato), Material 3 usato solo per struttura e accessibilità, tema personalizzato.
- **SDK**: `minSdk 26` (Android 8), `targetSdk 34` (o 36), `compileSdk 34/36`; **test reale su API 31** (Android 12).
- **JDK 17**, AGP 8.x, Gradle wrapper committato. Nessuna dipendenza oltre AndroidX + Compose + lifecycle.
- Pacchetti:

```
it.minimallauncher.paper (nome provvisorio)
├─ MainActivity.kt          manifest HOME/DEFAULT, singleTask, edge-to-edge
├─ data/AppRepository.kt    PackageManager.queryIntentActivities(MAIN/LAUNCHER), cache, ordinamento
├─ data/AppEntry.kt         label, packageName, component, icona (memoizzata in LRU)
├─ ui/LauncherState.kt      schermata corrente (Home / Drawer / Aspetto), ricerca, impostazioni
├─ ui/home/HomeScreen.kt    data, orologio, griglia 3×3, piede "Tutte le app"
├─ ui/drawer/DrawerScreen.kt ricerca, griglia 4 col, indice A–Z
├─ ui/settings/SettingsScreen.kt
├─ ui/theme/Paper.kt        token colore (carta/inchiostro), tipografia, dimensioni
├─ icons/IconMap.kt         packageName → R.drawable.ic_*
├─ icons/LegacyIcon.kt      fallback monocromatico per app non mappate
└─ settings/Preferences.kt  DataStore: tema, font scale, colonne, etichette, animazioni
```

- **Persistenza**: Jetpack DataStore (file locale), zero rete, zero permessi internet nel manifest.
- **Permessi manifest**: solo `QUERY_ALL_PACKAGES` con `tools:ignore`. Nessun permesso runtime.
- **Aggiornamento**: `BroadcastReceiver` per `PACKAGE_ADDED/REMOVED/REPLACED` per non ricalcolare a ogni frame.

## 6. Funzionalità

**v0.1 (MVP)**

- Registrazione come launcher di sistema (selezione "Home predefinita").
- Home: data, orologio, griglia configurabile 3×3 / 4×4, app preferite, apertura diretta.
- Drawer: ricerca istantanea, ordinamento alfabetico, indice A–Z, apertura.
- Icone line-art mappate + fallback monocromatico automatico.
- Tema carta e tema inchiostro; scala testo; etichette on/off; animazioni on/off.
- Impostazioni: nascondi app, rinomina etichetta, riordina preferiti, scelta icone.

**v0.2 (dopo la v0.1, solo se vuoi)**

- Long-press: info app, disinstalla, nascondi.
- Gesture: swipe su per il drawer, doppio tap per spegnere lo schermo / sospendere (solo se disponibile).
- Import/export impostazioni in JSON.
- Profili (es. "lettura" con tre app e orologio analogico a tratto).

**Fuori scope (decise ora per non gonfiare il progetto)**

- Widget Android nativi (complessità sproporzionata per un launcher minimale; inkOS li ha, noi no in v0.1).
- Icone a colori, temi multipli, font premium, feed/news, meteo, ricerca web.
- Play Store: sideload via `adb install` / APK firmato a mano, così nessuna revisione esterna.

## 7. Piano di lavoro (dopo il tuo OK)

| Fase | Contenuto | Verifica |
|---|---|---|
| 0 | Installazione JDK 17 + Android SDK cmdline tools + `adb`; `git init` | `java -version`, `sdkmanager --list`, `adb devices` |
| 1 | Scaffold: Gradle wrapper, manifest con HOME, MainActivity vuota che si registra come launcher | `./gradlew :app:assembleDebug`; `adb install` su S10+; scelta come home predefinita |
| 2 | Tema Paper (token, Literata nel pacchetto), tipografia, stati | Screenshot da emulatore API 31 confrontato con il mockup |
| 3 | AppRepository + Home + Drawer funzionanti con icone di sistema | Apertura di ogni app elencata; rotazione; cambio app predefinita |
| 4 | Set icone line-art (VectorDrawable) + mappa package Samsung + fallback grigio | Verifica su S10+: 20 icone mappate + app non mappate coerenti |
| 5 | Impostazioni (DataStore), hides, rinomina, tema notte | Test funzionale: ogni toggle persiste dopo riavvio |
| 6 | Bug hunt (lifecycle, race su package updates, cache icone), release | `assembleRelease` + verifica APK: dimensione, `aapt dump`, installazione pulita, sessione d'uso reale |

Tempi realistici: fasi 1–3 in una sessione di lavoro, fase 4 e 5 in una seconda, fase 6 più il tempo di
uso sul telefono per scovare difetti Samsung-specifici.

## 8. Rischi e mitigazioni

- **Samsung One UI**: se il launcher non viene eletto "predefinito" torna alla home Samsung; su Android 12 il
  primo avvio chiede la scelta. Verificheremo anche il comportamento del tasto Home e del multitasking.
  Alcune gesture One UI (swipe da bordo) restano di sistema e non si possono rimuovere senza root: lo diciamo ora.
- **`QUERY_ALL_PACKAGES`**: sui sideload nessun problema; sul Play Store verrebbe scrutinato. Non ci andiamo in v0.1.
- **Prestazioni delle icone**: `Drawable` restituiti da PackageManager vanno cacheati per package+versione,
  altrimenti apertura del drawer a scatti. Cache LRU + invalidazione su `PACKAGE_REPLACED`.
- **Qualità del fallback**: icone Samsung/scaricate possono avere sfondi scuri o gradienti che in scala di
  grigi diventano macchie. Regola: soglia di contrasto adattiva; per le app che usi davvero, le disegniamo a mano.
- **Ritardi di aggiornamento elenco app**: risolto con BroadcastReceiver e refresh su `onResume`.
- **Toolchain assente**: è il vero blocco alla partenza; senza SDK non si può compilare né installare.

## 9. Cosa mi serve da te per partire (in ordine)

1. **OK allo sviluppo** (hai detto che inizio solo dopo il tuo assenso).
2. **Licenza**: GPL-3.0 (come inkOS/Olauncher, coerenza con l'ecosistema libero) oppure Apache-2.0/MIT?
3. **Toolchain**: posso installare JDK 17 + Android SDK cmdline tools (~1.5 GB) su questa macchina,
   oppure preferisci usare Android Studio che hai già?
4. **Stack**: confermi Kotlin + Compose (consigliato) o preferisci Views/RecyclerView (più leggero, stile Olauncher)?
5. **Nome e package id**: propongo nome "Paper Launcher", `it.andrerizzo.paperlauncher`.
   Dimmi se hai un nome tuo.
6. **Icone**: parto con le 20 icone del mockup. Quando il telefono è collegato con `adb`, posso leggere
   l'elenco dei package installati (`adb shell pm list packages`) per preparare la mappa precisa
   (Telefono, Messaggi Samsung, Samsung Notes, Galaxy Store, ecc.). In alternativa il fallback copre tutte le altre.

## 10. File prodotti in questa fase (nessun codice dell'app)

- `preview/mockup.html` — simulazione grafica interattiva: 3 schermate, tema Carta/Inchiostro,
  icone cliccabili con feedback, palette commentata.
- `preview/mockup-carta.png` e `preview/mockup-inchiostro.png` — anteprime statiche (generate con Firefox headless).
- `docs/ricerca-github.md` — survey dei progetti GitHub con stack, SDK, licenze e link.
- `docs/report-progetto.md` — questo documento.

## 11. Stato al 28/12/2026 — approvato e implementato (v0.1.0)

Decisioni prese dall'utente: licenza **GPL-3.0**, stack **Kotlin + Jetpack Compose**, nome
**Paper Launcher** / package `it.andrerizzo.paperlauncher`, icone più grandi, repository e build su GitHub.

Repository pubblico: https://github.com/andrewilly/paper-launcher

Fatto:

- Progetto Android completo (Fase 0-3): manifest launcher, tema, repository app, home, cassetto con
  ricerca e indice A–Z, pannello Aspetto, dialog pressione lunga, icone VectorDrawable,
  test unitari JVM (`AlphabetTest`, `IconMapTest`), workflow GitHub Actions che compila e pubblica gli APK.
- **Icone ingrandite**: home cerchio 64 dp / icona 32 dp (prima 54/26), cassetto cerchio 48 dp /
  icona 28 dp (prima 42/23). Stessi valori nel mockup e nell'app.
- **CI GitHub**: https://github.com/andrewilly/paper-launcher/actions — verde al commit `0a86f94`
  (test + debug + release).

Scostamenti rispetto alla proposta, decisi in fase di implementazione:

- Preferenze con **SharedPreferences** invece di DataStore: zero dipendenze in più, stesso risultato.
- Carattere: `FontFamily.Serif` di sistema (Noto Serif su Android 12) invece di Literata inclusa nel
  pacchetto: nessun file font binario da distribuire, resa coerente col sistema.
- Release senza minify: APK più leggero non è un obiettivo per un launcher personale, R8 attivabile in seguito.
- APK pronto per installare: quello **debug** firmato dalla chiave di CI; la release resta non firmata.

Prossimi passi (dopo installazione sul telefono): verifica sul campo su One UI 4.1 (tasto Home,
scelta launcher predefinito, gesture One UI), mappa icone basata su `adb shell pm list packages`,
eventuale profilo "lettura" e long-press "app info".

## 12. Aggiornamento v0.2.0 — 28/12/2026

Richieste dell'utente successive alla v0.1.0:

- **Riordino delle app fissate in home**: le app fissate ora si salvano come lista ordinata
  (`pinned_order`, con migrazione automatica dal vecchio StringSet). Pressione lunga su un'app fissata →
  "Sposta a sinistra" / "Sposta a destra". La prima e l'ultima posizione mostrano solo il verso utile.
- **Tocco sull'orologio** → sveglie del clock di sistema (`AlarmClock.ACTION_SHOW_ALARMS`,
  poi Samsung Clock, Google Orologio); **tocco sulla data** → calendario (`CATEGORY_APP_CALENDAR`,
  poi Samsung Calendar, Google Calendar). Pressione lunga su entrambi → Aspetto.
- **Launcher predefinito**: nuova riga in Aspetto che apre `Settings.ACTION_HOME_SETTINGS`
  (fallback su gestione app predefinite e su Impostazioni). Le istruzioni manuali sono nel README.
- Test unitari aggiunti: `PinnedOrderTest` (toggle, spostamenti, bordi).

## 13. Aggiornamento v0.3.0 — 28/12/2026

- **Sfondo di sistema color carta**: nuova opzione in Aspetto → "Sfondo di sistema".
  `SystemWallpaper` salva lo sfondo attuale in `filesDir/wallpaper_backup.jpg` (se non già salvato),
  imposta un bitmap 64×64 del colore carta sul display di sistema (`WallpaperManager.setBitmap`,
  `FLAG_SYSTEM`) e lo ripristina disattivando l'opzione. Permesso normale `SET_WALLPAPER` aggiunto al
  manifest. Si riapplica al cambio tema; non tocca la schermata di blocco.
- **Aggiornamento senza disinstallare**: causa dell'errore era la firma debug diversa a ogni run di
  CI (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`). Risolto con un keystore PKCS12 RSA 2048 stabile
  (alias `paperlauncher`, validità 10000 giorni, generato con OpenSSL e custodito in
  `~/Documents/Projects/paper-launcher-signing/` fuori dal repo) caricato nei GitHub Secrets.
  Il workflow decodifica il keystore, esporta le variabili a Gradle per `signingConfigs.release`,
  verifica la firma con `apksigner --print-certs` e, sui tag `v*`, pubblica la release con
  `softprops/action-gh-release`. Gli APK release rinominati `paper-launcher-<versione>.apk`.
- `SystemWallpaperTest` aggiunto; versione 0.3.0 (versionCode 3).

## 14. Aggiornamento v0.4.0 — 28/12/2026

Segnalazione: lo sfondo color carta si vedeva solo nel quarto inferiore dello schermo.
Causa probabile: `WallpaperManager.setBitmap` con un bitmap 64×64 viene scalato/croppato in modo
anomalo da One UI. Correzioni:

- `applyPaper` ora costruisce il bitmap alla risoluzione dello schermo (`resources.displayMetrics`) e usa
  `eraseColor`; niente più swatch 64×64.
- Aggiunti sfondi PNG pronti in `wallpapers/` per l'impostazione manuale:
  `carta-1440x3040.png`, `carta-1080x2280.png`, `inchiostro-1440x3040.png`, `inchiostro-1080x2280.png`
  (PNG RGB a tinta unita, verificati con sips e lettura pixel: #F4EFE4 e #1F1E1B).
- Istruzioni manuali (Galleria → Imposta come sfondo → Schermata Home) nel README; avviso di
disattivare l'opzione in-app per non farla sovrascrivere.
- Versione 0.4.0 (versionCode 4).

## 15. Aggiornamento v0.5.0 — 29/12/2026

Richiesta utente: doppio tocco nella parte bassa della home (sotto la griglia) per spegnere lo schermo.

- `admin/PaperDeviceAdminReceiver.kt`, `admin/ScreenLock.kt`, `res/xml/device_admin.xml` (politica
  `force-lock`); receiver nel manifest con `BIND_DEVICE_ADMIN`, `DEVICE_ADMIN_ENABLED` e meta-data
  `android.app.device_admin`.
- `ScreenLock`: `isAdminActive`, `lockNow` (`DevicePolicyManager.lockNow`), `requestAdmin`
  (`ACTION_ADD_DEVICE_ADMIN` con `EXTRA_ADD_EXPLANATION`), `removeAdmin`.
- `HomeScreen`: Box con `pointerInput(Unit) { detectTapGestures(onDoubleTap = ...) }` attorno alla
  `LazyVerticalGrid`, callback in `rememberUpdatedState`; le tessere consumano i propri tocchi
  (`AppTile`), quindi il gesto vale solo sullo spazio vuoto sotto le righe e non interferisce con lo scroll.
- Prefs: `double_tap_lock` (default `true`). Aspetto: switch "Doppio tocco in basso" + riga
  "Amministratore dispositivo" con stato (attivo/non attivo) e pulsante Attiva/Disattiva; stato
  aggiornato con `LifecycleEventEffect(ON_RESUME)` (nuova dipendenza `lifecycle-runtime-compose` 2.8.7).
- Estratto `PillButton` per i pulsanti a pillola (Apri / Attiva / Disattiva).
- Se il doppio tocco arriva senza admin attivo si apre la schermata di sistema di attivazione.
- Versione 0.5.0 (versionCode 5).

## 16. Fix v0.5.1 — 29/12/2026

Segnalazione utente: "doppio tocco schermo non funziona" (nessun dettaglio; la v0.5.0 era stata installata).

Cause probabili nella v0.5.0:

1. la `LazyVerticalGrid` riempiva tutto il `Box` con il `pointerInput` e stava **sopra** la home
   nell'albero dei tocchi; se il figlio scorrevole consuma il `down`, il `detectTapGestures` del
   genitore non parte mai. In più la finestra predefinita di `detectTapGestures` (300 ms) è più
   stretta del previsto;
2. nessun feedback se il lancio di `ACTION_ADD_DEVICE_ADMIN` falliva (catch muto).

Correzioni:

- `HomeScreen`: la griglia della home non è più una `LazyVerticalGrid` (max 9 app, non serve lo scroll):
  `homeApps.chunked(prefs.homeColumns)` → righe `Row` con `Box(weight(1f))` per cella; **sotto** le righe
  c'è un `Box(weight(1f).fillMaxWidth())` dedicato, senza figli, con `pointerInput(Unit) { detectTapGestures(onTap = ...) }`.
- Doppio tocco riconosciuto su due `onTap` entro `DOUBLE_TAP_WINDOW_MS = 420L` (basato su `SystemClock.uptimeMillis`),
  più permissivo dei 300 ms di Android.
- `LauncherRoot`: se `requestAdmin` fallisce, Toast `screen_lock_unavailable` (niente più fallimenti silenziosi).
- Versione 0.5.1 (versionCode 6). Da far provare all'utente; nessuna verifica su device disponibile.

## 17. Fix v0.5.2 — 29/12/2026

Segnalazione utente (con v0.5.1 installata): al doppio tocco lo schermo si spegne e si riaccende
subito ("battito di ciglia"); in Aspetto "Amministratore dispositivo" = **attivo**.
Quindi il gesto funziona e `lockNow()` viene eseguito: il problema è ciò che succede dopo il blocco.

Causa (ricerca web + confronto con Lawnchair `SleepMethodDeviceAdmin` e Olauncher `lockPhone`, che
chiamano `lockNow()` senza attese): conflitto con il gesto di sistema One UI **"Doppio tocco per attivare
schermo"** (Impostazioni → Funzioni avanzate → Movimenti e gesti), che reagisce agli stessi due tocchi
attorno allo spegnimento. Sugli altri dispositivi non si vede; su questo S10+ sì.

Mitigazione in codice: `LOCK_DELAY_MS = 350L` in `LauncherRoot` — se l'admin è attivo,
`rememberCoroutineScope().launch { delay(350); ScreenLock.lockNow(context) }`, così quando il display
si spegne la finestra del gesto di sistema è già scaduta. Se l'admin non è attivo la richiesta
resta immediata (nessuna attesa).

Verifica chiesta all'utente: (1) con v0.5.2 il lampo sparisce? (2) in subordine, disattivare il gesto
di sistema "Doppio tocco per attivare schermo": se il lampo sparisce è conferma della causa.
Versione 0.5.2 (versionCode 7).

## 18. Fix v0.6.0 — 29/12/2026

Segnalazione utente (con v0.5.2 installata): lo schermo rimane acceso, il lampo resta e "in sottofondo
si apre la finestra impostazioni"; l'utente ha anche disattivato "Doppio tocco per attivare schermo"
di One UI senza cambiamenti. Domanda esplicita: controllare come fa Olauncher.

Analisi del sorgente di Olauncher (`tanujnotes/Olauncher`, master, 29/12/2026):

- su Android 9+ (API 28+, quindi anche il S10+ con Android 12) Olauncher NON usa
  `DevicePolicyManager.lockNow()`: usa un `AccessibilityService` (`helper/MyAccessibilityService.kt`)
  che su evento click di una view segnaposto (`FrameLayout` 1 dp con `contentDescription`) chiama
  `performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)`;
- l'amministratore dispositivo (`lockNow()`) resta solo per API < 28 (`lockPhone()`);
- in Impostazioni il toggle verifica `isAccessServiceEnabled()` leggendo
  `Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES` e apre `Settings.ACTION_ACCESSIBILITY_SETTINGS`;
- quindi il sintomo sul S10+ (lampo + finestra dell'amministratore) è coerente con il fallimento di
  `lockNow()` sul dispositivo, non col gesto One UI: `lockNow()` non riusciva, il codice chiamava
  `requestAdmin()` che apriva la schermata di attivazione (riaccende il display e resta in sottofondo),
  e il "lampo" era quello. La precedente ipotesi (conflitto col gesto di sistema, ritardo 350 ms)
  era sbagliata; l'ipotesi era presentata come tale ma la ricerca web l'aveva indirizzata male.

Implementazione v0.6.0:

- `admin/LockAccessibilityService.kt`: `AccessibilityService` con istanza statica e
  `performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)` (API 28+); `onAccessibilityEvent` vuoto;
  `res/xml/lock_accessibility_service.xml` con `typeWindowStateChanged`, `feedbackGeneric`, `flagDefault`,
  `canRetrieveWindowContent="false"`; `<service>` nel manifest con `BIND_ACCESSIBILITY_SERVICE`,
  `exported="false"` e meta-data `android.accessibilityservice`.
- `ScreenLock.isAccessibilityEnabled()` (legge `ACCESSIBILITY_ENABLED` +
  `ENABLED_ACCESSIBILITY_SERVICES`, confronto `flattenToString`/`flattenToShortString`) e
  `openAccessibilitySettings()` (`ACTION_ACCESSIBILITY_SETTINGS`).
- `LauncherRoot.onDoubleTapEmpty` → `lockScreenOrAsk(context)`: API ≥ 28 → `LockAccessibilityService.lockScreen()`;
  se non pronto avvisa (`accessibility_needed`) e apre Accessibilità; API < 28 → admin `lockNow()` /
  `requestAdmin()`. Rimosso il ritardo di 350 ms e la coroutine.
- Aspetto: su API ≥ 28 la riga "Amministratore dispositivo" è sostituita da "Servizio accessibilità"
  (stato attivo/non attivo, pulsante Attiva/Apri); su API < 28 resta la riga admin. Lo switch
  "Doppio tocco in basso" quando acceso apre Accessibilità (API ≥ 28) o la richiesta admin (API < 28).
- Versione 0.6.0 (versionCode 8). Da far provare all'utente: attivare il servizio accessibilità e
  fare doppio tocco; il gesto One UI può restare attivo (non era la causa).

## 19. Fix v0.6.1 — 29/12/2026

Segnalazione utente (dopo v0.6.0 funzionante per il blocco schermo): il tocco sull'orologio in home
non apre nulla. Richiesta: controllare come hanno implementato gli altri repository.

Confronto con i sorgenti:

- Olauncher (`helper/Utils.kt` → `openAlarmApp`): solo `Intent(AlarmClock.ACTION_SHOW_ALARMS)` +
  `context.startActivity`, nessun fallback; per questo offrono la scelta manuale dell'app orologio con
  pressione lunga (`prefs.clockAppPackage`).
- inkOS (`common/ContextExtensions.kt` → `openAlarmApp`): identico, solo `SHOW_ALARMS` con try/catch muto.
- Su Samsung One UI `SHOW_ALARMS` non è gestito in modo affidabile → serve avviare Samsung Clock.
  Anche il nostro fallback era sbagliato: `launcherIntent(pkg)` usava
  `Intent(ACTION_MAIN).addCategory(CATEGORY_LAUNCHER).setPackage(pkg)`, che su Android 12 non risolve
  in modo affidabile (e il fallimento era silenzioso). Il calendario funzionava perché il primo
  candidato `CATEGORY_APP_CALENDAR` è gestito da One UI.

Correzioni in `ui/SystemIntents.kt` (ora tutte le funzioni `openX` tornano `Boolean`):

- `openAlarms`: 1) `getLaunchIntentForPackage("com.sec.android.app.clockpackage")` (intent esplicito,
  Samsung Clock si apre sulla lista sveglie); 2) `Intent(AlarmClock.ACTION_SHOW_ALARMS)` per Google/AOSP;
  3) `getLaunchIntentForPackage` di `com.google.android.deskclock` e `com.android.deskclock`.
- `openCalendar`: `CATEGORY_APP_CALENDAR` + fallback con `getLaunchIntentForPackage`.
- Rimosso `launcherIntent(pkg)` (setPackage+CATEGORY_LAUNCHER). `LauncherRoot`: se `openAlarms` /
  `openCalendar` falliscono, Toast (`no_clock_app`, `no_calendar_app`).
- Versione 0.6.1 (versionCode 9). Da far confermare all'utente.

## 20. Prossimi passi — v0.7.0 (29/12/2026)

- **Dialog pressione lunga**: aggiunte "Info app" (`Settings.ACTION_APPLICATION_DETAILS_SETTINGS` con
  URI `package:`) e "Disinstalla" (`Intent.ACTION_DELETE` con URI `package:` → conferma di sistema).
  Nuove funzioni `openAppInfo` / `uninstallApp` in `ui/SystemIntents.kt`; voci presenti sia in home sia
  nel cassetto; dopo la disinstallazione il `BroadcastReceiver` su PACKAGE_REMOVED ricarica l'elenco.
- **Mockup allineato alla UI reale (v0.7.0)**: titolo "Paper Launcher"; schermata Aspetto con le 10
  righe effettive (Tema, Sfondo di sistema, Doppio tocco in basso, Servizio accessibilità con stato +
  pillola Apri, Dimensione testo, Griglia della home, Launcher predefinito, Etichette, Animazioni,
  App nascoste); rimosse le righe inesistenti ("Carattere", "Icone stilizzate"); orologio e data
  cliccabili con toast; note del footer aggiornate; PNG rigenerati. Verifica DOM: nessun overflow,
  10 righe, 2 pillole, `data-tap-label` Calendario/Sveglie.
- Versione 0.7.0 (versionCode 10). **Non fatti** (erano "solo se richiesti"): profili di lettura,
  drag & drop del riordino. Icone non toccate (scelta dell'utente).


## 21. v0.8.0 — 31/12/2026: schermata Batteria (A+B) e ottimizzazioni risorse

Approvato dall'utente: opzioni A e B del report batteria (`docs/report-batteria.md`); C (toggle via
ADB) non fatta per ora; elenco consumatori su **ultime 24 ore**.

Codice nuovo:
- `ui/battery/BatteryState.kt`: `BatteryState` + `readBattery` da `ACTION_BATTERY_CHANGED`
  (livello/scala, plugged, temperatura in decimi, tensione mV, salute, `isPowerSaveMode`);
  `rememberBatteryState()` registra il receiver sticky solo per la durata del Composable;
  `formatTemperature` (decimi → "31 °C") e `formatVoltage` (mV → "4,18 V", Locale.ITALIAN).
- `ui/battery/UsageAggregator.kt`: logica pura `topConsumers` (somma per package, esclude l'app stessa,
  scarta < 60 s, ordina, max 8) e `formatDuration`; `hasUsageAccess` via AppOps
  `OPSTR_GET_USAGE_STATS`; `loadTopConsumers` con `UsageStatsManager.queryAndAggregateUsageStats`
  su `now-24h .. now`.
- `ui/battery/BatteryScreen.kt`: schermata stile carta/inchiostro (percentuale 60 sp, stato in carica/in uso,
  righe con `SettingRow`, pillole Apri/Attiva/Aggiorna, elenco app più usate con etichetta e durata,
  tocco = apri app oppure Info app, nota "tempo in primo piano, non mAh"); ricalcolo su Aggiorna e su
  `ON_RESUME` (ritorno dalle impostazioni di sistema).
- `SystemIntents`: `openBatterySaverSettings` (`ACTION_BATTERY_SAVER_SETTINGS`), `openDeviceCare`
  (`com.samsung.android.lool` via launch intent + fallback), `openUsageAccessSettings`
  (`ACTION_USAGE_ACCESS_SETTINGS`).
- `PillButton` spostato da SettingsScreen a Components (pubblico). Aspetto: riga "Batteria → Apri".
  `LauncherScreen.BATTERY`; BackHandler: Batteria → Aspetto, Drawer/Aspetto → Home.
- Manifest: `PACKAGE_USAGE_STATS` con `tools:ignore="ProtectedPermissions"`.
- Test nuovi: `BatteryFormatTest`, `UsageAggregatorTest` (aggregazione, filtro proprio package, soglia,
  limite, durate).

Ottimizzazioni risorse/batteria:
- `HomeScreen`: data/ora estratte in `HomeHero`; tick sul cambio di minuto
  (`60_000 - System.currentTimeMillis() % 60_000 + 100`): niente più ricomposizione della home ogni
  secondo (60 tick/h invece di 3600), confinata al blocco orologio.
- Release: `isMinifyEnabled = true` + `isShrinkResources = true` (R8 + shrink risorse).
- Ricognizione: zero servizi, zero wakelock, zero timer periodici; receiver pacchetti (activity) e
  batteria (schermata) già a vita limitata; cache icone `LruCache(96)` esistente.

Versione 0.8.0 (versionCode 11).

## 22. v0.8.1 — 31/12/2026: ottimizzazioni (thread del receiver, dipendenze)

Richiesta utente dopo la v0.8.0: applicare i tweak proposti anziché lasciare tutto com'era.

Modifiche apportate:
- `LauncherApp`: il `BroadcastReceiver` degli eventi di pacchetto non chiama più
  `repository.loadApps()` sul thread principale; usa `rememberCoroutineScope().launch` e
  `withContext(Dispatchers.Default)` per costruire l'elenco, poi assegna lo stato Compose sul main.
  Il receiver resta leggero anche con raffiche di eventi (boot, aggiornamenti app).
- Rimossa la dipendenza `androidx.lifecycle:lifecycle-runtime-ktx` (inutilizzata: il codice usa
  `androidx.lifecycle.Lifecycle` e `LifecycleEventEffect` da `lifecycle-runtime-compose`).
  Aggiornato `gradle/libs.versions.toml`.

Valutati e NON adottati (con motivo):
- Inchiostro puro `#000000`: risparmio OLED di ~1–2% di luminanza rispetto a `#1F1E1B`, non percepibile.
- Cache icone fallback 96→72 px: risparmio ~1–2 MB nel caso peggiore, ma icone sfocate e l'utente ha
  detto che le icone vanno bene.
- Baseline profile (macrobenchmark): richiede emulatore in CI; la home resta in memoria, guadagno reale nullo.
- Rimozione di Material3: guadagno marginale con APK già 1,14 MB (R8), rischio UI.
- Opzione C (grant ADB `WRITE_SECURE_SETTINGS` → `LOW_POWER` + soglia automatica): rimandata per scelta
  dell'utente; unica leva di risparmio energetico di sistema rimasta.

Versione 0.8.1 (versionCode 12).

## 23. v0.9.0 — 31/12/2026: aggiornamento automatico dai GitHub Releases

Richiesta utente: procedura di aggiornamento automatico appena disponibile una nuova versione nel repo.

Implementazione:
- `updates/VersionCompare.kt` (puro): `parse` e `isNewer` numerico segmento per segmento (prefisso `v`
  ignorato). Test: `VersionCompareTest`.
- `updates/UpdateChecker.kt`:
  - `checkForUpdate(context)`: GET `api.github.com/repos/andrewilly/paper-launcher/releases/latest` con
    `HttpURLConnection`, `Accept: application/vnd.github+json`, `User-Agent: PaperLauncher`, timeout 8 s;
    legge `tag_name` e l'asset `paper-launcher-*.apk` (`browser_download_url`); ritorna `UpdateInfo` solo
    se `isNewer(tag, versionName installata)`. Errori → null, mai eccezioni propagate.
  - `downloadApk(context, info)`: GET dell'APK, salva in `cacheDir/updates/paper-launcher-<ver>.apk`, pulisce
    i vecchi file, sanità minima 1 MB; timeout 15/30 s.
  - `hasSameSignature(context, apkFile)`: confronta `signingInfo.apkContentsSigners` dell'APK con quelli
    dell'app (API ≥ 28) per un errore chiaro prima dell'installer.
  - `UpdateInstaller`: `canRequestPackageInstalls`, `openInstallPermissionSettings`
    (`ACTION_MANAGE_UNKNOWN_APP_SOURCES` sul nostro package), `installApk` con `FileProvider`
    (authority `${applicationId}.fileprovider`, `res/xml/file_paths.xml` su `cache-path updates/`),
    intent `ACTION_VIEW` type `application/vnd.android.package-archive` con grant URI.
- Manifest: `INTERNET`, `REQUEST_INSTALL_PACKAGES`, `<provider>` FileProvider.
- `Prefs`: `lastUpdateCheck()` / `setLastUpdateCheck()` (chiave `last_update_check`).
- `LauncherApp`: `LaunchedEffect(Unit)` all'avvio del launcher → se sono passate > 24 h dall'ultimo
  controllo, `UpdateChecker.checkForUpdate` su `Dispatchers.IO`, salva il timestamp, espone
  `availableUpdate` a SettingsScreen.
- `SettingsScreen`: nuova riga "Aggiornamenti": hint dinamico (versione/controllo/aggiornamento
  disponibile/scaricamento/esiti) e pillola "Cerca" o "Scarica e installa"; controllo manuale forza la
  richiesta; installazione su `Dispatchers.IO`, poi installer di sistema. Stato locale
  `checking`/`downloading`/`updateMessageRes`.
- Stringhe nuove (settings_updates, update_*). Versione 0.9.0 (versionCode 13).
- README aggiornato: "nessuna rete" → "rete solo per controllo aggiornamenti (max 1 richiesta/24 h) e
  download APK"; nuova sezione "Aggiornamenti dell'app (v0.9.0)", struttura e "Consumi e risorse" aggiornati.

Limiti dichiarati: Android non consente l'installazione silenziosa da app normali (serve device owner/root):
il controllo e il download sono automatici, la conferma finale nell'installer di sistema è dell'utente;
al primo uso serve il permesso "Installa app sconosciute" per Paper Launcher. **Non provato su device**
(rete, download, installer, FileProvider da verificare sul S10+).

## 24. Fix v0.9.1 — 02/01/2027: griglia 4×4 limitata a 9 app (bug)

Segnalazione utente: passando da griglia 3×3 a 4×4 la home mostra solo le prime nove app fissate.

Verifica sul codice (bug confermato, due cause nello stesso blocco di `HomeScreen`):
- `homeApps = remember(apps, prefs.pinned) { ... .take(9) ... }`: il limite era **fisso a 9** e
  ignorava `prefs.homeColumns`; con 4×4 gli slot sono 16. Anche il default era `apps.take(6)`.
- La chiave di `remember` non includeva `prefs.homeColumns`: cambiando la griglia la lista non veniva
  ricalcolata finché non cambiavano `apps` o le app fissate (secondo motivo per cui restavano 9).

Correzione:
- Nuovo `data/HomeLayout.kt` (puro, testato): `normalize` (3..4), `slots(columns)` = columns²
  (9 in 3×3, 16 in 4×4), `defaultCount(columns)` = columns×2 (6 in 3×3, 8 in 4×4).
- `HomeScreen`: `remember(apps, prefs.pinned, prefs.homeColumns)` con `slots` e `defaultCount` da
  `HomeLayout`; fallback se nessuna fissata installata invariato.
- Aspetto: hint sulla riga "Griglia della home": "fino a 9 app in 3×3, 16 in 4×4".
- Test: `HomeLayoutTest` (capienza, default, clamp).
- Versione 0.9.1 (versionCode 14). Prima release che può essere installata dall'app stessa
  (Aggiornamenti in Aspetto) partendo dalla v0.9.0.
