# Digital Escape Room: *The Ashgrove Affair*

A vintage detective mystery for the desktop. Inspector Elias Thorne has vanished. Follow his trail
through three connected rooms (**the Detective's Study**, **the Abandoned Laboratory** and
**the Ancient Tomb**) by investigating clues, solving puzzles and unlocking each room before your
lantern burns out.

![Overview](docs/screenshots-overview.jpg)

## ▶ Just want to play?

1. Install **Java 21** (free): https://adoptium.net
2. Open this repo's **Releases** page and download the jar for your computer
   (`DigitalEscapeRoom-Windows.jar`, `-Mac.jar` or `-Linux.jar`).
3. Double-click it, or run `java -jar DigitalEscapeRoom-Windows.jar`.

* 3 themed rooms, 12 puzzles, 7 puzzle types: number lock, cipher, pattern sequence, riddle,
  item combination, wiring and sliding tiles. Every answer can be deduced from in-game clues, and
  the test suite proves it.
* 8-slot satchel with drag-and-drop combining, item inspection and use-on-object.
* A casebook journal that records every clue, organised by chapter.
* Three difficulties: Easy (20 min, 5 hints), Medium (15 min, 3 hints), Hard (10 min, 1 hint, red herrings).
* A countdown timer that pauses correctly and warns in the final minute.
* Scoring with hint and mistake penalties, a 1–3 star rating, and a local leaderboard.
* Every scene, prop, glyph and icon is painted in Java. Music and sound effects are synthesised in
  Java. There are no binary assets and no CSS, FXML, HTML or JSON.

---

## Requirements

* **JDK 21** (any distribution)
* **Maven 3.9+**

JavaFX 21, SQLite JDBC and JUnit 5 are downloaded by Maven.

## Build and run

```bash
# Run straight from source
mvn javafx:run

# Run the unit tests (65 tests)
mvn test

# Build a single runnable jar, then launch it
mvn package
java -jar target/DigitalEscapeRoom.jar
```

`mvn package` makes a "fat" jar that contains JavaFX for the operating system you build on
(Windows, macOS or Linux). Build it on each platform you want to ship.

### Optional: a native installer

```bash
mvn package
jpackage --name "Digital Escape Room" --input target --main-jar DigitalEscapeRoom.jar \
         --main-class com.ashgrove.escape.app.Launcher --type app-image   # or exe / msi / dmg / deb
```

## How to play

| Action | Mouse | Keyboard |
|---|---|---|
| Examine, pick up or open | Click a glowing object | — |
| Use an item on an object | Drag it onto the object, or click the item and then the object | `1`–`8` select a slot |
| Combine items | Drag one item onto another, or Inspect → *Combine with* | — |
| Inspect an item | Right-click or double-click it | `E` |
| Journal | *Journal* button | `J` (`←` `→` change chapter) |
| Hint | *Hint* button | `H` |
| Pause, save, settings | *Menu* button | `Esc` |
| Fullscreen / mute | — | `F11` / `M` |
| Story pages | Click | `Space` to continue, `Esc` to skip |

**Scoring.** Each puzzle is worth 500 points and each second left is worth 4. The total is
multiplied by the difficulty (×1 / ×1.5 / ×2). Each hint costs 300 and each mistake costs 75 (a wrong
code, a failed circuit or an invalid combination). Stars compare your score with a perfect run:
3★ for 70% or more, 2★ for 50% or more, otherwise 1★.

Full story, all puzzle solutions (spoilers!), the screen flow and the class design are in
[`docs/DESIGN.md`](docs/DESIGN.md).

## Project structure

```
src/main/java/com/ashgrove/escape
├── app         Launcher (jar entry point), EscapeRoomApp (wiring + screen flow)
├── model       Difficulty, Inventory, Journal, GameTimer, ScoreCalculator, GameState, snapshots
├── puzzle      Puzzle / AnswerPuzzle interfaces + 7 reusable puzzle implementations
├── content     Rooms, hotspots, clues, items and story, all defined as Java data
├── controller  GameController: every game rule, with no JavaFX dependency
├── manager     Database, SaveManager, ScoreManager, SettingsManager, SceneManager, AudioManager
├── audio       SoundSynth (procedural music + effects)
└── view        ui (theme, widgets) · art (room painters) · puzzle (puzzle widgets) · screen (screens/overlays)
```

* **MVC.** Views call the controller and react to `GameListener` events. The controller and model
  can be driven entirely from unit tests.
* **New rooms or puzzles** need only a new `RoomDefinition` and, if it is a new type, a
  `Puzzle` + `PuzzleView`. The engine does not change.
* **The UI thread never blocks.** SQLite runs on a background executor and audio on its own thread.

## Saves, settings and robustness

* Data lives in `~/.ashgrove-escape/game.db` (SQLite). Override with `-Descape.dataDir=/some/folder`.
* The game autosaves at the start of each room and when you quit. You can also save from the pause menu.
  *Continue* resumes from the save.
* **A corrupt database** is moved aside to `game.db.corrupt-<time>` and a fresh one is created.
* **A corrupt or tampered save** is validated field by field and rejected with a clear message.
* **No audio device**: the game plays silently. **Unwritable data folder**: it falls back to memory and warns you.

## Assets

All art and audio are generated in code, so there is nothing to download. You can optionally
replace any sound by dropping a WAV file into `assets/audio/` next to where you launch the game,
or into `src/main/resources/audio/`:

* Effects: `click, hover, page, pickup, unlock, error, success, hint, tick, warning, door, combine,
  wire, spark, slide, dial, type, win, lose` (e.g. `assets/audio/unlock.wav`)
* Music: `music_menu, music_study, music_lab, music_tomb, music_ending`

Use **16-bit PCM mono, 22 050 Hz** WAV. A file that is missing or can't be read falls back to the
synthesised sound.

## Testing

`mvn test` runs 65 JUnit 5 tests:

* **Model and puzzles**: inventory, timer pausing, clamping and warnings, scoring, every puzzle type,
  and a breadth-first solver that proves every sliding-tile shuffle is solvable.
* **Solvable-from-clues**: each solution is *derived by parsing the clue text the player reads*
  (Roman numerals on the book spines, decoding the letter with the disk's shift, the schematic's
  logic rules, the reversed mural, the papyrus × plaque × jar cross-reference). Editing a clue so
  it no longer leads to its answer fails the build.
* **Full playthroughs** on all three difficulties through the controller, including locks, red
  herrings and the win condition.
* **Persistence**: save/restore round trip, corrupt rows, a garbage database file, leaderboard
  ordering and filtering, settings fallbacks, async operations.
* **Audio**: every effect and music loop renders non-silent PCM.

`src/test/java/.../dev/ScreenshotTour.java` is a developer tool, not a unit test. It launches the
real game, plays it with the JavaFX Robot (real mouse and keyboard events) and saves screenshots.
It produced the images in `docs/screenshots/`.

## Credits

Design, code, art and music: *The Ashgrove Studio*. Built with Java 21, JavaFX, SQLite and JUnit 5.

## Developer scripts (`dev/`)

These are only for environments without Maven Central access. They assume Ubuntu's packaged
libraries (`openjfx`, `libxerial-sqlite-jdbc-java`, `libslf4j-java`, `junit5`, `xvfb`):

* `dev/build-without-maven.sh`: compiles with `javac` and runs the JUnit suite.
* `dev/screenshot-tour.sh [outDir] [study|full|hard|lose]`: plays the game headlessly under Xvfb and saves screenshots.
