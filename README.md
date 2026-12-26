# WormGameJavaOOP

Java 21 + JavaFX 21 (MVC) simulation of the children's board game
**Da ist der Wurm drin** ("There's a worm in it"). Hot-seat multiplayer:
2–4 players share one device.

## Game rules (implemented)

- **Players**: 2–4, each controls one worm in its own parallel lane.
- **Hidden track**: a solid soil lid covers the lanes. Worms are visible only
  through the viewing windows at spaces **10** and **20**, or when a head
  breaks through the finish line at space **30**.
- **Color die** (6 faces, one per color: Blue, Yellow, Red, Green, Orange,
  Purple). The rolled color selects which color's pile to draw a block from.
- **Segment supply (`SegmentPool`)**: each `WormColor` has its own pile of
  `WormSegment(color, length)` blocks. When the game starts, each color's pile
  size is randomly chosen from **4 to 10 blocks**, and every block gets a
  random length from **1 to 6**, so both count and length distribution are
  randomized per game. Each pile is shuffled. `WormColor` itself has no length;
  lengths live only on `WormSegment`.
- **Minimum supply guarantee**: when initializing the pool for `P` players and
  track length `L`, the total length of all blocks is checked against
  `P * (L - 1) + 1`. If below that threshold, random segments (random color,
  length 1–6) are added until the threshold is met, then each pile is shuffled.
  This guarantees a winner can always be produced.
- **Growing**: the drawn segment is added **behind the previous blocks** (at
  the back of the worm), pushing the head forward by that segment's length
  (head position = sum of all segment lengths).
- **Empty pile rule**: if a player rolls a color whose pile is empty, the die
  is re-rolled from the remaining non-empty colors.
- **Exhausted supply fallback**: if **all** piles are empty before any worm
  reaches the finish line, the worm(s) farthest along the track win
  immediately (ties are possible). The UI shows the remaining block count per
  color.
- **Viewing windows**: crossing a window uses `headPosition >= windowPosition`
  (a long segment cannot skip a window). The first worm to reach a window
  resolves all bets placed on that window.
- **Winning**: immediately after growing, if `headPosition >= finishLine` (30),
  that player wins.
- **Betting tokens (bonus feature)**: each player starts with a **Daisy**
  token (first window) and a **Strawberry** token (second window). Before
  rolling, a player may place an unused token on any worm lane. When the first
  worm reaches that window, each correct bettor gains **+1 bonus point** and a
  special **white pattern block** added to the bettor's own worm:
  - Daisy bet → white **Daisy** block, length **1**
  - Strawberry bet → white **Strawberry** block, length **2**

  Betting is optional; bonus points do not affect who wins the race, but the
  reward block increases the bettor's head position (and can even push the
  bettor through the finish line).
- **Segment supply**: finite per color (random 4–10 blocks each, lengths 1–6);
  empty colors are re-rolled; if all piles are empty, the farthest worm(s) win
  immediately.
- **Overshoot**: allowed; the worm head position is the full sum of segments
  (e.g. 31 >= 30 wins).

## Architecture (strict MVC)

```
src/main/java/com/wurm/
├── Main.java                     entry point (JavaFX; --console for text UI)
├── ConsoleMain.java              console entry point
├── model/                        pure Java, no JavaFX imports
│   ├── WormColor.java            six die colors (no length)
│   ├── WormSegment.java          color + explicit length block (or white pattern block)
│   ├── SegmentPattern.java       NONE / DAISY / STRAWBERRY reward block patterns
│   ├── SegmentPool.java          shuffled per-color piles (4–10 blocks, lengths 1–6), minimum-supply check, draw + counts
│   ├── Worm.java                 newest block at the back, headPosition = sum
│   ├── Track.java                finishLine 30, windows [10, 20]
│   ├── Die.java                  color die abstraction
│   ├── ColorDie.java             six-sided color die (testable via Random)
│   ├── BetToken.java             DAISY (window 0), STRAWBERRY (window 1)
│   ├── Bet.java                  bettor + token + target worm
│   ├── BetResult.java            immutable outcome of one resolved bet
│   ├── Player.java               name, worm, tokens, bonus points
│   ├── Game.java                 turn order, pool draw, windows, bets, win
│   ├── GamePhase.java            SETUP / IN_PROGRESS / FINISHED
│   └── TurnResult.java           immutable result of one roll
├── controller/
│   └── GameController.java       creates games, bets, plays turns
└── view/                         JavaFX UI (+ console fallback)
    ├── MainApp.java              JavaFX application, screen switching
    ├── SetupView.java            2–4 players, names, color-die legend
    ├── GameView.java             board, die, supply bar, betting bar, peek toggle, overlay
    ├── BoardView.java            lanes + soil lid + worm segment nodes + confetti
    ├── DieView.java              color die
    ├── AnimationHelper.java      die wobble, worm push, lid fade
    ├── BackgroundMusic.java      loops /sounds/RandomDice.mp3 (javafx-media)
    ├── SoundEffects.java         dice_roll / worm_push / game_win wav clips
    ├── UiColors.java             segment and player colors
    └── ConsoleView.java          text fallback / debug view
```

Tests live in `src/test/java/com/wurm/model/` (JUnit 5) plus
`src/test/java/com/wurm/controller/`.

## JavaFX animations

- **Die roll**: `RotateTransition` wobble + `Timeline` cycling random colors,
  settling on the rolled color and calling an `onFinished` callback.
- **Worm push**: each worm is a node made of colored rectangular segment
  tiles. The newly added segment + head slide right by
  `length * PIXELS_PER_UNIT` using a `TranslateTransition` with `EASE_OUT`.
- **Soil lid**: `StackPane` overlay whose lid is built with
  `Shape.subtract(...)` to cut out the two viewing windows and the finish
  opening. A **Peek under soil** `ToggleButton` runs a `FadeTransition` on the
  lid for demos/debugging.
- **Winner**: confetti on a top canvas + fading winner overlay with roll count
  and bonus points; **Play Again** / **Change Players**.
- **Controls**: click **Roll the die** or press **Space** / **Enter**. The
  **Restart** button in the header starts a fresh game with the same players
  (new shuffled supply) at any time while playing.
- **Background music**: `sounds/RandomDice.mp3` loops for the whole app via
  JavaFX Media (`javafx-media`); it is bundled in the jar and app image.
- **Sound effects**: `dice_roll.wav` plays when the die is rolled,
  `worm_push.wav` when the new segment slides into place, and `game_win.wav`
  when a worm wins. All clips are bundled in the jar and app image.

## Run

Requirements: JDK 21+. Scripts download OpenJFX 21.0.13 jars into
`.tools/javafx/` on first use.

```bash
bash scripts/run.sh
```

Console mode:

```bash
bash scripts/run.sh --console
```

With Maven installed:

```bash
mvn javafx:run
```

## Test

```bash
bash scripts/test.sh
```

The script downloads the JUnit console runner into `.tools/` on first use.
With Maven installed you can also run `mvn test`.

## Build Windows executable

Requirements: JDK 21+ (with `jpackage`). Maven is not required.

```bash
bash scripts/build-exe.sh
```

This produces a standalone app image at `dist/WormGame/WormGame.exe` with
JavaFX bundled (no installer or WiX needed). If `javac` is not on your `PATH`,
set `JAVA_HOME` to your JDK installation first.
