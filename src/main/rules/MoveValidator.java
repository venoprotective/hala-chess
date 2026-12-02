package main.rules;

import main.model.board.Board;
import main.model.board.Position;
import main.model.piece.Piece;

import java.util.List;

public interface MoveValidator {

    List<Position> getLegalMoves(Board board, Piece piece);
}