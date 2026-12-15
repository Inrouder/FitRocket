# Rechnen in Zahlenfeldern – v0.20.5

Mengen- und Zahlenfelder akzeptieren direkt Rechnungen: `200 : 4` ergibt **50**. Die Mengen-Vorschau verwendet das Ergebnis; bei „Menge in g“ sind dies 50 g, bei „Portionen“ bleibt es eine Portionszahl. Eingabeart und Bezugsgröße werden durch eine Rechnung nicht gewechselt.

Unterstützt: `+`, `-`/`−`, `*`/`×`/`x`/`X`, `/`/`:`/`÷`, Klammern, Vorzeichen, Dezimalkomma oder Dezimalpunkt. Punkt-vor-Strich gilt, gleichrangige Operationen werden von links nach rechts ausgeführt. Leerzeichen sind möglich, aber keine Tausendertrennzeichen oder Einheiten im Zahlenfeld. Beispiel `2,5 × (3 + 1)` = 10. Bereits generierte wissenschaftliche Zahlenangaben wie `5E-3` bleiben lesbar.

## Oberfläche und Geltung

Die gemeinsame Zahlenfeld-Konfiguration verwendet eine Texttastatur ohne Wortvorschläge, damit Operatoren tatsächlich eingegeben/eingefügt werden können. Ein Tipp-Hinweis und kurze Hinweise in Lebensmittel-Formularen erklären die Eingabe. Beim Schreiben wird der Ausdruck nicht ersetzt; der Cursor bleibt erhalten. Galaktik-Formularwiederherstellung behält den Ausdruck. Schritt-Tasten werten zuerst aus und zeigen anschließend die veränderte Zahl.

Gilt für bestehende Mengen-, Nährwert-, manuelle Punkte-, Portions-, Gewichts-, Ziel-/Einstellungs-, Trainings- und Pet-Futterfelder. Die EAN/UPC-Eingabe bleibt numerisch und wird nicht ausgewertet. Freitexte, API-Schlüssel, Datums-/Uhrzeit-Picker und Rezept-Zutatenzeilen werden nicht als Zahlenrechnungen interpretiert.

Die bisherigen Fachregeln gelten weiterhin: Gramm müssen positiv und im erlaubten Bereich sein, Alter/Schritte/andere Integer-Felder benötigen ganze Ergebnisse, Pet-Futter höchstens eine Nachkommastelle. Diese Änderung macht bisher ganzzahlige Rezept-Portionsfelder nicht zu Bruch-Portionsfeldern. Unterstützte bestehende Bruch-Portionsfelder (z. B. spontane Mahlzeit) behalten diese Möglichkeit.

## Implementierung und Daten

`FitRocketExpression` ist ein eigener, Android-unabhängiger Parser mit höchstens 256 Zeichen und 32 Verschachtelungsebenen. Dezimalarithmetik nutzt DECIMAL128 (34 signifikante Stellen); Divisionen können gerundet werden, z. B. bei Dritteln. `number` übergibt das Ergebnis als Double an die unveränderten Fachrechnungen, `integer` verlangt ein exaktes Integer-Ergebnis, Pet verwendet weiterhin exakte Zehntel. Wissenschaftliche Literale sind auf Exponenten bis Betrag 308 begrenzt. Nicht darstellbare Ergebnisse, Über-/Unterläufe, unbekannte Zeichen, leere/unvollständige Ausdrücke und Division durch null lösen Fehler aus. Kein eval, Script-Interpreter oder externer Dienst.

`FitRocketNumberField.enable` stellt nur die Eingabe ein. `MainActivity.num`, die bisherigen Integer-Lesestellen und Galaktik-Schritt-Tasten nutzen den Parser; Pet-Futter ebenso. Formeln für Ernährung und Wochenpunkte, Katalog, Bezugsgrößen und Berechtigungen bleiben unverändert.

Persistiert werden nur die bisherigen numerischen Ergebnisse und vorhandenen Metadaten; der Ausdruck ist ausschließlich Formularentwurf. Keine neuen JSON-/Preference-Schlüssel, Backup-Schema bleibt **8**, keine Migration oder rückwirkende Änderung.

## Validierung

Zehn Logiktests prüfen Operatoren, Reihenfolge, Klammern/Vorzeichen, Komma/Punkt/Leerzeichen, Plain-/Exponentialzahlen, exakte Dezimal-Zehntel, unzulässige Eingaben, null/Über-/Unterläufe, Integer und Ressourcenlimits. Elf native Android-Flusstests prüfen echte 50-g-Buchung und Punkte, gekochte Barcode-Referenz, ungültige Eingaben ohne Buchung, Rotation und Schritt-Tasten, klassische Tastatur/Einfügen API 26, ZeroPoints 10 kg, Favoriten, Profil-Integer, EAN-Tastatur, spontane Bruchportion und Pet-Futter ohne reale Punkteänderung. Die vollständige bestehende Suite einschließlich Foto-/Pet-/Fasten-/No-Sugar-Backup-Roundtrip läuft zusätzlich.

Die lokale Cloud-Shell war nicht verfügbar; tatsächliche Testergebnisse werden über GitHub CI geprüft und im PR dokumentiert. Kein physischer Gerätetest oder Live-KI-/Barcode-Aufruf. CI druckt XML-Test-/Lint-Summen, prüft Release-Signatur gegen die vorhandene Identität und vergleicht den öffentlichen Download mit der signierten CI-APK samt latest-Metadaten.
