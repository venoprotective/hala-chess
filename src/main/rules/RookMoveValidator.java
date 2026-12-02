package main.rules;

import main.model.board.Board;
import main.model.board.Position;
import main.model.piece.Piece;

import java.util.List;

public class RookMoveValidator implements MoveValidator {

    @Override
    public List<Position> getLegalMoves(Board board, Piece piece) {
        return ZoneCrossingTraverser.traverse(
                board,
                piece.getPosition(),
                piece,
                true
        );
    }
}