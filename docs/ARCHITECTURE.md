# FitRocket – Architektur und technische Orientierung
Stand: 2026-10-30, Codebasis v0.16.9. Dies ist eine Beschreibung des aktuellen Quellcodes, keine Garantie für getestetes Laufzeitverhalten.

## Systemüberblick
Native Android-Anwendung in Java 17 (minSdk 26, target/compileSdk 35), Gradle Kotlin DSL. Keine zentrale Datenbank und kein eigener Server. Persistenz überwiegend Android SharedPreferences mit JSON-Strings; die Lebensmittel- und Rezeptgrunddaten werden aus gebündelten Assets geladen.

```mermaid
flowchart TD
 A[MainActivity: Android UI / Navigation] --> B[SharedPreferences: Tagebuch, Einstellungen, Nutzerrezepte]
 A --> C[Assets: foods.json / recipes.json]
 A --> D[FitRocketPointLedger + FitRocketMath]
 A --> E[FitRocketRecipe + FitRocketAiRules]
 A --> F[FitRocketAiService: OpenAI / Gemini]
 A --> G[Android SAF: Backup, Rezeptbilder]
 A --> H[HealthSync: optional Health Connect]
 A --> I[FitRocketInAppUpdate und Widgets]
```

## Verzeichnislandkarte
| Pfad | Verantwortung |
| --- | --- |
| `app/src/main/java/de/inrouder/fitrocket/MainActivity.java` | Monolithische Activity mit Oberflächen, Dialogen, Navigation, Rezeptverwaltung, Import/Export und Activity-Result-Verarbeitung. Vorsicht: große Datei, gezielt ändern. |
| `FitRocketNavigation.java` | Fünf Hauptreiter, Startreiter Tagebuch, Zuordnung von Unterseiten zu Tabs. |
| `FitRocketMath.java` | Grundrechenarten: Nährwertpunkte, Aktivitäts-/Bewegungswerte. |
| `FitRocketPointLedger.java`, `FitRocketWeeklyWallet.java` | Tages-/Wochenkonten und Überträge. |
| `FitRocketRecipe.java` | Rezept-Zutatenverknüpfung und Punkte je Portion auf Basis Katalog. |
| `FitRocketAiRules.java` | Validierung strukturierter KI-Ausgaben und Berechnung ausschließlich durch FitRocket. |
| `FitRocketAiService.java`, `FitRocketAiSecrets.java`, Gemini-API-Klassen | Provider-Anbindung, Antwortverarbeitung, Schlüsselverwaltung. |
| `HealthSync.java` | Optionale Schritte/Trainings von Health Connect. |
| `app/src/main/assets/foods.json` | Mitgelieferte Lebensmittel; ID ist stabiler Verweis. |
| `app/src/main/assets/recipes.json` | Mitgelieferte Rezepte mit Zutaten-IDs. |
| `app/src/main/res/drawable/fitrocket_background_rocket.xml` | Dezentes Raketen-Vektorbild im Hintergrund. |
| `app/build.gradle.kts` | SDK-Versionen, Abhängigkeiten, Version, Signing-Konfiguration. |
| `.github/workflows/android-apk.yml` | Validierung, JUnit, APK-Build, optional signiertes Release. |
| `scripts/validate_catalog.py`, `scripts/validate_ai_schema.py` | Katalog-/Schemaschutz vor Build. |

## Navigation und Darstellung
`MainActivity.shell(heading)` baut Scrollfläche, Seitenüberschrift und die fünfteilige Bottom-Navigation auf. Beim Tagebuch wird der frühere FitRocket-Textheader ausgelassen. Tabs sind als Icon plus getrennte, einzeilige Beschriftung implementiert; Höhen, Inset-Handling, Schrift- und Zeilenabstände gehören zusammen. `FitRocketNavigation.selectedTab` ordnet Unterseiten korrekt zu.
`card(...)`, `shape(...)`, `action(...)` sind wiederverwendete UI-Helfer; Themes über `FitRocketTheme`. Bei Änderungen immer Hell-/Dunkelmodus, 3-Tasten- und Gesten-Navigation, große Systemschrift und schmale Geräte testen.

## Datenfluss Ernährung und Wochenbudget
Mahlzeiten werden in `meals` als JSON-Array persistiert. Eigene Lebensmittel erscheinen in separaten JSON-Listen. Ein gebuchtes Essen beeinflusst Tagesverbrauch und Wochenüberschreitungen. Aktuelle Aktivitäten (Workouts und Schritte) können noch am selben Tag in das Wochenkonto fließen; ungenutzte Tagespunkte werden erst nach Abschluss des Tages übertragen. Der Bewegungsgutschriftanteil ist als Einstellung 0/50/100 % wählbar. Die exakten Regeln stehen in [FORMULAS.md](FORMULAS.md).

