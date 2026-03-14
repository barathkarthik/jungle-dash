# JUNGLE DASH — Rhythm Auto-Runner in JavaFX

A fully playable, jungle-themed Geometry Dash clone built from scratch in Java for an Object-Oriented Programming college project. Dodge grey stone obstacles, collect gold coins, triple-jump through the canopy, and beat 3 hand-authored levels — all at 60 fps with procedurally generated sound effects.

---

## Quick Start

```bat
compile.bat
run.bat
```

That's it. Both scripts are included. See **Setup** below if JavaFX is not yet installed.

---

## Controls

| Input | Action |
|---|---|
| `SPACE` | Jump / Double Jump / Triple Jump |
| `Hold SPACE` | Continuous jump — auto-bounces on every landing |
| `Left Click` | Same as SPACE |
| `Hold Click` | Continuous jump (mouse) |
| `ESC` | Pause / Resume |

---

## Gameplay

- The world auto-scrolls and accelerates over time — you only control jumping
- Up to **3 jumps** before you must land to reset
- **Hold** the jump key to automatically bounce the instant you touch ground (bhop mode)
- Collect gold coins for your session score
- Reach 100% of the level to trigger the win screen
- Your best percentage, attempt count, and coin total persist across sessions in `data/scores.txt`

### Characters

| Name | Description |
|---|---|
| **Monkey** | Brown cartoon monkey with expressive face, curling tail, and leaf trail |
| **Parrot** | Rainbow-feathered tropical bird with hooked beak and crest |
| **Frog** | Wide-bodied green frog with rolling pupils that follow the backflip |

All three characters react to physics state — pupils shift up/down on jumps and falls, mouths change shape, and a squash/stretch animation fires on every landing and take-off.

### Obstacles (Grey Stone)

| Type | Description |
|---|---|
| `SPIKE` | Jagged stalagmite rising from the ground |
| `SPIKE_CEIL` | Hanging stalactite from the ceiling |
| `BLOCK` | Stone brick wall with mortar lines and crack details |
| `FLYING` | Slowly tumbling boulder oscillating on a sine wave |

### Levels

| Level | BPM | Difficulty |
|---|---|---|
| Void Passage | 110 | Easy |
| Canopy Rush | 128 | Medium |
| Stone Gauntlet | 150 | Hard |

---

## Setup (one-time)

### Prerequisites

| Tool | Version |
|---|---|
| Java JDK | 17 or higher (tested on JDK 25) |
| JavaFX SDK | 21.0.5 (Windows x64) |

Modern JDKs do **not** bundle JavaFX. Download it once from Gluon:

1. Go to **https://gluonhq.com/products/javafx/**
2. Choose your OS → **SDK** type → Download
3. Extract so the structure looks like:

```
OOPJ 3/
  libs/
    javafx-sdk/
      lib/
        javafx.graphics.jar
        javafx.controls.jar
        javafx.base.jar
        ...
```

### Compile

```bat
compile.bat
```

Internally runs:
```
javac --module-path libs\javafx-sdk\lib --add-modules javafx.controls,javafx.graphics -d out @sources.txt
```

### Run

```bat
run.bat
```

Internally runs:
```
javaw --module-path libs\javafx-sdk\lib --add-modules javafx.controls,javafx.graphics -cp out com.geometrydash.main.Main
```

### IDE Setup (VS Code)

The `.vscode/settings.json` is included. It points the Java Language Server at the JavaFX JARs so all red squiggles resolve. After opening the project:

`Ctrl+Shift+P` → **Java: Clean Language Server Workspace** → Restart and delete

---

## Project Structure

