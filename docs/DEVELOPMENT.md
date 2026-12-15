# FitRocket – Entwicklerhandbuch

## Voraussetzungen
Java/JDK 17, Android SDK Platform 35, Android Build Tools 35, Gradle 8.11.1 (GitHub Actions). Repository klonen und im Projektverzeichnis arbeiten. Die Paket-ID lautet `de.inrouder.fitrocket`.

## Lokale Prüfungen
```bash
python3 scripts/validate_catalog.py
python3 scripts/validate_ai_schema.py
gradle :app:testDebugUnitTest :app:assembleDebug --no-daemon --stacktrace
```
Unter Android Studio kann der Gradle-Sync und ein Debug-Build auf einem Emulator/Telefon erfolgen. Die Debug-APK ist **kein** signiertes stabiles Update für bestehende Release-Installationen.

## Vor jeder Änderung
1. Zielklasse/-methode und genutzte Persistenz-Keys identifizieren; ohne Test keine Migration annehmen.
2. Bei Nahrungsmitteln feste IDs nicht wiederverwenden oder Referenzen in Rezepten brechen.
3. Bei Punkten `FORMULAS.md` und bestehende Unit-Tests lesen. KI darf keine eigene Punkteformel erfinden.
4. Bei neuer UI Navigation, Dark Mode, Bildschirmgrößen und Insets beachten.
5. Bei neuen Feldern Export, Import, Datenmigrationslogik und alte Backups prüfen.
6. Tests ergänzen, Build und CI ansehen, Release nur mit unveränderter App-ID und dem bestehenden Signaturkeystore.

## Ein neues Feature einbauen
Betroffene Dateien und Datenfluss im Pull Request dokumentieren; Inputs validieren; externe Requests zeit-/größenbegrenzen und niemals im UI-Thread ausführen; Fehler und leere Zustände abfangen; Tests für Normal-, Rand- und Rückwärtskompatibilitätsfälle schreiben. Feature-Name und Nutzerverhalten in CHANGELOG sowie Dokumentation aufnehmen. Keine API-Schlüssel, JKS-Dateien, Tokens oder echten Nutzerdaten committen.

## Testszenarien (manuell)
- Navigation: Alle fünf Namen sind auch bei großer Android-Schrift sichtbar und nicht abgeschnitten, sowohl Gesten als auch 3-Tasten-Navbar.
- Rezepte: KI-Rezept, eigenes Rezept, Link-Import ohne/mit KI, ungültige URL und fehlende Zutaten.
- Bilder: Galerie, Kamera, Bearbeiten, Neuinstallation über Backup (Foto bleibt erhalten), nicht mehr zugängliche ältere content-URIs.
- Punkte: Änderung von Mengen, Tag-/Wochenwechsel, Bewegungsgutschrift am selben Tag, 0/50/100%-Freigabe.
- Sicherung: kompletter Export/Import inkl. Nutzerrezepte und Fotos, historischer Backup-Datensatz und fehlerhafte Datei.
- Releases: installierte signierte Altversion über neue signierte APK aktualisieren und kontrollieren, dass Daten erhalten bleiben.

## GitHub Actions und Signieren
Der Workflow `.github/workflows/android-apk.yml` läuft auf `main`, Pull Requests und manuell; er validiert Daten, testet und baut eine Debug-APK. Die stabile Release-APK wird nur mit vollständig konfigurierten Signatur-Secrets gebaut, per apksigner geprüft und veröffentlicht. Siehe [SIGNING.md](SIGNING.md). Workflow-Dateinamen/Artefaktnamen können ältere hartkodierte Versionsangaben enthalten; beim Release mit Versionseinstellungen abgleichen.

## Definition of Done
Implementierter Code + Tests + verifizierter CI-Build + nachvollziehbare Änderung in CHANGELOG + aktualisierte technische Dokumentation + bei Datenformatänderungen getesteter Backup-Roundtrip. Unbestätigten Build ausdrücklich als unbestätigt kennzeichnen.