## Rezepte und Medien
`loadRecipes()` lädt Assets und ergänzt lokal gespeicherte `savedAiRecipes`. KI-Rezepte speichern strukturierte Zutaten und verknüpfte Lebensmittel; selbst angelegte Rezepte können `manualIngredients` und `manualPoints` enthalten. Nur Daten mit bekannten Nährwerten dürfen automatisch korrekt berechnet werden; manuelle Punkte sind vom Nutzer zu prüfen. `recipeScreen()` listet, `recipeDialog()` bucht, `editOwnRecipe()` editiert und `importRecipeLink()` versucht den Import strukturierter Recipe-JSON-LD-Daten. Bei aktiver KI wird deren bestehende Rezeptanalyse auf erkannte Angaben angewandt. Importierte URLs niemals als zuverlässige Nährwertquelle voraussetzen.
Rezeptfotos werden in `imageData` als komprimiertes JPEG in Base64 abgelegt. Ältere Einträge können noch `imageUri` enthalten; der Backup-Export versucht diese Inhalte einzubetten. Kamera-ACTION_IMAGE_CAPTURE liefert derzeit ein Thumbnail statt garantierter voller Auflösung. Dadurch sind Bildgröße und Qualität begrenzt.

## Backup und Datensicherheit
Export/Import laufen über Android Storage Access Framework und JSON. `savedAiRecipes` ist Bestandteil des Gesamt-Backups, einschließlich eingebetteter Fotos. Externe Bilder, die nicht mehr gelesen werden können, lassen sich nicht retten. JSON ist kein verschlüsseltes Format; Backups können personenbezogene Ernährungsdaten enthalten. API-Schlüssel werden bewusst nicht exportiert. Beim Backup keine absolute Dateipfade als portable Daten speichern. Importgrenzen, Schema-Versionen und Wiederherstellungstests bei Datenformatänderungen anpassen.

## Technische Schulden und Risiken
- `MainActivity` ist sehr groß; UI-, Persistenz- und Netzwerklogik schrittweise in testbare Komponenten auslagern.
- Manuelle Rezeptpunkte sind kein automatischer Nährwertnachweis; freie Textzutaten brauchen strukturiertes Mapping für belastbare Berechnungen.
- JSON-Backups mit Base64-Fotos können sehr groß werden; zukünftig ZIP mit Manifest, Größenlimit und Prüfsummen bevorzugen.
- Externe Rezeptseiten sind unzuverlässig; JSON-LD-Erkennung kann je nach HTML, Redirects und Bot-Schutz scheitern.
- Aktueller Kamera-Intent ist nur Vorschau: für volle Auflösung später FileProvider + EXTRA_OUTPUT und sauberes Lifecycle-Handling ergänzen.
- Release-Build und End-to-End-Tests sind nach Änderungen weiterhin explizit zu prüfen.

## Lebensmittelsuche (v0.16.2)
Die Methode `searchScreen()` gruppiert Textsuche, Barcode-Funktionen, KI-Küchenhelfer und Suchergebnisse in eigenständigen Cards. Barcode-Scan und manuelle Eingabe führen weiterhin zu `scanBarcode()` und `barcodeManualDialog()`; KI-Aktionen rufen `aiCompose("meal")` beziehungsweise `aiCompose("food")` auf. Suchergebnisse werden über den unveränderten `TextWatcher` und die lokale Katalogfilterung erzeugt. Beim UI-Test die Skalierung der Systemschrift und Dark Mode berücksichtigen.

## Kochbuch-Organisation (v0.16.4)
`hiddenStandardRecipes` enthält nur ausgeblendete IDs aus `recipes.json`; das Bundle wird nicht gelöscht. `recipeCategoryOverrides` speichert Kategorien für Standardrezepte, während eigene/AI-Rezepte `cookbookCategory` direkt im Rezeptobjekt halten. Beide zusätzlichen Prefs-Keys gehören zum JSON-Backup; fehlende Keys in Alt-Backups bedeuten keine ausgeblendeten Rezepte und keine Überschreibungen. Die Mahlzeitengruppe (`group`) bleibt für die Buchung unabhängig von der Kochbuch-Kategorie erhalten.

## Löschgeste für persönliche Kochbuchrezepte (v0.16.5)
Nur Rezepte mit IDs `OWN*` und `AIRECIPE*` dürfen über `attachSwipeDelete` und `confirmDeleteOwnRecipe` aus `savedAiRecipes` gelöscht werden; Standardrezepte nutzen weiter `hiddenStandardRecipes`. Nach Bestätigung wird die Liste neu geladen. Bestehende Tagebucheinträge bleiben unangetastet. Im Kochbuch muss die Wischgeste auf verschiedenen Android-Geräten und bei verschachtelten Buttons getestet werden.

## Gewichtsdiagramm (v0.16.6)
`FitRocketWeightChart` rendert offline. Horizontal werden Messpunkte nach tatsächlichem Datum positioniert, nicht nach Listeneintrag-Index. Die vertikale Skala schließt das Zielgewicht ein und berücksichtigt Sicherheitsabstand. Hell/Dunkel nutzen explizite kontrastreiche Farben. Die Kurve verbindet tatsächliche Messwerte ohne Interpolation; bei nur einer Messung wird nur ein Punkt dargestellt. Achsenbeschriftungen, Zielstrich und der jüngste Messpunkt sind gesondert lesbar. Bestehende Daten bleiben unverändert. Bei visuellen Tests auf kleinen Displays und mit großer Systemschrift prüfen.

## Tageszeit einer Buchung nachträglich ändern (v0.16.7)
`mealRow()` bietet die Aktion „Tageszeit ändern“. `changeMealGroup()` schreibt ausschließlich `group` des vorhandenen JSON-Eintrags aus `meals` und speichert anschließend die Liste über `persist`. Datum und Punkte werden nicht geändert. Die Tagebuchgruppen rendern nach `refreshMealContext()` neu. Dies gilt für manuelle, Katalog- und KI-Mahlzeiten.

