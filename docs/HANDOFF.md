# Topf Secret – Handoff

Stand: 2026-11-26

## Repository und Branch-Regeln
- Repository: https://github.com/firetvstick2k2-afk/Topf_Secret
- Sichtbarkeit: Public
- Hauptbranch: `main` (nicht direkt bearbeiten)
- Entwicklungsbranch: `development`
- Alle Entwicklungsänderungen ausschließlich auf `development`.
- Vor jeder Dateiänderung aktuellen Inhalt und Blob-SHA aus GitHub abrufen.
- Handoff und Projektdokumentation bei relevanten Änderungen aktuell halten.

## Aktueller Stand
- Android-Projektgrundgerüst mit Kotlin, Jetpack Compose und API-26-Mindestziel.
- Erste App-Struktur umgesetzt: Startseite im warmen Creme-/Kupfer-/Dunkelbraun-Design und Bottom-Navigation für Start, Rezepte, Kategorien und Favoriten.
- Die Startseite zeigt das Topf-Secret-Logo, Begrüßung, Markenbereich und Navigationseinstiege. Der Rezepte-Bereich ist mit der lokalen Datenbank verbunden. Die Kategorieansicht listet alle tatsächlich verwendeten Kategorien samt Rezeptanzahl und öffnet die jeweilige gefilterte Rezeptliste. Die Favoritenansicht zeigt alle als Favorit markierten Rezepte; ein Eintrag öffnet die zugehörige Rezeptdetailansicht.
- Navigation nutzt Compose-Zustand und benötigt noch keine zusätzliche Navigation-Bibliothek.
- Rezepteditor erweitert: Vorbereitungszeit und Kochzeit sowie kcal, Kohlenhydrate, Eiweiß und Fett je Portion können optional erfasst und in der Detailansicht angezeigt werden. Diese Felder sind keine Pflichtfelder; Nährwerte werden ausdrücklich als Richtwerte gekennzeichnet.
- Zutatenzeilen erkennen einfache Mengen-/Einheitenangaben am Zeilenanfang (z. B. `500 g Kartoffeln`, `2 EL Öl`) und speichern Menge und Zutatenname getrennt. Beim Bearbeiten werden beide Bestandteile wieder zusammengesetzt.
- Hell-/Dunkelmodus ist über ein Symbol oben rechts in der Kopfzeile umstellbar (Mond/Sonne). Daneben befindet sich ein Info-Button (ⓘ), der einen Dialog mit kleinem App-Logo, „Topf Secret by Andre Schlüter“ und der installierten App-Version öffnet. Die Versionsnummer wird zur Laufzeit aus den Paketinformationen gelesen. Die Modusauswahl wird lokal in den App-Einstellungen gespeichert und bleibt nach einem Neustart erhalten.
- Die Startseiten-Karte „Guten Appetit“ verwendet im Hell- und Dunkelmodus jeweils einen kontrastreichen dunklen Braunton mit heller Schrift; sie übernimmt nicht mehr versehentlich die dynamische Textfarbe als Hintergrund.
- Anzeigeproblem behoben: In der Überschrift der „Guten Appetit“-Karte wurde `\\n` als sichtbarer Text ausgegeben. Die Kotlin-Zeichenkette verwendet jetzt `\n`, sodass „Eure Küche.“ und „Eure Regeln.“ in zwei Zeilen dargestellt werden. Änderung auf `development` committed (`742f5d4`); neuer Release-Build und Gerätetest stehen noch aus.
- Info-Dialog: Die Autorenzeile ist jetzt bewusst zweizeilig (`Topf Secret by` / `Andre Schlüter`), damit der Vorname nicht am Ende der ersten Zeile steht. Änderung auf `development` committed (`d6beab6`); neuer Release-Build und Gerätetest stehen noch aus.
- Für diese Erweiterung war keine Room-Schemaänderung nötig; Datenbankversion 1 bleibt bestehen.
- Der Quellstand wurde auf Version 0.6.0 (`versionCode = 8`) angehoben. Build und Gerätetest für diese Erweiterung stehen noch aus.
- Room `2.8.3` ist eingebunden (Kotlin KAPT als Compiler-Anbindung). Die lokale Datenbank `topf_secret.db` wird bei Bedarf über `TopfSecretDatabase.getInstance(context)` erstellt.
- Datenmodell v1: `RecipeEntity` mit Titel, Beschreibung, Kategorie, Portionen, Zeiten, Bild-/Quellen-URI, Notizen, optionalen Nährwert-Schätzwerten pro Portion, Favoritenstatus und Zeitstempeln. Zutaten (`IngredientEntity`) und Zubereitungsschritte (`PreparationStepEntity`) sind normalisiert und per Fremdschlüssel mit Cascade Delete verknüpft.
- `RecipeDao` bietet Flow-Beobachtung aller Rezepte, einzelner Rezepte und Kategorien sowie transaktionales Speichern mit Ersetzen der Zutaten und Schritte. Der Rezepte-Bereich ist mit Room verbunden; Rezeptliste, Detailansicht und Eingabemaske unterstützen den ersten lokalen CRUD-Ablauf. Die Rezeptliste bietet eine Live-Suche über Rezeptname, Kategorie, Beschreibung und Zutatenname sowie einen Kategorienfilter. Kategorien werden aus den gespeicherten Rezepten abgeleitet; dafür war keine Room-Schemaänderung nötig. Migrationen über Datenbankversion 1 hinaus sind noch nicht umgesetzt.
- Pushes auf `development` lösen keinen Build mehr aus. Builds werden manuell über GitHub Actions → Android CI → Run workflow gestartet. Pull Requests gegen `development` lösen weiterhin automatisch einen Build aus.
- CI erstellt ein signiertes Release-APK und benennt es vor der Veröffentlichung nach der GitHub-Buildnummer, z. B. `topf_secret_#18.apk`.
- Manuelle Builds (`workflow_dispatch`) veröffentlichen die APK als direkt herunterladbares `.apk`-Asset in einem GitHub-Release mit Tag `build-<Run-Nummer>` (als Pre-Release markiert). Der Release-Titel enthält App-Version und Buildnummer (`Topf Secret v<Version> – Build #<Nummer>`); der Beschreibungstext nennt zusätzlich Version, Buildnummer und Commit-SHA. Dadurch lässt sich der installierte Stand eindeutig zuordnen. Pull-Request-Builds veröffentlichen keine Releases.
- Release-Bestand am 2026-11-26 geprüft: Es existieren zwei Releases (`build-21` und `build-29`), beide tragen aktuell denselben generischen Namen „Topf Secret Build“. Es handelt sich nicht um ein doppeltes Release, sondern um zwei unterschiedliche Builds. Die vorhandenen Release-Titel konnten über die hier verfügbare GitHub-Aktion nicht nachträglich geändert werden; neue manuelle Releases erhalten den eindeutigen Titel.
- Aktuelle App-Version im Quellstand: `versionCode = 8`, `versionName = 0.6.0`.
- Build 15 war erfolgreich. Build 16 scheiterte zunächst wegen eines falschen `KeyboardOptions`-Imports; der Import wurde auf `androidx.compose.foundation.text.KeyboardOptions` korrigiert.
- Der Nutzer bestätigte anschließend den erfolgreichen Build 17 und dass die Aktivierung den eingegebenen Key nach App-Neustart speichert.
- Workflow-Änderung: Release-APK wird mit der laufenden GitHub-Buildnummer benannt (`topf_secret_#<Run-Nummer>.apk`) und bei manuellem Start als direkter APK-Download in GitHub Releases veröffentlicht.
- Neues App-Symbol liegt unter `app/src/main/res/drawable-nodpi/topf_secret_app_icon.png`; `AndroidManifest.xml` verweist für `icon` und `roundIcon` auf `@drawable/topf_secret_app_icon`.
- Das vollständige Startlogo wurde als PNG unter `app/src/main/res/drawable-nodpi/topf_secret_logo.png` hochgeladen; der Kotlin-Ressourcenname bleibt `R.drawable.topf_secret_logo`.
- Die vorherige JPEG-Datei `topf_secret_logo.jpg` war unvollständig (APK enthielt 7.500 Bytes und der JPEG-Decoder meldete fehlende Bytes am Dateiende). Sie wurde aus `development` entfernt. Die frühere Annahme, die Dateiendung sei alleinige Ursache, war nicht korrekt.
- Build 9 (`b7f0a46`) und ein späterer Build stürzten beim Laden des Logos mit `NullPointerException: null cannot be cast to BitmapDrawable` in `painterResource` ab. Die PNG-Datei ist jetzt die aktive Ressource; erneuter Build und Gerätetest stehen noch aus.
- Zur Diagnose bleibt `TopfSecretApplication.kt` enthalten: Ein globaler Uncaught-Exception-Handler schreibt Absturzdetails (Zeitpunkt, App-/Android-Version, Gerätemodell, Thread und Stacktrace) als `.log`.
- Android 10+ speichert die Datei über MediaStore direkt im öffentlichen Ordner `/storage/emulated/0/Download`, ohne Speicherberechtigung. Android 8/9 nutzt den app-eigenen Download-Ordner.
- Für Updates wird ein fester Upload-Signaturschlüssel verwendet. Der Keystore gehört **nicht** ins öffentliche Repository.
- GitHub Actions benötigt vor dem ersten signierten Release diese Repository-Secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` (Wert: `topfsecret`) und `ANDROID_KEY_PASSWORD`. Der Nutzer muss sie unter Settings → Secrets and variables → Actions → New repository secret hinterlegen.
- Der gleiche Keystore muss für alle künftigen Versionen sicher aufbewahrt und wiederverwendet werden. Verlust des Schlüssels verhindert normale Updates dieser App-Installation.
- Nach Einrichtung der Secrets muss der Nutzer die bisherige, mit dem wechselnden Debug-Schlüssel installierte App einmal deinstallieren und die erste signierte Release-Version installieren. Ab dann sollten Updates mit derselben Signatur direkt über die vorhandene App möglich sein; App-Daten bleiben erhalten, sofern die App nicht deinstalliert wird.
- Gradle Wrapper ist noch nicht eingecheckt. CI verwendet vorerst Gradle 8.13 über `gradle/actions/setup-gradle@v4`.

## Admin-Freischaltung (Version 0.5.0)
- Beim Start erscheint vor dem Kochbuch eine lokale Freischaltseite.
- Ein gemeinsamer, dauerhaft gültiger Admin-Key ist für den Nutzer und seine Ehefrau vorgesehen: `KOCH-1312-2709-TOPF`.
- Die App vergleicht einen SHA-256-Prüfwert; der Klartext-Key ist nicht im Repository hinterlegt.
- Nach erfolgreicher Eingabe wird nur der Freischaltstatus in den privaten App-Einstellungen gespeichert. Der Key muss auf diesem Gerät danach nicht erneut eingegeben werden.
- Die Rezeptdatenbank wird durch Fehlversuche nicht verändert oder gelöscht.
- Die Freischaltung ist offline und gerätebezogen. Bei Neuinstallation muss der Key erneut eingegeben werden.
- Wichtige Einschränkung: Das Repository ist öffentlich. Eine lokale Schlüsselprüfung in einer öffentlich einsehbaren Android-App ist kein starker Kopierschutz und kann von technisch versierten Personen umgangen werden. Für eine spätere Verteilung an weitere Nutzer sind signierte, individuelle Lizenzen (und der separate Key Manager) vorgesehen.
- Der Admin-Key enthält die vom Nutzer gewünschten Zahlenfolgen 1312 und 2709. Er ist bewusst als gemeinsamer Familien-Key ausgelegt, nicht als sichere individuelle Lizenz.

## Vereinbarte Produktanforderungen
- Gemeinsames, PIN-freies Kochbuch für Nutzer und Ehefrau; keine privaten Rezeptbereiche.
- Die normale Android-Bildschirmsperre schützt den Gerätezugriff.
- Admin-Freischaltung bleibt davon unabhängig bestehen.
- Rezepte manuell erstellen, bearbeiten und speichern.
- Rezeptbilder aus Galerie, Kamera und Online-Bildersuche auswählen und anzeigen.
- Webseiten-Rezeptimport mit Vorschau und ausdrücklicher Übernahme.
- Nährwertberechnung, insbesondere kcal und Kohlenhydrate pro Portion und Portionsmenge.
- Vollständiger Rezept-Export/Import inklusive Bilder als Backup.
- Möglichst breite Android-Kompatibilität, vorläufig Android 8.0 / API 26.
- Öffentliches GitHub-Repository; private Daten und Zugangsdaten bleiben außerhalb des Repositories.

## Datenschutz- und Sicherheitsregeln
- Keine persönlichen PINs, Wiederherstellungscodes, privaten Profile oder biometrischen Zugangsdaten in Topf Secret.
- Keine echten Rezepte, privaten Fotos, Backups, Zugangsdaten, Keystores oder Cloud-Schlüssel committen.
- Die bestehende Admin-Aktivierung bleibt getrennt von der Rezeptverwaltung.
- Nährwerte als Schätzwerte kennzeichnen; keine medizinischen Therapieempfehlungen.
- Absturzprotokolle können technische Geräteinformationen enthalten; vor dem Teilen keine persönlichen Inhalte ergänzen.

## Nächste Schritte
1. Neue Online-Suchlogik auf dem Gerät testen: ausschließlich Wikimedia-Bitmap-Bilder (MIME image/*), Audio-/Video-Dateien ausschließen, mehrere deutsche/englische Suchvarianten nutzen und nur Titel mit Gerichte-/Speisenhinweisen anzeigen; besonders „Grünkohl“ und „Grünkohl Eintopf“ testen.
2. Bildgrößenoptimierung und Fehlerbehandlung für Galerie-, Kamera- und Onlinebilder ergänzen.
3. Gradle Wrapper aus vertrauenswürdiger Gradle-8.13-Installation ergänzen und CI darauf umstellen.
4. Version 0.6.0 in GitHub Actions bauen und auf dem Gerät testen: Hell-/Dunkelmodus, Rezeptzeiten, Nährwerte, Zutatenmengen sowie Anlegen/Bearbeiten/Löschen und Datenpersistenz.
5. Backup/Restore einschließlich aller Rezeptbilder und ihrer Quellenbelege umsetzen.
6. Danach Web-Rezeptimport und Zwei-Wege-Synchronisation planen.

## Aktueller Funktionsschritt
- PIN-/Biometrie-/Recovery-Code-/SQLCipher-Prototyp vollständig verworfen und aus dem App-Projekt entfernt. Die produktive Room-Datenbank blieb unverändert.
- CI führt keine Android-Emulator-Instrumentierung mehr aus; Release-Build und Unit-Tests laufen weiterhin.
- Rezeptbilder: Galerieauswahl über Android Document Picker; ausgewählte Bilddateien werden in `filesDir/recipe_images` kopiert, damit sie nicht von externen URI-Berechtigungen abhängen. Kameraaufnahme erfolgt über Android `TakePicture` und einen nicht exportierten `FileProvider`; auch Kamerabilder landen direkt im internen App-Speicher.
- Bildvorschau in Rezeptliste, Detailansicht und Editor; Bild ändern/entfernen. Alte intern verwaltete Bilddateien werden nach erfolgreichem Speichern ersetzt/entfernt; neu importierte Dateien werden beim Abbrechen des Editors bereinigt.
- Speicherung verwendet das bereits vorhandene Feld `RecipeEntity.imageUri`; Room-Schema bleibt Version 1. `AndroidManifest.xml` registriert den FileProvider und `res/xml/file_paths.xml` begrenzt den freigegebenen Pfad auf `recipe_images/`.
- Online-Gerichtebildersuche ergänzt: Suche nach Gerichtsnamen über die Wikimedia-Commons-Action-API, Treffer mit Vorschaubildern und Lizenz-/Urheberangaben; Auswahl lädt ein Vorschaubild in `filesDir/recipe_images` herunter. Ein begleitender `.source.txt`-Beleg speichert Commons-Dateiseite, Thumbnail-URL, Lizenz, Urheber und Attribution. Die Bildquelle wird beim Löschen/Ersetzen der verwalteten Bilddatei mit entfernt. Dafür ist die Android-Internetberechtigung erforderlich. Es werden keine Google-Bilderseiten gescrapt und kein API-Schlüssel benötigt.
- Online-Suche ist auf Gerichtefotos begrenzt; keine Rezept- oder Zutaten-Websuche. Ergebnisse ohne auslesbare Lizenzangabe werden ausgelassen. Vor der Übernahme werden Lizenz und Urheber im Treffer angezeigt.
- Suchlogik nach Grünkohl-Test verbessert (Commit `12c6c1e`, danach `0ce220f`): mehrere Suchvarianten pro Anfrage (u. a. „Gericht“, „gekocht“, „food“, „dish“; bei Grünkohl zusätzlich „Grünkohl mit Pinkel“, „Grünkohleintopf“, „Kale stew/soup“); Wikimedia-Treffer werden anhand `mediatype=BITMAP` und `mime=image/*` auf echte Bitmap-Bilder begrenzt. Audio-/Videoformate sowie offensichtliche Pflanzen-/Botanik-/Sound-Titel werden ausgeschlossen. Titel müssen außerdem einen Speisen-/Gerichtehinweis enthalten; passende Titel werden höher priorisiert. Build und Gerätetest dieser neuen Suchlogik stehen noch aus.
- Gerätetest des Nutzers bestätigt: Online-Suche, Galerie und Kamera funktionieren grundsätzlich. Beim Praxistest mit „Grünkohl“ und „Grünkohl Eintopf“ lieferte die Online-Suche jedoch überwiegend Gemüse-/Pflanzenmotive und Audio-Dateien statt zubereiteter Gerichte. Ursache im aktuellen Code: Wikimedia Commons `generator=search` sucht nur nach Dateititeln und die Implementierung filtert Dateityp/Lizenz, aber nicht semantisch nach fertigen Speisen. Nächster Schritt: Suchstrategie und Ergebnisfilter gezielt auf Food-/Dish-Fotos verbessern, Audio-Dateien und Pflanzenbilder zuverlässig ausschließen und Suchbegriffe bei Bedarf erweitern.
- Build 27 (`45770453918`) scheiterte an einer ungültigen Activity-Label-Referenz (`Unresolved label`). Der darauf folgende Build 28 (`45770905010`) zeigte, dass auch `this@MainActivity@onCreate` syntaktisch ungültig ist (`Unresolved label`, `Expecting ','`, `Unresolved reference onCreate`). Korrektur auf `development` committed: `MainActivity` erfasst `applicationContext` vor `setContent`, übergibt ihn explizit an `TopfSecretApp`, und die Bildbereinigung verwendet diesen Context-Parameter statt Kotlin-Labels. Commit `15bf57bc23029b4463a4029b8fb5b35cbf18665d`; Build 29 zur Verifikation steht noch aus.
- Nutzerbestätigung: Galerie, Kamera und Online-Suche funktionieren im Gerätetest grundsätzlich. Die Ergebnisqualität der Online-Suche ist noch unzureichend (Grünkohl-Test: Gemüse-/Pflanzenmotive und Audio-Dateien statt Gerichte); Suchlogik und Filter müssen nachgebessert werden.
- Noch offen: gezielte Ergebnisfilter/Suchverbesserung, Netzwerkfehler/Commons-Rate-Limits, Galerieformate und Kamera-Apps sowie Bildgrößen-/Speicheroptimierung.

## Letzter Hinweis
Die Versionsstände der Gradle-/Android-Plugins und Bibliotheken müssen beim ersten echten Build gegen die verfügbare Android-Studio-/SDK-Umgebung geprüft und gegebenenfalls aktualisiert werden.


## Ergänzung: Nährwert- und Einheitenberechnung (in Arbeit)
- Vereinbart: Lebensmittel per Barcode erkennen, Produktname und verfügbare Nährwerte übernehmen und alle berechenbaren Zutaten eines Gerichts addieren. Anzeige später für Gesamtgericht und je Portion, ausdrücklich als Schätzwert.
- Einheiten: mg/g/kg, ml/cl/dl/l sowie EL/TL/Tasse. Stück, Prise, Bund usw. nur mit bekanntem Stück-/Referenzgewicht.
- Open Food Facts API v3 ist als Barcode-Datenquelle vorgesehen. Produktabfragen erfolgen über `/api/v3/product/{code}` mit eigenem User-Agent; Lesezugriffe benötigen keinen API-Schlüssel. Die Daten können unvollständig/fehlerhaft sein. ODbL-/Datenlizenz-Attribution und Share-Alike-Bedingungen sind einzuhalten.
- Implementiert auf `development`: Room-Schema v2 mit optionalem Barcode, Nährwerten pro 100 g bzw. 100 ml und Quellenfeld je Zutat; Migration 1→2 erhält vorhandene Rezeptdaten. Zutatenparser erkennt zusätzlich mg, dl, Esslöffel, Teelöffel, Tassen und weitere Küchenmaße.
- Neue Rechenbasis `app/src/main/java/de/topfsecret/app/nutrition/IngredientNutrition.kt`: Gewichts-/Volumennormalisierung, definierte EL/TL/Tassen-Volumina und begrenzte lebensmittelspezifische Dichtewerte (z. B. Wasser, Milch, Öl, Honig). Volumen→Masse wird ohne bekannte Dichte bewusst nicht geraten. EL/TL/Tasse und Dichtewerte werden als Schätzungen markiert.
- Noch NICHT fertig/getestet: Barcode-Scanner-UI, API-Client, Übergabe der Barcode-Nährwerte in Zutaten, automatische Berechnung/Anzeige im Rezepteditor und in der Detailansicht, Unit-/Migrationstests und Android-Build.


### Fortschritt Barcode/Nährwerte (2026-11-26)
- Google Code Scanner integriert (play-services-code-scanner:16.1.0) und Barcode-UI im Rezepteditor ergänzt. Verwendet Google Play-Dienste; die App benötigt dafür keine eigene Kamera-Berechtigung. Unterstützte Formate im aktuellen Button: EAN-13, EAN-8, UPC-A und UPC-E. Scanner-Modul wird über Manifest-Metadaten zum Installationszeitpunkt angefordert.
- OpenFoodFactsClient fragt für einen erkannten Barcode die Open Food Facts API v3 ab. Angefordert werden Produktname (de/en), Marke und Nährwerte. Verwendet werden kcal (oder Umrechnung von kJ), Kohlenhydrate, Eiweiß und Fett je 100 g. Netzwerk-Timeouts, unbekannte Barcodes und fehlende Produktnamen werden abgefangen.
- Nach Scan erscheint eine Produktvorschau mit verfügbaren Nährwerten und bewusster Bestätigung. Bei Übernahme wird eine 100-g-Zeile in die Zutatenliste eingefügt; Menge kann anschließend editiert werden. Barcode, Nährwerte und Quellen-URL werden pro Zutat in Room gespeichert und beim erneuten Öffnen des Editors wieder geladen.
- Rezepteditor summiert aktuell erkannte Zutaten mit Nährwertdaten und zeigt Gesamtgericht sowie je Portion. Es wird angezeigt, wie viele Zutaten berechnet werden konnten; EL/TL/Tasse und Dichteumrechnungen werden als Schätzung kenntlich gemacht. Manuelle Nährwertfelder bleiben als Rückfall erhalten, wenn keine Barcode-Zutaten berechnet werden.
- Unit-Tests für mg/g/kg, ml/l/dl, EL/TL, Dichteumrechnung und deutsche Dezimalmengen hinzugefügt.
- Achtung: noch kein bestätigter Android-Build oder Gerätetest dieses neuen Schritts. Vor dem nächsten Release Build/CI ausführen und auf dem Telefon testen (Scanner-Modul/Google Play-Dienste, Barcode unbekannt, Produkt ohne Nährwerte, Mengenänderung, bestehende Datenbankmigration v1→v2).
- Open Food Facts-Daten sind community-gepflegt und können unvollständig oder fehlerhaft sein. ODbL-/Datenlizenzbedingungen und Quellenhinweis sind zu beachten; API-Limits beachten (Produktabfragen 15/min/IP). API-Doku: https://openfoodfacts.github.io/documentation/docs/Product-Opener/api/.


### Ergänzung Produktsuche nach Barcode (2026-11-26)
- Nutzerwunsch: Wenn ein Barcode nicht erkannt/abgerufen werden kann, der Produktname fehlt oder die Produktdaten nicht brauchbar sind, soll automatisch ein Such-Popup erscheinen. Die Produktsuche soll außerdem jederzeit manuell aus der Zutatenverwaltung geöffnet werden können.
- Umsetzung auf `development`: Open Food Facts Produktsuche über die Such-API ergänzt. Suche nach Lebensmittelbegriff oder Marke, Treffer zeigen Produktname/Marke und ob Nährwerte vorliegen. Auswahl öffnet die vorhandene Produktvorschau; Übernahme speichert die gefundenen Nährwerte wie beim Barcode-Scan.
- Wenn kein Treffer verfügbar ist, kann der Suchbegriff als normale Zutat ohne Produktdaten übernommen werden. Der Barcode ist damit optional und darf die Rezeptbearbeitung nicht blockieren.
- Fehler beim Barcode-Lookup, fehlender erkannter Barcode und Scannerfehler öffnen automatisch das Such-Popup. Zusätzlich gibt es neben „Barcode scannen“ die manuelle Aktion „Produkt suchen“.
- Datenquelle bleibt Open Food Facts; Produktdaten sind community-gepflegt und können unvollständig oder ungenau sein. Nährwerte bleiben Richtwerte.
- Noch offen: Android-Build/Unit-Tests und Gerätetest der Suche (z. B. „Semmelknödel“, Markenfilter, kein Treffer, API nicht erreichbar, Barcode 22018632).

### Erweiterung Produktquellen und lokale Barcode-Korrektur (2026-11-26)
- Open Food Facts Produktsuche wurde vom Legacy-Endpunkt `/cgi/search.pl` auf Search-a-licious `POST https://search.openfoodfacts.org/search` umgestellt. Die offizielle API dokumentiert JSON-POST mit `q`, `langs`, `page_size`, `page`, `boost_phrase` und `fields`; Antwortparser berücksichtigt Elasticsearch-`hits.hits` sowie `_source`. API-Referenz: https://openfoodfacts.github.io/search-a-licious/users/ref-openapi/.
- Barcode-Lookup prüft jetzt den zurückgegebenen Produktcode gegen den tatsächlich gescannten Barcode und weist abweichende Treffer zurück, statt sie als richtig auszugeben.
- Room-Datenbank auf Version 3 angehoben; Migration 2→3 ergänzt `local_food_products`. Die lokale Produkttabelle speichert Barcode, Name, Marke, Makronährwerte, Quelle, Qualitätsstatus und Änderungszeit.
- Im Rezepteditor werden lokale Produktzuordnungen vor Online-Lookups verwendet. Manuelle Suche zeigt lokale Produkte zuerst und kann diese auch dann anzeigen, wenn Open Food Facts nicht erreichbar ist.
- Produktvorschau bietet „Angaben korrigieren“: Barcode, Produktname, Marke sowie kcal/Kohlenhydrate/Eiweiß/Fett je 100 g lassen sich bearbeiten. Korrekturen werden lokal mit Status `VERIFIED_LOCAL` gespeichert; bestätigte Online-Treffer bleiben als `UNVERIFIED` gekennzeichnet. Ein geänderter Barcode ersetzt die alte lokale Zuordnung.
- Wichtige Einschränkung: Die lokale Produkttabelle ist geräteintern und noch nicht Bestandteil des Backup-/Restore-Formats. Export/Import dieser Daten muss beim Backup-Projekt ergänzt werden.
- Noch NICHT bestätigt: Android-Build, Room-Migration auf einem Gerät mit bestehenden v2-Daten, reale Search-a-licious-Antworten/„Semmelknödel“-Suche sowie Scanner-Regressionstest.
- Quellenrecherche für weitere kostenlose Suchanbieter: BLS 4.0 bietet mehr als 7.000 deutsche Lebensmittel/Gerichte und ist unter CC BY 4.0 kostenfrei nutzbar; MRI-Nennung erforderlich. Daten-Download: https://blsdb.de/download; MRI-Infos: https://www.mri.bund.de/de/institute/ernaehrungsverhalten/forschungsbereiche/bundeslebensmittelschluessel-bls/.
- Livsmedelsverket (Schwedische Lebensmittelbehörde) stellt eine JSON-API für ca. 2.500 Lebensmittel mit CC BY 4.0 bereit; Quellenangabe erforderlich: https://www.livsmedelsverket.se/en/about-us/open-data/food-composition-data.
- USDA FoodData Central ist CC0 und kostenlos, benötigt für die API jedoch einen data.gov-API-Key. Kein Schlüssel darf in die öffentliche App oder das Repository eingebettet werden; Integration erst mit sicherem Proxy oder vom Nutzer verwaltetem Schlüssel erwägen: https://fdc.nal.usda.gov/api-guide/.
- UK CoFID ist als herunterladbarer Datensatz auf GOV.UK verfügbar; vor einer Einbindung sind aktuelle Lizenz-/Attributionsbedingungen und Datenformat zu prüfen: https://www.gov.uk/government/publications/composition-of-foods-integrated-dataset-cofid.


## Quellen & Danksagungen / Transparenz
- Auf development wurde ein Drei-Striche-Menü auf der Startseite ergänzt, das zur Seite „Quellen & Danksagungen“ führt.
- Die Seite nennt den BLS 4.0 mit offizieller Zitierangabe des Max Rubner-Instituts und CC BY 4.0, Open Food Facts mit ODbL 1.0 sowie Wikimedia Commons mit dateispezifischen Lizenz-/Urheberangaben.
- Der BLS-Hinweis enthält eine ausdrückliche Nicht-Unterstützungs-/Nicht-Affiliationsklausel. Weitere Quellen und Mitwirkende können ergänzt werden; persönliche Namensnennungen nur mit Zustimmung.
- Rechtliche Umsetzung ist noch nicht abschließend geprüft: Vor Einbindung des BLS-Datensatzes müssen die Originaldateien, Metadaten, Lizenzhinweise und etwaige Änderungen/Aufbereitungen konkret dokumentiert werden. Für Open Food Facts ist die ODbL einschließlich etwaiger Share-Alike-Pflichten gesondert zu beachten.
- Die neue UI ist noch nicht gebaut oder auf einem Gerät getestet.


## BLS 4.0 – Import und Suche (Entwicklung)
- Room-Schema v4 ergänzt Tabelle `bls_foods` samt DAO und Migration 3→4. Gespeichert werden BLS-Code, deutsche/englische Bezeichnung, Energie (ENERCC), Protein (PROT625), verfügbare Kohlenhydrate (CHO), Fett (FAT) je 100 g sowie je Makronährstoff die originale Datenherkunft und Referenz aus den jeweils folgenden XLSX-Spalten.
- `BlsXlsxImporter` liest die offizielle BLS-4.0-Hauptdatei direkt aus einer vom Nutzer ausgewählten XLSX-Datei. Der Import verarbeitet das erste Tabellenblatt und erkennt die Spalten über die BLS-Codes; Werte, die fehlen oder nicht numerisch sind, bleiben null und werden nicht zu null Gramm umgedeutet.
- Im Zutaten-/Produktsuchdialog gibt es Schaltflächen zum Import der BLS-XLSX-Datei und zur Suche in den lokal importierten BLS-Lebensmitteln. Ein Treffer kann als Zutat übernommen werden; BLS-Code und Quelle werden in der Rezeptzutat kenntlich gemacht. BLS-Datensätze werden nicht in den Barcode-Produktkatalog geschrieben.
- Der Import speichert derzeit die vier für die bestehende Rezeptberechnung benötigten Makronährwerte; die übrigen 134 Nährstoffkomponenten werden noch nicht in Room übernommen. Datenherkunft/Referenzen der vier gespeicherten Werte bleiben erhalten.
- BLS-Import ist noch nicht mit der Originaldatei auf einem Gerät verifiziert; Build und Test stehen aus. Vor Freigabe muss der Import mit der offiziellen BLS_4_0_Daten_2025_DE.xlsx getestet werden.
- Android CI wurde so angepasst, dass Pushes auf `development` automatisch einen Build starten; Release-Veröffentlichung bleibt weiterhin manuell.


### Absturzdiagnose BLS-Datenbankmigration (2026-11-26)
- Nutzer-Gerätetest nach Installation von App 0.6.0 auf Samsung SM-S908B / Android 16 stürzte beim Öffnen der Room-Datenbank ab.
- Absturzprotokoll: `Migration didn't properly handle: bls_foods`. Die Migration 3→4 legt den Index `index_bls_foods_germanName` an, aber `BlsFoodEntity` hatte diesen Index nicht in der `@Entity`-Definition deklariert. Room erwartete deshalb ein Schema ohne Index und fand einen zusätzlichen Index.
- Korrektur auf `development`: `BlsFoodEntity` deklariert jetzt `Index(value = ["germanName"])`; dies stimmt mit dem bereits vorhandenen SQL in Migration 3→4 überein. Datenbankversion und Tabellen-/Spaltenstruktur bleiben unverändert; kein Datenbank-Reset und keine destructive migration.
- Noch offen: CI-Build des Korrektur-Commits und erneuter Installationstest auf dem betroffenen Gerät. Bis zur Bestätigung ist der Startfehler als behoben im Code, aber noch nicht auf dem Gerät verifiziert zu behandeln.


## BLS 4.0 – Offline-Vollintegration (2026-11-26)

- Der Nutzer hat den komprimierten Datensatz `app/src/main/assets/bls_foods_v4.jsonl.gz` auf `development` hochgeladen. GitHub-Blob-SHA: `827fc98c0a296d0eb64062f80cd31738f8a20f22`; lokale SHA-256 vor Upload: `96e3f2aaf98fa538f84dd6d826a36b1a7565e87f2520bb80b2d9b4aa51ec0bbf`.
- Umfang: 7.140 Lebensmittel mit jeweils 138 Nährstoffkomponenten. Alle Nährstoff-Tripel (Wert, Datenherkunft, Referenz) werden in `nutrientsJson` gespeichert; zusätzliche Datensatzhinweise in `note`. Textmarker wie `&lt;LOQ`, `&lt;LOD` und `-` bleiben im JSON erhalten und werden nicht als numerische Null interpretiert.
- Room-Schema v5 ergänzt `nutrientsJson` (Standardwert `{}`) und `note` über die nicht-destruktive Migration 4→5. Bestehende Rezepte, Zutaten und lokale Produktdaten bleiben erhalten.
- `BlsDatasetSeeder` liest das gzip-JSONL offline aus den App-Assets. Die Vollständigkeit wird anhand der erwarteten 7.140 Datensätze geprüft; ein unvollständiger Seed wird erneut aufgebaut. Die Suche sichert die Initialisierung zusätzlich ab.
- Der manuelle XLSX-Importer und dessen Dateiauswahl wurden entfernt. Die Rezeptbild-Dateiauswahl bleibt bestehen.
- ENERCC, PROT625, CHO und FAT werden für die bestehende Rezeptberechnung in die Makrospalten gespiegelt; alle 138 Nährstoff-Tripel bleiben parallel erhalten.
- **Status:** Code committed auf `development`. Android-CI-Build, Room-Migrationstest und Gerätetest sind noch offen. Die Integration ist noch nicht als auf dem Gerät verifiziert zu betrachten.
- Lizenz: Max Rubner-Institut (2025): Bundeslebensmittelschlüssel (BLS), Version 4.0, Karlsruhe; CC BY 4.0. Änderungen/Aufbereitung kenntlich machen; keine Unterstützung oder Prüfung durch das MRI suggerieren.

## CI-Trigger-Policy (maßgeblich, 2026-11-26)

- Android-CI läuft bei Pull Requests gegen `development` und bei manuellem Start (`workflow_dispatch`).
- Kein automatischer `push`-Trigger. Ältere Dokumentationsstellen, die einen Push-Build erwähnen, sind überholt.
- Ausschließlich `development` bearbeiten; `main` bleibt unangetastet.


## BLS-Suche: Korrektur nach Gerätetest-Rückmeldung (2026-11-26)

- Der Nutzer meldete, dass der Hinweis „BLS 4.0 wird offline vorbereitet …“ dauerhaft sichtbar blieb und Semmelknödel nicht gefunden wurden. Ursache im UI: Der Hinweis war nur ein initialer Platzhalter; die BLS-Abfrage war von der separaten Schaltfläche „BLS suchen“ getrennt. Die normale Schaltfläche „Suchen“ fragte ausschließlich lokalen Produktkatalog und Open Food Facts ab.
- Korrektur auf `development`: BLS wird nun bei der normalen Produktsuche zuerst initialisiert/validiert und parallel in die Trefferliste aufgenommen; anschließend folgen lokale Produktkatalog- und Online-Treffer. Die separate BLS-Schaltfläche und der irreführende Dauerhinweis wurden entfernt.
- Der Datensatz enthält nach Prüfung u. a. „Semmelknödel“, „Semmelknödel roh“, „Semmelknödel gekocht“ und „Semmelknödel getrocknet“.
- **Status:** UI-Code committed (Commit `5b451330263a65c1a3b2fb4ccbb8155c799354dc`). Build und erneuter Gerätetest stehen noch aus.


### BLS-Suche – APK-Bereitstellung und Update (2026-11-26)
- GitHub Actions Build #41 (`0a06d5168d2facf87d4bd0bfd8258d3afcce9197`) lief erfolgreich; die signierte APK wurde als Release `build-41` veröffentlicht. Die APK-Größe stieg gegenüber Build #39 von ca. 11,5 MB auf ca. 15,7 MB, konsistent mit dem gebündelten BLS-Asset (3,72 MB komprimiert). Der Android-Standardpfad `app/src/main/assets` wird ohne zusätzliche Gradle-Konfiguration in die APK übernommen.
- Für ein Update über eine vorhandene Installation muss `versionCode` steigen. Deshalb wurde auf `development` auf `versionCode = 9`, `versionName = 0.6.1` angehoben und die Release-Metadaten der CI angepasst. Die Room-Datenbank wird nicht zurückgesetzt; bestehende Rezepte bleiben erhalten.
- Nächster Schritt: manuellen Android-CI-Workflow auf `development` starten, APK-Asset/Build prüfen und auf dem Gerät installieren. Gerätetest der BLS-Suche (z. B. „Semmelknödel“) steht weiterhin aus.


### APK-Prüfung BLS-Asset (2026-11-26)
- Nutzer bestätigt: Version 0.6.1 aus Release `build-42` installiert; Fehler beim Öffnen von `bls_foods_v4.jsonl.gz` bleibt bestehen.
- Git-Tree des Build-42-Commits `28409a0935b575a535efaf33fa47efcfae93927b` enthält `app/src/main/assets/bls_foods_v4.jsonl.gz` mit 3.720.228 Bytes und Blob-SHA `827fc98c0a296d0eb64062f80cd31738f8a20f22`.
- Build #42 war erfolgreich; das beweist allein nicht, dass das Asset in der APK enthalten ist.
- CI-Workflow wurde auf `development` um einen harten APK-Integritätstest ergänzt: `unzip -Z1` muss `assets/bls_foods_v4.jsonl.gz` finden und der aus der APK extrahierte SHA-256 muss `96e3f2aaf98fa538f84dd6d826a36b1a7565e87f2520bb80b2d9b4aa51ec0bbf` entsprechen. Der nächste manuelle Build soll die Frage eindeutig entscheiden.
- Bis zum erfolgreichen APK-Asset-Test und Gerätetest bleibt BLS-Lauffähigkeit unbestätigt. Keine Deinstallation oder Datenlöschung.


### BLS-Assetfehler durch Android-GZIP-Asset-Paketierung behoben (2026-11-26)
- Nutzer hat bestätigt, Release Build #42 / Version 0.6.1 installiert zu haben; der Fehler beim Laden der Datei blieb bestehen.
- Diagnose anhand des CI-Laufs #43 (45871865372): Build und APK-Erstellung waren erfolgreich, aber die neue Integritätsprüfung brach ab. Die APK enthält `assets/bls_foods_v4.jsonl` (nicht `.jsonl.gz`). Android/AAPT hat das als `.gz` eingecheckte Asset beim APK-Packaging expandiert und die `.gz`-Endung entfernt.
- Seeder korrigiert: öffnet nun `bls_foods_v4.jsonl` und liest direkt UTF-8-JSONL; `GZIPInputStream` entfernt. Erwartete Datensatzanzahl und die vollständigen 138 Nährstoff-Tripel bleiben unverändert.
- CI-APK-Prüfung korrigiert: fordert `assets/bls_foods_v4.jsonl` und prüft den SHA-256 des entpackten Inhalts `b58c764620ab5b3b28f81aa3d7caca23b4b2665b151642fde809fca25f4890a6`.
- Updateversion auf 0.6.2 / versionCode 10 erhöht, damit das nächste Release über 0.6.1 aktualisierbar ist, ohne Deinstallation oder Verlust der lokalen Rezepte.
- Noch ausstehend: neuer manueller CI-Lauf muss Build und APK-Asset-Prüfung bestehen; danach Geräteprüfung der BLS-Erstinitialisierung und Suche nach Semmelknödel.

- Zusatzhärtung nach Diagnose: Der Seeder erkennt jetzt anhand der GZIP-Magic-Bytes, ob das unter `assets/bls_foods_v4.jsonl` ausgelieferte Asset noch gzip-komprimiert oder bereits entpackt ist. Beide Varianten werden korrekt verarbeitet.
- CI extrahiert das Asset und hasht immer den entpackten JSONL-Inhalt; damit ist der Test unabhängig davon, ob AAPT den Quellinhalt beim Packaging entpackt oder nur den Namen ändert.

## Zutatenzeilen und erweiterte Nährwertberechnung (2026-11-26)

- Nutzergerätetest mit drei Screenshots zeigte, dass die Produktauswahl in der Zutatenliste den literalen Text `\\n` statt eines echten Zeilenumbruchs einfügte. Die Ursache lag in `joinToString("\\\\n")` bei der Produktübernahme. Beide Übernahmepfade verwenden nun echte Zeilenumbrüche; die Zutatenliste normalisiert zusätzlich eingefügte Escape-Sequenzen.
- Rezepteditor analysiert nun jede nichtleere Zutatenzeile getrennt. Bei nicht berechenbaren Zutaten werden die Originalzeile und ein konkreter Grund angezeigt (z. B. fehlendes Stückgewicht, nicht unterstützte Einheit, fehlende Produktdaten oder nicht lesbare Mengenangabe).
- Stückmengen wie „4 Semmelknödel“ werden ohne bekanntes Stückgewicht nicht geschätzt. Eine eindeutige Namensähnlichkeit zu einem ausgewählten Produkt/BLS-Treffer kann dessen Nährwertdaten weiterhin zuordnen, die Stückmenge bleibt aber unberechenbar.
- Nährwertdarstellung im Editor erfolgt zeilenweise für Energie, Kohlenhydrate, davon Zucker, Ballaststoffe, Eiweiß, Fett, davon gesättigte Fettsäuren und Salz. Werte werden auf maximal zwei Nachkommastellen formatiert. Nicht vollständig verfügbare Detailwerte werden nicht als 0 ausgegeben.
- BLS 4.0-Komponenten werden anhand der offiziellen Codes gelesen: `SUGAR` (Gesamtzucker), `FIBT` (Gesamtballaststoffe), `NACL` (Salzäquivalent) und `FASAT` (gesättigte Fettsäuren). Nichtnumerische Marker wie `<LOQ`, `<LOD` und `-` bleiben fehlend und werden nicht zu Nullwerten.
- Open Food Facts liefert zusätzlich `sugars_100g`, `fiber_100g`, `salt_100g` und `saturated-fat_100g`, sofern vorhanden. Die Werte werden im lokalen Produktkatalog und an Rezeptzutaten gespeichert.
- Room-Schema von Version 5 auf 6 erweitert; Migration ergänzt nullable Spalten für Zutaten, lokale Produkte und Rezept-Portionswerte. Keine Tabellen werden gelöscht und keine destructive migration wird verwendet.
- Rezeptdetail zeigt die zusätzlich berechneten Werte pro Portion. Unvollständige Rezeptberechnungen werden als Teilmenge gekennzeichnet und nicht als vollständige Rezeptwerte gespeichert.
- App-Version auf 0.6.3 / versionCode 11 angehoben, damit das Update über eine vorhandene Installation möglich ist.
- Unit-Tests für zusätzliche Nährstoffskalierung, fehlende Nährwerte und Stückmengen ergänzt.
- **Noch nicht verifiziert:** Android-CI-Build/Unit-Tests, Room-Migration auf einem Gerät mit bestehenden Rezepten, echte OFF-Antworten für zusätzliche Nährstoffe und Gerätetest der Zeilenübernahme. Vor Release manuellen Workflow auf `development` starten. Keine Deinstallation oder Datenbanklöschung.
- Letzter dokumentierter CI-Trigger bleibt `workflow_dispatch` bzw. Pull Request gegen `development`; Pushes starten keinen Build.

- Nachprüfung der Stück-/Packungs-/Haushaltsmaße: Stück, Stk., Prise, Packung, Bund, Dose und Becher werden als eigene Einheiten erkannt und ohne Referenzgewicht nicht stillschweigend in Gramm umgerechnet. Die Fehlermeldung nennt die betroffene Einheit.
- Letzter Code-Stand vor dieser Dokumentationsaktualisierung: `ad56eeba9ae9cacec734b354c8c09518bd000421` auf `development`. Build #44 (Commit `2ae8f7c`) liegt vor diesen Änderungen und bestätigt sie nicht. Der nächste manuelle CI-Lauf muss Tests, APK-Build und BLS-Assetprüfung für den neuen Stand ausführen.


## Korrekturen nach Gerätetest – Cursor und gespeicherte Nährwerte (2026-11-26)

- Zutatenfeld verwendet nun `TextFieldValue`, damit die Cursorposition nach einer Produktübernahme explizit gesetzt wird. Nach Barcode- oder Produktsuche wird das Produkt als eigene Zeile übernommen und der Cursor steht direkt in der folgenden leeren Zeile; auch die manuelle Übernahme aus der Suche setzt ihn dorthin.
- Rezeptdetail berechnet Nährwerte erneut aus den tatsächlich gespeicherten Zutaten und deren gespeicherten Nährwertdaten, mit derselben `IngredientMeasureConverter`-/`NutritionPer100`-Logik wie im Editor. Gesamtgericht und Werte pro Portion werden angezeigt; unberechenbare Zutaten werden als Teilmenge ausgewiesen.
- Die bisherige Rückfalllogik, die bei einer nur teilweise möglichen automatischen Berechnung stattdessen manuell eingetragene Makrowerte als Rezeptberechnung anzeigen konnte, ist entfernt: Sobald mindestens eine Zutat automatisch berechnet wird, werden unvollständige automatische Gesamtergebnisse nicht durch manuelle Werte ersetzt. Wenn keine Zutat automatisch berechenbar ist, bleiben manuell gepflegte Altwerte sichtbar.
- Bestehende Datenbankstruktur bleibt unverändert; keine Migration, kein Löschen oder Überschreiben vorhandener Rezepte.
- **Noch nicht verifiziert:** Android-Build/Unit-Tests und Gerätetest dieses Fixes. Insbesondere prüfen: Produkt hinzufügen → Cursor steht in der nächsten leeren Zeile; gespeichertes Rezept zeigt dieselben Gesamt-/Portionswerte wie der Editor, mit Teilmengenhinweis bei nicht berechenbaren Stückmengen.
- Aktueller Code-Commit: `f96e71ec66c48683cf7faeb0cca29b279352c7cf` (Detailberechnung); Cursor-Fix: `49af76d562b3638a28ff034bc44a67e8d29227e3`. Danach wurde die Speichern-Fallbacklogik angepasst; finalen Branch-HEAD nach Doku-Commit prüfen.



## Nährwertangaben einklappbar (2026-11-26)

- Nährwertbereiche im Rezepteditor und in der Rezeptdetailansicht sind standardmäßig eingeklappt und über „Nährwerte anzeigen“ / „Nährwerte ausblenden“ erreichbar.
- In der Rezeptdetailansicht steht der Aufklappknopf erst nach Beschreibung, Zeiten, Zutaten und Zubereitung am Ende des Rezeptinhalts.
- Die Überschrift im aufgeklappten Bereich lautet einheitlich „Nährwertangaben“. Darunter sind „Gesamtgericht“ und „Pro Portion“ klar getrennt; manuell hinterlegte Altwerte tragen eine eigene Kennzeichnung.
- Auch im Rezepteditor liegen automatische Berechnung und optionale manuelle Nährwertfelder gemeinsam im aufklappbaren Bereich unterhalb der Zubereitung.
- Keine Datenbankänderung. Build/Tests und Gerätetest für Commit `fc1e5db39cbcc9ff1d2e9b479140daa11157bfdc` stehen noch aus.


## Eigene Zutaten im Produktkatalog (2026-11-26)
- Zutateneditor: Barcode-Scan, Produktsuche und „Zutat hinzufügen“ stehen als drei Aktionen untereinander bzw. nebeneinander in einer eigenen Zeile unter der Überschrift Zutaten, das Zutatenfeld folgt darunter.
- Eigene Zutaten erfassen Name, optionale Marke sowie Energie, Kohlenhydrate, Zucker, Ballaststoffe, Eiweiß, Fett, gesättigte Fettsäuren und Salz je 100 g oder 100 ml. Fehlende Werte bleiben leer.
- Eigene Einträge werden dauerhaft in Room lokal gespeichert, erhalten eine eigene CUSTOM-Kennung und erscheinen bei künftigen Produktsuchen vor BLS-, übrigen lokalen und Online-Treffern.
- Datenbankmigration 6→7 ergänzt die Bezugsbasis der lokalen Produkte; bestehende Rezepte und Produktdaten bleiben erhalten.
- Nährwertbasis 100 ml wird für flüssige Zutaten bei der Berechnung als Volumenbasis berücksichtigt. Build/Tests und Gerätetest für die neuen Commits stehen noch aus.
- Relevante Commits: `0e4f4022`, `a21cbbc7`, `953097df`, `56a03a74`, `79f445d4`, `fd429fac`, `b497093f`.


## Verifiziert: Datenbank und Nährwertberechnung (2026-11-26)

- Nutzer hat den aktuellen Android-Build und den Praxistest auf dem Gerät ausdrücklich als erfolgreich bestätigt („Hat alles bestens geklappt“).
- Room-Datenbank einschließlich Migration 6→7, BLS-4.0-Datenintegration, lokale Produktdaten und Nährwertangaben sind damit als integriert und getestet dokumentiert.
- Nährwertberechnung für Rezepte einschließlich Gesamtgericht/Portionen sowie Zucker, Ballaststoffe, Salz und gesättigte Fettsäuren wurde vom Nutzer im Gerätetest bestätigt.
- Eigene Zutaten mit Nährwerten je 100 g/100 ml können dauerhaft lokal gespeichert werden und stehen priorisiert in der Produktsuche.
- Diese Bestätigung gilt für den vom Nutzer getesteten Build. Der anschließende Online-Rezeptimport ist nur als Konzept/Planung besprochen und noch nicht implementiert.

## Planung: Online-Rezeptsuche und Rezeptübernahme

- Gewünschter Funktionsbereich: öffentliche Rezeptquellen durchsuchen, Rezeptdetails prüfen und – soweit Lizenz/Quelle dies erlaubt – in lokale Topf-Secret-Rezepte übernehmen.
- Chefkoch nicht automatisch scrapen: die verfügbaren Chefkoch-AGB untersagen automatisches Auslesen und den Aufbau eigener Suchsysteme auf Basis der Seiteninhalte. Chefkoch bietet laut eigener Hilfe private Rezept-/Linkablage und einen Rezeptimport als PLUS-Funktion; eine öffentliche Entwickler-API wurde in der Recherche nicht verifiziert.
- API-Kandidaten für weitere Prüfung: TheMealDB (öffentliche API, App-Store-Veröffentlichung erfordert Supporter-Key), Spoonacular (Attribution und strenge Cache-/Speicherbeschränkungen), Edamam (Web-Rezeptdaten meist ohne Kochanleitung; Originalquelle verlinken; Lizenz- und Caching-Regeln beachten).
- Alternative: Teilen eines Rezeptlinks an Topf Secret und Import nur aus explizit freigegebenen Quellen oder über strukturierte Recipe-Daten (Schema.org) mit Quellenlink und manueller Prüfung. Keine unzulässige Übernahme fremder Volltexte/Bilder.
- Vor Implementierung Anbieterbedingungen, Preise, API-Schlüsselverwaltung und erlaubte lokale Speicherung konkret prüfen.


## Online-Rezeptimport – erste Ausbaustufe (2026-11-26)

- App-Version für den nächsten Build auf 0.7.0 / versionCode 12 angehoben; CI-Release-Metadaten angepasst.
- In der Rezeptübersicht gibt es „Online-Rezept über Link importieren“.
- Neuer Importer liest ausschließlich strukturierte Schema.org/Recipe-Daten aus JSON-LD einer vom Nutzer eingegebenen HTTP(S)-Seite. Er übernimmt Titel, Beschreibung, Kategorie, Portionen, Vorbereitungs-/Kochzeit, Zutaten und Anweisungen, soweit von der Seite bereitgestellt.
- Vor dem Speichern wird eine Vorschau angezeigt. Der Nutzer bestätigt die Übernahme ausdrücklich. Das Originalbild und der vollständige Seitentext werden nicht kopiert; die endgültige URL wird als Quellenlink am Rezept gespeichert.
- Importierte Zutaten werden bestmöglich gegen den lokalen Produktkatalog und BLS 4.0 abgeglichen (exakte Namensübereinstimmung). Nur passende Treffer liefern direkt Nährwerte; alle anderen Zutaten bleiben im Rezept und können nachträglich zugeordnet werden.
- Der Import ist bewusst kein allgemeiner Web-Scraper und funktioniert nur auf Seiten mit strukturierten Rezeptdaten. Chefkoch-spezifisches automatisches Auslesen sowie API-Integrationen sind nicht Bestandteil dieser ersten Stufe.
- Sicherheit/Robustheit: HTTP(S) only, Verbindungs- und Lese-Timeouts, Größenlimit 1.5 MB, HTTP-Statusprüfung; keine neue Bibliothek.
- **Noch nicht verifiziert:** Android-Build, Parser-Tests und Geräteprüfung. Vor Freigabe insbesondere prüfen: unterstützte Schema.org-Seite, Seite ohne JSON-LD, Redirect, Sonderzeichen/UTF-8, BLS-Zutatenabgleich und Datenbankpersistenz.
- Implementierungscommits: Parser 83b6087a / Schema-Typ-Fix 4da75be8; UI-/Flow-Commits 57983ab1, e9428961, db05edd3, d9e1a5f1, d705093e, 7d709976; Version 01a63c6e, CI-Metadaten 1a8cd9e2.


## Online-Rezeptimport – Kategorien und Quell-Nährwerte (2026-11-26)

- Importvorschau fragt vor dem Speichern eine frei editierbare Kategorie ab; vorhandene Schema.org-Kategorie wird als Vorschlag vorbelegt, kann aber überschrieben werden.
- Strukturierte Schema.org Recipe/NutritionInformation-Werte werden – soweit vorhanden – ausgelesen: Energie, Kohlenhydrate, Zucker, Ballaststoffe, Eiweiß, Fett, gesättigte Fettsäuren und Salz. Sodium wird, wenn kein expliziter Salz-Wert vorhanden ist, in Gramm umgerechnet und mit 2,5 als Salzäquivalent abgeleitet.
- Quell-Nährwerte werden als Werte pro Portion in vorhandenen RecipeEntity-Feldern gespeichert und in der Vorschau angezeigt. In der Rezeptdetailansicht bleiben sie von der eigenen Zutatenberechnung getrennt sichtbar, damit abweichende Daten nicht vermischt werden.
- Fehlen strukturierte Nährwerte in der Quelle, wird nichts erfunden; die bestehende Zutatenberechnung aus BLS/lokalen Produkten bleibt verfügbar.
- App-Version 0.7.1 / versionCode 13. Änderungen implementiert, aber Build und Gerätetest stehen noch aus.


## Online-Rezeptimport – Bildgalerie und Bildauswahl (2026-11-26)

- Der Importer sammelt jetzt mehrere Bildkandidaten aus den strukturierten Schema.org-Rezeptdaten (`image`), den Open-Graph-/Twitter-Meta-Tags (`og:image`, `twitter:image`) sowie Bild-Tags (`img src`/`data-src`). Relative URLs werden gegen die finale Rezeptseiten-URL aufgelöst; es werden höchstens 24 Kandidaten angeboten.
- Die Vorschau zeigt die gefundenen Bilder einzeln. Der Nutzer wählt ausdrücklich das gewünschte Gerichtsfoto aus; ein Werbe-/anderes Seitenbild kann dadurch abgewählt werden. Ohne Bild kann das Rezept weiterhin importiert werden.
- Beim Speichern wird nur das ausgewählte Bild geladen und lokal unter `filesDir/recipe_images` abgelegt, damit es offline verfügbar bleibt. Bild- und Rezeptquellen-URL werden in einer Begleitdatei festgehalten; das Rezept speichert den lokalen Bildpfad und den Rezeptquellen-Link.
- Download mit HTTP(S)-Beschränkung, Timeouts, Bild-Content-Type-Prüfung und 8-MB-Limit. Die Bildanzeige in der Vorschau lädt die Kandidaten temporär von der Quellseite.
- Version 0.7.2 / versionCode 14. **Build und Gerätetest stehen aus.** Prüfen: Chefkoch-Seite mit mehreren Bildern, Auswahl des richtigen Bildes, Speichern/offline-Neustart, Seite ohne Bilder, ungültige/zu große Bildquelle.


## Integrierter Rezept-Browser (2026-11-26)

- Neuer unterer Navigationseintrag „Browser“ mit Android WebView; Startseite Chefkoch.de.
- Adress-/Suchfeld: direkte HTTP(S)-URLs oder Websuche, plus Zurück/Vorwärts/Aktualisieren und Chefkoch-Schnellzugriff.
- WebView verwendet JavaScript und DOM Storage für moderne Rezeptseiten; Datei-/Content-Zugriff und Popup-Fenster sind deaktiviert. Navigation wird auf HTTP(S) beschränkt.
- Fester Button „Dieses Rezept übernehmen“ reicht die aktuell geöffnete Seiten-URL an den vorhandenen Online-Rezeptimport weiter. Die bekannte Vorschau mit Kategorie, strukturierten Nährwerten und Bildauswahl wird wiederverwendet.
- Kein Chefkoch-Sonder-Scraping und keine Umgehung von Login, Paywall, Captcha oder Zugriffsschutz. Import bleibt abhängig von den strukturierten Rezeptdaten der geöffneten Seite.
- App-Version 0.8.0 / versionCode 15. **Build und Gerätetest stehen aus.** Prüfen: Chefkoch-Suche und Rezeptdetail, andere Rezeptseite, Importübergabe der finalen URL, Zurück/Vorwärts, Dark Mode und WebView-Rotation/Neuerstellung.


## Rezept-Entdecken – Netflix-artige Oberfläche (2026-11-26)

- Der frühere Browser-Tab wird durch „Entdecken“ ersetzt: eigener Topf-Secret-Feed mit Hero-Rezept, Bildkarten und horizontalen Kategorie-Chips/Karussells.
- Erste angebundene öffentliche Datenquelle: TheMealDB API (Test-/öffentlicher Schlüssel `1`), Kategorien Chicken, Beef, Seafood, Vegetarian, Pasta, Dessert und Starter; Suchfeld nutzt Rezeptnamenssuche.
- Neue `RecipeDiscoveryClient.kt` kapselt API-Aufrufe. Bilder werden direkt aus den API-Bild-URLs in Rezeptkarten angezeigt.
- Auswahl einer Karte übergibt aktuell die TheMealDB-Webadresse des Rezepts an den bestehenden strukturierten URL-Importer. Der Import hängt davon ab, ob die Rezeptdetailseite passende Schema.org-Daten liefert; API-direkter Detailimport mit Zutaten/Anweisungen ist ein nächster sinnvoller Schritt.
- Chefkoch ist nicht als API-Quelle eingebunden; keine offizielle öffentliche Rezept-API bestätigt. Spätere Anbieter nur über zulässige APIs/Integrationen.
- Version 0.9.0 / versionCode 16. **Build und Gerätetest stehen aus.** Testen: Feed-Laden, Kategorien, Suche, Kartenbilder, Rezeptübernahme und Verhalten bei Netzwerkfehlern.


### G.15 TheMealDB: vollständiger Rezeptabruf (2026-11-26)
- Entdecken-Karten übergeben TheMealDB-Rezept-IDs intern an den Rezeptimport; kein Umweg mehr über die öffentliche HTML-Detailseite und Schema.org-Parser.
- Detaildaten werden direkt über TheMealDB `lookup.php?i=` geladen: Titel, Kategorie, Region, Bild, Zutaten mit Mengen und Zubereitungsschritte.
- Vorhandene Vorschau, Kategorieauswahl, Zutatenverarbeitung und lokale Speicherfunktion werden wiederverwendet. Fehlende Nährwerte und Zeiten bleiben leer; Portionszahl vorerst Standardwert 2.
- Chefkoch bleibt beim bestehenden Linkimport. Eine offizielle Chefkoch-Such-API ist weiterhin nicht bestätigt; keine automatisierte Chefkoch-Suche oder Seitenauslesung vortäuschen.
- Version 0.9.1 / versionCode 17. Build und Gerätetest stehen aus.


### G.16 TheMealDB-Bild in der Rezeptvorschau (2026-11-26)
- Ursache: Die Detailabfrage lieferte `imageUrl`, die gemeinsame Vorschau rendert Bildkandidaten aber ausschließlich aus `imageUrls`. Deshalb erschien „Bildauswahl“ ohne Bild.
- TheMealDB-Detailantwort übergibt das vorhandene Rezeptfoto jetzt zusätzlich als einzigen Bildkandidaten. Es wird in der Vorschau angezeigt und ist standardmäßig ausgewählt; beim Speichern wird es wie beim bisherigen Import lokal abgelegt.
- Version 0.9.2 / versionCode 18. Build und Gerätetest stehen aus.


### G.16 Chefkoch als externe Suchquelle (2026-11-26)
- Entdecken erhält eine Quellenumschaltung zwischen TheMealDB und Chefkoch.
- Chefkoch-Suche öffnet die offizielle Chefkoch-Suche mit dem eingegebenen Suchbegriff im Browser. Der Nutzer kopiert anschließend den konkreten Rezeptlink und nutzt den bestehenden Online-Linkimport in Topf Secret.
- Keine automatisierte Chefkoch-Suche, kein Scraping und keine Umgehung von Zugriffsbeschränkungen; die Chefkoch-Bedingungen untersagen automatisches Auslesen und den Aufbau eigener Suchsysteme.
- Version 0.9.3 / versionCode 19. Build und Gerätetest stehen aus. Deutsche Übersetzung für TheMealDB ist als nächster Umsetzungsschritt offen.

## Produktentscheidung: getrennte Admin-, Release- und Lizenzmanager-Apps (2026-11-26)

- Der Nutzer plant Topf Secret perspektivisch für einen kleinen, ausgewählten Nutzerkreis anzubieten. Das Modell ist ein einmaliger Kauf mit passendem Lizenz-Key, ausdrücklich **kein Abo**.
- Es sollen drei getrennte Android-Apps entstehen:
  1. **Topf_Secret_Admin**: private Familien-/Entwicklungs-App für den Nutzer und seine Ehefrau. Hier wird die umfangreichere Entdecken-Funktion weiterentwickelt und getestet (u. a. TheMealDB, spätere Übersetzung und weitere Testquellen); Nutzung mit dem vorhandenen Familien-Key.
  2. **Topf Secret Release 1.0**: Kunden-App mit stabiler, rechtlich geprüfter Entdecken-Ansicht. Sie enthält erlaubte externe Rezeptseiten als Linkbuttons, öffnet deren Originalseiten im Browser und unterstützt den bestehenden URL-/Linkimport nach manuellem Kopieren/Teilen der Rezeptadresse. Keine nicht autorisierte automatisierte Rezept- oder Bildübernahme.
  3. **Topf Secret Lizenzmanager**: separate Android-App nur für den Betreiber zur Erstellung und Verwaltung individueller Lizenz-Keys.
- Die drei Apps sollen getrennte Application IDs/Installationen und Build-Konfigurationen erhalten. Gemeinsame, bewährte Rezeptfunktionen sollen soweit sinnvoll aus einer gemeinsamen Codebasis stammen; Admin-Funktionen und Testquellen dürfen nicht versehentlich in Release gelangen.
- Lizenzmanager-Eingabe: Kundenname, E-Mail-Adresse und frei wählbare Lizenzlaufzeit; Aktion „Generate Key“. Lizenztypen/Laufzeiten sollen mindestens Beta, 1 Monat, 3 Monate, 6 Monate, 1 Jahr, 2 Jahre und Lifetime unterstützen. Die Laufzeitliste soll später erweiterbar bleiben. Lifetime hat kein Ablaufdatum; zeitlich begrenzte Keys erhalten ein festes Ablaufdatum.
- Der Lizenzmanager speichert lokal eine Kunden-/Lizenzübersicht mit Name, E-Mail, Key bzw. sicher verwalteter Key-Referenz, Lizenztyp, Ausstellungs-/Ablaufdatum und Status. Der Betreiber kann nach Name/E-Mail suchen, einen verlorenen Key wiederfinden bzw. erneut ausgeben und Lizenzen verwalten.
- Vorgesehen ist ein offline prüfbares Lizenzformat mit digitaler Signatur: der Lizenzmanager besitzt den privaten Signaturschlüssel; Admin- und Release-App enthalten ausschließlich den öffentlichen Prüfschlüssel. Der private Schlüssel darf niemals in den Apps, im öffentlichen Repository oder in Kunden-APKs liegen. Lizenzdaten enthalten mindestens Lizenz-ID, Lizenztyp, Ausstellungsdatum, Ablaufdatum (außer Lifetime), Kundenreferenz/E-Mail und ggf. Gerätebindung.
- **Kein zentraler Lizenzserver und keine laufenden Serverkosten sind für die erste Ausbaustufe vorgesehen.** Die Lizenzdatenbank liegt zunächst lokal im Lizenzmanager. Regelmäßige verschlüsselte Exporte/Backups und eine sichere Wiederherstellung des Lizenzmanagers sind deshalb Pflichtbestandteile der späteren Umsetzung.
- Wichtige technische Grenze ohne Server: Eine Offline-Lizenz kann lokal signaturgeprüft und ihr Ablaufdatum kontrolliert werden. Eine bereits ausgegebene Lizenz/ein altes Gerät lässt sich aber nicht aus der Ferne sofort sperren oder deaktivieren. Bei Handywechsel kann der Betreiber eine neue Lizenz/Neuaktivierung ausstellen; die alte Installation wird ohne Online-Widerruf nicht zuverlässig remote abgeschaltet. Diese Einschränkung muss vor Umsetzung transparent berücksichtigt werden.
- Die E-Mail-Adresse wird als Kunden-Zuordnung gespeichert. Eine tatsächliche E-Mail-Verifizierung erfolgt in der ersten manuellen Version durch den Betreiber (z. B. Bestätigung über die Kundenkommunikation); automatischer Einmalcode-Versand würde einen Maildienst und damit ggf. Kosten/Serverintegration erfordern.
- Beta-Keys sind eigene, vom Betreiber vergebene Testlizenzen mit konfigurierbarer Laufzeit und Kennzeichnung als Beta. Sie dürfen nicht mit regulären Kauf-Lizenzen verwechselt werden.
- Vor kommerzieller Veröffentlichung müssen Nutzungsrechte, Attribution, Caching- und Bildrechte jeder externen Rezeptquelle separat geprüft und dokumentiert werden. TheMealDB ist für die Entwicklungsintegration vorgesehen; die kommerzielle Freigabe/Bedingungen müssen vor Release geklärt werden. Chefkoch bleibt bei externem Öffnen und manuellem URL-Import; kein Scraping oder automatischer Suchindex.
- Status: **Produktentscheidung und Architekturvorgabe festgehalten; noch nicht implementiert.** Keine APKs, Lizenzverwaltung, Signaturschlüssel oder Datenbank für Lizenzen wurden mit dieser Dokumentationsänderung erstellt.


## Startanimation – frecher Geheimtopf (2026-11-26)
- Beim App-Start erscheint vor der Aktivierungsprüfung eine kurze Compose-Animation (ca. 3,6 Sekunden): Kochtopf fährt ein, Deckel hebt sich/wackelt, Dampf steigt auf, anschließend erscheint der Markenname mit augenzwinkerndem Begrüßungstext.
- Animation ist vollständig lokal mit Jetpack Compose umgesetzt; keine zusätzliche Bibliothek, kein Netzwerk und keine Bilddatei erforderlich.
- App-Version auf 0.9.4 / versionCode 20 erhöht. CI-Build und Gerätetest stehen noch aus.

## Entdecken: Suchfelder entfernt, TheMealDB-Übersetzung und wechselnde Auswahl (2026-11-26)
- Die beiden nicht zuverlässig funktionierenden Suchfelder in der Entdecken-Ansicht wurden entfernt. TheMealDB wird über die Kategorie-Chips durchstöbert; Chefkoch wird über den einzelnen Button „Chefkoch öffnen“ aufgerufen. Es wird kein Suchbegriff mehr vorgetäuscht oder in ein leeres Chefkoch-Suchfeld übernommen.
- „Für dich“ lädt nun bei jedem Öffnen der Entdecken-Ansicht eine zufällig gewählte TheMealDB-Kategorie statt immer dieselbe Chicken-Liste. Die Auswahl kann sich dadurch bei jedem Aufruf ändern.
- TheMealDB-Rezeptdetails werden vor der Vorschau mit Google ML Kit lokal von Englisch nach Deutsch übersetzt: Titel, Kategorie, Herkunft, Zutaten und Zubereitungsschritte. Das Übersetzungsmodell wird beim ersten Bedarf heruntergeladen und danach auf dem Gerät wiederverwendet; ohne verfügbares Modell/Netzwerk wird ein verständlicher Fehler angezeigt statt stillschweigend Englisch als deutsche Übersetzung auszugeben.
- Version 0.9.5 / versionCode 21. CI-Build und Gerätetest stehen noch aus.

## Persönliche Begrüßung beim ersten Start (2026-11-26)
- Bei der ersten Nutzung nach dem Splash und der Aktivierungsprüfung fragt Topf Secret nach dem Vornamen. Der Name wird lokal in den App-Einstellungen gespeichert und nicht an einen Server übertragen.
- Auf der Startseite wird der Nutzer abhängig von der lokalen Gerätezeit begrüßt: morgens „Guten Morgen“, tagsüber „Guten Tag“, abends „Guten Abend“, nachts eine freundliche Nacht-Begrüßung – jeweils mit gespeichertem Namen.
- Die Namensabfrage erscheint nur, solange noch kein Name gespeichert ist. Eine spätere Änderungsmöglichkeit kann in den Einstellungen ergänzt werden.
- Version 0.9.6 / versionCode 22; CI-Build und Gerätetest offen.


## Build-Fix: ML-Kit-Import (2026-11-27)
- Android-CI-Lauf #55 (`45908052183`) schlug bei `:app:compileReleaseKotlin` fehl: `DownloadConditions` wurde aus dem falschen Paket importiert.
- Import in `RecipeDiscoveryClient.kt` auf `com.google.mlkit.common.model.DownloadConditions` korrigiert. ML-Kit-Translate-Abhängigkeit bleibt `17.0.3`; keine Änderung an Datenbank, Rezeptdaten oder App-Version (0.9.6 / versionCode 22).
- Fix auf `development` committed. Neuer CI-Build und anschließender Gerätetest stehen noch aus.


## TheMealDB-Übersetzung entfernt und Rezept-Backup ergänzt (2026-11-27)
- Auf Nutzerwunsch wurde die automatische Englisch→Deutsch-Übersetzung vollständig entfernt. TheMealDB-Details bleiben in der gelieferten Originalsprache; keine automatische Sprachmodell-Installation oder Übersetzungsabhängigkeit.
- ML-Kit-Translate-Abhängigkeit aus `app/build.gradle.kts` entfernt. Der separate Google ML Kit Barcode Scanner bleibt unverändert.
- Neuer Menüpunkt „Backup & Import“ auf der Startseite.
- Backupformat: ZIP mit `recipes.json`, lokalen Rezeptbildern und vorhandenen Bildquellen-Dateien. Enthalten sind Rezeptfelder, Kategorien, Portionen, Zeiten, Beschreibung, Notizen, Favoriten, Nährwerte, Zutaten samt Nährwert-Metadaten sowie Zubereitungsschritte.
- Export über Android-Dateiauswahl; Import akzeptiert ZIP, prüft Format/Version, begrenzt die entpackte Gesamtgröße auf 100 MB und weist ungültige Pfade zurück.
- Import fügt Rezepte mit neuen lokalen IDs hinzu und überschreibt keine bestehenden Rezepte. Doppelte Rezepte (gleicher Titel und gleiche Quell-URL) werden übersprungen. Lokale Bilder werden in den App-Bildordner kopiert; vorhandene Bildquellen werden mitgesichert.
- Room-Schema bleibt Version 7; keine Migration und kein Löschen bestehender Daten.
- Version 0.9.7 / versionCode 23. Implementierung committed auf `development`; Android-CI-Build, Tests und Wiederherstellungstest auf Gerät stehen noch aus. Vor einer Neuinstallation muss ein Backup erstellt und dessen Import praktisch geprüft werden.


## CI-Korrektur: verwaiste Übersetzungsreferenz entfernt (2026-11-27)
- GitHub Actions Lauf #45910259779 scheiterte bei `:app:compileReleaseKotlin` in `RecipeDiscoveryClient.kt:89` mit `Unresolved reference 'translated'`.
- Ursache: Nach dem Entfernen von ML Kit Translation blieb in `details()` die Zuweisung `title = translated.title` zurück, obwohl kein `translated`-Objekt mehr existiert.
- Korrektur: Rezepttitel wird direkt aus `meal.optString("strMeal")` übernommen. Das entspricht der festgelegten Entscheidung, TheMealDB-Inhalte unverändert in Originalsprache anzuzeigen.
- Commit auf `development`: `8349915c5990f9378a3fe6c07cfe9eb19ee96343`. Erneuter CI-Build und Gerätetest stehen noch aus; bis zum erfolgreichen Build keine App-Daten löschen oder Wiederherstellungstest starten.

### H.6 Backup-Ansicht scrollbar (2026-11-27)
- Gerätetest zeigte, dass der Importbereich samt „Backup auswählen“-Button auf kürzeren Displays unterhalb des sichtbaren Bereichs lag.
- Ursache: Die äußere Compose-Column verwendete `fillMaxSize()` ohne vertikales Scrollen.
- `verticalScroll(rememberScrollState())` ergänzt; Export- und Importkarten sowie Statusmeldungen sind jetzt durch Scrollen erreichbar.
- Keine Änderung an Backupformat, Room-Datenbank oder Rezeptdaten. Commit: `414cf23636a63f99f3f87607eaf0940e7aa85203` auf `development`.
- CI-Build und erneuter Gerätetest stehen noch aus.

### H.7 Backup-Import transaktionssicher gemacht (2026-11-27)
- Bisher wurden importierte Rezepte einzeln committed; ein Fehler bei einem späteren Rezept konnte einen Teilimport hinterlassen.
- RecipeDao.importRecipesWithDetails() fügt jetzt alle Rezepte, Zutaten und Schritte innerhalb einer einzigen Room-@Transaction ein. Bei einem Datenbankfehler wird der gesamte Batch zurückgerollt.
- Import parst und validiert zunächst das vollständige Archiv, filtert Duplikate (auch innerhalb derselben ZIP), staged benötigte Bilder/Quellbelege und ruft erst danach die Batch-Transaktion auf.
- Bei Fehlern vor oder während der Transaktion werden alle neu gestagten Bild- und Sidecar-Dateien entfernt. Bestehende Rezepte und Bilder bleiben unangetastet.
- Keine Änderung am ZIP-Format, an der Datenbankversion (weiter 7) oder an vorhandenen Rezeptdaten.
- Commits auf development: DAO 233647e5d6d6d091340e29855c5a3d95855b2e85; Importer ecae999222229ada6495a31bbc850e07261c2a02; Cleanup-Härtung ffa99eb5bd1b8071ad75964cd325508777e548af.
- Android-CI-Build und Geräteprüfung stehen noch aus. Der Import gilt erst nach erfolgreichem Build und einem praktischen Wiederherstellungstest als verifiziert.


## Lifetime-Seriennummernaktivierung (2026-11-27)
- Erste Offline-Aktivierung für individuelle Lifetime-Lizenzen ergänzt.
- `LicenseVerifier.kt` prüft das Format `TSL1.<payload>.<signature>` mit ECDSA P-256 / SHA-256 und dem öffentlichen X.509-Schlüssel aus Licence Studio. Zuerst wird die Signatur über die unveränderten Payload-Bytes geprüft; danach werden Version (`1`), Produkt (`topf_secret`), Lizenztyp (`lifetime`), Ausstellungszeitpunkt, Kundenname und UUID geprüft.
- Der öffentliche Prüfschlüssel entspricht dem im Licence-Studio-Screenshot angezeigten Schlüssel. Es wird ausschließlich der öffentliche Schlüssel in Topf Secret eingebettet; kein privater Signaturschlüssel.
- Aktivierungsseite enthält nun das Eingabefeld „Seriennummer“ für den vollständigen Lizenz-Token. Ein gültiger Token wird lokal in SharedPreferences gespeichert und bei jedem App-Start erneut kryptografisch geprüft. Fehlerhafte oder manipulierte Tokens schalten nicht frei.
- Bestehender Admin-Key und sein SHA-256-Prüfwert bleiben unverändert. Der Admin-Zugang ist separat hinter „Admin-Zugang“ erreichbar; `admin_unlocked` wird weiterhin unterstützt.
- Keine Room-Datenbankänderung, keine Netzwerkprüfung und keine Gerätebindung. Offline-Lifetime-Token kann auf mehreren Geräten verwendet werden; Remote-Widerruf ist ohne Server nicht möglich.
- App-Version auf 0.9.8 / versionCode 24 erhöht. Release-Workflow-Metadaten ebenfalls aktualisiert.
- Implementierungscommits auf `development`: Prüfer `a10d663d244cb65e292511e5f9c5bf8281d70470`; Aktivierungsoberfläche `07b131e38f7d13aa17b1347d1dc0a6bcd808ab60`; Version `85941e195cc45c071267ab46258fe18724f07f14`; CI-Metadaten `ed8d4341de23e8ea39aff450e12f571ce375429f`.
- **Noch nicht verifiziert:** Android-CI-Build und Installation stehen aus. Anschließend mit dem auf dem Screenshot gezeigten Orucevic-Lifetime-Token testen, zusätzlich ungültigen/abgeänderten Token und Admin-Key prüfen.


## Getrennte Admin- und Kunden-APK (2026-11-27)
- Android-Produktvarianten `admin` und `customer` auf derselben Codebasis eingerichtet.
- Kundenvariante: Application ID `de.topfsecret.app`, App-Name **Topf Secret**, Aktivierung ausschließlich mit gültigem, lokal signaturgeprüftem Licence-Studio-Token.
- Adminvariante: Application ID `de.topfsecret.admin`, App-Name **Topf Secret ADMIN**, Aktivierung ausschließlich mit dem bestehenden Admin-Key.
- Die Aktivierungsprüfung ist zur Build-Zeit über `BuildConfig.ADMIN_ONLY` getrennt. Kunden-Build akzeptiert keinen Admin-Key; Admin-Build akzeptiert keinen Lizenz-Token. Die beiden Apps können parallel installiert werden und verwenden getrennte App-Datenbereiche.
- CI-Workflow baut beide signierten Release-Varianten und veröffentlicht bei manuellem Start beide APKs als `TopfSecret.apk` und `TopfSecret_ADMIN.apk`.
- Gemeinsame Funktionen und Datenbankschema bleiben unverändert; Admin- und Kundenvariante verwenden dieselbe Quellcodebasis.
- Version bleibt 0.9.8 / versionCode 24.
- **Noch nicht verifiziert:** Android-CI-Build, APK-Installation und Negativtests beider Aktivierungswege stehen aus. Erst nach erfolgreichem CI-Lauf und Tests sind die APKs als testbereit zu betrachten.


## Lizenzanzeige und professioneller Info-Dialog (2026-11-27)

- Die Kunden-App zeigt im Startmenü den Eintrag „Lizenz & Version“.
- Der Lizenzstatus wird direkt aus dem Aktivierungs-Gate bereitgestellt und als „Lifetime-Lizenz aktiv“ oder „Nicht aktiviert“ angezeigt. Produkt, Lizenztyp und App-Version werden ergänzt.
- Die ADMIN-Variante erhält keinen Kunden-Lifetime-Menüpunkt.
- Der Dialog „Über Topf Secret“ wurde auf eine klare Entwicklerdarstellung umgestellt: „Entwickelt & gestaltet von Andre Schlüter“, App-Version und unabhängiges Projekt.
- Noch ausstehend: CI-Build beider Varianten und Gerätetest; insbesondere prüfen, dass der Lizenzstatus in der Kunden-App korrekt angezeigt wird und ADMIN keinen Kunden-Lizenzdialog anbietet.


## Release-Version 1.0 (2026-11-27)

- Kunden- und Admin-Variante werden auf App-Version **1.0** gesetzt.
- Android `versionName` ist `1.0`; `versionCode` wird zur Upgrade-Kennzeichnung auf 25 erhöht.
- Der „Über Topf Secret“-Dialog zeigt die professionelle Entwicklerdarstellung „Entwickelt & gestaltet von Andre Schlüter“, die App-Version und den Hinweis „Ein unabhängiges Projekt“.
- Der Lizenzdialog zeigt Lizenzstatus, Lifetime-Typ, Produkt und App-Version.
- Build und Gerätetests beider APKs sind weiterhin ausstehend.


## Getrennte Schlüsselprüfung: neue Licence-Studio-Identität (2026-11-27)
- Der öffentliche Lifetime-Prüfschlüssel in `app/src/main/java/de/topfsecret/app/LicenseVerifier.kt` wurde auf den nach Neuinstallation erfolgreich wiederhergestellten Licence-Studio-Schlüssel umgestellt.
- Die Änderung betrifft ausschließlich die kryptografische Prüfung der Kunden-/öffentlichen Variante (`customer`). Der private Signaturschlüssel ist nicht in Topf Secret enthalten.
- Die getrennte Build-Variante bleibt erhalten: `customer` (`de.topfsecret.app`) prüft ausschließlich den Lifetime-Token über `LicenseVerifier`; `admin` (`de.topfsecret.admin`) verwendet weiterhin ausschließlich den bestehenden Admin-Key-Prüfpfad und speichert `admin_unlocked`. Der Admin-Prüfwert wurde nicht geändert.
- Geplanter Gerätetest: (1) neuer Licence-Studio-Lifetime-Token in Kunden-APK muss funktionieren; (2) Admin-Key in Kunden-APK muss abgelehnt werden; (3) bestehender Admin-Key in Admin-APK muss funktionieren; (4) neuer Lifetime-Token in Admin-APK muss abgelehnt werden. Die beiden APKs bleiben getrennt installierbar.
- Status: Quellcodeänderung committed auf `development`; CI-Build und alle vier Kreuztests stehen noch aus. Erst nach erfolgreichem Build und Gerätetest als verifiziert betrachten.


## Zeitlich begrenzte Kundenlizenzen: Aktivierung und Anzeige vervollständigt (2026-11-27)
- Der Kunden-Prüfer liefert nach erfolgreicher Signatur- und Payload-Prüfung jetzt die verifizierten Lizenzdetails zurück: Lizenztyp, Ausstellungszeitpunkt, Ablaufzeitpunkt und Dauer.
- Das Aktivierungs-Gate der Kundenvariante verwendet diese Details statt eines pauschalen Lifetime-Status. Gespeicherte Tokens werden beim App-Start erneut kryptografisch und zeitlich geprüft; abgelaufene Tokens schalten nicht frei. Der bestehende SharedPreferences-Schlüssel bleibt aus Kompatibilitätsgründen erhalten.
- Der Dialog „Lizenz & Version“ zeigt den tatsächlichen Lizenztyp. Zeitlich begrenzte Lizenzen zeigen „Gültig bis TT.MM.JJJJ“, Lifetime zeigt weiterhin „Dauerhafte Freischaltung bestätigt“.
- Unterstützte Typen: Lifetime, 1 Monat, 3 Monate, 6 Monate, 1 Jahr sowie individuelle Dauer mit Einheit.
- Admin-Zweig (`ADMIN_ONLY`, Admin-Key-Prüfung und `admin_unlocked`) wurde nicht geändert; der Admin-Build erhält keine Kunden-Lizenzdetails.
- Commits auf `development`: Prüfer `1d0547283123d406f63d91ddc9ff602fd69c0b7e`; Aktivierungs-Gate `af395c460c02e9a3ab2484e1333efe1df63d00d5`; Lizenzdialog `5a46dcad0cd4b89eab7cc74967126b6144dffa5b`.
- Ergänzung im Aktivierungs-Gate: Eine zeitlich begrenzte Lizenz wird auch während einer laufenden App-Sitzung beim Erreichen des Ablaufzeitpunkts deaktiviert; der Admin-Zweig bleibt davon unberührt. Commit: `156b26ec528b13a17c9b5bf17b55c24cf23e26d2`.
- CI-Build und Gerätetest stehen noch aus. Zu testen: Jahreslizenz wird als „1 Jahr“ mit Ablaufdatum angezeigt; Lifetime bleibt dauerhaft; abgelaufener zeitlich begrenzter Token wird abgelehnt; Admin-Key-Prüfweg bleibt unverändert.


## CI-Fix: Sichtbarkeit der Lizenzdetails (2026-11-27)
- Android-CI-Lauf #64 (`45933656383`) scheiterte beim Kompilieren beider Varianten (`admin` und `customer`) in `ActivationGate.kt:46`: Eine öffentliche CompositionLocal-Eigenschaft verwendete den nur internen Typ `CustomerLicenseInfo`.
- Ursache gezielt behoben: `CustomerLicenseInfo` in `LicenseVerifier.kt` ist jetzt öffentlich sichtbar. Lizenzfelder, Signaturprüfung, Ablaufprüfung, Admin-Key-Prüfung und Build-Konfiguration wurden nicht verändert.
- Fix-Commit auf `development`: `c008fbc7ccbad2e44b59143dc153e1c754d65276`.
- **Noch nicht verifiziert:** Neuer Android-CI-Build und Gerätetest stehen aus. Jahreslizenz, Lifetime, Ablaufverhalten und unveränderter Admin-Zugang anschließend testen.


## Nearby-Rezeptteilen zwischen Android-Geräten – erster technischer Stand (2026-12-02)

### Vereinbartes Ziel
- Rezepte sollen direkt von einem Android-Handy auf ein nahegelegenes anderes Handy übertragen werden – ohne Cloudkonto und ohne manuelles Exportieren/Importieren.
- Gewünschter Ablauf: Absender öffnet ein Rezept und tippt auf „Teilen“; das Empfängergerät wird in der Nähe gefunden und zeigt eine eingehende Anfrage mit Rezept-/Absenderhinweis; Empfänger stimmt ausdrücklich zu; anschließend wird das vollständige Rezept in die lokale Topf-Secret-Datenbank übernommen.
- Die Übertragung soll alle Rezeptdaten erhalten: Titel, Beschreibung, Kategorie, Portionen, Vorbereitungs-/Kochzeit, Notizen, Nährwerte, Zutaten inklusive Mengen und Nährwert-Metadaten, Zubereitungsschritte sowie Rezeptbild und vorhandenen Bildquellenbeleg.
- Bestehende Rezepte dürfen nicht ungefragt überschrieben werden. Duplikate sollen übersprungen bzw. dem Nutzer nachvollziehbar angezeigt werden.
- Transportentscheidung: Google Nearby Connections SDK für die lokale Geräteerkennung und Peer-to-Peer-Verbindung. Die SDK übernimmt die Auswahl geeigneter Nahbereichs-Transportwege (z. B. Bluetooth/BLE/WLAN); es ist kein eigener Cloud-Transferdienst vorgesehen.
- Für eine Verbindung muss die Nutzeroberfläche die Verbindungsanfrage ausdrücklich annehmen oder ablehnen. Der Authentifizierungscode soll vor dem Verbindungsaufbau auf beiden Geräten sichtbar verglichen werden.

### Bereits auf development committed – noch nicht buildverifiziert
- Neue Transportklasse: `app/src/main/java/de/topfsecret/app/sharing/NearbyRecipeSharing.kt`.
- Die Klasse kapselt Nearby Connections für die Strategie `P2P_POINT_TO_POINT` und stellt Funktionen für Sichtbarkeit/Advertising, Gerätesuche/Discovery, Verbindungsanfrage, Annahme/Ablehnung, Byte-Payload-Versand, Empfang, Fortschrittsmeldungen und Abbruch bereit.
- Eingehende Verbindungen werden in der Transportklasse ausdrücklich nicht automatisch angenommen. Die UI muss den Gerätenamen und Authentifizierungscode anzeigen und nach Nutzerzustimmung `acceptConnection()` oder `rejectConnection()` aufrufen.
- Rezeptpakete werden aktuell als undurchsichtige Byte-Payload transportiert; die maximale Paketgröße der ersten Implementierung ist 20 MiB. Validierung, Vorschau und Datenbankimport sind noch nicht mit dieser Transportklasse verbunden.
- Abhängigkeit `com.google.android.gms:play-services-nearby:19.5.1` in `app/build.gradle.kts` ergänzt.
- Nahbereichs-Berechtigungen in `app/src/main/AndroidManifest.xml` ergänzt (Bluetooth/WLAN/Standort für ältere Android-Versionen sowie Bluetooth- und Nearby-Wi-Fi-Berechtigungen für neuere Versionen). Die zur jeweiligen Android-Version passenden Laufzeitberechtigungen müssen vor Discovery/Advertising noch in der UI angefordert und getestet werden.
- GitHub Actions Workflow `.github/workflows/android-ci.yml` so angepasst, dass Pushes auf `development` ebenfalls einen CI-Lauf auslösen sollen.

### Noch nicht implementiert
1. UI für „Rezept teilen“ und „Rezept empfangen“ sowie Geräteerkennung und Geräteauswahl.
2. Laufzeitberechtigungen mit Android-Versionsabstufung und verständlicher Erklärung; Discovery/Advertising nur während einer aktiven Teilen-/Empfangen-Sitzung und danach zuverlässig stoppen.
3. Authentifizierungscode auf beiden Geräten und ausdrückliche Bestätigung vor Verbindung/Übertragung.
4. Einzelrezept-Paketformat (z. B. ZIP mit einem Rezept, Bild und Quellenbeleg). Das bestehende Backupformat und dessen sichere Importlogik sollen soweit möglich wiederverwendet werden; nicht das komplette Kochbuch übertragen.
5. Validierung des empfangenen Pakets, Größen-/Pfadschutz, Vorschau und ausdrückliche Importbestätigung.
6. Import in Room über die bestehende transaktionale DAO-Funktion; lokale Bilddateien sicher im App-internen Rezeptbildordner ablegen und bei Fehlern aufräumen.
7. Duplikaterkennung und verständliche Erfolg-/Fehler-/Fortschrittsanzeigen.
8. Unit-Tests für Paketformat, Validierung und Duplikate sowie CI- und Gerätetests mit zwei Android-Geräten.

### Commits dieser ersten technischen Etappe
- `0973e07e3d9c7a8b79f7cc61e9642b8707e67305` – Nearby-Connections-Transportklasse ergänzt.
- `8a968b87978b85649618460a68fff76d4c79689c` – Nearby-Connections-Abhängigkeit ergänzt.
- `b50b12f71a9f1d09f9203aacf75193b0f03deaa6` – Android-Berechtigungen ergänzt.
- `9e6e4c650d6307d9fbeadc8613e269ee9eacf6bb` – CI-Workflow für Pushes auf development angepasst.

### Verifikationsstatus und Hinweise
- Zum Zeitpunkt dieses Handoffs wurde noch kein CI-Lauf für die neuen Commits bestätigt. Es gibt daher **keine Build- oder Gerätetest-Freigabe** für Nearby-Rezeptteilen.
- Die Transportklasse ist ein erster Infrastrukturbaustein, keine fertige Endnutzerfunktion. Vor der Integration sind SDK-API-/Kotlin-Kompilierbarkeit, Versionsberechtigungen, Verbindungslebenszyklus und Fehlerfälle im CI-Build zu prüfen.
- Nearby Connections setzt Google Play-Dienste auf den Geräten voraus. Falls Geräte ohne Google Play-Dienste unterstützt werden müssen, ist später eine alternative lokale Transportlösung zu evaluieren.
- Keine privaten Rezepte, Bilder, Backups oder persönlichen Daten ins Repository committen.
- Alle weiteren Änderungen ausschließlich auf `development`; `main` bleibt unangetastet.


## Backrezepte – separater Rezeptmodus (2026-12-23)

### Vereinbarter Umfang
- [x] Neben dem vorhandenen Kochrezept-/Linkimport gibt es in **Rezepte** den zweiten Knopf **Backrezept hinzufügen**. Auswahl „Manuell eingeben“ oder „Über Rezeptlink importieren“. Die Übersicht filtert Alle / Kochen / Backen; Favoriten, Kategorien, Suche, Bilder und Teilen funktionieren auch bei Backrezepten.
- [x] Eigene manuelle Backmaske mit Rezeptname, frei editierbarer Kategorie, Ertrag/Backform als Text (z. B. „70–80 Stück“), Vorbereitung/Backzeit, Beschreibung, Backzutaten je Zeile, Zubereitung, Notizen, optionaler Quellenadresse und Rezeptbild (Galerie/Kamera/Online-Bildsuche). Kein Barcode-/Lebensmittel-Nährwertdialog und keine Kalorienberechnung im Backeditor. Mengen bleiben unverändert, auch z. B. „½ TL Salz“, „1,5 EL Milch“, „100–150 g Schokolade“; unerkannte Zeilen werden vollständig gespeichert.
- [x] Bestehenden benutzerinitiierten Schema.org-Rezeptlinkimport wiederverwenden: Backrezept-Importvariante liest keine Nährwertdaten, führt **keine BLS-/Open-Food-Facts-Zutatensuche** durch und erlaubt vor dem Speichern die Bearbeitung der übernommenen Zutaten, Schritte, Kategorie, Bildwahl und Ertrag/Backform. Chefkoch kann wie bisher offiziell im Browser geöffnet und der einzelne Rezeptlink eingefügt werden. Keine neue automatisierte Suche, kein Umgehen von Website-Sperren; Import funktioniert nur bei zugänglichen strukturierten Rezeptinformationen. Bei nicht unterstützter Quelle gibt es einen direkten Wechsel in die manuelle Backmaske mit bereits eingetragenem Quellenlink.
- [x] Backrezepte tragen das persistente Flag `isBaking` unabhängig von Kategorien. Room-Schema **7 → 8**, ausschließlich additive Migration `isBaking INTEGER NOT NULL DEFAULT 0` und `bakingYield TEXT NOT NULL DEFAULT ''`; bestehende Kochrezepte, Bilder, Kategorien, Nutzer- und Lizenzdaten bleiben erhalten. Keine destruktive Migration. Das Detail zeigt Backzeit, Ertrag/Backform, Mengen, Zubereitung, Quellen und Notizen statt Nährwerte; kein Auswerten der Zutaten für Nährwerte. Repository/DAO verhindern bei Backrezepten das Mitspeichern von Nährwerttabellen und Zutaten-Nährwertmetadaten.
- [x] Backupformat v1 erhält additive optionale Felder `isBaking` und `bakingYield`; alte Backups ohne Felder werden als Kochrezepte importiert. Duplikatvergleich berücksichtigt die Rezeptart, damit Koch- und Backrezepte mit demselben Namen/Quelle nicht gegenseitig blockieren. Nearby nutzt denselben Einzelrezept-Paketexport/-Import; beide Geräte sollten auf die neue App-Version aktualisiert werden. Bestehende ZIP-/Pfad-/Größenschutzregeln bleiben unverändert.
- [x] App-Version **1.0.27 / versionCode 27** für Admin und Kunde, Package IDs, Signaturkonfiguration, PIN-/Admin-/Lifetime-Lizenzarchitektur und Android-CI unverändert.

### Prüfung und Übergabe
- [x] Baseline `6752cde`, Build #80, bestehende Version 1.0.26; keine Rücksetzung des Datenbestands.
- [x] Synthetische JVM-Unit-Tests für Mengen/Brüche/Spannen, wiederholte Zutaten, originalen Backertrag, Standard-Kochtyp, Nährwertentfernung und Duplikatschlüssel pro Rezeptart. Die Tests werden ausschließlich im automatisch ausgelösten Push-CI ausgeführt; keine manuellen Actions, Builds oder Gerätetests gestartet.
- [ ] Automatischen Android-CI-Lauf prüfen (beide signierten APKs, Unit-Tests, vorhandener BLS-Prüfschritt).
- [ ] Gerätetest Andre: Update einer vorhandenen 1.0.26-Installation ohne Deinstallation; alte Rezepte / Bilder / Favoriten / Nährwerte unverändert, Backrezept offline manuell anlegen/bearbeiten/schließen/wieder öffnen, strukturierten Rezeptlink mit Mengen wie ½ TL und „70–80 Stück“ importieren bzw. bei nicht erfolgreicher Quelle manuell übernehmen; keine Nährwertanzeige/Routine im Backmodus. Altes Backup in aktualisierte App importieren, neues Backrezept exportieren und auf zweitem aktualisierten Handy importieren bzw. per Nearby teilen. Koch- vs. Backrezept mit identischem Titel und Quelle müssen separat bestehen bleiben. Kundenzugang und Admin-Zugang bleiben getrennt.
- [ ] Verifikation von Chefkoch/anderen konkreten Rezeptseiten auf Android je nach Quellverfügbarkeit; kein Versprechen für alle Seiten und kein Scraping-Fallback.

### Geänderte Bereiche
`MainActivity.kt` (eigenständiger Backeditor, Vorschau/Filter/Detail/Routing), `OnlineRecipeImporter.kt` (optionale Nährwertauswertung, Ertragstext), `RecipeRepository.kt`, `BakingIngredientLine.kt`, `RecipeEntities.kt`, `TopfSecretDatabase.kt`, `RecipeDao.kt`, `RecipeBackup.kt`, Nearby-Beschreibung, `BakingRecipeTest.kt`, `app/build.gradle.kts` und diese Doku. Alle Änderungen nur `development`. Keine Übernahme privater Rezeptdaten, keine Änderung an `main` oder Lizenz-/Signaturschlüsseln.

## 2026-12-23 – Rezeptimport: kompakte Bildauswahl (1.0.28)
- [x] Nutzer bestätigt, dass Backrezepte in 1.0.27 / Build #81 am Gerät funktionieren.
- [x] Bildkandidaten bei Koch- und Backrezepten bereits im gemeinsamen OnlineRecipeImporter auf maximal drei unterschiedliche HTTP(S)-URLs begrenzt (vorher bis zu 24). Reihenfolge unverändert: strukturierte Rezeptbilder, Metadaten, dann übrige HTML-Bilder. Erstes Bild bleibt vorausgewählt, manuelle Wahl weiterhin möglich. Keine zusätzlichen Bilddownloads für weitere Kandidaten.
- [x] Versionsnummer 1.0.28 / Code 28. Keine Änderungen an Datenbank, Nährwerten, Lizenzierung, Signing oder bestehender manueller Bildwahl.
- [ ] Automatischen CI-Build sowie Import mit 0, 1, 3 und mehr als 3 Kandidaten am Gerät prüfen; Koch- und Backrezepte, erstes Bild vorausgewählt. Keine manuellen CI-Runs.
