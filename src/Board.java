// Returns true if the cell at (row, col) is revealed
import java.util.Random;

import java.io.Serializable;

public class Board implements Serializable {
    private static final long serialVersionUID = 1L;
    private Cell[][] cells;
    private int rows;
    private int cols;
    private int numMines;
    private boolean gameOver;
    private boolean gameWon;
    private int revealedCells;

    public Board(int rows, int cols, int numMines) {
        this.rows = rows;
        this.cols = cols;
        this.numMines = numMines;
        this.gameOver = false;
        this.gameWon = false;
        this.revealedCells = 0;
        initializeBoard();
    }

    private void initializeBoard() {
        cells = new Cell[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cells[i][j] = new Cell(i, j);
            }
        }
    }

    public void placeMines(int firstRow, int firstCol) {
        Random random = new Random();
        int minesPlaced = 0;

        while (minesPlaced < numMines) {
            int row = random.nextInt(rows);
            int col = random.nextInt(cols);

            // Don't place a mine on the first clicked cell or where a mine already exists
            if ((row != firstRow || col != firstCol) && !cells[row][col].isMine()) {
                cells[row][col].setMine(true);
                minesPlaced++;
            }
        }

        // Calculate adjacent mines for each cell
        calculateAdjacentMines();
    }

    private void calculateAdjacentMines() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (!cells[i][j].isMine()) {
                    int count = countAdjacentMines(i, j);
                    cells[i][j].setAdjacentMines(count);
                }
            }
        }
    }

    private int countAdjacentMines(int row, int col) {
        int count = 0;
        for (int i = Math.max(0, row - 1); i <= Math.min(rows - 1, row + 1); i++) {
            for (int j = Math.max(0, col - 1); j <= Math.min(cols - 1, col + 1); j++) {
                if (cells[i][j].isMine()) {
                    count++;
                }
            }
        }
        return count;
    }

    public boolean revealCell(int row, int col) {
        if (gameOver || cells[row][col].isRevealed() || cells[row][col].isFlagged()) {
            return false;
        }

        cells[row][col].reveal();
        revealedCells++;

        if (cells[row][col].isMine()) {
            gameOver = true;
            revealAllMines();
            return false;
        }

        if (cells[row][col].getAdjacentMines() == 0) {
            // Reveal adjacent cells recursively if no adjacent mines
            for (int i = Math.max(0, row - 1); i <= Math.min(rows - 1, row + 1); i++) {
                for (int j = Math.max(0, col - 1); j <= Math.min(cols - 1, col + 1); j++) {
                    if (!cells[i][j].isRevealed() && !cells[i][j].isFlagged()) {
                        revealCell(i, j);
                    }
                }
            }
        }

        // Check if the game is won
        if (revealedCells == (rows * cols - numMines)) {
            gameWon = true;
            gameOver = true;
            flagAllMines();
        }

        return true;
    }

    public void toggleFlag(int row, int col) {
        if (!gameOver && !cells[row][col].isRevealed()) {
            cells[row][col].toggleFlag();
        }
    }

    private void revealAllMines() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (cells[i][j].isMine()) {
                    cells[i][j].reveal();
                }
            }
        }
    }

    private void flagAllMines() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (cells[i][j].isMine() && !cells[i][j].isFlagged()) {
                    cells[i][j].toggleFlag();
                }
            }
        }
    }

    public void resetBoard() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cells[i][j].reset();
            }
        }
        gameOver = false;
        gameWon = false;
        revealedCells = 0;
    }

    public Cell[][] getCells() {
        return cells;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isGameWon() {
        return gameWon;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean isCellFlagged(int row, int col) {
        return cells[row][col].isFlagged();
    }

    public int getNumMines() {
        return numMines;
    }

    public boolean isCellRevealed(int row, int col) {
        return cells[row][col].isRevealed();
    }

    public int getFlagCount() {
        int count = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (cells[i][j].isFlagged()) {
                    count++;
                }
            }
        }
        return count;
    }
}