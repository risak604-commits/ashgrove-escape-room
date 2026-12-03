# Digital Escape Room: *The Ashgrove Affair*. Design Document

## 1. Story

**London, autumn 1931.** Inspector Elias Thorne, your mentor, has been missing for three
nights. He had been investigating the *Ashgrove Society*, a circle of wealthy scientists
said to be chasing an ancient elixir. His study was found locked from the inside. You have
the spare key to the building and nothing else.

| Chapter | Room | Beat |
|---|---|---|
| Intro | – | A typed telegram and a typewriter-style narration set the scene. |
| I | **The Detective's Study** | Thorne hid his trail on purpose. A coded letter in his safe points to the old Ravenscar lighthouse. |
| Transition | – | You find the lighthouse. Below it is the abandoned laboratory of Dr. Helena Vesper, the Society's chemist. |
| II | **The Abandoned Laboratory** | You restore power, uncover invisible ink and open Vesper's vault. Behind it, a stair runs down into the cliffs. |
| Transition | – | The stair is far older than the lighthouse. Vesper's notes name the Tomb of Queen Nefer-Ankh, where the elixir was sealed. |
| III | **The Ancient Tomb** | You answer the Sphinx, read Ra's journey backwards, rebuild the Winged Scarab and break the canopic seal. |
| Ending | – | There is no queen inside the sarcophagus. Thorne is there, bound and weak but alive. Vesper has taken the elixir and fled to Cairo. *"And we're going after her."* |
| Lose | – | Your candle gutters out. Thorne's trail goes cold, but you can try again. |

## 2. Puzzle solutions (12 puzzles, 4 per room)

Every answer can be deduced from in-game clues. Each puzzle has two hint levels.

### Room I: The Detective's Study
| # | Puzzle | Type | Where | Clues | Solution | Reward |
|---|---|---|---|---|---|---|
| 1 | Wall Safe | Number lock (4) | Safe behind the painting | **Desk note**: "Only the red volumes matter, read their spines left to right." **Bookshelf**: red volumes numbered III, VIII, I, VI | `3816` | Key Blade (item) and Encrypted Letter (clue) |
| 2 | Thorne's Diary | Cipher (Caesar) | Cipher disk on the desk; unlocks once the safe is open | **Cipher disk**: brass marker set to *A → D* (shift 3). **Letter**: `VHDUFK EHQHDWK WKH OLJKWKRXVH` | Decodes to *SEARCH BENEATH THE LIGHTHOUSE*. Word lock = `LIGHTHOUSE` | Diary entry (clue) |
| 3 | Spiral Cabinet | Pattern sequence | Cabinet | **Diary**: "each number the sum of the two before it" | `1 1 2 3 5 8 _ _` → `13, 21` | Lighthouse Map (item) |
| 4 | The Broken Key | Item combination | Inventory | Coat pocket holds a Key Bow. The safe holds a Key Blade. | Key Bow + Key Blade = **Brass Key** | Brass Key opens the door |

Hard-mode red herrings: a sticky note reading "Safe = 1931?", and a Rusty Key that fits nothing.

### Room II: The Abandoned Laboratory
| # | Puzzle | Type | Where | Clues | Solution | Reward |
|---|---|---|---|---|---|---|
| 5 | Power Panel | Wiring | Panel | **Burnt schematic**: (a) Red goes to III. (b) Blue's terminal is directly above Red's. (c) Green is never on I. Wires: Red, Blue, Yellow, Green | Red→III, Blue→II, Green→IV (I is ruled out), Yellow→I | Power restored. Lights come on. |
| 6 | Specimen Cabinet | Sliding tiles (3×3) | Cabinet (needs power) | A target picture is shown on the lid | Rebuild the picture | UV Bulb (item) |
| 7 | Ultraviolet Lamp | Item combination | Inventory | Lamp Housing on the workbench | Lamp Housing + UV Bulb = **UV Lamp** | UV Lamp |
| 8 | Vesper's Vault | Number lock (6) | Vault (needs power) | **UV Lamp on chalkboard** reveals "GOLD · IRON · CARBON, two digits each". **Periodic poster**: Au 79, Fe 26, C 06 | `792606` | Vault opens to the tunnel |

Hard-mode red herrings: a note reading "Vault code 123456 (CHANGED)", and a jar of Phosphor Powder that combines with nothing.

### Room III: The Ancient Tomb
| # | Puzzle | Type | Where | Clues | Solution | Reward |
|---|---|---|---|---|---|---|
| 9 | Sphinx | Riddle | Sphinx statue | "I have cities but no houses, mountains but no stone, water but no fish." Wall glyph: "The answer rests in your own hands." (you are carrying a map) | `MAP` | Golden Wings (item) |
| 10 | Glyph Wall | Pattern sequence (symbols) | Glyph wall | **Mural**: Ra travels Sunrise → Noon → Sunset → Night. **Inscription**: "read as the dead read: in reverse" | `Sunrise, Night, Sunset, Noon, Sunrise, _, _` → `Night, Sunset` | Scarab Amulet (item) |
| 11 | Winged Scarab | Item combination | Inventory | – | Scarab Amulet + Golden Wings = **Winged Scarab** | Winged Scarab |
| 12 | Canopic Seal | Number lock (4) | Sarcophagus. Place the Winged Scarab in its socket first. | **Papyrus**: order is Imsety, Hapi, Duamutef, Qebehsenuef. **Plaque**: Imsety = human, Hapi = baboon, Duamutef = jackal, Qebehsenuef = falcon. **Jars** (shown out of order): human 4, baboon 7, jackal 2, falcon 9 notches | `4729` | Sarcophagus opens. Ending. |

