# Ricerca GitHub — launcher minimali ed e-ink (28/12/2026)

Ricerca fatta con l'API pubblica di GitHub (`/search/repositories`, ordinamento per stelle) su:
`eink launcher android`, `e-ink launcher`, `minimal android launcher`.
Per ciascun progetto rilevante ho scaricato `build.gradle(.kts)` e `AndroidManifest.xml` da
`raw.githubusercontent.com` per leggere stack, SDK e configurazione reale (non solo il README).

## Progetti trovati

### Launcher e-ink (il filone più vicino all'idea)

- **gezimos/inkOS** — 582★ · Kotlin + Jetpack Compose (Material 3) · GPL-3.0 · minSdk 26, compileSdk 36 · Java 17 · ultimo push 11/2026
  Testo e inchiostro come linguaggio visivo: home multipagina, 9 stili di orologio, 7 tipi di widget
  inferiore, drawer A–Z, ricerca multi-sorgente, tastiera optional. `QUERY_ALL_PACKAGES` dichiarato nel manifest.
  Dipendenze: core-ktx, appcompat, recyclerview, lifecycle-viewmodel-ktx, navigation, work, constraintlayout-compose,
  activity-compose, compose material3/ui/foundation/animation, material-icons-extended, glide, gson, glance (widget), biometric.
- **Modificator/E-Ink-Launcher** — 265★ · Java · Apache-2.0 · minSdk 14, compile/target 28 · ultimo push 02/2026
  Il classico per reader e-ink cinesi: una sola Activity (`cn.modificator.launcher.Launcher`) con intent-filter
  `MAIN` + `HOME` + `DEFAULT`, `launchMode=singleInstance`. Dipendenze minime (androidx.core, documentfile, ftpserver).
  Include file manager e FTP. Stack obsoleto (target 28) ma dimostra che un launcher e-ink sta in pochissimo codice.
- **hissinger/readblio** — 21★ · Kotlin · GPL/NOASSERTION · e-ink · ultimo push 12/2026
  Launcher e-ink orientato alla lettura: i libri si aggiungono da soli in home, log di lettura, KOReader.
- **woxakv/kolauncher** — 18★ · Kotlin · GPL-3.0 · launcher minimale e-ink costruito attorno a KOReader.
- **TaoZang/EInkLauncher** — 11★ · Kotlin · launcher minimale senza animazioni per reader e-ink.
- **zanjie1999/Eink-Launcher** — 29★ · Java · Apache-2.0 · fork compatto del precedente.
- **MatiasDesuu/ThinkLauncher** — 94★ · Java · GPL-3.0 · minSdk 21, target 34 · AndroidX Views (appcompat, recyclerview, viewpager2).
- **dsimbiriatin/simple-ink-launcher** — 69★ · Java · GPL-3.0 · fermo al 2019.

### Launcher minimali "generici" (utili per UX e gestione permessi)

- **tanujnotes/Olauncher** — 4.103★ · Kotlin · GPL-3.0 · minSdk 24, compile/target 36 · Java 17 · Views (no Compose)
  Il riferimento del minimalismo: home quasi solo testo (orologio, data, poche app), drawer con ricerca,
  gesti, niente effetti. Piccolo, molto curato, distribuito su F-Droid.
- **jrpie/launcher** — 535★ · Kotlin · licenza NOASSERTION · minSdk 21, target 36 · Views, `compose = false`
  La documentazione migliore del lotto: `docs/build.md` spiega build CLI (`./gradlew assembleDefaultRelease` + `apksigner`),
  `docs/declined-features.md` elenca cosa NON entra, `docs/security.md` e `docs/known-issues.md`.
- **luantak/FokusLauncher** — 329★ · Kotlin · GPL-3.0 · launcher basato su testo.
- **GeorgeClensy/Escape-Launcher** — 507★ · Kotlin · minimalista anti-dipendenza.

## Cosa hanno in comune (lo scheletro da replicare)

1. **Manifest**: una Activity (o quasi) con
   `android.intent.action.MAIN` + `CATEGORY_HOME` + `CATEGORY_DEFAULT` + `CATEGORY_LAUNCHER`,
   `launchMode="singleTask"` (o `singleInstance`), `excludeFromRecents="true"`, `configChanges`.
