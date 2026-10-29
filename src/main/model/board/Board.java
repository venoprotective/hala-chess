package main.model.board;

import main.util.BoardConstants;

public class Board {
    private final int size;
    private final Cell[][] cells;

    public Board() { this(BoardConstants.SIZE); }

    public Board(int size) {
        this.size = size;
        this.cells = new Cell[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Zone zone = BoardConstants.isMiddle(r, c) ? Zone.MIDDLE : Zone.CORNER;
                cells[r][c] = new Cell(new Position(r, c), zone);
            }
        }
    }

    public int size() { return size; }
    public boolean isInside(Position p) { return p.isInside(size); }
    public Cell getCell(Position p) { return cells[p.row()][p.col()]; }
    public Zone zoneAt(Position p) { return getCell(p).getZone(); }
}