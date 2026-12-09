# Challenges und Medaillen – v0.20.2

Zugang über **Fortschritt → Challenges öffnen**, das Profil oder die Tagebuch-Schnellzugriffe. **Medaillen-Archiv** ist eine eigene scrollbare Seite mit Alle/Verdient/Offen und anklickbaren Details. Die sechs Hauptreiter bleiben erhalten. Beide Seiten gehören zu Fortschritt, unterstützen Zurück, Geräteneustart und große Schrift. Die bestehende obere Tagebuch-Schaltfläche bleibt an ihrem Platz.

[Entwickleransicht aller Motive – Spoiler](design/fitrocket-medals-27.png) · [Historische Archivansicht mit Spoilern](design/fitrocket-medal-archive.png)

## Drei freiwillige Challenges

Jede Challenge beginnt nach ausdrücklichem Start **heute** und dauert wahlweise 7, 14 oder 30 Kalendertage. Innerhalb dieses Zeitraums zählen aufeinanderfolgende erfolgreiche Tage. Ab 7/14/30 Tagen in Folge gibt es Bronze/Silber/Gold; eine laufende 30-Tage-Challenge kann die kleineren Medaillen bereits unterwegs freischalten. Fehlende Tage gelten nicht als Erfolg. Ein Tag lässt sich nicht mehrfach zählen; zukünftige Tage und Tage vor dem Start sind gesperrt.

- **Low Carb:** tägliche eigene Bestätigung nach dem persönlichen Ernährungsplan. Die App besitzt nicht für alle Lebensmittel vollständige Kohlenhydratdaten und prüft deshalb keinen automatischen Grenzwert.
- **Trink Wasser:** automatische Auswertung vorhandener Wassereinträge. Das persönliche Trinkziel wird beim Start übernommen und für diese Challenge festgehalten. Ein später geändertes Profilziel verändert die laufende Challenge nicht. Mehr Wasser als das Ziel gibt keine zusätzlichen Erfolge oder Punkte.
- **No Sugar:** eigene Tagesbestätigung für **ohne raffinierten Zucker**. Obst, Fruchtzucker (auch reine Fruktose) und natürlicher Milchzucker sind erlaubt. Keine automatische Ableitung aus Kalorien, ZeroPoints oder dem gesamten Zucker-Nährwert. Neue Buchungen liefern gegebenenfalls einen überprüfbaren Hinweis, siehe unten.

Tage im gestarteten Zeitraum können nachträglich bestätigt oder korrigiert werden. Wasser wird ausschließlich im normalen Wassertagebuch erfasst. Eine Challenge kann bestätigt beendet oder neu gestartet werden. Dabei wird nur ihr aktueller Zeitraum ersetzt. Verpasste Tage kosten keine Ernährungs-/Pet-Punkte, und verdiente Medaillen bleiben erhalten. Sanfte Bewegung und Ruhetage sind ausdrücklich willkommen.

## Zucker-Hinweise ab v0.20.1

Nur neu gebuchtes Essen innerhalb des laufenden No-Sugar-Zeitraums wird geprüft; bereits vorhandene Mahlzeiten werden beim Aktivieren nicht rückwirkend untersucht. Eine nachgetragene Mahlzeit muss zum laufenden Zeitraum gehören. Abgelaufene oder nicht gestartete Challenges lösen keinen Hinweis aus.

Die Prüfung bleibt vollständig lokal und verwendet vorhandene Zutatenlisten (`ingredientsText`), Rezeptzutaten und KI-Zutaten. Barcode-Abfragen lesen zusätzlich die vorhandene deutsche bzw. allgemeine Zutatenliste aus derselben Open-Food-Facts-Antwort; manuell ergänzte Nährwerte verlieren diese Liste nicht. Steht eine Zutatenliste bereit, hat sie Vorrang vor einem verdächtigen Namen. Fehlt die Zusammensetzung, können beispielsweise Kuchen, Cookies oder Cola einen ausdrücklich unsicheren Hinweis auslösen. Begriffe wie Zucker, Saccharose und Glukosesirup liefern konkrete Texthinweise. Frucht-/Milchzucker, Nährwertangaben „davon Zucker“ und eindeutig zuckerfreie Namensvarianten lösen für sich keinen Hinweis aus. Industrieller Glukose-Fruktose-Sirup zählt zu den Hinweisen auf zugesetzten raffinierten Zucker, reine Fruktose dagegen nicht. Honig, unraffinierter Vollrohrzucker und Süßungsmittel werden nicht pauschal als raffinierter Zucker behandelt. Es gibt keinen Gramm-Grenzwert.