## Rezeptzutaten und Portionen (v0.16.8)
Beim Speichern von KI-Rezepten zuerst `FitRocketAiRules.matchCatalog` (ID und Name), dann `existingByName` mit exakt normalisiertem Namen und schließlich nur bei keinem Treffer `newFood` verwenden. Im selben Rezept neu erzeugte Lebensmittel gehören sofort zur Lookup-Liste. Keine unscharfen Ähnlichkeitstreffer zwischen Sorten. `FitRocketRecipe.pointsPerServing` und `FitRocketAiRules.pointsPerServing` teilen Zutatenmengen durch `servings`, addieren Nährwerte je Portion und runden erst das Gesamtergebnis. Bestehende historische Duplikate werden bei dieser Änderung nicht automatisch gelöscht.

## Refactoring und Audit-Korrekturen (v0.16.9)
- **ZeroPoints**: Nur `status=basic` ergibt unabhängig von der Menge 0. Alle `nutrition`-Lebensmittel werden aus den Nährwerten der tatsächlichen Menge mit `FitRocketMath.foodPointsPrecise` gerundet auf Zehntelpunkte berechnet.
- **Rezept-Pipeline**: `FitRocketRecipe.pointsPerServingPrecise` aggregiert alle Zutaten inklusive Portionsdivision, `FitRocketAiRules.pointsPerServingPrecise` macht dies bereits in der KI-Vorschau. Eine explizite `nutritionOverride` ist eine **Rezept-Eigenschaft**, nicht die Änderung eines ZeroPoints-Katalogprodukts.
- **Eigene Rezepte**: Freitext-Zeilen im Format `250 g Tomaten` oder `Tomaten 250 g` werden exakt auf eine bestehende ID abgebildet. Unbekannte Zutaten erfordern einen Katalogeintrag oder eine explizite manuelle Bewertung; automatische 0-Punkte-Annahme ist verboten.
- **Duplikate**: Neue Einträge gleichen normalisierte Namen exakt ab. Historische Dubletten werden im Suchergebnis zusammengeführt, aber nie automatisch im Speicher gelöscht, da Rezepte alte IDs referenzieren.
- **Schutz vor defekten Rezepten**: Das Entfernen eines referenzierten persönlichen Lebensmittels wird verweigert. Fehlerhafte Rezepte bleiben sichtbar mit einer Fehlermeldung.
- **Medien**: JSON-Rezepte speichern `imageFile` als sicheren Dateinamen; die Datei liegt privat in `files/recipe_photos`. Beim Backup exportieren die Rezeptdaten zusätzlich temporär Base64 `imageData`; beim Import wird daraus erneut eine private Datei. Alte `imageData`-Datensätze werden lazily migriert.
- **Bewegung**: Workouts bevorzugen den einmal gespeicherten `points`-Wert. `stepPointHistory` speichert Tages-Snapshots einschließlich Export/Import; Health Connect berechnet sie nach Synchronisierung neu und bereinigt sie beim Trennen.
- **Grenzen**: Unbekannte historische Daten und Differenzen zwischen Produkt-Namen und Sorten werden nicht per fuzzy matching zusammengelegt. Kamera-Intent liefert weiterhin ein Vorschaubild; volle Kameraauflösung bleibt ein eigenständiges UX-Feature.

## Favoritennotizen (v0.16.10)
Favoriten werden als Objekte im SharedPreferences-JSON-Array `favoriteMeals` gespeichert. Das optionale Feld `note` enthält eine persönliche, mehrzeilige Freitextnotiz von maximal 600 Zeichen. `MainActivity.saveFavorite()` ermöglicht die Eingabe bei Neuanlage, `editFavoriteNote()` bearbeitet den gespeicherten Favoriten anhand der stabilen `favoriteId` (Fallback für alte Einträge ohne ID). Die Favoritenansicht zeigt die Notiz; bei der Wiederverwendung bleibt sie sichtbar. Die Notiz beeinflusst keinerlei Mengen, `FitRocketFavoriteMath`-Berechnungen oder ZeroPoints-Regeln.

**Backup:** Das vorhandene Gesamt-Backup exportiert und importiert bereits die komplette `favoriteMeals`-Liste, einschließlich `note`. Dafür ist keine Schema-Migration notwendig; fehlende `note`-Felder sind weiterhin gültig. Prüfe bei späteren Änderungen, dass der Favoriten-JSON-Roundtrip sämtliche unbekannten optionalen Felder bewahrt.

## Spontanes Lebensmittel (v0.16.11)
Der Tagebuch-Schnellzugriff ruft `MainActivity.quickMealDialog()` auf. `FitRocketQuickMeal.create` validiert Namen, Punkte je Portion und Portionszahl und speichert im bestehenden `meals`-Array. `points` enthält die aus `pointsPerPortion * portions` gerundeten Gesamtpunkte, daneben die optionalen Metadaten `pointsPerPortion` und `portions`. Es wird **kein** Lebensmittel in `foods` oder `aiFoods` erzeugt oder aktualisiert. Echte ZeroPoints im Katalog bleiben unverändert. Die Buchung wird auf das im Tagebuch gewählte Datum und die ausgewählte Tageszeit geschrieben und ist in alten Backup-Formaten als normaler Mahlzeiteintrag kompatibel.

