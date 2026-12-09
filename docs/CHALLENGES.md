# Challenges und Medaillen – v0.20.0

Zugang über **Fortschritt → Challenges öffnen**, das Profil oder die Tagebuch-Schnellzugriffe. **Medaillen-Archiv** ist eine eigene scrollbare Seite mit Alle/Verdient/Offen und anklickbaren Details. Die sechs Hauptreiter bleiben erhalten. Beide Seiten gehören zu Fortschritt, unterstützen Zurück, Geräteneustart und große Schrift. Die bestehende obere Tagebuch-Schaltfläche bleibt an ihrem Platz.

[Alle 27 Pixel-Medaillen](design/fitrocket-medals-27.png) · [Native Archivansicht](design/fitrocket-medal-archive.png)

## Drei freiwillige Challenges

Jede Challenge beginnt nach ausdrücklichem Start **heute** und dauert wahlweise 7, 14 oder 30 Kalendertage. Innerhalb dieses Zeitraums zählen aufeinanderfolgende erfolgreiche Tage. Ab 7/14/30 Tagen in Folge gibt es Bronze/Silber/Gold; eine laufende 30-Tage-Challenge kann die kleineren Medaillen bereits unterwegs freischalten. Fehlende Tage gelten nicht als Erfolg. Ein Tag lässt sich nicht mehrfach zählen; zukünftige Tage und Tage vor dem Start sind gesperrt.

- **Low Carb:** tägliche eigene Bestätigung nach dem persönlichen Ernährungsplan. Die App besitzt nicht für alle Lebensmittel vollständige Kohlenhydratdaten und prüft deshalb keinen automatischen Grenzwert.
- **Trink Wasser:** automatische Auswertung vorhandener Wassereinträge. Das persönliche Trinkziel wird beim Start übernommen und für diese Challenge festgehalten. Ein später geändertes Profilziel verändert die laufende Challenge nicht. Mehr Wasser als das Ziel gibt keine zusätzlichen Erfolge oder Punkte.
- **No Sugar:** eigene Tagesbestätigung für **ohne zugesetzten Zucker**. Obst und natürlicher Milchzucker sind erlaubt. Keine automatische Ableitung aus Kalorien, ZeroPoints oder lückenhaften Nährwerten.

Tage im gestarteten Zeitraum können nachträglich bestätigt oder korrigiert werden. Wasser wird ausschließlich im normalen Wassertagebuch erfasst. Eine Challenge kann bestätigt beendet oder neu gestartet werden. Dabei wird nur ihr aktueller Zeitraum ersetzt. Verpasste Tage kosten keine Ernährungs-/Pet-Punkte, und verdiente Medaillen bleiben erhalten. Sanfte Bewegung und Ruhetage sind ausdrücklich willkommen.

## Alle 27 Medaillen

| Nr. | Medaille | Bedingung |
| --- | --- | --- |
| 1–3 | Low Carb · Bronze / Silber / Gold | 7 / 14 / 30 Tage in Folge in einer gestarteten Low-Carb-Challenge |
| 4–6 | Trink Wasser · Bronze / Silber / Gold | 7 / 14 / 30 Tage in Folge mit dem beim Start gespeicherten Trinkziel |
| 7–9 | No Sugar · Bronze / Silber / Gold | 7 / 14 / 30 selbst bestätigte Tage in Folge in einer gestarteten Challenge |
| 10 | Erster Stern | An einem Tag eine Mahlzeit eintragen |
| 11 | Tagebuch-Trio | 3 Tage in Folge Mahlzeiten eintragen |
| 12 | Sternenwoche | 7 Tage in Folge Mahlzeiten eintragen |
| 13 | Mondjournal | 30 Tage in Folge Mahlzeiten eintragen |
| 14 | Erster Wassertropfen | An einem dokumentierten Tag das aktuelle Trinkziel erreichen |
| 15 | Tropfen-Trio | 3 Tage in Folge das aktuelle Trinkziel erreichen |
| 16 | Sanfter Start | An einem Tag mindestens 10 Trainingsminuten, auch Spaziergänge |
| 17 | Bewegungs-Trio | 3 Tage in Folge mit mindestens 10 Trainingsminuten |
| 18 | Eine Woche in Bewegung | 7 Tage in Folge mit mindestens 10 Trainingsminuten |
| 19 | Raketenroutine | 10 Trainingseinheiten mit positiver Dauer |
| 20 | Eine aktive Stunde | Insgesamt 60 Trainingsminuten |
| 21 | Sternenreisender | Insgesamt 300 Trainingsminuten |
| 22 | Kleiner Sternenkoch | Ein Rezept aus dem Kochbuch buchen |
| 23 | Galaktische Küche | 10 Rezeptmahlzeiten aus dem Kochbuch buchen |
| 24 | Herzensgericht | Eine Mahlzeit als Favorit speichern |
| 25 | Ein Freund zieht ein | Pet adoptieren |
| 26 | Gemeinsam wachsen | Pet-Stufe 3 erreichen |
| 27 | Sternenwächter | Pet-Stufe 5 erreichen |

