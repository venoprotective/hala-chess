package main.rules;

import main.model.board.Board;
import main.model.board.Position;
import main.model.board.Zone;
import main.model.piece.Piece;

import java.util.ArrayList;
import java.util.List;

public final class ZoneCrossingTraverser {

    private static final int[][] STRAIGHT = {
            {1, 0}, {-1, 0},
            {0, 1}, {0, -1}
    };

    private static final int[][] DIAGONAL = {
            {1, 1}, {1, -1},
            {-1, 1}, {-1, -1}
    };

    private ZoneCrossingTraverser() {}

    public static List<Position> traverse(
            Board board, Position from, Piece piece, boolean rook) {

        List<Position> moves = new ArrayList<>();
        Zone startZone = board.zoneAt(from);

        // Определяем тип движения в начале хода.
        boolean diagonal = rook
                ? startZone == Zone.MIDDLE
                : startZone == Zone.CORNER;

        for (int[] dir : diagonal ? DIAGONAL : STRAIGHT) {

            Position next = from.offset(dir[0], dir[1]);

            Zone previousZone = startZone;
            int crossings = 0;

            while (board.isInside(next)) {

                Zone zone = board.zoneAt(next);

                // Нельзя пересекать границу дважды.
                if (zone != previousZone) {
                    crossings++;

                    if (crossings > 1) {
                        break;
                    }
                }

                Piece target = board.getPiece(next);

                // Своя фигура блокирует путь.
                if (target != null
                        && target.getColor() == piece.getColor()) {
                    break;
                }

                moves.add(next);

                // Чужую фигуру можно взять,
                // но двигаться дальше нельзя.
                if (target != null) {
                    break;
                }

                previousZone = zone;
                next = next.offset(dir[0], dir[1]);
            }
        }

        return moves;
    }

    // Маршрут для подсветки в интерфейсе.
    public static List<Position> pathForMove(
            Board board, Position from, Position to,
            Piece piece, boolean rook) {

        if (traverse(board, from, piece, rook).contains(to)) {
            return List.of(from, to);
        }

        return List.of();
    }
}