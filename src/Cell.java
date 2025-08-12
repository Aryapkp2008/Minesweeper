import javax.swing.*;
import java.awt.*;

import java.io.Serializable;

public class Cell extends JButton {
    private static final long serialVersionUID = 1L;
    private int row;
    private int col;
    private boolean isMine;
    private boolean isRevealed;
    private boolean isFlagged;
    private int adjacentMines;

    // Renderer interface and field
    public interface CellRenderer extends Serializable {
        void render(boolean revealed, boolean flagged, boolean mine, int adjacent);
    }
    private transient CellRenderer renderer;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.isMine = false;
        this.isRevealed = false;
        this.isFlagged = false;
        this.adjacentMines = 0;
        this.setPreferredSize(new Dimension(30, 30));
        this.setMargin(new Insets(0, 0, 0, 0));
        this.setFont(new Font("Arial", Font.BOLD, 12));
        this.setFocusPainted(false);
        this.setBorderPainted(true);
        this.setContentAreaFilled(true);
        this.setOpaque(true);
    }
    
    // Custom serialization handling
    private void writeObject(java.io.ObjectOutputStream out) throws java.io.IOException {
        out.defaultWriteObject();
    }
    
    private void readObject(java.io.ObjectInputStream in) throws java.io.IOException, ClassNotFoundException {
        in.defaultReadObject();
        // Restore transient UI properties after deserialization
        this.setPreferredSize(new Dimension(30, 30));
        this.setMargin(new Insets(0, 0, 0, 0));
        this.setFont(new Font("Arial", Font.BOLD, 12));
        this.setFocusPainted(false);
        this.setBorderPainted(true);
        this.setContentAreaFilled(true);
        this.setOpaque(true);
    }

    public void setRenderer(CellRenderer renderer) {
        this.renderer = renderer;
        updateRender();
    }

    public void updateRender() {
        if (renderer != null) {
            renderer.render(isRevealed, isFlagged, isMine, adjacentMines);
        }
    }

    public boolean isMine() {
        return isMine;
    }

    public void setMine(boolean mine) {
        isMine = mine;
    }

    public boolean isRevealed() {
        return isRevealed;
    }

    public void setRevealed(boolean revealed) {
        isRevealed = revealed;
        updateRender();
    }

    public boolean isFlagged() {
        return isFlagged;
    }

    public void setFlagged(boolean flagged) {
        isFlagged = flagged;
        updateRender();
    }

    public int getAdjacentMines() {
        return adjacentMines;
    }

    public void setAdjacentMines(int adjacentMines) {
        this.adjacentMines = adjacentMines;
        updateRender();
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public void reveal() {
        if (!isRevealed && !isFlagged) {
            isRevealed = true;
            updateRender();
        }
    }

    public void toggleFlag() {
        if (!isRevealed) {
            isFlagged = !isFlagged;
            updateRender();
        }
    }

    public void reset() {
        isMine = false;
        isRevealed = false;
        isFlagged = false;
        adjacentMines = 0;
        setText("");
        setBackground(null);
        setForeground(Color.BLACK);
        updateRender();
    }
}