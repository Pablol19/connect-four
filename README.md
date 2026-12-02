# Connect Four

CSCI 4448/5448 project - Pablo Roig

Connect Four for the console, written in Java. You can play against a friend or against the computer (easy, medium or hard). You can undo moves, see the move history, and if you quit in the middle of a game it gets saved so you can keep playing later.

## How to run

You need JDK 25.

```
./gradlew -q --console=plain run
```

(On Windows it's `gradlew.bat`.)

During the game type a column number (1-7) to drop a disc. Other commands:
- `u` undo
- `h` show the move history
- `q` save and quit

The game is saved in `saves/game.properties`. Next time you run it, the menu lets you resume it.

## Tests and coverage

```
./gradlew check
```

This runs the JUnit tests and JaCoCo. The build fails if less than 50% of the methods in the model code are tested (the console UI and `Main` don't count). The report ends up in `build/reports/jacoco/test/html/index.html`.

## Patterns

- **Strategy**: the computer's difficulty. `MoveStrategy` has three versions: `RandomStrategy` (easy), `GreedyStrategy` (medium) and `MinimaxStrategy` (hard). `ComputerPlayer` uses whichever one it gets.
- **Command**: every move is a `DropDiscCommand` with `execute()` and `undo()`. They're kept in `CommandHistory`, which is how undo and the history work.
- **Observer**: `Game` tells its `GameListener`s when a move is played, undone or the game ends. `ConsoleView` prints the board and `AutoSaver` saves the game, so `Game` doesn't know about either of them.
- **Factory Method**: each `Difficulty` creates its own strategy with `createStrategy()`, so there's no switch on the difficulty.
- **Memento**: `Game.createMemento()` saves the moves played into a `GameMemento`, and `Game.restore()` replays them to load a game.

## Other things

- Dependency injection: objects get what they need through the constructor and everything is created in `Main`. That makes testing easy: the tests use a fake player, a fake strategy and an in-memory save.
- Coding to interfaces: `Player`, `MoveStrategy`, `WinDetector`, `HumanInput`, `GameListener`, `GameRepository`.
- Polymorphism: the game just calls `takeTurn()` on whoever's turn it is, human or computer. The console commands and menu options are stored in a map/list instead of a long if-else.
