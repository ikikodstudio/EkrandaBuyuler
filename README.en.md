# Ekranda Büyüler

[Türkçe](README.md)

A client-side Fabric mod for Minecraft Java Edition 1.21 – 26.4. When you switch the held item, the game briefly shows the
item's name above the hotbar; this mod lists the item's **enchantments** right under that name.
("Ekranda Büyüler" is Turkish for "enchantments on screen".)
The list appears with the name and fades out with it. For items without enchantments, or with the mod turned off,
the screen looks exactly like the vanilla game.

![Sword with 7 enchantments: curse on top, the rest as "+3 more"](docs/ekran-goruntuleri/yedi-buyu.png)

*Screenshots were taken with the game in Turkish; the mod is fully translated to English.*

## What it shows

- The item's enchantments and levels (e.g. "Sharpness IV"); for enchanted books, the enchantments stored in the book.
- Enchantment names come from the game's own translations, so the list follows your game language.
- **Curses on top** in red, **enchantments at their maximum level** in gold, the rest in light gray.
  Single-level enchantments (e.g. Mending) keep the plain color.
- The number of lines is limited (default 5). Whatever doesn't fit is shown as "+K more" on the last line
  (that line counts towards the limit). At least one enchantment is always shown; the list is never just "+K more".
- On small screens the list stays below the crosshair; if it would overlap the heart, armor or air rows (or the
  mount's health while riding) it moves above them. It also stays below the large attack indicator shown while looking at a mob.
- While the action bar shows a message (e.g. "Press Left Shift to Dismount" after mounting a horse), the list moves
  above it and goes back once the message is gone.
- If an item's tooltip hides its enchantments (e.g. reward items in custom maps), no list is shown.

![Enchanted book](docs/ekran-goruntuleri/buyulu-kitap.png)

## Key

| Key | Action |
|---|---|
| **B** | Open the settings screen |

Ctrl+B (Cmd+B on macOS) is the game's narrator shortcut, so it does not open the settings screen.
The key can be changed in the game's **Options → Controls → Key Binds** menu, under "Ekranda Büyüler".
If [Mod Menu](https://modrinth.com/mod/modmenu) is installed, the settings screen also opens from the Mods list
(not required).

## Settings (B)

![Settings screen](docs/ekran-goruntuleri/ayar-ekrani-en.png)

- Enchantment list on/off
- Maximum lines (1–10; default 5)
- Three colors: plain, maximum level, curse. Each button cycles through 10 preset colors; the preview on the right
  updates right away.
- Reset to defaults

Settings are saved to the game's `config/ekrandabuyuler.json` file. For a color that isn't a preset, write it as
`#RRGGBB` into `normalColor`, `maxLevelColor` or `curseColor` in that file.

## Together with Ekranda Envanter

Works together with [Ekranda Envanter](https://github.com/ikikodstudio/EkrandaEnvanter): the list never covers
anything that mod **actually draws**. An empty inventory or a hidden panel (J) leaves the space free; if a panel was
moved with the layout editor, the list follows its new position.

![Together with Ekranda Envanter](docs/ekran-goruntuleri/ekranda-envanter-ile.png)

## Download: which file for which Minecraft version?

All files are in the **[v0.2.0 release (GitHub Releases)](https://github.com/ikikodstudio/EkrandaBuyuler/releases/tag/v0.2.0)**.
Your game version is shown in the launcher; download the file of the matching row. Each file only starts on the
versions in its row (with the wrong file, Fabric tells you so while the game starts).

| Minecraft | File | Fabric Loader (minimum) |
|---|---|---|
| 26.4 | [`ekrandabuyuler-0.2.0+mc26.4.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc26.4.jar) | 0.20.0 |
| 26.3 | [`ekrandabuyuler-0.2.0+mc26.3.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc26.3.jar) | 0.19.3 |
| 26.2 | [`ekrandabuyuler-0.2.0+mc26.2.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc26.2.jar) | 0.18.4 |
| 26.1 – 26.1.2 | [`ekrandabuyuler-0.2.0+mc26.1-26.1.2.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc26.1-26.1.2.jar) | 0.18.4 |
| 1.21.11 | [`ekrandabuyuler-0.2.0+mc1.21.11.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.11.jar) | 0.17.3 |
| 1.21.9 – 1.21.10 | [`ekrandabuyuler-0.2.0+mc1.21.9-1.21.10.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.9-1.21.10.jar) | 0.17.0 |
| 1.21.6 – 1.21.8 | [`ekrandabuyuler-0.2.0+mc1.21.6-1.21.8.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.6-1.21.8.jar) | 0.16.13 |
| 1.21.5 | [`ekrandabuyuler-0.2.0+mc1.21.5.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.5.jar) | 0.16.10 |
| 1.21.2 – 1.21.4 | [`ekrandabuyuler-0.2.0+mc1.21.2-1.21.4.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.2-1.21.4.jar) | 0.16.8 |
| 1.21 – 1.21.1 | [`ekrandabuyuler-0.2.0+mc1.21-1.21.1.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21-1.21.1.jar) | 0.15.11 |

**Fabric API** (the version for your game) is required too.

To verify the download, put the release's `SHA256SUMS.txt` in the same folder and run
(on Windows: compare the output of `certutil -hashfile <file> SHA256` with the line in the file):

```sh
sha256sum -c --ignore-missing SHA256SUMS.txt
```

## Installation

**With the Fabric installer (official Minecraft launcher):**
1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for your game version.
2. Put the matching file of [Fabric API](https://modrinth.com/mod/fabric-api) into the `mods` folder.
3. Put the downloaded `ekrandabuyuler-…jar` into the `mods` folder.
4. Start the game with the Fabric profile.

**With the Modrinth App:**
1. Create (or open) an instance with your game version and the Fabric loader.
2. Add Fabric API to the instance from the Modrinth App's content search.
3. In the instance's Content section, choose **Add from file** from the menu next to **Add content** and pick the
   downloaded jar.
4. Start the instance.

The mod is client-side only. It doesn't need to be installed on servers and can be used on multiplayer servers;
it sends nothing to the server.

## For developers

```sh
./build.sh                   # 26.2 jar → dist/ (+ SHA256SUMS.txt); ./build.sh all → all versions
./test.sh                    # language file and personal path checks + unit tests + build
./test.sh client             # development client (run/ folder)
./test.sh gametest           # automated client test; screenshots in build/ekran-goruntuleri/
./test.sh gametest-modmenu   # same test with Mod Menu loaded
./test.sh gametest-birlikte  # together with Ekranda Envanter (jar: ../EkrandaEnvanter/dist/ or EKRANDA_ENVANTER_JAR)
./test.sh gametest-max 1.21-fabric  # a group's jar on the group's highest version (e.g. 1.21.1)
./test.sh tum-surumler       # all tests on all versions + summary table (takes long)
```

Commands take a node name (e.g. `./test.sh gametest 1.21.5-fabric`); 26.2 if omitted. Requires Java 25 (26.x) and
Java 21 (1.21.x). Multi-version setup: [Stonecutter](https://stonecutter.kikugie.dev/).
Detailed plan (Turkish): [PLAN.md](PLAN.md) · Changes: [CHANGELOG.md](CHANGELOG.md)

## License

MIT, see [LICENSE](LICENSE). This mod is not affiliated with Mojang Studios or Microsoft.

The idea was inspired by the Held Item Info mod; none of its code, texts, colors or images were used. Code, texts,
colors and the icon were written/drawn from scratch.

## AI note

This mod was made with the help of Claude Code (AI); the idea, design and testing are my own.
The icon was also drawn pixel by pixel with Claude Code's help (`scripts/simge-ciz.py`).