Die zusätzlichen Erfolge verwenden vorhandene Daten, auch ältere gültige Einträge. Tage werden als eindeutige Kalendertage gezählt; mehrere Einträge am selben Tag verlängern keine Serie. Trainingsminuten desselben Tages werden addiert; Schritte allein gelten nicht als Training. Rezeptmahlzeiten erkennt die bestehende Qualitätsmarkierung `FitRocket-Rezept`, nicht ein ähnlich klingender Lebensmittelname. ZeroPoints-Mahlzeiten zählen selbstverständlich als Tagebucheintrag. Zukünftige oder fehlerhafte Datumswerte werden nicht belohnt.

Freischaltung erfolgt beim Öffnen von Challenges/Archiv oder beim Backup-Export. Die gespeicherte Freischaltung bleibt bei späteren Korrekturen/Löschungen der zugrunde liegenden Einträge erhalten. Das Datum im Archiv ist das Datum der ersten Freischaltung in der App, nicht ein rückwirkend erfundenes historisches Abschlussdatum. „Neu“ verschwindet erst nach dem Öffnen der Medaille. Es gibt keine zusätzlichen Ernährungs-, Wochen-, Futter- oder Sternenpunkte.

## Bilder und Architektur

27 eigenständige süße Maskottchen-Illustrationen als **Raster-PNGs**, verteilt auf drei Atlanten mit je neun Motiven: `fitrocket_medals_challenges`, `fitrocket_medals_habits`, `fitrocket_medals_adventures`. Bronze/Silber/Gold tragen passende Schleifen; Motive zeigen Gemüse, Wassertropfen, Tagebuch, Trainingshelden, Sternenküche und Pet-Entwicklung. `medal_frames.json` enthält die vollständigen sichtbaren Rechtecke inklusive Schleifen. `FitRocketMedalView` nutzt diese Grenzen und zeigt offene Medaillen entsättigt. Keine SVG-Maskottchen, Netzwerkbilder oder neuen Berechtigungen. Der kurze Effekt beim Öffnen verdienter Orden respektiert die Animationseinstellung.

`FitRocketChallenges` ist Android-unabhängige Auswertungs-/Validierungslogik. `FitRocketChallengeStore` liest die vorhandenen Einträge und schreibt **ausschließlich** den Schlüssel `challenges`. `FitRocketChallengeUi` enthält die native Oberfläche; `MainActivity` nur Integration/Navigation/Backup. Punktformeln, ZeroPoints-Zuordnung, Mahlzeiten, Fotos, Favoriten, Pet und Fastenlogik werden nicht verändert.

## Speicher- und Backup-Vertrag

Neuer optionaler SharedPreferences-String **`challenges`**, JSON-Objekt mit:

- `runs`: maximal drei aktuelle Zeiträume, Schlüssel `lowcarb`, `water`, `nosugar`; je `start` (ISO-Datum), `days` (7/14/30), `waterMl` (festes Trinkziel, bei manuellen Challenges 0), `checks` (höchstens 30 Datums-/Boolean-Einträge; bei Wasser leer).
- `best`: beste jemals in einem gestarteten Zeitraum erreichte Serie je Haupt-Challenge, maximal 30.
- `unlocked`: höchstens 27 stabile Medaillen-IDs mit `earnedOn` (ISO-Datum) und `seen` (Boolean).

Mutationen arbeiten auf geprüften Kopien. Ungültige IDs, Zahlen-/Boolean-Typen, Zeiträume und übergroße Zustände werden zurückgewiesen; unbekannte optionale Metadaten bleiben erhalten. Es gibt keine Neuberechnung historischer Ernährungspunkte und keinen Hintergrunddienst.

**Backup-Schema 8** exportiert diesen Zustand zusammen mit allen bisherigen Daten. Import prüft Challenges **vor** einer Ersetzung; ein Format-8-Backup ohne Challenge-Daten wird abgewiesen. Formate 1–7 bleiben importierbar und liefern eine leere Challenge-Sammlung, weil sie diese Daten nicht enthalten. Ein vollständiger Import ersetzt auch aktuelle Challenges und Orden; die Vorschau zeigt die Medaillenzahl. Ältere App-Versionen bis 0.19.3 unterstützen Format 8 nicht. Dafür bleiben der bisherige Git-Tag und die signierte Version 0.19.3 als Rückgriff verfügbar; für persönliche Daten den bisherigen Export aufbewahren.

## Prüfung

Logiktests decken alle neun Challenge-Medaillen und ihre Meilensteine, Duplikate, Lücken, spätere Bestätigungen, Zukunftstage, eingefrorene Wasserziele, Trainingsserien, ungültige Daten, Neustarts, dauerhafte Orden und alte/neue Backups ab. Native UI-Tests prüfen die Dialoge, Abbrechen, Korrektur, Rotation, Archivfilter, Neu-Status, klassisches Theme auf API 26 und Systemschrift 2. Der bestehende echte Backup-Roundtrip prüft zusätzlich aktive Challenges und freigeschaltete Orden zusammen mit Fotos, Pet, Fasten und geheimnisfreiem Export. Native Kontaktbögen unter `app/build/outputs/pet-previews/medals-all-27.png` sowie Challenges-/Archivansichten werden visuell geprüft. Kein physischer Gerätetest oder Live-KI-Aufruf.

Lokal geprüft: **279 Tests bestanden**, 0 Fehler/Skip, Debug-Build erfolgreich, Android Lint **0 Fehler/186 Warnungen**. Die Kontaktbögen und Seitenansichten wurden visuell kontrolliert. Öffentliche Signatur, Version und Update-Erkennung werden nach Veröffentlichung gesondert geprüft.
