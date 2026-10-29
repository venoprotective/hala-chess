package main.model.board;

import main.model.piece.Color;
import main.model.piece.Piece;
import main.model.piece.PieceType;
import main.util.BoardConstants;

import java.util.ArrayList;
import java.util.List;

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

    public Piece getPiece(Position p) {
        return isInside(p) ? getCell(p).getPiece() : null;
    }

    public boolean isEmpty(Position p) {
        return isInside(p) && getCell(p).isEmpty();
    }

    public void placePiece(Piece piece, Position p) {
        getCell(p).setPiece(piece);
        piece.setPosition(p);
    }

    public Piece removePiece(Position p) {
        return getCell(p).removePiece();
    }

    public List<Position> findAllPositions(Color color, PieceType type) {
        List<Position> result = new ArrayList<>();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Piece piece = cells[r][c].getPiece();
                if (piece != null && piece.getColor() == color && piece.getType() == type) {
                    result.add(new Position(r, c));
                }
            }
        }
        return result;
    }

    public long countPieces(Color color, PieceType type) {
        return findAllPositions(color, type).size();
    }

    public void print() {
        System.out.println("   a b c d e f g h i j");
        for (int r = size - 1; r >= 0; r--) {
            System.out.printf("%2d ", r + 1);
            for (int c = 0; c < size; c++) {
                Piece p = cells[r][c].getPiece();
                System.out.print((p == null ? "." : p.shortName()) + " ");
            }
            System.out.printf("%2d%n", r + 1);
        }
        System.out.println("   a b c d e f g h i j");
    }
}