Der Dialog zeigt das betroffene Essen, Datum und den Grund. **„Nee, stimmt gar nicht“** lässt den Durchlauf samt Tagesbestätigungen unverändert weiterlaufen; Zurück/Abbrechen hat dieselbe Wirkung. Das gilt nur für diesen Eintrag, nicht als globale Freigabe des Lebensmittels. Erst **„Ja, Challenge beenden“** markiert diesen Challenge-Tag als nicht geschafft und beendet den aktuellen No-Sugar-Durchlauf. Andere Challenges und vorhandene Orden bleiben erhalten. Es werden weder Ernährungspunkte noch Wochenkonto/Pet verändert. Ein dabei gerade fälliger No-Sugar-Orden wird nicht zuerst auf Basis des korrigierten Tages neu vergeben.

Ein offener Hinweis überlebt Rotation/App-Neustart. Die Entscheidung ist an die individuelle Durchlaufkennung und das Buchungsdatum gebunden: Nach Neustart einer Challenge am selben Tag, Verschieben oder Löschen der Mahlzeit kann ein alter Dialog keinen anderen Durchlauf beenden. Die Entscheidung wird zusammen mit der Mahlzeit atomar gespeichert.

**Grenzen:** Produktdaten, freie Namen und KI-Zutaten können unvollständig oder falsch sein. Die Erkennung ist eine Hilfestellung mit möglichem Fehlalarm oder übersehenem Zucker, kein sicherer Lebensmitteltest. Fehlender Hinweis bedeutet nicht garantiert zuckerfrei; die Tagesbestätigung bleibt bei dir. Es erfolgt keine zusätzliche KI-Anfrage und keine Übertragung des Tagebuchs.

## Geheimnisse ab v0.20.2

Gesperrte Medaillen sind im Archiv vollständig neutral: identisches Fragezeichen-Bild, „Geheime Medaille“, „Überraschung“ und „Noch nicht freigeschaltet“. Weder Kategorie noch konkreter Fortschritt, Name, Motiv oder Bedingung werden verraten. Auch Antippen und Android-Vorlesen enthüllen keine Einzelheiten. Filter und Sammelzähler bleiben nutzbar. Erst nach tatsächlicher Freischaltung erscheinen Motiv, Name und normale Details; bereits verdiente Medaillen bleiben sichtbar.

Challenge-Karten zeigen ihre Medaille nur, wenn sie verdient wurde. Die Begrüßung verwendet eine bereits verdiente Medaille oder denselben neutralen Platzhalter. Bekannte Challenge-Ziele (7/14/30 Tage) bleiben bei der Challenge-Auswahl verständlich; neue freie Erfolge bleiben überraschend.

Bei der Pet-Entwicklung sind nur aktuelle und frühere erreichte Formen sichtbar. Zukünftige Formen erhalten dasselbe Fragezeichen und „Noch geheim“ im Vorlesetext. Beim Wachsen wird nur die neu erreichte Form enthüllt. Der KI-Assistent zeigt die aktuelle entdeckte Form (vor Adoption das Ei) und keine feste spätere Stufe.

Das ist eine UI-Regel, keine Verschlüsselung der offline gebündelten Grafiken oder des öffentlichen Quellcodes. Es gibt keine neuen Datenfelder oder Migration: Medaillen nutzen weiterhin `unlocked`, Pet-Stufen weiterhin `fedTenths`. Backup-Schema 8, Freischaltbedingungen, vorhandene Auszeichnungen, Futter und echte Punktekonten bleiben unverändert. Ein Import zeigt automatisch genau die im importierten Stand erreichten Inhalte.

<details>
<summary>Spoiler für Entwickler: alle 27 Medaillen und Bedingungen</summary>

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

</details>

Die zusätzlichen Erfolge verwenden vorhandene Daten, auch ältere gültige Einträge. Tage werden als eindeutige Kalendertage gezählt; mehrere Einträge am selben Tag verlängern keine Serie. Trainingsminuten desselben Tages werden addiert; Schritte allein gelten nicht als Training. Rezeptmahlzeiten erkennt die bestehende Qualitätsmarkierung `FitRocket-Rezept`, nicht ein ähnlich klingender Lebensmittelname. ZeroPoints-Mahlzeiten zählen selbstverständlich als Tagebucheintrag. Zukünftige oder fehlerhafte Datumswerte werden nicht belohnt.