```
src/com/geometrydash/
│
├── interfaces/
│   ├── Renderable.java        render(GraphicsContext gc)
│   ├── Animatable.java        update(double dt), reset()
│   ├── Collidable.java        getBounds(), default isCollidingWith()
│   └── Spawnable.java         getSpawnX/Y(), getType()
│
├── entities/
│   ├── GameObject.java        Abstract base — implements all 4 interfaces
│   └── Player.java            Physics state, triple jump, squash/stretch, 3 character renderers
│
├── obstacles/
│   ├── Obstacle.java          Abstract — scrolls left, deactivates off-screen
│   ├── Spike.java             Grey stone stalagmite / stalactite
│   ├── Block.java             Grey stone brick wall
│   └── FlyingObstacle.java    Tumbling boulder on sine-wave path
│
├── collectibles/
│   ├── Collectible.java       Abstract
│   └── Coin.java              Hexagonal gold pickup, floats up on collect
│
├── factory/
│   ├── ObstacleFactory.java   Factory Pattern — creates obstacles by type string
│   └── CollectibleFactory.java
│
├── engine/
│   ├── GameEngine.java        Singleton — master tick(), state machine, spawn, collision
│   ├── GameLoop.java          AnimationTimer subclass — 60 fps logic loop
│   ├── PhysicsEngine.java     Static utility — gravity, movement, ground/ceiling clamp
│   ├── CollisionDetector.java AABB via Collidable interface default method
│   ├── BeatMapper.java        Fires BeatListener callbacks at each BPM interval
│   └── InputHandler.java      Maps SPACE/click to jump; tracks hold state for continuous jump
│
├── level/
│   ├── Level.java             Data class — name, BPM, total width, obstacle/coin lists
│   ├── LevelLoader.java       Parses assets/levels/*.txt into Level objects
│   └── Background.java        3-layer parallax — canopy, mid-trees, ground grid
│
├── ui/
│   ├── MenuScreen.java        Star field + jungle background, character select, level buttons
│   ├── GameScreen.java        Owns Canvas, HUD, DeathScreen, WinScreen; routes input
│   ├── HUD.java               Progress bar, attempt counter, coin count, beat visualiser
│   ├── DeathScreen.java       Slide-up panel with RETRY / MENU buttons
│   ├── WinScreen.java         Jungle-themed overlay — wood plank board, vine animations, confetti
│   └── CharacterSelect.java   3-character carousel on the menu
│
├── score/
│   ├── ScoreManager.java      Singleton — tracks attempt, best %, coins; delegates to storage
│   └── FileScoreStorage.java  Reads/writes data/scores.txt (pipe-delimited)
│
├── audio/
│   ├── SoundManager.java      Singleton — loads and plays 5 WAV clips
│   └── SoundClip.java         javax.sound.sampled wrapper; degrades gracefully if file missing
│
├── utils/
│   ├── Constants.java         All magic numbers — window, physics, colours, paths
│   ├── ParticleSystem.java    Jump puffs, death burst, coin sparkle, win leaf confetti
│   ├── AnimationFrame.java    Easing functions (easeOut, etc.)
│   └── SpriteLoader.java      Image loader utility
│
└── main/
    ├── Main.java              JavaFX Application entry point
    └── GameWindow.java        Stage manager — showMenu() / showGame()

assets/
  levels/   level1.txt  level2.txt  level3.txt
  audio/    jump.wav  death.wav  coin.wav  win.wav  bgmusic.wav

data/
  scores.txt   (auto-created on first run)

libs/
  javafx-sdk/lib/   (you provide this)
```

---

## OOP Concepts Demonstrated

| Concept | Implementation |
|---|---|
| **Abstraction** | `GameObject` hides coordinate/bounds logic; `Obstacle` hides scroll logic; 4 interfaces define contracts without implementation |
| **Encapsulation** | All mutable state is private; singletons expose controlled APIs; `Constants` centralises all magic numbers |
| **Inheritance** | `Player → GameObject`; `Spike / Block / FlyingObstacle → Obstacle → GameObject`; `Coin → Collectible → GameObject` |
| **Polymorphism** | `render()` produces entirely different visuals per subclass at runtime; `collect()` differs per collectible; `Collidable.isCollidingWith()` is a default interface method used across unrelated classes |
| **Factory Pattern** | `ObstacleFactory.create(type, x, y, speed)` and `CollectibleFactory.create(...)` decouple object creation from the caller |
| **Singleton Pattern** | `GameEngine`, `ScoreManager`, `SoundManager` — each enforces one instance via private constructor + static `getInstance()` |
| **Observer Pattern** | `BeatMapper` fires `BeatListener` callbacks; `HUD` subscribes to receive beat pulses without polling |
| **Strategy (implicit)** | `PhysicsEngine` is a stateless static utility operating on `Player` — physics logic is swappable independently of the entity |

---

## Audio

All 5 sound effects are generated programmatically by `SoundGenerator.java` using pure sine-wave math — no external audio assets needed:

| File | Description |
|---|---|
| `jump.wav` | Quick upward frequency sweep |
| `death.wav` | Descending buzzy wail |
| `coin.wav` | Bright metallic ding |
| `win.wav` | 4-note ascending fanfare (C → E → G → C) |
| `bgmusic.wav` | 128 BPM loop — kick, snare, hi-hat, bass line, arpeggio |

To regenerate:
```
javac SoundGenerator.java && java SoundGenerator
```

If any file is missing, `SoundClip` sets `valid = false` and all calls become silent no-ops — the game never crashes due to audio.

---

## Level File Format

```
NAME=Void Passage
BPM=110
SONG=assets/audio/bgmusic.wav
LENGTH=6000

# BEAT, TYPE, X, Y
1,  SPIKE,    700,    0
3,  COIN,     900,  -80
5,  FLYING,  1100, -120
8,  BLOCK,   1400,    0
10, SPIKE_CEIL, 1600, 0
```

**Types:** `SPIKE` `SPIKE_CEIL` `BLOCK` `BLOCK_TALL` `FLYING` `COIN`

`Y = 0` means ground level. Negative Y values place obstacles/coins higher up.

---

## Score Persistence

`data/scores.txt` is created automatically. Format:

```
Level Name|bestPercent|attempts|coins
Void Passage|87.3|4|12
```

---

*JUNGLE DASH — Built with Java 25 + JavaFX 21.0.5. Zero external dependencies.*
