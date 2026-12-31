<img src="docs/icon.png" width="120" alt="FOX-Chords-Symbol" align="right">

# FOX Chords Light
Deine Songbook-Pro-Songs auf dem Light Phone III – Akkorde, Texte, Setlists und Übe-Aufnahmen, offline.

<p>
  <img src="docs/screenshots/1-start.png" width="200" alt="Startseite">
  <img src="docs/screenshots/2-songs.png" width="200" alt="Songliste">
  <img src="docs/screenshots/3-song.png" width="200" alt="Song mit Akkorden">
  <img src="docs/screenshots/4-stimmgeraet.png" width="200" alt="Stimmgerät">
  <img src="docs/screenshots/5-einstellungen.png" width="200" alt="Einstellungen im Song">
</p>

Ich wollte meine Akkorde und Liedtexte aus Songbook Pro (iPad) auch auf dem Light Phone dabeihaben – also habe ich mit Claude ein eigenes Tool dafür gebaut. Es liest das Backup von Songbook Pro direkt ein und läuft komplett offline: kein Konto, keine Cloud, kein Tracking.

## Funktionen

- **Import über WLAN:** Auf dem Telefon „Import“ öffnen, die angezeigte Adresse in Safari auf dem iPad aufrufen und das Songbook-Pro-Backup hochladen. Songs, Setlists und Transpositionen werden übernommen. ChordPro-Dateien gehen auch.
- **Songs und Suche:** Suche nach Titel, Interpret und Liedtext.
- **Songanzeige:** Akkorde stehen über dem Text, die Schriftgröße ist einstellbar, hell und dunkel umschaltbar.
- **Transponieren:** Mit Capo-Anzeige, auch deutsche H-Schreibweise wird erkannt.
- **Auto-Scroll:** In 15 Stufen einstellbar. Das Display bleibt an, solange gescrollt wird.
- **Übe-Aufnahmen:** MP3s hochladen. Sie werden automatisch per Dateiname zugeordnet und im Song abgespielt, mit Tempo von 50–125 % ohne Tonhöhenänderung. Der Text scrollt passend zur Aufnahme mit. Songs mit Aufnahme tragen ein ♪.
- **Setlists:** Die Setlists aus Songbook Pro und eigene, auf dem Telefon angelegt und sortiert. Im Song blätterst du direkt zum nächsten Song der Setlist.
- **Songs entfernen und wiederherstellen.**
- **Stimmgerät** über das Mikrofon, mit Anzeige in Cent.

## Installation

 In Bright Market `github.com/meisterreineke83/FOX-Chords-Light` hinzufügen oder die APK unter Releases laden und über den Tool Manager installieren.