Freischaltung erfolgt beim Öffnen von Challenges/Archiv oder beim Backup-Export. Die gespeicherte Freischaltung bleibt bei späteren Korrekturen/Löschungen der zugrunde liegenden Einträge erhalten. Das Datum im Archiv ist das Datum der ersten Freischaltung in der App, nicht ein rückwirkend erfundenes historisches Abschlussdatum. „Neu“ verschwindet erst nach dem Öffnen der Medaille. Es gibt keine zusätzlichen Ernährungs-, Wochen-, Futter- oder Sternenpunkte.

## Bilder und Architektur

27 eigenständige süße Maskottchen-Illustrationen als **Raster-PNGs**, verteilt auf drei Atlanten mit je neun Motiven: `fitrocket_medals_challenges`, `fitrocket_medals_habits`, `fitrocket_medals_adventures`. Bronze/Silber/Gold tragen passende Schleifen; Motive zeigen Gemüse, Wassertropfen, Tagebuch, Trainingshelden, Sternenküche und Pet-Entwicklung. `medal_frames.json` enthält die vollständigen sichtbaren Rechtecke inklusive Schleifen. `FitRocketMedalView` nutzt diese Grenzen und zeichnet offene Medaillen seit v0.20.2 ausschließlich als neutrales Fragezeichen, ohne den echten Atlas-Ausschnitt zu laden. Keine SVG-Maskottchen, Netzwerkbilder oder neuen Berechtigungen. Der kurze Effekt beim Öffnen verdienter Orden respektiert die Animationseinstellung.

`FitRocketChallenges` ist Android-unabhängige Auswertungs-/Validierungslogik. `FitRocketChallengeStore` liest die vorhandenen Einträge und schreibt **ausschließlich** den Schlüssel `challenges`. `FitRocketChallengeUi` enthält die native Oberfläche; `MainActivity` nur Integration/Navigation/Backup. Punktformeln, ZeroPoints-Zuordnung, Mahlzeiten, Fotos, Favoriten, Pet und Fastenlogik werden nicht verändert.

## Speicher- und Backup-Vertrag

Neuer optionaler SharedPreferences-String **`challenges`**, JSON-Objekt mit:

- `runs`: maximal drei aktuelle Zeiträume, Schlüssel `lowcarb`, `water`, `nosugar`; je `start` (ISO-Datum), `days` (7/14/30), `waterMl` (festes Trinkziel, bei manuellen Challenges 0), `checks` (höchstens 30 Datums-/Boolean-Einträge; bei Wasser leer), ab v0.20.1 optional `instanceId` (UUID; neue Durchläufe erhalten eine neue Kennung).
- `best`: beste jemals in einem gestarteten Zeitraum erreichte Serie je Haupt-Challenge, maximal 30.
- `unlocked`: höchstens 27 stabile Medaillen-IDs mit `earnedOn` (ISO-Datum) und `seen` (Boolean).

Mutationen arbeiten auf geprüften Kopien. Ungültige IDs, Zahlen-/Boolean-Typen, Zeiträume und übergroße Zustände werden zurückgewiesen; unbekannte optionale Metadaten bleiben erhalten. Es gibt keine Neuberechnung historischer Ernährungspunkte und keinen Hintergrunddienst.

Ab v0.20.1 ist bei geprüften Mahlzeiten optional `noSugarReview` gespeichert: `id` und `runId` (UUID), `day` (ISO-Datum), `status` (`pending`, `allowed`, `confirmed`, `stale`) und kurzer `reason`. Der Import prüft diese Felder vor jeder Ersetzung. Alte Mahlzeiten ohne diese Daten und alte Durchläufe ohne Kennung bleiben gültig; eine fehlende Durchlaufkennung wird erst mit dem ersten konkreten Hinweis ergänzt. Bestehende Einträge und Punkte werden nicht migriert. Schema 8 bleibt unverändert; v0.20.0 kann die optionalen Metadaten erhalten, besitzt aber keine Zuckerwarnung.