2. **Elenco app**: su Android 11+ (S10+ arriva ad Android 12, API 31) serve `QUERY_ALL_PACKAGES`
   oppure un blocco `<queries>`; altrimenti `PackageManager` restituisce solo il proprio pacchetto.
   Nessuno di questi launcher chiede permessi runtime per il funzionamento base.
3. **Stack**: chi punta al minimo assoluto resta su Views + RecyclerView (Olauncher, jrpie, ThinkLauncher);
   chi punta a espressività e iterazione rapida usa Kotlin + Compose Material 3 (inkOS, minSdk 26, target 36).
4. **Icone**: nessuno dei progetti trovati usa un set completo di icone disegnate a mano.
   Mostrano testo, o icone dell'app desaturate. ⇒ il nostro set proprietario di icone line-art è il
   vero differenziale grafico, non un dettaglio.
5. **Build**: Gradle wrapper + JDK 17 + Android SDK. `jrpie/launcher` documenta la sequenza CLI completa.

## Differenziali che ci proponiamo rispetto a loro

- Set di icone **line-art originali** (SVG → VectorDrawable), mappate per package name, con
  fallback automatico monocromatico per le app non mappate.
- **Identità e-ink su OLED**: tema "carta" e tema "inchiostro" come unica palette, tipografia
  da libro (serif), zero animazioni decorative, zero rete, zero tracker.
- Target primario esplicito: **Galaxy S10+ / Android 12 (API 31)**, non un reader e-ink.
- Licenza e dipendenze scelte in modo minimale, senza Play Services e senza Libreria di terze parti obbligatoria.

## Fonti (riassunto modelli manifest/build)

- `Modificator/E-Ink-Launcher`: `app/build.gradle` compilesdk 28, minSdk 14, androidx core/documentfile/ftpserver;
  manifest con `android:sharedUserId` commentato e intent-filter HOME.
- `gezimos/inkOS`: `app/build.gradle.kts` compileSdk/targetSdk 36, minSdk 26, JavaVersion 17, `buildFeatures.compose = true`;
  manifest con `QUERY_ALL_PACKAGES`, `EXPAND_STATUS_BAR`, `PACKAGE_USAGE_STATS`, FileProvider.
- `tanujnotes/Olauncher`: `app/build.gradle` compileSdk 36, minSdk 24, Java 17, appcompat/material/lifecycle/navigation/work.
- `jrpie/launcher`: `app/build.gradle.kts` compileSdk/targetSdk 36, minSdk 21, `compose = false`; `docs/build.md`.
- `MatiasDesuu/ThinkLauncher`: `app/build.gradle` compileSdk 34, minSdk 21, Java 11.

## Link

- https://github.com/gezimos/inkOS
- https://github.com/tanujnotes/Olauncher
- https://github.com/jrpie/launcher
- https://github.com/Modificator/E-Ink-Launcher
- https://github.com/MatiasDesuu/ThinkLauncher
- https://github.com/hissinger/readblio
- https://github.com/woxakv/kolauncher
- https://github.com/zanjie1999/Eink-Launcher
- https://github.com/TaoZang/EInkLauncher
- https://github.com/luantak/FokusLauncher
- https://github.com/GeorgeClensy/Escape-Launcher
- https://github.com/dsimbiriatin/simple-ink-launcher

Esempio di build da CLI documentata: https://github.com/jrpie/launcher/blob/master/docs/build.md

## Note di licenza

- GPL-3.0 (inkOS, Olauncher, ThinkLauncher, kolauncher): se si copia codice da questi progetti, l'intero
  launcher deve essere distribuito con la stessa licenza e con il sorgente.
- Apache-2.0 (E-Ink-Launcher, Eink-Launcher): più permissiva, obbligo di mantenere avvisi e NOTICE.
- Se scriviamo da zero (scelta consigliata) possiamo decidere liberamente; da decidere con te:
  GPL-3.0 per coerenza con l'ecosistema F-Droid/IzzyOnDroid, oppure Apache-2.0 / MIT se vuoi chiudere la porta agli obblighi copyleft. 
