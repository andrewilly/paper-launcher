# Report — funzione Batteria: monitor e risparmio energetico (proposta, prima dello sviluppo)

Data: 31/12/2026 · Stato: **A+B approvate e implementate nella v0.8.0 (31/12/2026); C non implementata**
(documento di analisi e motivazioni; le voci C restano come riferimento se in futuro arriverà il grant ADB)
Scope: Paper Launcher v0.7.0 su Galaxy S10+ (Android 12 / One UI 4.1, API 31), non root, app normale.

---

## 1. Risposta breve

- **Monitorare: sì.** Livello, stato di carica, temperatura, salute, tensione, risparmio energetico
  attivo/inattivo si leggono senza permessi; i "consumatori" (app usate di più oggi) si leggono con un
  consenso speciale dell'utente (Accesso ai dati di utilizzo).
- **Ottimizzare automaticamente: solo in parte.** Un'app normale su Android 12 **non può** accendere
  o spegnere il Risparmio energetico, chiudere app o toccare le impostazioni di One UI. Può però:
  mostrare lo stato, portarti nella schermata giusta con un tocco, e — solo con un **grant ADB una
  tantum** (`WRITE_SECURE_SETTINGS`, nessun root) — togliere il lucchetto a `Settings.Global.LOW_POWER`,
  cioè l'interruttore vero del Risparmio energetico di sistema, con un'eventuale regola automatica.

## 2. Cosa può e non può fare un'app di terze parti (Android 12, S10+, non root)

**Leggibile senza permessi** (`BatteryManager` / broadcast sticky `ACTION_BATTERY_CHANGED`):
- livello %, in carica/in scarica, alimentazione (rete/USB/wireless);
- temperatura (`EXTRA_TEMPERATURE` / 10 → °C), tensione (`EXTRA_VOLTAGE` → mV), salute, tecnologia;
- `PowerManager.isPowerSaveMode` → se il Risparmio energetico di sistema è attivo.

**Serve un consenso dell'utente (impostazione di sistema, revocabile)**:
- `PACKAGE_USAGE_STATS` — "Accesso ai dati di utilizzo" (`Settings.ACTION_USAGE_ACCESS_SETTINGS`):
  `UsageStatsManager.queryUsageStats` → tempo in primo piano per app (oggi / ultime 24 h). **Non dà
  i mAh per app**: quella classifica ce l'ha solo il sistema (Device care).
- `WRITE_SECURE_SETTINGS` — **non ottenibile da un'app normale**; concedibile solo via ADB una tantum:
  `adb shell pm grant it.andrerizzo.paperlauncher android.permission.WRITE_SECURE_SETTINGS`.
  Con quel permesso si può scrivere `Settings.Global.LOW_POWER` (0/1): è la stessa cosa che fa
  `adb shell settings put global low_power 1`, cioè accende/spegne il Risparmio energetico di sistema.