## Rückwirkende Tagebuchbuchungen (v0.16.12)
`FitRocketDiary.bookingDate` löst den optionalen Mahlzeitengruppen-Kontext auf, sonst gilt `diaryDate`. `MainActivity.mealBookingDate()` ist die gemeinsame Datumsauswahl für `addMeal` (Katalog, Barcode, Offline-Text, manuell, KI, Rezepte), Favoriten und spontane Mahlzeiten. Hauptreiter behalten das gewählte Datum; die explizite Heute-Aktion setzt es zurück. Beim Rückweg ins Tagebuch wird alter Gruppen-Kontext gelöscht, nach erfolgreicher Buchung zuvor dessen Datum übernommen. Bundle-State sichert Datum und Buchungsgruppe bei Activity-Neuerstellung.

`FitRocketDiary.editPoints` verändert ausschließlich den gebuchten Eintrag und dessen manuelle Qualitätsmarkierung; bei spontanen Mahlzeiten wird auch `pointsPerPortion` an den korrigierten Gesamtwert angepasst. Katalogeinträge bleiben unverändert, `status=basic` erzwingt 0. Die vorhandene Persistenz aktualisiert Widgets; Tages- und Wochenkonten werden weiterhin aus den Mahlzeiten berechnet. JSON-Schlüssel und Backup-Schema bleiben kompatibel, unbekannte Felder werden bewahrt. Keine Migration.

## Mahlzeiten verschieben (v0.16.13)
`moveMealDialog` ersetzt die reine Tageszeit-Auswahl durch einen gemeinsamen Dialog für Datum und Tageszeit. Der Kalender lässt Tage bis heute zu. Die Auswahl bleibt lokal bis zum Bestätigen; Abbrechen verändert keine Daten. `FitRocketDiary.move` validiert Datum und Gruppe vor der Mutation und ändert ausschließlich `date` und `group` am vorhandenen Mahlzeitobjekt. Danach persistiert die Activity die bestehende Liste, aktualisiert Widgets und öffnet den Zieltag. Tages- und Wochenkonten werden wie bisher aus den Einträgen abgeleitet. Keine neue Buchung, keine Schemaänderung oder Migration. Tests prüfen Objektidentität/Felder, JSON-Roundtrip, beide Tage/Wochen, gleiches Datum, ZeroPoints und ungültige Eingaben ohne Mutation.


## Intervallfasten und optionale Tagesüberträge (v0.17.0)
`FitRocketFasting` enthält die Android-unabhängige Fastenlogik. `FitRocketFastingUi` rendert die Tagebuchkarte und eine eigene scrollbare Unterseite mit der bestehenden Palette (`FitRocketTheme`), Cards und Planringen. `MainActivity.fastingScreen` nutzt weiterhin `shell`; `Intervallfasten` gehört zum Tagebuch-Tab. Zugang auch über Profil → Meine Ziele. Der Schnellzugriff zeigt das laufende Fasten nur im heutigen Tagebuch; historische Mahlzeiten bleiben davon unabhängig.

SharedPreferences-String `fasting` enthält ein JSON-Objekt:
- `planHours`: 12/14/16/17/18/20, Standard 16.
- optional `active`: `start`, `goal` als Unix-Millisekunden sowie `planHours`.
- `history`: neueste abgeschlossene Einträge zuerst, maximal 100; zusätzlich zu den aktiven Feldern jeweils `end`. Die UI zeigt die letzten sieben Einträge.

Start und Ziel liegen maximal 24 Stunden auseinander. Ein neuer Start liegt bei der aktuellen Gerätezeit; bei Zeitkorrekturen darf er nicht in der Zukunft liegen. Ein Ziel darf bereits verstrichen sein. Nach Zielerreichung läuft die Anzeige bis zum bewussten Beenden weiter; auch vorzeitiges Beenden wird protokolliert. Abbrechen verwirft ausschließlich das aktive Fasten. Planwechsel beim laufenden Fasten erfordert Bestätigung und setzt das Ziel neu relativ zum bestehenden Start. Änderungen arbeiten auf validierten Kopien und bewahren unbekannte optionale JSON-Felder.

Der Timer leitet die Dauer aus absoluten Zeitpunkten ab und übersteht Prozessende, Neustart, Mitternacht und Sommerzeitwechsel. Der Handler aktualisiert nur sichtbare Ansichten im Vordergrund und wird bei Navigation/Pause/Destroy entfernt. Kein Hintergrunddienst, keine Benachrichtigungen und keine automatische Wiederholung. Gerätezeitänderungen beeinflussen die Dauer; vor dem Start liegende Gerätezeiten werden angezeigt und negative Dauern auf null begrenzt. Der Timer misst keine physiologischen Phasen und verändert weder Punkte noch Mahlzeiten.

SharedPreferences-Boolean `rolloverEnabled` (Standard `true`) steuert die vierpunktbegrenzten Tagesüberträge über den neuen Parameter von `FitRocketPointLedger.weekRollovers`. Die bestehende Signatur bleibt kompatibel und entspricht `true`. Die Einstellung gilt bei jeder Berechnung für die gesamte aktuelle Woche, ohne tägliche Gutschriften zu persistieren. Wochenstart, Tagesbudget, Überziehungen und Bewegungsgutschriften bleiben unverändert. Aktivitätskonto und FAQ zeigen die gewählte Regel.

