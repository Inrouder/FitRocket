# Galaktik-Verfeinerung v0.19.1

Ausgangspunkt ist die veröffentlichte Version v0.19.0 (`4e76d305043697383ff547147a7ddde579f10c10`). Die Fotos des Nutzers zeigen zu dicht stehende Aktionen, unterschiedliche Kartenhöhen und verrutschenden Kopfschmuck. Der bestehende Git-Tag und die alte signierte APK bleiben erhalten.

[Aktuelle native Ansichten](design/galaktik-dark-native.png) · [Pet in allen Laufphasen](design/galaktik-dark-pet-walk.png)

## Layout und Licht

`FitRocketGalaxy.Column` und `Row` setzen tatsächliche Außenabstände, berücksichtigen vorhandene Ränder und lassen native Eingaben/Schaltflächen mindestens 52 dp hoch sowie mit ihrem Inhalt wachsen. Horizontale Aktionen gleichen ihre Höhen über das native LinearLayout aus. Das verhindert feste, für mehrzeilige Schrift zu kleine Flächen. Seiten, Formulare und Karten verwenden diese Bausteine nur im Galaktik-Theme; klassisches Hell/Dunkel bleibt verfügbar. Kinder bleiben auf ihre Grenzen beschnitten, damit eigene Canvas-Ansichten wie das Gewichtsdiagramm keine benachbarten Felder übermalen. Seitliche Polster halten die dezenten Schatten innerhalb der Scrollfläche.

Rezeptkarten reservieren zwei Titelzeilen, zwei Metadatenzeilen und dieselbe Bildhöhe. Der vollständige Titel bleibt als Zugänglichkeitsbeschreibung und in den Details erhalten. Bei schmalen Displays oder größerer Schrift wird auf eine Spalte gewechselt. Ein nicht dekodierbares eigenes Foto wird beim Anzeigen durch ein Motiv oder Symbol ersetzt; Originalfelder und Dateien werden nicht gelöscht. Erfolgreich geladene eigene Bilder haben weiter Vorrang und dieselben runden Ecken.

Die nativen Oberflächen erhalten sanfte Verläufe, eine helle Kante und geringe Elevation; ab API 28 mit dezent gefärbtem Schatten. Der Punkte-/Fastenorbit zeichnet einen schwachen mehrstufigen Schein. Keine neuen Netzwerkbilder oder neuen Animationsschleifen.

## Gemüsezuordnung

Der Fehler entsteht, wenn ein KI-Zutatenname vom Katalognamen abweicht: z. B. „Brokkoli“ statt „Broccoli“, „Karotte“ statt „Karotten“ oder „rote Paprika“ statt „Paprika“. Der bisherige exakte Namensvergleich konnte dann neue Nährwertprodukte erzeugen und deren Gemüsekalorien in Punkte umrechnen.

`FitRocketVegetables` ordnet ausdrücklich aufgeführte **Vollnamen** bekannten bestehenden ZeroPoints-IDs zu. Entfernt werden ausschließlich begrenzte harmlose Qualifikatoren wie Bio/frisch/roh/TK/gekocht/gegart/gedämpft oder „ohne Zusätze/Fett/Öl“. Es gibt keine freie Teilwortsuche. „Brokkoli mit Käse“, „Paprika in Öl“, „Paprikapulver“, „Karottenkuchen“ und unbekannte Mischgerichte bleiben eigenständig. Unbekannte bzw. ungeprüfte Lebensmittel werden nicht automatisch null.

Die Zuordnung ergänzt `FitRocketZeroPoints` und wird deshalb von der vorhandenen KI-Vorschau, Namensauflösung, Produkterstellung, geladenen persönlichen Lebensmitteln, dem Ledger und Rezepten verwendet. Der strenge ID-/Name-Schutz gegen gefälschte Katalogzuordnungen bleibt erhalten. Ein explizites `catalogOptOut` bzw. `nutritionOverride` für geänderte Verarbeitung bleibt eine lokale Rezeptentscheidung und ändert keinen Katalogeintrag. Die Grundformel und die gebündelten JSON-Kataloge bleiben unverändert.

## Zubehör

`FitRocketPetRig` enthält eigene Kopfanker für alle vier Laufbilder und alle fünf Stimmungen sowie neu kalibrierte Aktionsposen. Sie beziehen sich auf die tatsächlich sichtbaren, alpha-beschnittenen Sprite-Grenzen. `FitRocketPetScene` verwendet denselben Frame bei Figur, Kopfschmuck, Helm und Futterziel; die gemeinsame Bewegungsbegrenzung berücksichtigt nun alle Anker. Krone/Mütze sind proportionaler und sitzen höher; die Helmoberkante nimmt den Kopfschmuck auf. PNG-Figuren und Gegenstände bleiben unverändert. Kein Eingriff in Spielstände oder die Spielwirtschaft.

## Daten und Prüfung

Keine Schemaerhöhung oder Bestandsmigration. Alte persönliche Gemüseprodukte werden wie bisher beim Laden als Kopie klassifiziert, ihre IDs, Nährwerte und Zusatzfelder bleiben erhalten. Historische Mahlzeiten behalten ihre gespeicherten Punkte; Korrektur erfolgt ausdrücklich über den bestehenden Bearbeitungsweg. Bestehende Rezept- und Foto-Backups bleiben gültig. API-Schlüssel werden nicht exportiert und nicht an zusätzliche Dienste gesendet.

Neue Tests prüfen Gemüse-Aliasse bei 100 g/10 kg und in Rezepten, unbekannte/zusammengesetzte Produkte, Öl, explizite Overrides und unveränderte Metadaten. Native Layouttests prüfen identische Kartenhöhen, lange Namen, unlesbare Fotos, Außenabstände und einheitliche Aktionshöhen. Kontaktbögen `galactic-refined-walk-*.png` zeigen sämtliche Laufphasen, beide Richtungen und fünf Stufen für alle drei Kopfschmuckarten; die bisherigen Ruhe-/Fress-/Spiel-/Streichelbögen bleiben bestehen. Die Bilder sind Robolectric-Native-Graphics-Renderings, kein physischer Gerätetest. Reale Provider-Antworten werden ohne Nutzer-Schlüssel nicht live getestet.
