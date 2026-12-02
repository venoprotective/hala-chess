package main.rules;

import main.model.board.Board;
import main.model.board.Position;
import main.model.board.Zone;
import main.model.piece.Color;
import main.model.piece.Piece;

import java.util.ArrayList;
import java.util.List;

public class PawnMoveValidator implements MoveValidator {

    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    @Override
    public List<Position> getLegalMoves(Board board, Piece pawn) {
        Position from = pawn.getPosition();
        List<Position> moves = new ArrayList<>();
        Color color = pawn.getColor();

        boolean ownCorner = board.zoneAt(from) == Zone.CORNER
                && ((color == Color.WHITE) == (from.row() < board.size() / 2));

        // Движение пешки в своём углу
        if (ownCorner) {
            int dr = color == Color.WHITE ? 1 : -1;
            int dc = from.col() < board.size() / 2 ? 1 : -1;

            Position first = from.offset(dr, dc);

            if (!board.isEmpty(first)) {
                return moves;
            }

            moves.add(first);

            // Первый ход на две клетки
            if (!pawn.hasMoved()
                    && board.zoneAt(first) == board.zoneAt(from)) {

                Position second = first.offset(dr, dc);

                if (board.isEmpty(second)) {
                    moves.add(second);
                }
            }

            return moves;
        }

        // В средней зоне и углах противника
        // пешка ходит и рубит на одну клетку
        // в любом направлении.
        for (int[] dir : DIRECTIONS) {
            Position to = from.offset(dir[0], dir[1]);

            if (!board.isInside(to)) {
                continue;
            }

            Piece target = board.getPiece(to);

            if (target == null || target.getColor() != color) {
                moves.add(to);
            }
        }

        return moves;
    }
}