**Backup:** Schema 7 bleibt wegen ausschließlich optionaler Zusatzfelder erhalten. Export schreibt `fasting` als Objekt und `rolloverEnabled` als Boolean. `FitRocketBackupCheck` validiert beide vor dem Importdialog; die Vorschau nennt Verlauf, laufendes Fasten und Übernahme-Einstellung. Import stellt beides mit dem übrigen Preference-Editor wieder her. Fehlende Felder in alten Sicherungen bedeuten leeres Fasten mit Standardplan 16:8 und aktivierte Punkteübernahme; vorhandene Fastendaten werden entsprechend dem ersetzenden Import zurückgesetzt. Keine Bestandsmigration. Alte App-Versionen ignorieren die neuen Felder; ein erneuter Export durch alte Versionen bewahrt sie nicht.


## Pixel-Pet und Fastenziel-Alarme (v0.18.0)
`FitRocketPet`, `FitRocketPetUi` und `FitRocketPetView` bilden das lokale Minispiel im sechsten Reiter. Fiktives Futter wird aus abgeschlossenen Tagesrestpunkten abgeleitet und durch einen monotonen Datumscursor einmalig gutgeschrieben. Die realen Punktekonten bleiben unverändert. Sechs generierte PNG-Atlanten/Kulissen bilden alle Figuren und Gegenstände ab. `FitRocketPetMotion` steuert ab v0.18.1 die pausierbare Vordergrunduhr und Lauf-/Fress-/Spiel-/Streichelsequenzen ohne Spielwährungsänderungen. `FitRocketPetScene` rendert Bitmap-Frames mit festen Bewegungsgrenzen; `FitRocketPetRig` liefert pro Wachstumsstufe/Pose Befestigungspunkte für mitbewegten Kopfschmuck. Die View bleibt bei Pflege und Ausstattung erhalten. `FitRocketFastingReminder` nutzt einen einzelnen ersetzbaren Alarm, `FitRocketFastingAlarmRules` verhindert veraltete oder doppelte Zustellungen. Neue optionale Schema-7-Backupfelder sind `pet` und `fastingReminderEnabled`; das aktive Fasten kann `notifiedGoal` enthalten. Keine Bestandsmigration. Datenmodell, Berechtigungen, Grafikaufteilung und Prüfszenarien stehen in [PET_AND_FASTING_REMINDERS.md](PET_AND_FASTING_REMINDERS.md).

## Fastenzeiten korrigieren (v0.18.2)
`FitRocketFasting.start(state,start,now)` erlaubt einen gewählten vergangenen Beginn. `moveStart` erhält die bestehende Dauer `goal-start` (auch ein individuell angepasstes Ziel) und verschiebt das Ziel um denselben absoluten Zeitraum. Eine tatsächliche Zeitänderung entfernt den bisherigen `notifiedGoal`-Marker; `FitRocketFastingUi.save` ersetzt Alarm und Zielbenachrichtigung. `finish(state,end,now)` speichert die gewählte tatsächliche Endzeit; `editEnd` ändert ausschließlich `history[index].end` in einer validierten Kopie. Beide erlauben über das Ziel hinausgehende Dauer, aber kein Ende vor dem Beginn oder in der Zukunft. Historienkorrekturen erhalten das aktive Fasten samt Alarm und Benachrichtigung.

`FitRocketFastingUi` bietet Startauswahl (Ab jetzt/Früher begonnen), einen gemeinsamen scrollbaren Datum-/Uhrzeitdialog mit Vorschau und Inline-Fehlern, zeitverschiebenden Starteditor und Endkorrekturen im Verlauf. Alle bis zu 100 gespeicherten Einträge sind über „Alle Fastenzeiten anzeigen“ erreichbar. Ein Dialog prüft vor der Mutation, ob sich sein aktiver/abgeschlossener Eintrag geändert hat. Nach einem Neuaufbau der Detailseite wird die aktuelle Ansicht aktualisiert. Keine neuen JSON-Keys, kein neues Backup-Schema, keine Migration. Weitere Abläufe und Grenzen: [FASTING_TIMES.md](FASTING_TIMES.md).

## ZeroPoints-Naturprodukte und Altprodukte (v0.18.3)
`FitRocketZeroPoints` enthält die explizite Vollnamen-Zuordnung für Cocktail-/Cherry-/Kirschtomaten und körnigen Frischkäse bis 0,5 % Gesamtfett. `apply` erzeugt eine Kopie und setzt bei eindeutiger Zuordnung `status=basic`, `points=0` und `estimatedPoints100=0`; ID, Barcode, Nährwerte und unbekannte Felder bleiben erhalten. `MainActivity.loadAiFoods/loadScannedFoods` wenden diese Klassifikation beim Laden an, ohne lokale Arrays umzuschreiben oder IDs zu entfernen. `foodDialog` prüft auch unmittelbar ausgewählte Produkte. `FitRocketAiRules.existingByName` bevorzugt die beiden kanonischen neuen Katalog-IDs für die ausdrücklich zugelassenen Synonyme; der strenge ID+Name-Abgleich gegen gefälschte KI-Zuordnungen bleibt bestehen.

Ledger, Rezept-/KI-Berechnung, Favoriten und Tagebuchkorrektur respektieren dieselbe Ausnahme. Ein explizites Rezept-Override bleibt lokal. `FitRocketProductLookup.Product` erhält den optionalen Gesamtfettwert, übernimmt `fat_100g` nach `nutrition.fat_g` und berechnet/erzeugt konsistent ZeroPoints. Der bisherige Konstruktor bleibt kompatibel. Gesamtfett kann im Produkteditor ergänzt werden; fehlende Werte werden nicht aus gesättigten Fettsäuren geschätzt.

