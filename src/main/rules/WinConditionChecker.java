package main.rules;

import main.game.GameStatus;
import main.model.board.Board;
import main.model.board.Position;
import main.model.piece.Color;
import main.model.piece.PieceType;
import main.util.BoardConstants;

import java.util.HashSet;
import java.util.List;

public class WinConditionChecker {

    public GameStatus check(Board board) {
        int whiteKings = (int) board.countPieces(Color.WHITE, PieceType.KING);
        int blackKings = (int) board.countPieces(Color.BLACK, PieceType.KING);

        if (whiteKings == 0) return GameStatus.BLACK_WINS;
        if (blackKings == 0) return GameStatus.WHITE_WINS;

        if (whiteKings == 2 && bothKingsOnCenter(board, Color.WHITE)) return GameStatus.WHITE_WINS;
        if (blackKings == 2 && bothKingsOnCenter(board, Color.BLACK)) return GameStatus.BLACK_WINS;

        // обоим не хватает по королю — ничья
        if (whiteKings < 2 && blackKings < 2) return GameStatus.DRAW;

        return GameStatus.IN_PROGRESS;
    }

    private boolean bothKingsOnCenter(Board board, Color color) {
        List<Position> kings = board.findAllPositions(color, PieceType.KING);
        if (kings.size() != 2) return false;
        return new HashSet<>(BoardConstants.CENTER_SQUARES).containsAll(kings);
    }

    /** Проверка "Гала" — под боем ли хотя бы один король цвета. */
    public boolean isKingInCheck(Board board, Color kingColor, MoveValidatorFactory factory) {
        List<Position> kings = board.findAllPositions(kingColor, PieceType.KING);
        for (Position kingPos : kings) {
            for (int r = 0; r < board.size(); r++) {
                for (int c = 0; c < board.size(); c++) {
                    Position from = new Position(r, c);
                    var piece = board.getPiece(from);
                    if (piece == null || piece.getColor() == kingColor) continue;
                    var validator = factory.get(piece.getType());
                    if (validator.getLegalMoves(board, piece).contains(kingPos)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}