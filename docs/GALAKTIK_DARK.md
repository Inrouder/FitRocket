# Galaktik Dark – Umsetzung und Rückweg

Stand 01.12.2026, Version 0.19.0 / Code 54. [Ausgewählte Vorlage](design/galaktik-dark-reference.png) · [Native Ansichten](design/galaktik-dark-native.png).

## Oberfläche

Die zwölf Ansichten der Bildvorlage sind native Android-Views. Texte, Mengen, Lebensmittel, Zeitangaben, Diagramme und Pet-Zustand stammen aus den vorhandenen Datenmodellen. Die Bildtafel enthält Beispieldaten, keine verbindlichen Punktwerte; etwa die Banane bleibt gemäß Katalog ZeroPoints. Zusätzliche vorhandene Funktionen sind über Optionen, Unterseiten oder die klassische Darstellung erreichbar. Schriftvergrößerung und Bildschirmbreite dürfen Layout und Scrollhöhe verändern; die Bildvorlage ist kein geräteunabhängiger Pixelvergleich.

| Ansicht | Umsetzung / erhaltener Datenpfad |
| --- | --- |
| Tagebuch | Mondgarten mit tatsächlichem Pet, Restpunkteorbit, Datum, Wasser, Fasten und fünf Mahlzeitengruppen; Buchungen/Ändern/Löschen/Favoriten unverändert |
| Suche | Suche, ZeroPoints-/Favoritenfilter, Scanner, Codeeingabe und weitere bisherige Erfassungswege |
| Lebensmittel | Eigene native Detailseite mit Menge/Portionsmodus, Vorschau, Mahlzeit, Presets und Mengensteuerung; ursprünglicher Buchungscode |
| Kochbuch/Rezept | Rasterkarten und eigene Fotos, Kategorie-/Bearbeitungs-/Importoptionen; Zutaten und Zubereitung als umschaltbare Ansichten; ursprüngliche Portionsberechnung |
| KI | Aufgabe, Entwurf, Anbieterwahl und verdeckte Schlüsselanzeige; erweiterte Modelle, Einrichtung und Reserve weiterhin erreichbar; kein zusätzlicher automatischer Request |
| Fortschritt/Bewegung | Echte Gewichts-/Aktivitätsdaten, Trainingsart/Dauer mit bisheriger Intensitäts-, Schritt- und Speicherbestätigung; Detailkonto und Health Connect bleiben erreichbar |
| Fasten | Orbit und aktuelle Zeiten; Startwahl, rückwirkender Start, Beginn-/Zieländerung, tatsächliches Ende, Verlaufskorrektur, Planwechsel und Android-Erinnerungsfreigaben |
| Pet | Bestehende Rasteranimationen und Kopf-Slots, Astronautenhelm, kompakte Aktionen, Entwicklungs- und Ausstattungsansichten; unveränderte Spielwirtschaft |
| Profil/Sicherung | Übernahme, Erinnerungen, Design, Animationen, alle Einstellungen und unveränderter SAF-Backup-Dialog mit Foto-/Rezept-/Favoriten-/Pet-/Fastendaten |

## Trennung von Darstellung und Daten

`FitRocketGalaxy` enthält Farben, Vektor-Icons, abgerundete Flächen, Bildatlas-Ausschnitte, native Orbitringe, Wassertropfen und Druckanimationen. `FitRocketTheme` entscheidet über Galaktik bzw. klassische Paletten und Nunito. `MainActivity` verwendet Galaktik-Seiten bedingt und verwendet dieselben Buchungs-/Provider-/Backup-Methoden. `FitRocketFastingUi`, `FitRocketPetUi`, `FitRocketPetScene` und `FitRocketWeightChart` zeichnen mit derselben Auswahl.

`FitRocketMath`, `FitRocketPointLedger`, `FitRocketAiRules`, `FitRocketRecipe` und die Lebensmittel-/Rezeptkataloge werden durch dieses Design nicht verändert. Das Tagebuch zeigt den Pet-Zustand ohne Adoption, Fütterung oder Ernte. Futterernte findet weiterhin nur im bestehenden Pet-Ablauf statt. Nutzereigene Rezeptfotos gehen vor den mitgelieferten Serviervorschlägen.

Beim ersten Start setzt `installGalactic` ausschließlich `appearance=galactic`, `appearanceBeforeGalactic` und `galacticDesignV1Applied=true`. Die Umstellung läuft einmal; eine anschließend bewusst gewählte klassische Darstellung bleibt erhalten. Mahlzeiten, Gewichte, Aktivität, Katalog, Schlüssel und Pet werden dabei nicht verändert. Die neue Animationsoption `galaxyMotion` ist standardmäßig true, wird als optionaler Boolean in Schema 7 exportiert und vor dem Import streng geprüft. Alte Backups ohne Feld bleiben gültig. Migrationsflag und vorherige lokale Darstellung bleiben gerätelokal.

Temporäre Lebensmittel-/Rezeptformulare und der KI-Entwurf werden im Activity-Bundle wiederhergestellt, nicht als Tagebuchbuchungen gespeichert. Ein Spinner-Ereignis beim ersten Layout darf eine wiederhergestellte Menge nicht mit der Standardportion überschreiben. Die Minutenauswahl ist ein Entwurf; gespeichert wird weiterhin erst nach Trainingsprüfung und Bestätigung.

## Bewegung und Bedienbarkeit

