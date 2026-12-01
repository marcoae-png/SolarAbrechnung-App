# Solar Widget (Android)

Zeigt Batteriestand, Reichweite und Ladestatus als Widget auf dem Startbildschirm.
Die Daten kommen vom Widget-Link deines Workers (`…/widget?t=…`).

## APK bauen (ohne Android Studio)
1. Alle Dateien dieses Ordners in ein neues GitHub-Repository hochladen
   (inklusive `.github/workflows/build.yml`).
2. Im Repository: Actions → "Build APK" → "Run workflow".
3. Nach ca. 3–6 Minuten: Lauf öffnen → unten bei "Artifacts" `SolarWidget-APK` herunterladen (ZIP, darin `app-debug.apk`).
4. APK auf dem Handy öffnen und installieren (Installation aus unbekannten Quellen erlauben).
5. App "Solar Widget" öffnen, Widget-Link einfügen, speichern, Widget hinzufügen.