## Prüfszenarien Intervallfasten / Punkteübernahme
- Heute-Tagebuch → Fasten öffnen → alle sechs Pläne; aktiver Planwechsel bestätigt die neue Zielzeit. Hauptnavigation und Zurück prüfen.
- Starten, Start/Ziel per Datum und Uhrzeit ändern; ungültige Reihenfolge, Zukunftsstart und mehr als 24 Stunden ohne Änderung abweisen. Ziel in der Vergangenheit zeigt „Ziel erreicht“.
- App schließen/Prozess beenden, erneut öffnen und Gerät drehen; Uhrzeit, Dauer und Plan bleiben erhalten. Mitternacht und Sommerzeitwechsel prüfen.
- Vor und nach Ziel beenden (ein Verlaufseintrag), abbrechen (kein Eintrag), danach neu starten. Dialogabbruch verändert keine Daten.
- Hell/Dunkel, schmales Display, große Systemschrift und Android-Systemnavigation prüfen. Alle Aktionsflächen bleiben durch Scrollen erreichbar.
- Profil → Punktebudget → Übernahme aus/an: aktuelle Woche neu berechnet, Zehntelpunkte und 4-Punkte-Grenze korrekt, Bewegung und Überschreitungen bleiben bestehen. Montag übernimmt nichts aus der Vorwoche.
- JSON-Roundtrip mit Verlauf, aktivem Fasten und deaktiviertem Übertrag; alte Backups ohne Zusatzfelder; fehlerhafte Fastendaten vor Ersetzung zurückweisen. Rezeptfotos/Favoriten weiterhin erhalten.


## Pixel-Pet und Fastenziel-Benachrichtigungen
Siehe [PET_AND_FASTING_REMINDERS.md](PET_AND_FASTING_REMINDERS.md) für Datenfelder und manuelle Szenarien. Unit-Tests prüfen insbesondere die Unabhängigkeit des realen Punktekontos, einmalige Futtergutschrift, Stimmungswechsel, Wachstum, Zubehör und Backup. Die PNG-Atlanten werden auf alle erforderlichen belegten Sprite-Felder geprüft. Android-Oberflächen-/Alarmtests verwenden Robolectric mit Android-Ressourcen; Native-Graphics-Renderings unter `app/build/outputs/pet-previews` sind JVM-Renderings und keine echten Geräte-Screenshots.

### Pet-Bewegung (v0.18.1)
`FitRocketPetMotionTest` prüft Laufphasen, Richtungswechsel, Interaktionsübergänge und pausierte Hintergrundzeit; `FitRocketPetRigTest` Kopfbefestigung und Gesichtsfreiraum. `FitRocketPetSceneTest` zeichnet dieselbe Canvas-Szene wie die App: alle fünf Stufen mit drei Kopfschmuckarten und allen Interaktionsposen sowie Bildfolgen für Füttern/Spielen/Streicheln. Die PNG-Kontaktbögen liegen unter `app/build/outputs/pet-previews/pet-outfit-*.png`, Sequenzen unter `pet-motion-*.png`. Diese nach jeder Änderung der Rasterausschnitte oder Kopf-Slots visuell prüfen. Die nicht gleichmäßigen Rasterabstände sind in `FitRocketPetScene.load` ausdrücklich hinterlegt. Die Android-Flusstests prüfen zusätzlich die Wiederverwendung der Szene und unveränderte Futter-/Tagebuchwerte beim wiederholten Pflegen/Anziehen. Für eine praktische Bewegungsprüfung weiterhin ein echtes Gerät verwenden.

### Fastenzeiten (v0.18.2)
Die Logiktests prüfen rückwirkenden Start, frühere/spätere Startkorrektur mit erhaltener individueller Dauer, Sommer-/Winterzeit, gewähltes tatsächliches Ende, Verlaufskorrektur und atomare Ablehnung ungültiger Zeiten. `FitRocketFastingFlowTest` verwendet echte Android-DatePicker-/TimePicker-/Bestätigungsdialoge unter Robolectric API 28/35; nach Buttonklicks den pausierten Main-Looper ausführen. Tests prüfen Abbruch, Vorschau, Persistenz, Alarmersetzung, Benachrichtigungserhalt beim Korrigieren alter Einträge, veraltete Dialoge und erneut aufgebaute Detailseiten. Native Dialog-Renderings liegen im bestehenden CI-Vorschauartefakt unter `app/build/outputs/pet-previews/fasting-*.png`; keine echten Geräte-Screenshots. Manuelle Szenarien: [FASTING_TIMES.md](FASTING_TIMES.md).

### ZeroPoints-Korrekturen (v0.18.3)
`FitRocketZeroPointsTest` liest den echten Katalog und prüft alle vorgesehenen Namen, 100 g/10 kg, Gesamtfettgrenze, widersprüchliche/fehlende Fettwerte, Varianten mit Zusätzen, Barcode-/Markendaten, KI-/Rezeptpfade, lokale Overrides, Favoriten und JSON-Metadaten. Der Android-Flusstest `savedTomatoesShowZeroAndOldBookingCanBeExplicitlyCorrected` lädt ein altes eigenes Nährwertprodukt, prüft 0 Punkte in der Suche und bei neuer Buchung sowie die ausdrückliche Korrektur eines Alt-Eintrags ohne automatische Umschreibung beim App-Start. IDs, Notizen und rohe lokale Produktdaten bleiben erhalten. Manuell Natur-/Markenprodukte über Suche und Barcode, das optionale Gesamtfettfeld und die Etikettgrenze 0,5 % prüfen.

