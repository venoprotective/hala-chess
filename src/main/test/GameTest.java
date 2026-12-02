package main.test;

import main.game.Game;
import main.model.board.Position;
import main.game.GameStatus;
import main.model.piece.Color;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameTest {
    @Test
    void turnSwitchesAfterMove() {
        Game g = new Game();
        g.makeMove(new Position(2, 1), new Position(4, 3)); // b3 -> d5
        assertEquals(Color.BLACK, g.getCurrentPlayer());
        assertEquals(GameStatus.IN_PROGRESS, g.getStatus());
        assertEquals(1, g.getHistory().size());
    }

    @Test
    void cannotMoveEnemyPiece() {
        Game g = new Game();
        assertThrows(RuntimeException.class,
                () -> g.makeMove(new Position(6, 9), new Position(5, 9))); // чёрная пешка при ходе белых
    }
}