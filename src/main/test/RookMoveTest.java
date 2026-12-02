package main.test;

import main.game.Game;
import main.model.board.Position;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RookMoveTest {

    @Test
    void rookInCornerMovesOrthogonally() {

        Game game = new Game();

        Position rookPosition = new Position(2, 0);

        // Изначально ладья заблокирована своими фигурами.
        assertTrue(
                game.legalMoves(rookPosition).isEmpty()
        );

        // Освобождаем клетку b3.
        game.makeMove(
                new Position(2, 1),
                new Position(4, 3)
        );

        var moves = game.legalMoves(rookPosition);

        // b3 свободна.
        assertTrue(
                moves.contains(new Position(2, 1))
        );

        // a2 занята своим слоном.
        assertFalse(
                moves.contains(new Position(1, 0))
        );

        // b2 занята своей фигурой.
        assertFalse(
                moves.contains(new Position(1, 1))
        );
    }
}