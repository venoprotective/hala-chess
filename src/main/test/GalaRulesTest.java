package main.test;

import main.game.*;
import main.model.board.*;
import main.model.piece.*;
import main.rules.*;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

public class GalaRulesTest {

    private Position p(String cell) {
        return new Position(
                Integer.parseInt(cell.substring(1)) - 1,
                cell.charAt(0) - 'a'
        );
    }

    private void put(Board board, Piece piece, String cell) {
        board.placePiece(piece, p(cell));
    }

    @Test
    void rookMovesStraightFromCorner() {
        Board b = new Board();
        Rook rook = new Rook(Color.WHITE);

        put(b, rook, "d7");
        put(b, new Pawn(Color.BLACK), "a7");
        put(b, new Pawn(Color.BLACK), "f7");

        var moves = new RookMoveValidator().getLegalMoves(b, rook);

        assertTrue(moves.contains(p("a7")));
        assertTrue(moves.contains(p("f7")));
        assertFalse(moves.contains(p("f6")));
        assertFalse(moves.contains(p("g5")));

        assertEquals(
                List.of(p("d7"), p("f7")),
                ZoneCrossingTraverser.pathForMove(
                        b, p("d7"), p("f7"), rook, true)
        );
    }

    @Test
    void bishopCapturesInMiddle() {
        Board b = new Board();
        Bishop bishop = new Bishop(Color.WHITE);

        put(b, bishop, "e5");
        put(b, new Rook(Color.BLACK), "h5");
        put(b, new Pawn(Color.BLACK), "e9");

        var moves = new BishopMoveValidator().getLegalMoves(b, bishop);

        assertTrue(moves.contains(p("h5")));
        assertTrue(moves.contains(p("e9")));
        assertFalse(moves.contains(p("i5")));
        assertFalse(moves.contains(p("f6")));
    }

    @Test
    void bishopDoesNotTurnWhileCrossingBorder() {
        Board b = new Board();
        Bishop bishop = new Bishop(Color.BLACK);

        put(b, bishop, "i10");

        var moves = new BishopMoveValidator().getLegalMoves(b, bishop);

        assertTrue(moves.contains(p("f7")));
        assertFalse(moves.contains(p("e7")));
        assertFalse(moves.contains(p("f6")));
    }

    @Test
    void movementChangesOnNextTurn() {
        Board b = new Board();
        Rook rook = new Rook(Color.WHITE);

        put(b, rook, "d7");
        assertTrue(new RookMoveValidator()
                .getLegalMoves(b, rook).contains(p("f7")));

        b.removePiece(p("d7"));
        put(b, rook, "f7");

        var moves = new RookMoveValidator().getLegalMoves(b, rook);

        assertTrue(moves.contains(p("g8")));
        assertFalse(moves.contains(p("f8")));
    }

    @Test
    void cannotCrossTwoBorders() {
        Board b = new Board();
        Rook rook = new Rook(Color.WHITE);

        put(b, rook, "d7");

        var moves = new RookMoveValidator().getLegalMoves(b, rook);

        assertTrue(moves.contains(p("f7")));
        assertFalse(moves.contains(p("g7")));
    }

    @Test
    void cannotJumpOverPieces() {
        Board b = new Board();
        Rook rook = new Rook(Color.WHITE);

        put(b, rook, "d7");
        put(b, new Pawn(Color.WHITE), "c7");
        put(b, new Pawn(Color.BLACK), "e7");

        var moves = new RookMoveValidator().getLegalMoves(b, rook);

        assertFalse(moves.contains(p("c7")));
        assertFalse(moves.contains(p("a7")));
        assertTrue(moves.contains(p("e7")));
        assertFalse(moves.contains(p("f7")));
    }

    @Test
    void pawnCanCaptureInCenter() {
        Board b = new Board();
        Pawn pawn = new Pawn(Color.BLACK);

        put(b, pawn, "f6");
        put(b, new Bishop(Color.WHITE), "e5");

        assertTrue(new PawnMoveValidator()
                .getLegalMoves(b, pawn).contains(p("e5")));
    }

    @Test
    void kingCanCaptureInSameZone() {
        Game game = new Game();
        Board b = game.getBoard();

        // Убираем фигуры для отдельной проверки.
        for (int r = 0; r < b.size(); r++) {
            for (int c = 0; c < b.size(); c++) {
                b.removePiece(new Position(r, c));
            }
        }

        put(b, new King(Color.WHITE), "e5");
        put(b, new Pawn(Color.BLACK), "f5");

        assertTrue(game.legalMoves(p("e5")).contains(p("f5")));
        assertTrue(game.legalMoves(p("e5")).contains(p("b4")));
        assertFalse(game.legalMoves(p("e5")).contains(p("a4")));
    }

    @Test
    void victoryAfterSecondKingCaptured() {
        for (Color loser : Color.values()) {
            Board b = new Game().getBoard();
            WinConditionChecker checker = new WinConditionChecker();
            String rank = loser == Color.WHITE ? "1" : "10";

            b.removePiece(p("a" + rank));
            assertEquals(GameStatus.IN_PROGRESS, checker.check(b));

            b.removePiece(p("j" + rank));
            assertEquals(
                    loser == Color.WHITE ? GameStatus.BLACK_WINS
                            : GameStatus.WHITE_WINS,
                    checker.check(b)
            );
        }
    }

    @Test
    void drawWhenBothLoseKing() {
        Board b = new Game().getBoard();
        b.removePiece(p("a1"));
        b.removePiece(p("a10"));

        assertEquals(
                GameStatus.DRAW,
                new WinConditionChecker().check(b)
        );
    }
}