Ausführlich: [Aufs Light Phone bringen](#aufs-light-phone-bringen).

## Bedienung im Detail

- **Import vom iPad über WLAN:** Auf dem Telefon „Import“ öffnen, die angezeigte Adresse in Safari
  auf dem iPad aufrufen und das Songbook-Pro-Backup (`.sbpbackup`) auswählen. Kein Kabel, kein Konto,
  keine Cloud. ChordPro-Dateien (`.cho`, `.pro`, …, auch als Zip) gehen ebenfalls.
- **Songs:** alphabetische Liste mit Suche (Titel, Interpret und Liedtext, Umlaute egal).
- **Setlists:** die aus Songbook Pro (in deren Reihenfolge und Transpositionen) und **eigene**:
  In „Setlists“ mit `+` anlegen, mit dem Stift bearbeiten (`+ SONG`, Reihenfolge mit ↑/↓, ✕ entfernt,
  Name ändern, Setlist löschen). Im Song unten geht „ZU SETLIST HINZUFÜGEN“. Eigene Setlists bleiben
  bei einem neuen Backup erhalten. Im Song blätterst du mit ↑/↓ unten zum vorigen/nächsten Song.
- **Songs entfernen:** im Song unten „SONG ENTFERNEN“ (zweimal tippen). Entfernte Songs bleiben auch nach
  einem neuen Backup weg und lassen sich hinter dem Zahnrad unter „ENTFERNT“ wiederherstellen.
- **Songanzeige:** Akkorde über dem Text, saubere Umbrüche zwischen Wörtern, Tabs und Grids in
  Festbreitenschrift (seitlich scrollbar).
- **Transponieren:** `−` / `+` neben der Tonart, Tippen auf die Tonart setzt zurück. Die Wahl bleibt
  pro Song gespeichert. Capo wird berücksichtigt („Capo 2 (A)“ = Griffe in A). Deutsche Schreibweise
  mit H wird erkannt und beibehalten.
- **Aufgeräumte Songansicht:** Über dem Text steht nur eine Zeile mit Tonart, Capo, Position und
  Aufnahme-Zeit. Das Zahnrad unten klappt die Einstellungen auf: TONART, SCHRIFT, SCROLL und – wenn
  eine Aufnahme da ist – TEMPO. Die Zeile MP3 ist immer da: `START`/`PAUSE`, `‹10` und `…` zum
  Wechseln der Aufnahme, oder `ZUORDNEN`, wenn der Song noch keine hat. **VOLLBILD** zeigt nur noch den Text; ein Tipp
  darauf holt die Bedienung zurück.
- **Rad an der Seite:** Scrollt den Songtext (auch im Vollbild, ein Klick etwa drei Zeilen) und alle Listen – Songs, Setlists und Auswahllisten – um einen Eintrag pro Klick.
- **Schriftgröße** unter SCHRIFT. **Auto-Scroll** mit ▶ unten; das Tempo (Stufe 1–15) stellst du
  unter SCROLL ein, es bleibt gespeichert. Tippen auf den Wert startet nur das Scrollen ohne Musik.
- **Übe-Aufnahmen:** MP3s (auch M4A, WAV, OGG, FLAC) genauso über den WLAN-Import hochladen. Heißt die
  Datei wie der Song (`Africa.mp3`, `Toto - Africa.mp3`), wird sie automatisch zugeordnet; sonst unter
  dem Song „MP3 ZUORDNEN“. Im Song (Einstellungen → MP3): `START` spielt/pausiert, `‹10` springt 10 Sekunden zurück,
  TEMPO `−` / `+` ändert das Tempo von 50 % bis 125 % ohne die Tonhöhe zu verändern. Zieht man den Kopfhörer ab,
  pausiert die Musik – und ein zusammen gestarteter Auto-Scroll hält mit an. ▶ unten startet
  Aufnahme und Auto-Scroll zusammen. Songs mit Aufnahme tragen in den Listen ein kleines ♪ im Kreis.
  Unter „MP3s“ auf der Startseite lassen sich Dateien löschen.
- **Scrollen passend zur Aufnahme:** Läuft beim Auto-Scroll die MP3 mit (▶ unten startet beides), passt
  sich das Tempo automatisch an, sodass der Text zusammen mit dem Lied endet („▶ MIT MP3“). Auch das
  Tempo der Aufnahme (50–125 %) wird berücksichtigt.
- **Display bleibt an,** solange Auto-Scroll oder die Aufnahme läuft, und beim Stimmgerät.
- **Stimmgerät:** im Hauptmenü. Zeigt Ton, Oktave, Frequenz und die Abweichung in Cent (Kammerton
  A = 440 Hz). Das Mikrofon hört nur zu, solange die Seite offen ist; aufgenommen wird nichts.
- **Update-Hinweis:** Gibt es auf GitHub eine neuere Version, steht oben im Hauptmenü „UPDATE“.
  Unter „VERSION“ siehst du die installierte Version und kannst neu prüfen. Installiert wird wie
  gewohnt über Bright Market oder den Tool Manager – selbst installieren darf ein Tool nicht.
- Hell/Dunkel umschaltbar.

## Was aus dem Backup übernommen wird

Songbook Pro speichert ein Backup als Zip mit einer Datei `dataFile.txt` (Versionszeile + JSON).
Das Tool liest daraus: Titel, Interpret, Inhalt (ChordPro), Tonart, Transposition, Capo, Tempo,
Notizen und die Setlists. Gelöschte Songs und PDF-Songs werden übersprungen. Die App-Einstellungen
im Backup (`settings.hive`, enthält z. B. das Sync-Konto) werden **nicht** gelesen.

Ein neues Backup ersetzt Songs und Setlists vollständig. Einzeln importierte ChordPro-Dateien bleiben.
Auf dem Telefon geänderte Transpositionen bleiben erhalten, solange der Song im neuen Backup dieselbe
Transposition hat wie vorher – hast du ihn auf dem iPad umgestellt, gewinnt das iPad.

Das Format ist nicht offiziell dokumentiert, sondern aus einem echten Backup (Songbook Pro 25.1)
abgeleitet. Ändert Songbook Pro es, muss der Import angepasst werden.

## Datenschutz

| Was | Wohin | Wozu |
|---|---|---|
| Backup / ChordPro-Dateien / Aufnahmen | nur vom iPad direkt ins lokale WLAN zum Telefon | Import |
| Mikrofon | bleibt auf dem Telefon, wird nicht gespeichert | Stimmgerät |
| Anfrage nach der neuesten Version | api.github.com | Update-Hinweis |

- Ins Internet geht das Tool nur für eine Sache: höchstens einmal am Tag (und unter „VERSION“ auf
  Wunsch) fragt es bei GitHub, ob es eine neuere Version gibt. Dabei wird nichts über dich oder deine
  Songs gesendet. Die Berechtigung `INTERNET` braucht Android außerdem für die Upload-Seite im WLAN.
- Die Upload-Seite läuft nur, solange der Import-Bildschirm offen ist, und ihre Adresse enthält
  einen zufälligen Code.
- Die Songs liegen im privaten Speicher des Tools auf dem Telefon.

## APK bauen lassen

Bei jedem Push auf `main` baut **Actions → „APK bauen“** die App, führt die Tests aus und legt
unter **Releases** die Datei `FOX-Chords-Light.apk` ab.

Lokal geht es auch mit Android Studio oder:

```
./gradlew :tool:assembleDebug -DlightSdk.toolOnly=true
```

## Aufs Light Phone bringen

**Variante A – Tool Manager über WLAN (ohne Kabel)**

1. Im [Light-Dashboard](https://dashboard.thelightphone.com) den Entwicklermodus einschalten.
2. Telefon und Computer ins selbe WLAN, auf dem Telefon in den Einstellungen den Tool Manager
   starten und die angezeigte Adresse im Browser am Computer öffnen.
3. Unter `Developer` → `Developer Keys` die Datei
   [`docs/sideloading/light_debug_signing_key.txt`](docs/sideloading/light_debug_signing_key.txt)
   hochladen (falls noch nicht geschehen).
4. Unter `Upload Tools` die `FOX-Chords-Light.apk` hochladen. Danach erscheint „Chords“ in der Toolbox.

**Variante B – per Kabel mit adb:** `adb install FOX-Chords-Light.apk`

## Songs vom iPad holen

1. In Songbook Pro auf dem iPad: **Einstellungen → Backup & Sync → „Backup Library“** und die Datei
   in „Dateien“ speichern.
2. Auf dem Light Phone: Chords → **Import**. Das Telefon zeigt eine Adresse wie
   `http://192.168.178.23:8080/k7mq`.
3. Auf dem iPad (im selben WLAN) diese Adresse in Safari öffnen, „Datei auswählen“ tippen und das
   Backup wählen. Nach ein paar Sekunden steht dort z. B. „121 Songs, 1 Setlist importiert“.

## Aufbau

Der Code liegt in [`tool/src/main/kotlin/io/github/lightsongbook`](tool/src/main/kotlin/io/github/lightsongbook):

| Datei | Inhalt |
|---|---|
| `core/Importer.kt` | liest `.sbpbackup` (Zip + JSON) und ChordPro-Dateien |
| `core/ChordPro.kt` | zerlegt Songtexte in Abschnitte, Wörter und Akkorde |
| `core/Chords.kt` | Akkorde erkennen und transponieren (inkl. H/B) |
| `core/Model.kt` | Songs, Setlists, Suche, Tonart/Capo |
| `core/SongRendering.kt` | wendet die Transposition an, hält Akkordzeilen in ihren Spalten |
| `core/LibraryStore.kt` | Ablage im privaten Speicher des Tools |
| `core/UploadServer.kt` | kleine Upload-Seite fürs WLAN (ohne Bibliothek, nur `java.net`) |
| `ui/…Screen.kt` | Oberfläche mit den Bausteinen der Light SDK |

`core/` kommt ohne Android aus; die Tests dazu liegen in `tool/src/test`.

Der Rest des Repos ist die [Light SDK](https://github.com/lightphone/light-sdk) (Version 0.4.7),
deren ursprüngliche README in `README.light-sdk.md` liegt.

## Für die offizielle Tool-Bibliothek

Das Tool arbeitet komplett lokal, ohne Konto und ohne Tracking. Offene Frage für eine Einreichung
wäre höchstens das Einlesen des Songbook-Pro-Formats. Für den Eigengebrauch per Sideload spielt das
keine Rolle.
