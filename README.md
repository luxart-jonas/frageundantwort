# Frage

Antippen, Frage sprechen, die Antwort wird vorgelesen.

Live: https://luxart-jonas.github.io/frageundantwort/

## So geht's (für Angehörige)

**Gedrückt halten** – Frage sprechen – **loslassen**. Dann kommt die Antwort.
**Oder:** einmal tippen – Frage sprechen – nochmal tippen.
**Während der Antwort tippen** = Stopp.
**Bluetooth-Knopf:** 1x drücken – Frage sprechen – nochmal drücken. Während der Antwort drücken = Stopp.
(Die App zeigt unten klein an, welche Taste der Knopf sendet.)
**Zum Lesen:** „Bitte Text anzeigen“ oder „Zeig mir den Text“ sagen – die letzte Antwort erscheint groß auf dem Bildschirm. Wischen = scrollen, tippen = schließen.
**Kürzer?** Danach einfach fragen: „Sag das kürzer."

Weiß = bereit. Grün = hört zu. Orange = Antwort.

## Technik

- Aufnahme: eigene Mikrofon-Aufnahme im Browser (kein Android-Piepton), Spracherkennung über DeepSeek (`/v1/tools/asr`, via `frage-proxy`).
- Vorlesen: Chrome auf Android (Stimme aus den Android-Einstellungen „Text-in-Sprache").
- Antworten: DeepSeek (`deepseek-flash`) mit eingebauter Internetsuche; dazu Wetter von Open-Meteo und Meldungen der Tagesschau.
- Kein Schlüssel im Browser: Die App spricht mit der Supabase-Funktion `frage-proxy`, die den DeepSeek-Schlüssel geheim hält (Secret `DEEPSEEK_API_KEY`) und Modell, Internetsuche und Grenzen fest vorgibt. Niemand muss etwas einrichten.
- Verstecktes Menü (Stimme): 5x schnell unten links in die Ecke tippen.
