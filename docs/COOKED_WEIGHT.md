# Nudeln/Reis: Packungswerte oder gekocht gewogen – v0.20.4

100 g trockene und 100 g gekochte Nudeln sind verschiedene Bezugsgrößen. Beim Kochen kommt unterschiedlich viel Wasser hinzu; aus dem Barcode allein lässt sich kein verlässlicher Umrechnungsfaktor bestimmen. FitRocket verwendet deshalb die gewählte Quelle ausdrücklich statt gescannte Punkte pauschal zu halbieren oder auf vier festzusetzen.

## Ablauf

Bei erkannten einfachen gescannten Nudeln und passenden Reisvarianten zeigt die Mengenansicht **„Wie hast du gewogen?“**. Auch bereits lokal gespeicherte Scanprodukte erhalten diese Auswahl, sofern ihr Name zur Regel passt.

- **Packungswerte:** Nährwerte des gescannten Produkts bleiben maßgeblich. Gewogen wird der Zustand, auf den sich das Etikett bezieht – bei typischer Trockenware das Trockengewicht.
- **Gekocht gewogen:** Eine passende bestehende gekochte Bibliotheksreferenz auswählen und das gekochte Gewicht eingeben. Bei mehreren möglichen Sorten ist auch die Referenz ausdrücklich zu wählen. Dies ist ein allgemeiner Schätzwert ohne Soße/weitere Zusätze, keine aus dem Barcode berechnete exakte Herstelleranalyse. Die Referenz und Punkte je 100 g werden angezeigt.

Ohne gültige Auswahl wird keine Mahlzeit gespeichert. Menge und Mahlzeitengruppe bleiben beim Wechsel erhalten; die Grammzahl wird nicht automatisch umgerechnet. Beispiel mit vorhandenen Bibliotheksdaten: CALC011 (Vollkornnudeln gekocht) ergibt 3,0 P für 100 g und 4,4 P für 150 g; CALC010 (Weizennudeln gekocht) ergibt 3,8 P für 100 g. Nährwerte werden für die tatsächliche Menge skaliert und erst danach gerundet; ein bereits gerundeter 100-g-Punktwert wird nicht einfach multipliziert.

Die Namensregeln bieten bekannte einfache Nudelsorten und Basmati-/Jasminreis an. Sie ersetzen keine gefüllten Nudeln, Soßen, Fertiggerichte oder unbekannten Sorten. Vollkorn-/Natur-/Wildreis wird mangels entsprechender vorhandener Referenz nicht pauschal auf weißen Reis abgebildet. Für andere Produkte gilt weiterhin die normale Etikettprüfung/Erfassung. Die Bibliothek und gescannten Produktdaten werden durch die Wahl nicht verändert.

## Erhaltung bestehender Daten

Neue Buchungen tragen optional `preparationBasis`, `preparationSourceId`, `preparationSourceName`, `preparationBarcode`. foodId/baseName der gekochten Buchung beziehen sich auf die ausdrücklich gewählte Bibliotheksreferenz. Die ursprüngliche Zutatenliste (`ingredientsText`) bleibt beim Essen und dessen Favoriten erhalten, damit No Sugar weiterhin Zuckerhinweise aus dem tatsächlichen Produkt prüfen kann. Herkunftsmetadaten berechnen selbst keine Punkte.

Backup-Schema bleibt **8**: optionale Felder werden zusammen mit allen bisherigen Daten erhalten; Alt-Einträge ohne diese Angaben bleiben gültig. Keine Datenmigration. Schon gespeicherte Mahlzeiten werden nicht automatisch umgeschrieben, weil der tatsächliche Wiegezustand unbekannt ist. Bestehende Einträge lassen sich weiterhin im Tagebuch über die vorhandene ausdrückliche Punktekorrektur bearbeiten. Zutatenlisten bleiben Hinweise, kein Nachweis vollständiger Herstellerdaten.

## Prüfung und Grenzen

Acht Logik- und neun native UI-Tests prüfen die Zuordnung als ausdrückliches Angebot, echte Buchungen, einmalige Rundung, Pflichtauswahl, Referenzwahl, Wechsel, klassische Scrollansicht, große Schrift, Rotation, alte Formular-Bundles, Favoriten, No Sugar und JSON. Der vollständige Backup-Roundtrip enthält zusätzlich Herkunft und Zutaten eines gekochten Eintrags/Favoriten samt Fotos, Pet und Fasten. Paketwerte des Testartikels (350 kcal usw.) sind synthetische Testdaten; die verlinkte EDEKA-Seite war nicht abrufbar. Ein passender Name beweist keine identische Rezeptur. Kein Live-Barcode-/KI-Aufruf oder physischer Gerätetest.

Lokale Validierung: vollständiger Lauf mit 339 bestandenen Tests, anschließend nach der letzten Scroll-/Sichtbarkeitsanpassung alle 17 Vorbereitungstests erneut bestanden. Debug-APK und Lint erfolgreich; 0 Fehler/0 Fatal, 192 Warnungen. Native Vorschauen für gekocht, Packungswerte, klassische Ansicht und große Schrift wurden erzeugt und geprüft. Die finale vollständige CI-Prüfung erfolgt am PR-Commit.