**Impossibile senza root o privilegi di sistema**:
- energia/mAh consumati per singola app (`BatteryStats` non è API pubblica);
- forzare la chiusura di altre app (`killBackgroundProcesses` esiste ma su Android moderno è quasi
  inutile, e Samsung gestisce già il background; l'arresto forzato resta manuale in Info app);
- cambiare "Risparmio energetico adattivo", "Mantenimento batteria", limiti dati in background di One UI;
- accedere alle schermate interne di Device care (`com.samsung.android.lool`) oltre che aprirle.

## 3. Opzioni proponibili

### A — Monitor leggero (zero permessi, base consigliata)
Nuova schermata **Batteria** raggiungibile da Aspetto (nuova riga "Batteria → Apri"), in stile carta
e inchiostro:
- numero grande: `62%` — etichetta "in carica · 80%" oppure "in uso";
- riga dati: Temperatura 31 °C · Salute Buona · Tensione 4.18 V;
- riga "Risparmio energetico di sistema: attivo/non attivo" (lettura di `isPowerSaveMode`);
- tre pillole che aprono le schermate di sistema:
  - **Risparmio energetico** → `Settings.ACTION_BATTERY_SAVER_SETTINGS`;
  - **Uso batteria** → avvio Samsung Device care (`com.samsung.android.lool` con
    `getLaunchIntentForPackage`), fallback `ACTION_BATTERY_SAVER_SETTINGS`;
  - **Accesso utilizzo** → `Settings.ACTION_USAGE_ACCESS_SETTINGS` (serve per la parte B).
- I dati arrivano dal broadcast sticky `ACTION_BATTERY_CHANGED`, registrato **solo mentre la
  schermata Batteria è visibile**: nessun polling, nessun wakelock, nessun servizio.
- Nota onesta in schermata: "La grafica carta su OLED consuma più della media; il tema Inchiostro
  è il risparmio vero del launcher" (coerente con quello che facciamo già).

### B — "App che usi di più oggi" (PACKAGE_USAGE_STATS)
- Riga "Accesso ai dati di utilizzo: concesso / non concesso" + pillola "Apri" (o "Attiva").
- Se concesso: lista delle 5–8 app con più tempo in primo piano da mezzanotte (o ultime 24 h),
  in ordine, con minuti; tocco → apre l'app; pressione lunga → apre il menu che già conosci
  (Info app, Disinstalla, Nascondi…).
- Etichetta chiara in UI: "tempo in primo piano, non consumo in mAh" — i due dati non coincidono.
- Calcolo eseguito **solo all'apertura della schermata** o con una pillola "Aggiorna": nessun loop.
- Dati solo in memoria, nessuna rete (l'app non ha `INTERNET`).

### C — Ottimizzazione attiva (opzionale, richiede il grant ADB una tantum)
- Se `WRITE_SECURE_SETTINGS` è presente: interruttore **Risparmio energetico** che scrive
  `Settings.Global.LOW_POWER` (0/1) e regola automatica "attiva sotto la soglia X% / disattiva in carica".
- Se il permesso manca: la schermata spiega come concederlo con il comando ADB e resta la pillola
  verso le impostazioni (nessuna funzione rotta o nascosta).
- **Limite tecnico verificato**: `ACTION_BATTERY_LOW` non è tra le eccezioni alle restrizioni dei
  broadcast di Android 8+, quindi un receiver nel manifest **non lo riceve**. Per la regola
  automatica servono: un receiver dinamico nel processo del launcher (che è la home predefinita,
  quindi quasi sempre vivo) e/o una valutazione all'apertura dell'app. Un timer periodico
  (JobScheduler/WorkManager, minimo 15 min) è l'alternativa per soglie personalizzate, ma introduce
  risvegli che contraddicono lo spirito "minimale": in v1 **non** lo farei.
- **Da verificare sul tuo S10+**: che scrivere `LOW_POWER` accenda esattamente il "Risparmio
  energetico" di One UI (Samsung ha anche il "Risparmio massimo", che non tocchiamo). Se il toggle
  non rispecchia `isPowerSaveMode`, la UI lo mostra e si disattiva da sola.

### D — Automatismi "soft" (scartati)
Consigli testuali (riduci luminosità, attiva Inchiostro…): poco valore, non li propongo.

## 4. Costo energetico della funzione stessa

Principio: **zero quando non serve**.
- Nessun servizio in background, nessun wakelock, nessun sensore, nessun timer.
- Monitor: solo broadcast sticky a schermata aperta; si aggiorna quando cambia il livello.
- Consumatori: query UsageStats una volta per apertura/Aggiorna.
- Regola automatica (C): reattiva su cambio livello, niente job periodico in v1.

## 5. Permessi e privacy

- A: nessun permesso nuovo.
- B: `PACKAGE_USAGE_STATS` dichiarato nel manifest (con `tools:ignore`) ma va concesso a mano in
  Impostazioni → Accesso ai dati di utilizzo; senza quel consenso la sezione mostra solo la guida.
- C: `WRITE_SECURE_SETTINGS` dichiarato con `tools:ignore="ProtectedPermissions"`; funziona solo dopo
  il grant ADB; di solito **si perde disinstallando/reinstallando** l'app (da rifare).
- Nessun dato esce dal telefono; l'app continua a non avere `INTERNET`.

## 6. Rischi e limiti noti (da dire prima)

- "Consumatori" = tempo in primo piano, **non** mAh: si rischia di leggere il dato come consumo di
  batteria; lo mitighiamo con l'etichetta esplicita.
- Il toggle LOW_POWER dipende dall'implementazione Samsung: da provare su device; niente garantito.
- Il grant ADB richiede un PC con `adb` (ad oggi sulla tua macchina non c'è) e si perde al reinstall;
  per questo C è opzionale e la A+B funzionano senza.
- Le schermate di sistema (Device care, Risparmio energetico) restano di One UI: possiamo aprirle,
  non replicarle.
- Nessuna regressione attesa: si aggiunge una schermata e un receiver leggero; la home non si tocca.

## 7. Proposta di lavoro (se dai l'OK)

- **Fase 1 — v0.8.0**: schermata Batteria (A) + riga "Batteria" in Aspetto; `BatteryManager` per i
  dati; pillole verso Risparmio energetico, Device care, Accesso utilizzo; test unitario per la
  formattazione (°C, mV) e la logica di soglia.
- **Fase 2 — v0.8.1**: "App che usi di più oggi" (B) con `PACKAGE_USAGE_STATS`.
- **Fase 3 — opzionale, solo se vuoi C**: toggle `LOW_POWER` + regola automatica, con istruzioni ADB.
- CI e release come sempre (firma stabile, tag → release automatica); documentazione aggiornata.

## 8. Cosa mi serve decidere prima di partire

1. **A e B bastano**, o vuoi anche C (toggle con grant ADB)? La C senza ADB non può esistere.
2. Per C, accetti il grant ADB una tantum da PC (niente root)? Se no: A+B e solo scorciatoie alle impostazioni.
3. Punto d'ingresso: riga **Batteria** in Aspetto (proposta), come da mockup delle altre schermate.
4. Nell'elenco consumatori preferisci "da mezzanotte" o "ultime 24 ore"?

Fonti: Android — `Settings.Global.LOW_POWER`, `Manifest.permission.WRITE_SECURE_SETTINGS`,
broadcast-exceptions (Android 8+), `UsageStatsManager`, `BatteryManager`; Samsung Support — Device care
(`com.samsung.android.lool`).

---

## 9. Approfondimento opzione C — che comporta, cos'è ADB, come si concede

### Cosa comporta in pratica
- Aggiunge in schermata Batteria un interruttore **Risparmio energetico** che accende/spegne lo stesso
  interruttore di sistema (quello della tendina rapida / Impostazioni → Mantenimento dispositivo →
  Batteria). Nessun altro effetto: non chiude app, non cambia "Risparmio adattivo" né "Risparmio massimo".
- Opzionale, una regola automatica valutata sugli eventi: sotto la soglia X% e non in carica → attiva;
  quando parte la carica → disattiva. Niente timer periodico in v1.
- Richiede **una volta sola** il permesso `android.permission.WRITE_SECURE_SETTINGS`, che un'app
  normale non può ottenere da sola: lo concede l'utente da computer con ADB. Senza il permesso la
  schermata lo spiega e resta la scorciatoia alle impostazioni.

### Che cos'è ADB
- **Android Debug Bridge**: strumento ufficiale di Google, gira sul computer (macOS/Windows/Linux) e
  parla con il telefono via cavo USB quando è attivo "Debug USB" nelle Opzioni sviluppatore.
- `adb shell pm grant <pacchetto> <permesso>` gira con l'utente di sistema `shell`, che può concedere
  permessi di protezione "development" come `WRITE_SECURE_SETTINGS`. Non è root, non modifica il
  sistema, non sblocca Knox: non invalida la garanzia.
- Il permesso concesso **resta** anche spegnendo il Debug USB e attraverso gli aggiornamenti dell'app;
  **si perde** disinstallando/reinstallando l'app (firma diversa = reinstall) e si può revocare in
  qualsiasi momento con `adb shell pm revoke <pacchetto> android.permission.WRITE_SECURE_SETTINGS`.
- Nota di trasparenza: `WRITE_SECURE_SETTINGS` abilita in teoria altre impostazioni di sistema; nel
  codice lo useremmo solo per `Settings.Global.LOW_POWER`. Il sorgente è pubblico (GPL-3.0), l'app
  non ha `INTERNET`: verificabile.

### Procedura sul Galaxy S10+ (una tantum)

1. **Telefono — attiva Opzioni sviluppatore**: Impostazioni → Info telefono → Informazioni software →
   tocca 7 volte **Numero di build**.
2. **Telefono — Debug USB**: Impostazioni → Opzioni sviluppatore → attiva **Debug USB**.
3. **Mac — installa solo ADB** (Homebrew è già presente in `/usr/local/bin/brew`):
   `brew install android-platform-tools` — oppure scarica lo zip "Platform-tools for Mac" da
   developer.android.com e mettilo nel PATH. ~10 MB, niente SDK/Android Studio.
4. **Collega** il telefono al Mac con cavo USB (dati), sbloccalo. Sullo schermo compare
   "Consentire il debug USB?": spunta "Consenti sempre da questo computer" → Consenti.
   Se non compare: `adb devices` da terminale (la prima volta avvia il demone), scollega/ricollega.
5. **Concedi il permesso** (dopo aver installato la versione dell'app che lo dichiara):
   `adb shell pm grant it.andrerizzo.paperlauncher android.permission.WRITE_SECURE_SETTINGS`
6. **Verifica**: `adb devices` mostra il seriale con stato `device`; in app la schermata Batteria
   abilita l'interruttore. Controllo da terminale (facoltativo):
   `adb shell dumpsys package it.andrerizzo.paperlauncher | grep WRITE_SECURE_SETTINGS`.
7. **Finito**: puoi disattivare Debug USB e scollegare il cavo. Il permesso resta.
   Revoca: `adb shell pm revoke it.andrerizzo.paperlauncher android.permission.WRITE_SECURE_SETTINGS`.

Su questa macchina `adb` **non è installato** ora: se approvi C lo installo io con Homebrew quando
serve (o puoi farlo tu con il comando del punto 3).
