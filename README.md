# Katana Client

Wlasny klient (mod Fabric) na **Minecraft 1.21.11**: konfigurowalny HUD z edytorem, kosmetyki
(wings / hats / capes / back) i ekran tytulowy z animowanym tlem.

## Funkcje
- **HUD:** FPS, CPS, koordy + kierunek, ping, keystrokes (WASD + LMB/RMB), pancerz z wytrzymaloscia
- **Edytor HUD:** przeciagasz elementy myszka, kolko = rozmiar, zapis do `config/katana.json`
- **Zoom** (klawisz `C`)
- **Kosmetyki (23 sztuki):** 6 wings, 7 hats, 6 capes, 4 back (m.in. katana na plecach)
- **Ekran tytulowy:** tlo z klatek GIF-a, fade-in, panel z przyciskami i czerwonym akcentem
- Menu klienta: `PRAWY SHIFT`

## Uruchomienie (dev)
Wymagania: **JDK 21**.

1. Wygeneruj wrapper Gradle (raz): wejdz na https://fabricmc.net/develop/template/ , wybierz 1.21.11,
   pobierz template i **skopiuj z niego tylko**: `gradlew`, `gradlew.bat`, folder `gradle/`.
   (albo, jesli masz Gradle: `gradle wrapper --gradle-version 9.2.1`)
2. `./gradlew runClient` - odpala Minecrafta z modem
3. `./gradlew build` - gotowy jar w `build/libs/`

## GitHub
```bash
git init
git add .
git commit -m "Katana Client"
git branch -M main
git remote add origin https://github.com/TWOJ_NICK/katana-client.git
git push -u origin main
```
- Kazdy push buduje jar (**Actions -> build -> Artifacts**).
- Release: `git tag v1.0.0 && git push origin v1.0.0` - jar sam wyladuje w zakladce Releases.

## Dodawanie kosmetykow
1. Wrzuc PNG do `src/main/resources/assets/katana/textures/cosmetics/`
2. Dopisz wpis do `assets/katana/cosmetics.json`:
```json
{ "id": "wings_moje", "type": "wings", "name": "Moje Wings", "rarity": "epic", "model": "wings", "glow": false }
```
   `id` = nazwa pliku PNG bez rozszerzenia. `type`: wings / hat / cape / back.
   `rarity`: common / rare / epic / legendary. `glow: true` = swieci.
3. `model` to ksztalt 3D (kolumna nizej) - tekstura musi pasowac do jego ukladu UV:

| model | uzycie | tekstura |
|---|---|---|
| wings | skrzydla | 64x64, tyl `(22,1)` 20x24, przod `(1,1)` lustrzanie |
| cape | peleryna | 64x32, tak jak vanilla cape (10x16 na `(12,1)`) |
| kasa, horns, ears, halo, crown, tophat | nakrycia glowy | 64x64 |
| katana, backpack, quiver | na plecy | 64x64 |

Wszystkie obecne tekstury generuje `python3 tools/gen_assets.py` (pillow) - mozesz go edytowac.
Wlasne, ladniejsze modele zrobisz w Blockbench i dopiszesz jako nowy ksztalt w `CosmeticModels.java`.

## Zmiana tla tytulowego
Podmien `tools/title.gif`, uruchom `python3 tools/gen_assets.py`, a wypisane
`klatek` / `fps` wpisz w `KatanaTitleScreen` (`FRAME_COUNT`, `FPS`).

## Ograniczenia
- Kosmetyki widzisz **tylko Ty**. Zeby inni gracze z modem je widzieli, potrzebny jest backend
  (UUID gracza -> lista kosmetykow) - miejsce: `CosmeticManager` + `CosmeticFeature`.
- Klient zawiera tylko legalne funkcje (bez cheatow).

## Licencja
MIT