Hard-mode red herrings: graffiti reading "the jars read left to right" (gives 9427, wrong), and a Clay Shard.

## 3. Rules

| | Easy | Medium | Hard |
|---|---|---|---|
| Time | 20 min | 15 min | 10 min |
| Hints | 5 | 3 | 1 |
| Red herrings | – | – | yes |
| Score multiplier | ×1.0 | ×1.5 | ×2.0 |
| Hotspot sparkles | yes | – | – |

**Score** = round((500 × puzzles solved + 4 × seconds left) × multiplier) − 300 × hints − 75 × mistakes, floored at 0.
Mistakes are wrong answers, failed wiring checks and invalid item combinations.
**Stars** compare the score with the maximum possible score (every puzzle solved with all the time left): 3★ at 70% or more, 2★ at 50% or more, otherwise 1★. Only winning runs are added to the leaderboard.

**Timer**: runs only while the player is in a room. It pauses during the pause menu, settings, room transitions and when the window is minimised. Large frame gaps are clamped to 250 ms, so a system stall never takes time from the player. In the final minute the timer turns red and pulses, a clock ticks, and a one-time warning appears.

## 4. Screen flow

```
Main Menu ─┬─ Continue ──────────────────────────────┐
           ├─ New Game → Difficulty → Intro → (Tutorial, first run) → Room I
           ├─ How to Play (Tutorial)                  │
           ├─ Leaderboard                             ▼
           ├─ Settings                Room I → Chapter card → Room II → Chapter card → Room III
           ├─ Credits                    │ Esc: Pause (Resume / Save / Settings / How to Play / Menu)
           └─ Quit                       ├─ time runs out → Lose → Retry | Menu
                                         └─ sarcophagus opened → Win (score, stars, name) → Leaderboard | Credits | Menu
```
Overlays inside a room: Puzzle, Inspect (zoom), Journal, Pause, Settings.

**Controls**: mouse to explore. Drag an item onto another item to combine, or onto an object to use it. Right-click or double-click an item to inspect it.
Keys: `Esc` pause/close · `J` journal · `H` hint · `1–8` select slot · `E` inspect selected · `Enter` submit · `F11` fullscreen · `M` mute · `Space` continue story.

## 5. Architecture (MVC)

```
com.ashgrove.escape
├── app         Launcher (fat-jar entry), EscapeRoomApp (JavaFX Application, wiring)
├── model       Difficulty, Item, Clue, Inventory, Journal, GameTimer, ScoreCalculator,
│               ScoreBreakdown, GameState, GameSnapshot, HighScore, Settings
├── puzzle      Puzzle (interface), AnswerPuzzle (interface), AbstractPuzzle, PuzzleType,
│               AttemptResult, NumberLockPuzzle, CipherPuzzle, PatternSequencePuzzle,
│               RiddlePuzzle, CombinationPuzzle, WiringPuzzle, SlidingTilePuzzle
├── content     GameContent, RoomDefinition, Hotspot, HotspotAction (sealed), Reward, Recipe,
│               ItemCatalog, Story, StudyRoom, LaboratoryRoom, TombRoom
├── controller  GameController (all rules, UI-free and unit tested), GameListener, InteractionResult
├── manager     Database, SaveManager, ScoreManager, SettingsManager, SceneManager, AudioManager
├── audio       SoundSynth (procedural music and effects), Sfx, MusicTrack
└── view
    ├── ui      Theme, Ui (widget factory), Toast, StarRow
    ├── art     Painter helpers, StudyPainter, LabPainter, TombPainter, ItemArt, Glyphs, MenuBackdrop
    ├── puzzle  PuzzleViewFactory, NumberLockView, CipherView, SequenceView, RiddleView,
    │           WiringView, SlidingTileView, PuzzleOverlay
    └── screen  MainMenuScreen, DifficultyScreen, StoryScreen (intro/transition/ending),
                TutorialScreen, GameScreen, InventoryBar, JournalOverlay, InspectOverlay,
                PauseOverlay, SettingsScreen, ResultScreen, LeaderboardScreen, CreditsScreen
```

* **Model and controller have no JavaFX dependency.** The whole game can be played from a unit test (`FullPlaythroughTest`).
* **Content is data in Java classes.** A room is a `RoomDefinition` made of hotspots, puzzles, rewards, recipes and clues. Adding a room needs no engine changes.
* **Threading.** SQLite work runs on one background executor (`CompletableFuture`). Results return through `Platform.runLater`. Audio is generated on a daemon thread. The FX thread never blocks on I/O.
* **Robustness.** Missing audio device: sound is disabled. Missing optional assets: procedural fallback. A corrupt database file is renamed to `*.corrupt-<time>` and rebuilt. A corrupt save row is validated field by field and rejected with a message.
* **Scaling.** Everything is laid out on a 1280×720 design canvas. It is scaled uniformly and letterboxed to any window size or fullscreen.
