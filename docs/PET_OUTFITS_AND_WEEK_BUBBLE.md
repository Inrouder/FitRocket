# Pet-Outfits, Wochenblase und vollständige ZeroPoints-Liste – v0.19.2

Ausgangspunkt: v0.19.1 (`50832488e6d9b762f081c0f398f9f612ab99f6d7`). Git-Tag und signierte APK dieser vorherigen Version bleiben als Rückgriff erhalten.

[Native App-Ansichten](design/galaktik-dark-native.png) · [Angezogene Laufbilder in beiden Richtungen](design/galaktik-dark-pet-walk.png)

## Bereits angezogene Pixel-Figuren

Für **Hundeohren, Raketen-Kappe und Sternenkrone** gibt es jeweils drei eigene transparente PNG-Sprite-Sheets: Ruhe/Stimmungen (25 Bilder), Laufen (20 Bilder) und Fressen/Spielen/Streicheln (30 Bilder). Das sind **75 vollständig angezogene Figuren je Accessoire**, verteilt auf alle fünf Entwicklungsstufen. Kopfschmuck und Glashelm sind Bestandteil jedes Rasterbilds und werden gemeinsam mit dem Körper gespiegelt, bewegt und geneigt. Es gibt keine nachträglich über den Kopf gelegten Accessoire-Grafiken mehr. Die Ausrüstung verwendet auch im klassischen Theme dieselben neuen Raster-Outfits.

`pet_outfits.json` beschreibt die vollständigen sichtbaren Rechtecke jedes Bilds in Zeilenreihenfolge, jeweils fünf Entwicklungsstufen pro Zeile. Die letzten zwei Werte eines Rechtecks sind die Originalmaße der zugehörigen PNG; der Renderer skaliert auf seine Dekodiergröße. Explizite Bildgrenzen bewahren den ganzen Schwanz, Helm und die Ohren auch bei breiten Spielposen. Nach Bildänderungen müssen diese Metadaten neu geprüft werden. Der Katalog der Spielgegenstände bleibt unverändert; die kleinen Gegenstands-Icons dienen weiterhin der Auswahl. Die Figur ohne Kopfschmuck verwendet ihre bisherigen Bilder und im Galaktik-Theme den bisherigen transparenten Vektorhelm. Kopfanker dienen nur noch Futter-/Streicheleffekten und diesem Helm, nicht zum Anziehen von Accessoires.

Ausrüstungs-IDs, freigeschaltete Gegenstände, Sterne, Futter, Entwicklung, Stimmungen und die vorhandenen Interaktionen bleiben erhalten. Fiktives Pet-Futter verändert weiterhin keine echten Tages- oder Wochenpunkte.

## Wochenpunkte und Suche

Im Pet-Garten des Galaktik-Tagebuchs steht eine separate, sanft schwebende Wochenblase. Sie liest `availableWeek()` und damit Startbudget, tatsächlich erlaubte abgeschlossene Tagesüberträge, Aktivitätsanteil und Wochenverbrauch. Antippen öffnet die bestehende Bewegungs-/Wochenkonto-Seite. Der Tagespunkteorbit bleibt gesondert sichtbar. Bei großer Schrift wachsen Garten und Blase; Vordergrund-/Fenster-Lifecycle, die Einstellung für Animationen und deaktivierte Android-Animationen stoppen das Schweben.

In der Galaktik-Suche bleibt der kleine Barcode-Scanner direkt neben der Suche. Die doppelte große Scanner-Karte entfällt; manuelle Produktnummer und weitere Erfassungswege bleiben verfügbar. **ZeroPoints** listet alle im aktuellen Lebensmittelbestand verfügbaren, nach Namen zusammengeführten ZeroPoints-Produkte ohne die bisherige Begrenzung auf 8 beziehungsweise 70 Ergebnisse. Eine sichtbare vertikale Scrollleiste und die Trefferzahl machen den Umfang erkennbar. Textsuche, persönliche Lebensmittel, Buchungsdatum/-gruppe und die bisherige Buchungsansicht bleiben erhalten. „Alle“ und „Favoriten“ behalten ihre bestehende Vorschau-Begrenzung.

Keine Änderung am Lebensmittel-/Rezeptkatalog, Punktformeln, historischen Einträgen, Backup-Schema oder gespeicherten Schlüsseln. Keine Datenmigration. Die neuen Sprite-Metadaten gehören zum App-Bundle, nicht zum persönlichen Backup.

## Prüfung

Zusätzliche native Tests prüfen vollständige Raster-Frames und Metadaten, alle 225 angezogenen Figuren, sämtliche Laufphasen in beiden Richtungen, die vollständige ZeroPoints-Liste einschließlich letztem Produkt, Textfilter, genau einen Scanner, reale Wochenpunkte, große Schrift sowie Pause/Navigation/Animationseinstellung. Die bestehende Suite prüft weiterhin unter anderem ZeroPoints bei 100 g und 10 kg, Rezepte/Overrides, Backup mit Fotos, Pet-Spielstand, Fasten und sechs Hauptreiter. Kontaktbögen und Seitenansichten entstehen als native Android-Renderings unter `app/build/outputs/pet-previews/` und im CI-Artefakt. Kein physischer Gerätetest oder Live-KI-Aufruf.

Lokal geprüft: **261 Tests bestanden**, 0 Fehler/übersprungene Tests; Debug-APK gebaut und Android Lint ohne Fehler (184 Warnungen). Nach abschließender Ergänzung des Rotationsfalls: **22 native Galaktik-UI-Tests bestanden**. Die öffentliche signierte APK wird zusätzlich nach dem CI-Release auf Paket, Versionscode, Signaturidentität, Sprite-Assets und Update-Erkennung geprüft.
