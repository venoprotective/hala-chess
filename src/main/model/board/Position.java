package main.model.board;

import java.util.Objects;

public final class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int row() { return row; }
    public int col() { return col; }

    public Position offset(int dRow, int dCol) {
        return new Position(row + dRow, col + dCol);
    }

    public boolean isInside(int size) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position p = (Position) o;
        return row == p.row && col == p.col;
    }

    @Override
    public int hashCode() { return Objects.hash(row, col); }

    @Override
    public String toString() {
        return "" + (char) ('a' + col) + (row + 1);
    }
}