Keine Schemaerhöhung und keine Bestandsmigration. Das optionale Nährwertfeld bleibt im bestehenden JSON-Backup erhalten. Historische Mahlzeiten behalten ihren gespeicherten Wert bis zur ausdrücklichen Aktion „Punkte ändern“; bei einem identifizierten ZeroPoints-Lebensmittel korrigiert diese Aktion auf 0 und bewahrt Datum, Menge und sonstige Metadaten. Nicht eindeutig zuordenbare Produkte werden weiter nach Nährwerten bewertet.

## Gemini-Serverausfälle und begrenzte Wiederholung (v0.18.4)
`FitRocketGeminiApi` baut die Anfrage einmalig für das ausgewählte Modell. Der neue Android-unabhängige `FitRocketGeminiTransport` sendet bei HTTP 500/502/503/504 höchstens dreimal denselben Body an denselben Modellendpunkt. Zwischen den Versuchen liegen 2 bzw. 4 Sekunden plus 0–750 ms Zufallsanteil. `Retry-After` wird als Sekunden oder HTTP-Datum beachtet; fordert Google mehr als 15 Sekunden Wartezeit oder reicht das verbleibende Zeitbudget nicht, wird kein weiterer Versuch gestartet. Das Gesamtbudget beträgt 120 Sekunden und wird vor neuen Versuchen sowie für Verbindungs-/Lesetimeouts berücksichtigt. Eine bereits blockierende Übertragung wird dadurch nicht aktiv unterbrochen. Verbindungen werden vor dem Warten und bei allen Ausgängen geschlossen; Weiterleitungen werden nicht verfolgt.

Keine automatischen Wiederholungen bei 400/401/403/404/429, anderen nicht freigegebenen Statuscodes, Socket-/Netzwerkfehlern oder einer ungültigen erfolgreichen Modellantwort. Insbesondere darf eine unklare Übertragungsunterbrechung nicht automatisch eine möglicherweise bereits verarbeitete Generierung erneut absenden. Keine Modell-/Anbieterwechsel, keine neuen Hintergrundjobs und keine Persistenzfelder.

`FitRocketAiService.Callback` hat kompatible Default-Hooks `isCancelled`/`onRetry`. Die Activity setzt einen thread-sicheren Abbruchmarker beim Schließen des Ladedialogs und zeigt die Wiederholung an. Gemini prüft diesen Marker vor Anfragen, zwischen Warteabschnitten, beim Lesen und vor UI-Callbacks. Ein Abbruch verhindert weitere Versuche und späte Anzeigen; ein bereits beim Anbieter laufender Aufruf kann bis zum nächsten Socket-/Leserücklauf fortbestehen. HTTP-Fehler zeigen ausschließlich feste Meldungen, das freigegebene Modell und die Anzahl Versuche. Rohe Fehlerantworten, Schlüssel und Prompts werden nicht protokolliert oder in Diagnosedaten gespeichert.

HTTP 503 ist laut Google eine zeitweilige Nichtverfügbarkeit/Überlastung; aus dem Status allein lassen sich weder die konkrete Kapazitätsursache noch die Ausfallhäufigkeit eines Nutzerprojekts feststellen. Offline-Tests ersetzen keine Live-Messung mit dem betroffenen Projekt. Quellen und Prüfszenarien: [GEMINI_AVAILABILITY.md](GEMINI_AVAILABILITY.md).


## Groq und optionale Gemini-Reserve (v0.18.5)
`FitRocketGroqApi` bindet den festen HTTPS-Chat-Completions-Endpunkt mit Bearer-Authentifizierung und strengem JSON-Schema an. Das GPT-OSS-Modell wird auf 20B/120B begrenzt. `FitRocketAiTransport` ersetzt den bisherigen Gemini-Transport und erhält dessen Tests und Grenzen; nur Groq verwendet den Authorization-Header. `FitRocketAiFallback` startet genau einmal Groq nach einer expliziten Gemini-HTTP-Serverfehlermeldung. `onUnavailable` ist von normalen Fehlern getrennt; die UI informiert beim Wechsel. Neue lokale Konfiguration: `aiProvider=groq`, `groqModel`, `geminiGroqFallback=false`. Neue Schlüssel-Slots `groq_cipher`/`groq_iv` im bestehenden privaten Keystore-Preferencebereich; bisherige Slots bleiben erhalten. Verbindungsdaten und automatische Reservefreigabe werden nicht ins JSON-Backup übernommen. Keine Migration. Details: [GROQ.md](GROQ.md).

## Galaktik Dark (v0.19.0)

`FitRocketGalaxy` bündelt native Darstellungsbausteine. `FitRocketTheme.GALACTIC` ergänzt die klassischen Paletten; einmalige optische Migration mit lokal gespeichertem vorherigem Theme. `MainActivity` verzweigt auf native Galaktik-Layouts und verwendet die bisherigen Domain-/Speicherpfade. `galaxyMotion` ist ein streng geprüfter optionaler Boolean in Backup-Schema 7 (fehlend = true). Lebensmittel-/Rezeptformular und KI-Entwurf werden bei Activity-Neustart temporär wiederhergestellt. Details, Bildquellen, Navigation und Backup-Tag: [GALAKTIK_DARK.md](GALAKTIK_DARK.md).

