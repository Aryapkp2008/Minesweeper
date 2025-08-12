# Java Minesweeper Game

A simple implementation of the classic Minesweeper game using Java and Swing.

## Features

- Three difficulty levels: Beginner, Intermediate, and Expert
- Timer to track your solving time
- Mine counter
- Left-click to reveal cells, right-click to flag potential mines
- Auto-reveal of adjacent empty cells
- Game over detection (win or lose)

## How to Play

1. Left-click on a cell to reveal it
2. Right-click on a cell to flag it as a potential mine
3. The numbers on revealed cells indicate how many mines are adjacent to that cell
4. Use the numbers as clues to determine where the mines are
5. Flag all mines and reveal all non-mine cells to win the game
6. If you reveal a mine, the game is over

## Controls

- Left-click: Reveal a cell
- Right-click: Flag/unflag a cell as a potential mine
- New Game button: Start a new game
- Difficulty dropdown: Change the difficulty level (Beginner, Intermediate, Expert)

## Compilation and Running

To compile the game:

```
javac -d bin src/*.java
```

To run the game:

```
java -cp bin Minesweeper
```

## Requirements

- Java Development Kit (JDK) 8 or higher 