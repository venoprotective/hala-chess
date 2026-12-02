package main.test;

import main.model.board.Position;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PositionTest {
    @Test
    void toStringIsAlgebraic() {
        assertEquals("a1", new Position(0, 0).toString());
        assertEquals("j10", new Position(9, 9).toString());
        assertEquals("e5", new Position(4, 4).toString());
    }

    @Test
    void equalsAndHashCode() {
        assertEquals(new Position(3, 7), new Position(3, 7));
        assertEquals(new Position(3, 7).hashCode(), new Position(3, 7).hashCode());
    }
}