### Gemini-Verfügbarkeit (v0.18.4)
`FitRocketAiTransportTest` verwendet eine Fake-HTTP-Verbindung und injizierte Uhr/Wartefunktion ohne Netz, echte Schlüssel oder echte Pausen. Geprüft werden 503→503→200, maximal drei Versuche, identischer Body/Modell, zulässige/ausgeschlossene Statuscodes, Retry-After als Sekunden/Datum, überlange Hinweise, Zeitbudget, Abbruch vor/während/nach einem Versuch, Unterbrechung, Socketfehler ohne erneutes POST, Größenlimit und Schließen der Verbindungen. Fehlerpayloads dürfen im Fake nicht gelesen werden. `FitRocketGeminiApiTest` prüft zusätzlich die Unterscheidung von 503 und Kontingent-/Schlüsselfehlern. Manuelle/Livetests: [GEMINI_AVAILABILITY.md](GEMINI_AVAILABILITY.md). Kein Test verwendet einen Nutzer-API-Schlüssel.


### Groq (v0.18.5)
`FitRocketGroqApiTest` prüft Schema, Modellauswahl, öffentliche Kataloghinweise, Antwortabschluss, Ablehnung leerer/verweigerter/abgeschnittener Antworten und die lokale Nährwert-/Punkteprüfung. `FitRocketAiTransportTest` erhält die bisherigen Gemini-Fälle und prüft zusätzlich Groq-Endpoint/Bearer-Header, fehlenden Google-Header und 429-/Redirect-Verhalten. `FitRocketAiFallbackTest` prüft einmalige Reserve, normale Fehler, späte Ergebnisse und Abbruch. `FitRocketAiSecretsTest` validiert synthetische Groq-Keys. `FitRocketGroqFlowTest` prüft die echten Android-Dialoge auf API 28/35, Auswahl, Modellpersistenz, verdecktes Schlüsselfeld, Console-Link, Voraussetzung für Reservefreigabe und isoliertes Löschen. Vorschau `groq-setup.png` im bestehenden CI-Artefakt. Keine echten Schlüssel/Live-API-Aufrufe; manuelle Fälle stehen in [GROQ.md](GROQ.md).

### Galaktik Dark (v0.19.0)

`FitRocketGalacticUiTest` prüft die neuen nativen Seiten getrennt von den ausdrücklich klassischen Flowtests. Renderings: `galactic-overview.png`, zwölf Einzelansichten, `galactic-narrow.png`, `galactic-large-font.png` und `galactic-outfit-*.png` im bisherigen Vorschauartefakt. API 26/28/35, Systemschrift 2, Domain-Invarianz, Buchungen, Formularwiederherstellung, Bewegungsbestätigung, Wasserziele und echter Export-/Importpfad mit Foto werden geprüft. Nach Änderungen Kontaktbögen visuell mit der gespeicherten Vorlage vergleichen; weiterhin kein physischer Gerätetest. [Umsetzung und manueller Rückweg](GALAKTIK_DARK.md).

### Galaktik-Verfeinerung (v0.19.1)

`FitRocketVegetablesTest` prüft echte Katalogverweise, 100 g/10 kg, Rezepte, Öl, Overrides, Vollnamen-Abgrenzung und Metadatenerhalt. `FitRocketGalacticUiTest` ergänzt gleich hohe Rezeptkarten bei langen Titeln/unlesbarem Foto, Aktionsabstände und alle vier Laufphasen in beiden Richtungen. `FitRocketPetRigTest` verhindert das Wiederverwenden eines einzigen Kopfankers für verschiedene Frames. Die neuen Kontaktbögen visuell mit den Nutzerscreenshots vergleichen. Kein physischer Gerätetest oder Live-KI-Aufruf. [Hintergrund](GALAKTIK_REFINEMENT.md).

### Eigene Outfit-Atlanten und Wochenblase (v0.19.2)

