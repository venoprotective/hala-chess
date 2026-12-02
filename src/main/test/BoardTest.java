package main.test;


import main.initial.InitialSetup;
import main.model.board.Board;
import main.model.piece.Color;
import main.model.piece.PieceType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BoardTest {
    @Test
    void initialSetupHasAllPieces() {
        Board b = new Board();
        InitialSetup.applyTo(b);
        assertEquals(2, b.countPieces(Color.WHITE, PieceType.KING));
        assertEquals(5, b.countPieces(Color.WHITE, PieceType.ROOK));
        assertEquals(5, b.countPieces(Color.WHITE, PieceType.BISHOP));
        assertEquals(8, b.countPieces(Color.WHITE, PieceType.PAWN));
        assertEquals(2, b.countPieces(Color.BLACK, PieceType.KING));
        assertEquals(5, b.countPieces(Color.BLACK, PieceType.ROOK));
        assertEquals(5, b.countPieces(Color.BLACK, PieceType.BISHOP));
        assertEquals(8, b.countPieces(Color.BLACK, PieceType.PAWN));
    }

    @Test
    void initialEmptySquaresCount() {
        // 100 - 40 = 60
        assertEquals(60, InitialSetup.initialEmptySquares().size());
    }
}