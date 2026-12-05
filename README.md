# ModHelfer (Fabric, Minecraft 1.21.11)

Reine Client-Mod. Du brauchst Fabric Loader (ab 0.18.1), Fabric API und Java 21.

## Bauen
    ./gradlew build          (Windows: gradlew.bat build)
Die fertige Datei ist build/libs/modhelfer-1.5.0.jar (nicht die -sources.jar).
Ab in den mods-Ordner, zusammen mit Fabric API.

## Tasten (in den Steuerungsoptionen änderbar)
- G  Straf-Menü (angeschauter Spieler ist vorausgewählt)
- J  Filter-Chat
- V  Schnellbefehle und Textbausteine
- H  Filter-Fenster ein/aus
- K  Hauptmenü (alles im Spiel einstellbar)

## Neu in 1.1
- Eigene Hotkeys: K, "Hotkeys bearbeiten", Befehl wählen, auf "Hotkey" klicken, Taste drücken
- Fenster verschieben und vergrößern: K, "Fenster verschieben"
- Farben: K, "Style und Farben"
- Profile: K, "Profil" (auch /mh profil <name>)
- Wortfilter erkennt gestreckte und getrennte Schreibweisen. Eigene Muster mit regex:
  Beispiel:  regex:h[uv]+r+[e3]n

## Befehle
- /mh strafe <Spieler>
- /mh notiz <Spieler> <Text>
- /mh wort add <Wort>   /mh wort remove <Wort>
- /mh test <Text>       Filter ausprobieren
- /mh reload            Config neu laden

## Dateien in config/modhelfer/
- config.json            Profil "standard"
- profiles/NAME.json     weitere Profile
- notes.json             Spieler-Notizen
- chat-DATUM.log         ganzer erkannter Chat (abschaltbar: "logAllChat": false)
- auffaellig-DATUM.log   nur markierte Nachrichten

## Wichtig
- Die Straf-Befehle sind Beispiele im Stil gängiger Plugins (z. B. LiteBans).
  Vanilla kennt kein warn, tempmute oder tempban. Prüfe mit /help oder frag dein Team.
- "Befehl gesendet" in den Notizen heißt nicht, dass der Server ihn angenommen hat.
- Wörter: "idiot" trifft nur das ganze Wort, "fick*" auch längere Wörter.
- Bei Plugin-Chat wird der Absender aus der Zeile geraten. Nicks oder
  ungewöhnliche Formate werden eventuell nicht erkannt.
- Der Filter kann sich irren. Lies die Nachricht, bevor du bestrafst.
- Frag die Serverleitung, ob die Mod erlaubt ist und ob du Chat speichern darfst.

## Neu in 1.2
- Namens-Ping: K, "Namens-Ping"
- Auto-Strafen: K, "Auto-Strafen". Standardmaessig aus. N bestaetigt einen Vorschlag.
- Notaus: /mh auto aus
- Automatisch gesendet wird hoechstens 5x pro Minute und 1x pro Minute je Spieler.
- Bei Plugin-Chat ist der Absender geraten. Jemand koennte eine Zeile faelschen,
  deshalb ist "Auch Plugin-Chat" standardmaessig aus.

## Neu in 1.3
- K, "Auto-Texte und Timer": eigene Texte und Timer (Intervall in Minuten + Mindest-Chatzeilen)
- Bei Schnellbefehlen: "Text aus meinen Texten waehlen"
- Timer laufen nur auf dem Server, auf dem du sie eingeschaltet hast. Aus: /mh timer aus

## Neu in 1.4
- Spielerauswahl mit Suchleiste (auch Offline-Namen)
- Straf-Menue mit Reitern Strafe, Notizen, Chat; alle Optionen direkt anklickbar

## Neu in 1.5
- Chat oeffnen (T) und im Filter-Fenster eine Nachricht anklicken: Straf-Menue mit passendem Grund
- Auch im grossen Filter-Chat (J) ist die ganze Zeile anklickbar