**Backup-Schema 8** exportiert diesen Zustand zusammen mit allen bisherigen Daten. Import prüft Challenges **vor** einer Ersetzung; ein Format-8-Backup ohne Challenge-Daten wird abgewiesen. Formate 1–7 bleiben importierbar und liefern eine leere Challenge-Sammlung, weil sie diese Daten nicht enthalten. Ein vollständiger Import ersetzt auch aktuelle Challenges und Orden; die Vorschau zeigt die Medaillenzahl. Ältere App-Versionen bis 0.19.3 unterstützen Format 8 nicht. Dafür bleiben der bisherige Git-Tag und die signierte Version 0.19.3 als Rückgriff verfügbar; für persönliche Daten den bisherigen Export aufbewahren.

## Prüfung

Ab v0.20.2 prüft `FitRocketSecretsUiTest` pixelgleiche Platzhalter für alle 27 Orden und alle fünf Pet-Stufen, verborgene Texte inklusive Accessibility/Detaildialogen, Challenge-Vorschauen, echte Freischaltung und Neu-Status, Pet-Wachstum samt Rotation, KI-Assistent mit jeder erreichten Form, API 26 klassisch und Schriftfaktor 2. Die bestehende vollständige Testsuite prüft weiterhin Punkte, No Sugar, Pet-/Challenge-Zustand und Backup-Roundtrips. Native Ansichten: `secrets-medals-locked.png`, `secrets-medals-classic.png`, `secrets-medals-large-font.png`, `secrets-pet-before-growth.png` und `secrets-pet-after-growth.png` im CI-Vorschauartefakt.


Zusätzlich ab v0.20.1: `FitRocketNoSugarGuardTest` prüft erlaubten Frucht-/Milchzucker, echte raffinierte Zutaten, Namensverdacht, Negationen, Vorrang von Zutatenlisten, Produkt-/Rezept-/KI-Verknüpfungen, begrenzte Rekursion, aktive Zeiträume, beide Entscheidungen, irreversible alte Orden und veraltete Dialoge. `FitRocketNoSugarFlowTest` prüft echte Schnell-/Produkt-/Favoritenbuchungen, Rotation, Abbruch, Neustart, unveränderte Punkte sowie zurückgewiesenen fehlerhaften Import. Der bestehende Foto-/Pet-/Fasten-Backup-Roundtrip enthält jetzt auch einen offenen Zuckerhinweis samt Durchlaufkennung. Native Dialogansichten liegen als `no-sugar-warning*.png` im CI-Vorschauartefakt (normal, Schriftfaktor 2 und API 26 klassisch).


Logiktests decken alle neun Challenge-Medaillen und ihre Meilensteine, Duplikate, Lücken, spätere Bestätigungen, Zukunftstage, eingefrorene Wasserziele, Trainingsserien, ungültige Daten, Neustarts, dauerhafte Orden und alte/neue Backups ab. Native UI-Tests prüfen die Dialoge, Abbrechen, Korrektur, Rotation, Archivfilter, Neu-Status, klassisches Theme auf API 26 und Systemschrift 2. Der bestehende echte Backup-Roundtrip prüft zusätzlich aktive Challenges und freigeschaltete Orden zusammen mit Fotos, Pet, Fasten und geheimnisfreiem Export. Native Kontaktbögen unter `app/build/outputs/pet-previews/medals-all-27.png` sowie Challenges-/Archivansichten werden visuell geprüft. Kein physischer Gerätetest oder Live-KI-Aufruf.

Prüfstand des bisherigen v0.20.0: **279 Tests bestanden**, 0 Fehler/Skip, Debug-Build erfolgreich, Android Lint **0 Fehler/186 Warnungen**. Die Kontaktbögen und Seitenansichten wurden visuell kontrolliert. Öffentliche Signatur, Version und Update-Erkennung werden nach Veröffentlichung gesondert geprüft.

Prüfstand v0.20.1: **306 Tests bestanden**, 0 Fehler/Skip; Debug-Build erfolgreich, Android Lint **0 Fehler/186 Warnungen**. Normale, große und klassische Dialogansichten wurden visuell geprüft. Kein physischer Gerätetest und kein Live-KI-/Barcode-Dienst-Aufruf.

Prüfstand v0.20.2: **314 Tests bestanden**, 0 Fehler/Skip; Debug-Build erfolgreich, Android Lint **0 Fehler/186 Warnungen**. Geheimansichten in Galaktik, klassisch API 26 und mit Schriftfaktor 2 wurden visuell geprüft. Kein physischer Gerätetest.