`FitRocketPetArtTest` prüft neun eigene transparente Outfit-Atlanten und sämtliche 225 Frame-Rechtecke aus `pet_outfits.json`. `FitRocketPetRigTest` prüft jetzt nur noch Interaktionsziele; separate Accessoire-Montagen existieren nicht mehr. Die nativen Kontaktbögen `galactic-dressed-all-frames-*.png` enthalten alle fünf Stimmungen, vier Laufbilder und sechs Interaktionsbilder in fünf Entwicklungsstufen für jedes Outfit; `galactic-refined-walk-*.png` ergänzt beide Laufrichtungen. `FitRocketGalacticUiTest` prüft die vollständige ZeroPoints-Liste inklusive letztem Eintrag und Textfilter, genau einen kleinen Barcode-Zugang, die tatsächlichen Wochenpunkte samt Konto-Link sowie große Schrift und Animation/Lifecycle. `galactic-week-bubble*.png` und `galactic-zero-points.png` visuell prüfen. [Verhalten und Datenvertrag](PET_OUTFITS_AND_WEEK_BUBBLE.md).

### Schneller Tagebuch-Einstieg (v0.19.3)

Die bestehenden Galaktik-UI-Tests prüfen die vollständige Sichtbarkeit von „Etwas Leckeres eintragen“ ohne Scrollen bei Systemschrift 2 sowie eine echte Lebensmittelbuchung über diese Schaltfläche. Die nativen Tagebuch-Renderings zeigen den neuen Platz unter der Begrüßung; keine Änderung am Datenformat.

### Challenges und Medaillen (v0.20.0)

`FitRocketChallengesTest` prüft alle 27 Definitionen, 7/14/30-Meilensteine, ausdrücklichen Start, Kalendergrenzen/Lücken, nur eine Bestätigung pro Tag, Wasserziel-Snapshots, Trainingsserien, permanente Freischaltungen, unbekannte Metadaten und Backup-Formate. `FitRocketChallengeUiTest` verwendet native Dialoge und prüft Bestätigung/Abbruch/Korrektur, Rotation, Archivfilter, „Neu“, Kopf-/Zurück-Navigation, API 26 klassisch sowie Schriftfaktor 2. Alle Kalenderzeilen müssen mindestens 52 dp hoch bleiben; leere Restplätze dürfen Zeilen nicht auf 1 px zusammendrücken. Die letzte ungerade Archivkarte muss dieselbe Höhe wie die übrigen haben. Der vorhandene Backup-Roundtrip prüft zusätzlich Schema 8, eine aktive No-Sugar-Challenge und Orden zusammen mit Fotos/Pet/Fasten. Grafiken/Ansichten: `medals-all-27.png`, `medals-archive.png`, `challenges-home.png`, `challenges-active.png` sowie große-Schrift-/klassische Varianten im CI-Vorschauartefakt. [Regeln und Datenvertrag](CHALLENGES.md).

### No-Sugar-Hinweise (v0.20.1)

`FitRocketNoSugarGuardTest` und `FitRocketNoSugarFlowTest` prüfen Zutatenpriorität, Fruchtzucker, Nährwertabgrenzung, Namensheuristik, Rezepte/KI/Barcode, übergroße/rekursive Eingaben, beide Entscheidungen, Wiederholungen, Kalendergrenzen, Legacy- und neue Durchlaufkennungen, Neustart am selben Tag sowie den Tag-7-Orden vor Korrektur. Native Schnell-/Produkt-/Favoriten-/Rezept- und KI-Buchungen sowie ergänzte Barcode-Nährwerte prüfen unveränderte Punkte, Rotation und Abbruch. Backup-Tests erhalten Fotos/Pet/Fasten plus offenen Hinweis; fehlerhafte neue Metadaten müssen vor Ersetzung scheitern. Dialoge `no-sugar-warning.png`, `no-sugar-warning-large-font.png`, `no-sugar-warning-classic.png` visuell prüfen; beide Aktionen vertikal, scrollbar und ohne abgeschnittene Beschriftung. Kein Live-Produktdienst, KI-Aufruf oder physischer Gerätetest. Manuell zusätzlich mit echten Verpackungen prüfen; Hinweise können falsch sein oder bei fehlenden Zutaten ausbleiben.

### Geheimnisse ohne Vorschau-Spoiler (v0.20.2)

`FitRocketSecretsUiTest` prüft die tatsächlichen Pixel aller gesperrten Medaillen und Pet-Icons auf Gleichheit, damit weder Farbe noch Silhouette das Motiv verraten. Zusätzlich Namen/Beschreibungen in sichtbaren Texten und ContentDescriptions prüfen, auch im gesperrten Detaildialog. Echte Tagesbestätigung muss eine Medaille vollständig enthüllen und „gesehen“ korrekt speichern; echtes Füttern darf nur die gerade erreichte Pet-Stufe aufdecken. Rotation, dauerhaft verdiente Orden, Challenge-Begrüßung/-Karten und KI-Hub mit allen erreichten Ständen, API 26 klassisch und Schriftfaktor 2 sind abgedeckt. `secrets-*.png` im CI-Vorschauartefakt visuell prüfen; volle Motivkontaktbögen bleiben ausschließlich Entwickleransichten mit Spoilern. Backup-Schema 8 und vorhandene Roundtrips unverändert.

