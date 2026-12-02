package main.rules;

import main.model.board.Board;
import main.model.board.Position;
import main.model.piece.Piece;
import main.util.BoardConstants;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class KingMoveValidator implements MoveValidator {

    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},          {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    private final Set<Position> initialEmptySquares;

    public KingMoveValidator(Set<Position> initialEmptySquares) {
        this.initialEmptySquares = initialEmptySquares;
    }

    @Override
    public List<Position> getLegalMoves(Board board, Piece king) {
        Position from = king.getPosition();
        Set<Position> moves = new LinkedHashSet<>();

        // Одна клетка в любую сторону, обычное взятие.
        for (int[] dir : DIRECTIONS) {
            Position to = from.offset(dir[0], dir[1]);
            if (!board.isInside(to)) continue;

            Piece target = board.getPiece(to);

            if (target == null || target.getColor() != king.getColor()) {
                moves.add(to);
            }
        }

        // Из центра король может прыгнуть на поле,
        // которое было пустым в начале игры.
        if (BoardConstants.CENTER_SQUARES.contains(from)) {
            for (Position to : initialEmptySquares) {
                if (board.isEmpty(to)) {
                    moves.add(to);
                }
            }
        }

        return new ArrayList<>(moves);
    }
}