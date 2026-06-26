# Snake

A classic Snake game written in Clojure, rendered in a desktop window with
[Quil](http://quil.info/) (a Clojure wrapper over Processing).

Steer the snake to eat food and grow. The game ends if you run into a wall or
into your own body.

## Gameplay

- **Move:** Arrow keys or `W` `A` `S` `D`
- **Eat:** Run the snake's head over the red food to grow and score a point
- **Avoid:** Walls and your own body — hitting either ends the game
- **Restart:** Press `R` at any time (including on the Game Over screen)
- **Quit:** Close the window

The snake cannot instantly reverse 180° into itself, and turns are applied one
per move, so a fast double-tap won't fold it back on itself.

## Requirements

- **Java** 11+ (developed and tested on Java 25)
- **Clojure CLI** (`clojure` / `clj`) — see the
  [official install guide](https://clojure.org/guides/install_clojure)

Dependencies (Clojure and Quil/Processing) are declared in `deps.edn` and are
downloaded automatically on first run.

## Running

From the project root:

```bash
clojure -M:run
```

A 600×600 window titled **"Snake"** will open. The first launch is slower while
the Quil/Processing jars download from Maven/Clojars; subsequent runs start
quickly.

You can also start a REPL and launch it manually:

```bash
clojure
```
```clojure
(require 'snake.core)
(snake.core/-main)
```

## Project structure

```
snake-game-clojure/
├── deps.edn            ; dependencies + the :run alias
├── README.md
└── src/
    └── snake/
        └── core.clj    ; the whole game
```

## How it works

The game is built in Quil's **functional mode** (`quil.middleware/fun-mode`):
the entire game state is a single immutable map threaded through pure
functions.

- The board is a **30×30 grid** of cells (each 20px → a 600×600 window).
- State map keys: `:snake` (vector of `[x y]` cells, head first), `:dir` /
  `:next-dir` (heading vectors), `:food`, `:score`, `:game-over?`.
- `update-state` advances one cell per frame; the frame rate (10 fps) sets the
  snake's speed.
- Input only **queues** the next direction; the turn is committed once per tick,
  which prevents unfair self-reversals.

## Possible next steps

- Speed up as the score climbs
- Persist a high score
- Pause key
- Start / Game Over menus