## Galaktik-Verfeinerung und Gemüse (v0.19.1)

Native Spalten/Zeilen steuern Abstände und inhaltsabhängige Höhen; Rezeptkarten reservieren einheitliche Bild-/Textbereiche und lesen Fotos mit geprüftem Fallback. Pet-Anker unterscheiden alle Laufbilder/Stimmungen und bleiben unabhängig vom Spielstand. `FitRocketVegetables` erweitert ausschließlich die strenge Vollnamen-Zuordnung in `FitRocketZeroPoints` auf bekannte Gemüsevarianten. Keine Änderung der Formel, Katalog-JSONs, historischen Mahlzeiten oder Backup-Schemaversion. [Details](GALAKTIK_REFINEMENT.md).

## Angepasste Pet-Sprite-Sheets und Wochenblase (v0.19.2)

`FitRocketPetScene` wählt für Hundeohren, Raketen-Kappe und Sternenkrone jeweils eigene vollständige Raster-Outfits für alle Stufen, Stimmungen und Aktionsphasen. Die PNG-Frame-Grenzen liegen im Bundle `pet_outfits.json`; Kopfschmuck wird nicht mehr separat montiert. `FitRocketWeekBubble` stellt im Galaktik-Garten das bestehende echte Wochenkonto dar und pausiert seine Animation beim Verlassen der Seite. Die ZeroPoints-Suche zeigt alle verfügbaren Treffer und eine vertikale Scrollleiste; nur die allgemeine Vorschau bleibt begrenzt. Kein neues Persistenzfeld oder Backup-Schema. [Details](PET_OUTFITS_AND_WEEK_BUBBLE.md).

## Tagebuch-Schnellzugriff (v0.19.3)

`MainActivity.galaxyHistory` fügt die bestehende Schaltfläche „Etwas Leckeres eintragen“ direkt nach der Seitenbegrüßung und vor dem Pet-Garten ein. Der vorhandene `searchScreen`-Pfad und das gewählte Tagebuchdatum bleiben erhalten; keine neuen Speicherfelder. Die klassische Darstellung bleibt unverändert.

## Challenges und Medaillen (v0.20.0)

`FitRocketChallenges` validiert und berechnet drei freiwillige Challenge-Zeiträume und 27 Erfolge ohne Android-Abhängigkeit. `FitRocketChallengeStore` liest die vorhandenen Daten und schreibt ausschließlich SharedPreferences `challenges`. `FitRocketChallengeUi` und `FitRocketMedalView` rendern native Seiten und drei neue Raster-Atlanten mit Frame-Grenzen aus `medal_frames.json`. Einstieg über Fortschritt, Profil und Tagebuch-Schnellzugriffe; Unterseiten gehören zu Fortschritt, die sechs Hauptreiter bleiben bestehen. Die Seiten behalten den gemeinsamen Shell-Header und verwenden einen eigenen Inhaltscontainer für lokale Neuberechnungen.

Backup-Schema 8 enthält die Sammlung und laufende Challenges. Import alter Formate liefert einen leeren Challenge-Zustand; neue Daten werden vor jeder Ersetzung streng geprüft. Keine Ernährungspunkt-, Pet- oder Fastenmutation. [Datenvertrag und alle Bedingungen](CHALLENGES.md).

### No-Sugar-Hinweise (v0.20.1)

`FitRocketNoSugarGuard` prüft lokal Zutatenlisten und verschachtelte Rezept-/KI-Zutaten, ersatzweise Namen; Nährwert-Zuckergramm sind kein Signal. Begrenzte Textlänge, Tiefe und Knotenanzahl schützen vor unbeschränkten Importdaten. `prepare` erstellt nur für neu gebuchte Mahlzeiten während eines aktiven No-Sugar-Durchlaufs einen Hinweis. `decide` arbeitet auf Kopien: Ignorieren ändert keine Checks; Bestätigen setzt zunächst den betroffenen Tag auf false, wertet anschließend aus und beendet nur diesen Durchlauf. So wird kein neuer Orden aus dem gerade widersprochenen Tag vergeben; vorhandene Orden bleiben dauerhaft.

`MainActivity.afterMealAdded` läuft nach dem Anhängen aller Rezept-/KI-Metadaten. Alle drei Einfügepfade (addMeal, Schnellbuchung, Favorit) übergeben die konkrete neue Mahlzeit. Hinweis und Challenge werden in einem SharedPreferences-Commit gespeichert; die bestehende JSONObject-Identität für Tagebuchaktionen bleibt erhalten. OnResume zeigt passende offene Hinweise erneut; onDestroy schließt nur das Fenster. Optionaler UUID-`instanceId` je Durchlauf schützt vor alten Dialogen nach Neustart. Optionales `noSugarReview` je Mahlzeit und Kennungen bleiben in Backup-Schema 8; Validierung vor Import. Keine Netzwerk-/KI-Anfrage für die Prüfung, Punktformeln und ZeroPoints unverändert. [Details](CHALLENGES.md).

### Geheimansichten (v0.20.2)