### Vollständige Favoriten (v0.20.3)

`FitRocketFavoritesUiTest` reproduziert auf dem alten Stand das Fehlen manueller Mahlzeiten und prüft nach der Korrektur 80 Treffer ohne die früheren 8/70-Grenzen, alle 300 erlaubten gespeicherten Favoriten, gleiche foodId bei unterschiedlichen Referenzmengen, KI-/Rezept-/manuelle und verwaiste Favoriten. Native Scrollprüfung erreicht den letzten Eintrag oberhalb der Navigation; tatsächliche Buchung prüft Menge, Zehntelpunkte und gewähltes historisches Datum. Weitere Fälle: Notizsuche, Ein-Buchstaben-Suche, Rotation, korrektes Bearbeiten/Löschen gleichnamiger Favoriten, Alt-Referenzkorrektur, klassisches Theme API 26 und Schriftfaktor 2. Der bestehende vollständige Foto-/Pet-/Fasten-/No-Sugar-Backup-Roundtrip prüft zusätzlich einen wiederhergestellten Favoriten mit Notiz, Mengenreferenz und unbekanntem optionalem Feld. Native Vorschauen: `favorites-galactic-top.png`, `favorites-galactic-bottom.png`, `favorites-large-font.png`, `favorites-management-large-font.png`, `favorites-classic.png`. Kein physischer Gerätetest oder Live-KI-Aufruf.

### Gekocht gewogene Barcode-Portionen (v0.20.4)

`FitRocketPreparationTest` prüft erkannte Vollkorn-Muscheln/Pastasorten/Reisvarianten, vorhandene Referenzen, ausgeschlossene Misch-/Fertiggerichte/Meeresfrüchte, fehlende/fehlerhafte Kandidaten, kopierte Objekte, unveränderte Packungsdaten, ZeroPoints 100 g/10 kg und Herkunft/Zutaten in JSON. `FitRocketPreparationUiTest` prüft fehlende Wiegezustands-/Referenzwahl ohne Buchung, echte gekochte und Packungsbuchungen, passende Punkte/Menge/Datum/Gruppe, Wechsel ohne Gewichtsumschreibung, Rotation und alte Positions-Bundles, erhaltene No-Sugar-Warnungen nach Favoritenübernahme, klassisch API 26 und Schriftfaktor 2 mit erreichbarem Buchungsbutton. Der bestehende Foto-/Pet-/Fasten-/No-Sugar-/Favoriten-Backup-Roundtrip enthält zusätzlich gekochte Herkunftsdaten und Originalzutaten.

Native Ansichten `preparation-cooked.png`, `preparation-package.png`, `preparation-classic.png`, `preparation-large-font*.png` im CI-Vorschauartefakt visuell prüfen. Nährwerte des synthetischen Test-Scanprodukts sind keine verifizierten Herstellerdaten aus dem vom Nutzer verlinkten Shop (dort Zugriffssperre). Kein physischer Gerätetest oder Live-Barcode-/KI-Aufruf. Die 17 neuen Tests ergänzen die bestehende Suite.

### Zahlenfeld-Rechnungen (v0.20.5)

`FitRocketExpressionTest` (10) und `FitRocketExpressionUiTest` (11) prüfen Parsergrenzen, Operatoren/Dezimalzahlen, ungültige/überlaufende Rechnungen sowie tatsächliche Mengen-/Favoriten-/Profil-/Pet-/Schnellbuchungen, EAN-Ausnahme und Rotation/Steppers. Klassischer Tastatur-/Einfügetest auf API 26, Galaktik auf API 35. Keine neuen Datenfelder; vollständige bisherige Backup-/No-Sugar-/ZeroPoints-Suite erhalten. [Details](NUMBER_EXPRESSIONS.md).

`scripts/summarize_android_checks.py` protokolliert die echten XML-Test- und Lint-Summen in CI. Release-Build verifiziert zusätzlich den bekannten öffentlichen Signaturfingerabdruck; `scripts/verify_public_release.py` prüft nach Veröffentlichung Downloadgleichheit und öffentliche latest-Metadaten. Keine privaten Signaturdaten ausgeben. Lokale Umgebung war bei dieser Änderung nicht verfügbar; CI-Ergebnisse im PR dokumentieren, keinen lokalen Test behaupten.