Button-Druckanimationen, gestaffeltes Einblenden der Wassertropfen und die vorhandenen Pet-Sequenzen verwenden native Android-Animationen. `galaxyMotion=false` oder deaktivierte Android-Animatoren stoppen dekorative Bewegung in Galaktik. Die Pet-Uhr pausiert außerhalb des Vordergrunds. Klassische Animationseinstellungen bleiben unverändert. Navigation wird bei wenig Platz oder großer Schrift auf mehrere Zeilen verteilt; Formulare sind scrollbar. Die festen Bedienelemente und der Punkteorbit vergrößern sich mit der Systemschrift.

## Sicherung vor der Änderung

Basis: Commit `08059f7524fbdd8877fc84bbafd0a1f4f23fcd0c` (v0.18.5, Code 53).

- Remote-Tag `backup-pre-galaktik-dark-2026-12-01` und Branch `backup/pre-galaktik-dark-2026-12-01` zeigen auf diese Basis.
- Arbeitsumgebung: `/workspace/backups/fitrocket-pre-galaktik-2026-12-01/` enthält Quellcode-Tarball, vollständiges Git-Bundle, alte signierte APK und `SHA256SUMS`. Das Bundle wurde mit `git bundle verify` geprüft.
- Alte öffentliche APK: Release v0.18.5. Zertifikat SHA-256 `f3179d3ae528fd2a3a23b3ba4eb18615167070015fe75f9173ab0e90d583233f`.
- Sicherung betrifft den Projektstand und die APK. Es wurde kein Zugriff auf persönliche Daten des Telefons behauptet. Dafür bleibt der bestehende lokale JSON-Export zuständig.

Für einen visuellen Rückweg genügt **Profil → Design / Thema → Vorheriges Design**. Für eine Quellcodewiederherstellung einen separaten Checkout des Backup-Tags verwenden. Ein reguläres Android-Downgrade von Code 54 auf 53 kann scheitern; deshalb keine Deinstallation als normalen Designwechsel empfehlen.

## Bilder und Lizenzen

- Sternenhimmel, Mondgarten, Sicherungsbanner und zwei 2×3-Serviervorschlagsatlanten: für diese Umsetzung mit dem Bildgenerator erzeugte PNG-Rastergrafiken. Keine eingebrannten UI-Texte; interaktive Inhalte bleiben echte Android-Elemente. Die vorhandenen Pet-Atlanten werden weiterverwendet.
- Lebensmittelbilder sind Illustrationen/Serviervorschläge, keine Produktverpackungs- oder Nährwertnachweise. Nicht zuordenbare Rezepte erhalten ihre bestehende Symbolgrafik; eigene Fotos werden beibehalten.
- 37 native `VectorDrawable`-Icons nach Lucide (ISC, [Lizenz](licenses/Lucide-LICENSE.txt)); Ringe und Helm als native Canvas-Vektoren.
- Nunito aus dem Google-Fonts-Projekt, statische Instanzen Gewicht 500/800 aus der offiziellen variablen Schrift (deren Standardachse 200 für UI zu dünn wäre). Android-Familie ordnet Regular/Bold korrekt zu. [SIL-OFL-Lizenz](licenses/Nunito-OFL.txt).

## Prüfungen und Grenzen

`FitRocketGalacticUiTest` rendert die zwölf nativen Ansichten und prüft Datenstabilität, einmalige Designumstellung, Wiederherstellung, echte ZeroPoints-/Rezeptbuchungen, Provider-/Übernahmeauswahl, Bewegungsbestätigung, alle Wasserziele und Backup-Export/Import mit wiederhergestelltem Foto und unveränderten Schlüsseln. API 26/28/35, schmales Display und Schriftfaktor 2 werden abgedeckt. Drei weitere Kontaktbögen zeigen alle fünf Pet-Stufen mit Öhrchen/Mütze/Krone in Ruhe, Laufen, Fressen, Spielen und Streicheln. Die klassischen Android-Flusstests markieren die Designmigration als bereits abgeschlossen, damit ihre ausdrücklich gewählten klassischen Dialoge weiter geprüft werden.

Zusätzlich gesamte bestehende Testsuite, Katalog-/KI-Schema-Prüfung, Debug-Build, Android Lint und CI. Die Lint-Prüfung wurde um korrekte Konstanten und die bestehenden API-34-Grenzen von `HealthSync` bereinigt (`ChecksSdkIntAtLeast`/`RequiresApi`, keine unterdrückten Prüfungen und kein geänderter Synchronisationsablauf); der API-26-Test prüft die sichere Ablehnung von Health Connect. Release erst als veröffentlicht bezeichnen, nachdem öffentliche APK, Version und bestehendes Signaturzertifikat geprüft wurden. Kontaktbögen sind reproduzierbare Robolectric-Native-Graphics-Renderings, keine Fotos eines Telefons. Physisches Update/Hersteller-Energiesparen, echter Scanner, Galerie/Kamera, Health-Connect-Systemdialoge und reale KI-Dienste bleiben praktische Geräte-/Livetests.

Lokaler Prüfstand vor Freigabe: **250 Tests, 0 Fehler, 0 übersprungen**, Debug-APK gebaut, Android Lint **0 Fehler / 177 Warnungen** (u. a. vorhandene harte UI-Texte und ungenutzte Ressourcen). Die CI führt Lint zusätzlich zu den bisherigen Tests aus und stellt Bericht und native Vorschaubilder im Testartefakt bereit. Katalog- und KI-Schema-Prüfung erfolgreich; die maßgeblichen Domainklassen und JSON-Kataloge sind bytegleich zum Backup-Stand.
