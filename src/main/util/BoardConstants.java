package main.util;

import main.model.board.Position;

import java.util.List;

public final class BoardConstants {
    public static final int SIZE = 10;
    public static final int CORNER_SIZE = 4;

    /** 4 центральных поля: e5, f5, e6, f6 */
    public static final List<Position> CENTER_SQUARES = List.of(
            new Position(4, 4), new Position(4, 5),
            new Position(5, 4), new Position(5, 5)
    );

    private BoardConstants() { }

    /** Средняя зона: крест: строки 4–5 или столбцы 4–5 */
    public static boolean isMiddle(int row, int col) {
        return row == 4 || row == 5 || col == 4 || col == 5;
    }
}