`FitRocketMysteryArt` rendert einen einzigen neutralen Fragezeichen-Platzhalter ohne Medaillen-/Stufenparameter. `FitRocketMedalView` lädt und zeichnet echte Atlas-Ausschnitte ausschließlich bei `unlocked=true`; gesperrte Motive werden weder entsättigt noch als Silhouette verwendet. `FitRocketChallengeUi` maskiert Archiv-/Detailtexte und Accessibility, prüft beim Öffnen eines Detaildialogs den aktuellen gespeicherten Freischaltstand und maskiert auch Challenge-Karten/Begrüßung. `FitRocketPetView.StageIcon` verlangt explizit den Entdeckungsstatus; für gesperrte Stufen wird keine Pet-Szene angelegt und kein Stufenname gesetzt. `FitRocketPetUi` zeigt nur `i <= stage` offen. Der KI-Assistent verwendet den aus validiertem Pet-Zustand abgeleiteten aktuellen Stand statt eines festen späteren Stadiums. Keine Modell-, Speicher- oder Backup-Änderung; bestehende Offline-Atlanten bleiben erhalten.

### Vollständige Favoriten im Galaktik-Suchfilter (v0.20.3)

`MainActivity.galaxySearchScreen` verzweigt für `galaxyFoodFilter=2` vor der Katalogsuche direkt auf `favoriteItems()` / SharedPreferences `favoriteMeals`. Die frühere foodId-Schnittmenge und Namens-Deduplizierung sind für Favoriten entfernt; die 8/70-Grenze bleibt ausschließlich bei der allgemeinen Katalogsuche. Gespeicherte Einträge behalten Reihenfolge und Identität, auch bei gleicher foodId, fehlendem Katalogprodukt, KI- oder Rezeptmahlzeiten. `favoriteCard` wird als kompakte buchbare Karte und als Verwaltungskarte mit bestehenden Aktionen verwendet; `bookFavoriteDialog` erhält das konkrete Favoritenobjekt. `favoriteReference` fängt nur ungültige optionale Alt-Mengen ab und leitet zur bisherigen ausdrücklichen Referenzabfrage weiter. Formeln bleiben in `FitRocketFavoriteMath` / `FitRocketPointLedger`.

Favoritenfilter und Verwaltung aktivieren die Scrollleiste der bestehenden äußeren ScrollView, ohne verschachtelten Scroller. Filter zählt Treffer/Gesamtzahl; Namen, Notizen und Mahlzeitengruppen werden durchsucht. Query und gewählter Filter nutzen die vorhandene Bundle-Wiederherstellung. Keine neuen Preference-/JSON-Felder und keine Migration; Backup-Schema 8 bleibt gültig. [Details](FAVORITES.md).

### Packungswerte und gekochtes Gewicht (v0.20.4)

`FitRocketPreparation.cookedChoices` liefert ausschließlich geprüfte Kopien vorhandener Referenzen CALC010/011 (Weizen-/Vollkornnudeln gekocht) und CALC012/013 (Basmati-/Jasminreis gekocht) für erfasste einfache Barcode-Produkte. Namensregeln steuern nur ein ausdrückliches Vergleichsangebot, keine automatische Punkte-/Nährwertzuordnung. Mehrdeutige Sorten verlangen eine Referenzwahl. Gefüllte/vermischte/zubereitete Gerichte und nicht vorhandene Varianten werden nicht durch einen ähnlichen Eintrag ersetzt.

`FitRocketPreparationUi` hält die zwei neuen Formular-Spinner samt Erklärung; `MainActivity.nutritionDialog` berechnet erst nach einer gültigen Auswahl mit `FitRocketPointLedger.food(effectiveFood,grams)`. Die eingegebenen Gramm werden nicht umgerechnet. Bei gekochter Bibliothekswahl stehen foodId/baseName/referencePoints für die gekochte Referenz; der Original-Scan bleibt unverändert. Klassische Form nutzt jetzt ebenfalls eine ScrollView. Neue Spinner werden in `galaxyFields` von den alten Positionsschlüsseln ausgenommen und separat gesichert/wiederhergestellt; ältere Formular-Bundles behalten ihre Bedeutung und verlangen die neue Auswahl.

Optionale Metadaten `preparationBasis` (package/cooked_catalog), `preparationSourceId`, `preparationSourceName`, `preparationBarcode` dokumentieren die ursprüngliche Quelle. Die originale `ingredientsText` bleibt an neuen Einträgen erhalten, damit No Sugar nicht durch die generische Referenz umgangen wird. `FitRocketPreparation.copy` gibt diese Daten in Favoriten und erneute Buchungen weiter; sie steuern keine Punktberechnung. JSON-Backup erhält optionale Felder im bestehenden Format 8. Keine Migration oder rückwirkende Neubewertung. [Verhalten und Grenzen](COOKED_WEIGHT.md).

### Rechnungen in Zahlenfeldern (v0.20.5)

`FitRocketExpression` wertet begrenzte Grundrechenarten mit DECIMAL128 aus, ohne Codeausführung. `MainActivity.num`, UI-Integer-Lesestellen und Galaktik-Steppers verwenden dieselbe Logik; Pet-Futter übernimmt das Decimal-Ergebnis in die vorhandene exakte Zehntelprüfung. `FitRocketNumberField` erlaubt Operatoren über die Tastatur. EAN/UPC bleibt numerisch; Textfelder, Parser für externe Daten und gespeicherte numerische Preferences bleiben getrennt.

Ausdrücke bleiben nur im Formular/Bundle; gespeichert werden bestehende numerische Felder. Keine Migration oder Schemaänderung (Backup 8). Alle bisherigen Fachgrenzen, ZeroPoints und Punkteformeln bleiben maßgeblich. [Verhalten und Grenzen](NUMBER_EXPRESSIONS.md).
