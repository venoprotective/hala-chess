package main.initial;

import main.model.board.Board;
import main.model.board.Position;
import main.model.piece.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class InitialSetup {

    private static final List<Object[]> WHITE = List.of(
            new Object[]{PieceType.KING,   0, 0},
            new Object[]{PieceType.KING,   0, 9},
            new Object[]{PieceType.ROOK,   2, 0},
            new Object[]{PieceType.ROOK,   1, 1},
            new Object[]{PieceType.ROOK,   0, 2},
            new Object[]{PieceType.ROOK,   0, 8},
            new Object[]{PieceType.ROOK,   1, 9},
            new Object[]{PieceType.BISHOP, 1, 0},
            new Object[]{PieceType.BISHOP, 0, 1},
            new Object[]{PieceType.BISHOP, 0, 7},
            new Object[]{PieceType.BISHOP, 1, 8},
            new Object[]{PieceType.BISHOP, 2, 9},
            new Object[]{PieceType.PAWN,   3, 0},
            new Object[]{PieceType.PAWN,   2, 1},
            new Object[]{PieceType.PAWN,   1, 2},
            new Object[]{PieceType.PAWN,   0, 3},
            new Object[]{PieceType.PAWN,   0, 6},
            new Object[]{PieceType.PAWN,   1, 7},
            new Object[]{PieceType.PAWN,   2, 8},
            new Object[]{PieceType.PAWN,   3, 9}
    );

    private static final List<Object[]> BLACK = List.of(
            new Object[]{PieceType.KING,   9, 9},
            new Object[]{PieceType.KING,   9, 0},
            new Object[]{PieceType.ROOK,   7, 9},
            new Object[]{PieceType.ROOK,   8, 8},
            new Object[]{PieceType.ROOK,   9, 7},
            new Object[]{PieceType.ROOK,   9, 1},
            new Object[]{PieceType.ROOK,   8, 0},
            new Object[]{PieceType.BISHOP, 8, 9},
            new Object[]{PieceType.BISHOP, 9, 8},
            new Object[]{PieceType.BISHOP, 9, 2},
            new Object[]{PieceType.BISHOP, 8, 1},
            new Object[]{PieceType.BISHOP, 7, 0},
            new Object[]{PieceType.PAWN,   6, 9},
            new Object[]{PieceType.PAWN,   7, 8},
            new Object[]{PieceType.PAWN,   8, 7},
            new Object[]{PieceType.PAWN,   9, 6},
            new Object[]{PieceType.PAWN,   9, 3},
            new Object[]{PieceType.PAWN,   8, 2},
            new Object[]{PieceType.PAWN,   7, 1},
            new Object[]{PieceType.PAWN,   6, 0}
    );

    private InitialSetup() { }

    public static void applyTo(Board board) {
        place(board, WHITE, Color.WHITE);
        place(board, BLACK, Color.BLACK);
    }

    private static void place(Board board, List<Object[]> specs, Color color) {
        for (Object[] spec : specs) {
            PieceType type = (PieceType) spec[0];
            int row = (int) spec[1];
            int col = (int) spec[2];
            Piece piece = create(type, color);
            board.placePiece(piece, new Position(row, col));
        }
    }

    private static Piece create(PieceType type, Color color) {
        return switch (type) {
            case KING -> new King(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case PAWN -> new Pawn(color);
        };
    }

    /** Клетки, свободные в начале партии (для телепорта короля). */
    public static Set<Position> initialEmptySquares() {
        Set<Position> occupied = new HashSet<>();
        for (Object[] s : WHITE) occupied.add(new Position((int) s[1], (int) s[2]));
        for (Object[] s : BLACK) occupied.add(new Position((int) s[1], (int) s[2]));
        Set<Position> empty = new HashSet<>();
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                Position p = new Position(r, c);
                if (!occupied.contains(p)) empty.add(p);
            }
        }
        return empty;
    }
}