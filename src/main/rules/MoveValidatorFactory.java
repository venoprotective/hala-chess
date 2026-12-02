package main.rules;

import main.model.board.Position;
import main.model.piece.PieceType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public class MoveValidatorFactory {

    private final Map<PieceType, MoveValidator> validators =
            new EnumMap<>(PieceType.class);

    public MoveValidatorFactory(Set<Position> initialEmptySquares) {

        validators.put(PieceType.KING,
                new KingMoveValidator(initialEmptySquares));

        validators.put(PieceType.ROOK,
                new RookMoveValidator());

        validators.put(PieceType.BISHOP,
                new BishopMoveValidator());

        validators.put(PieceType.PAWN,
                new PawnMoveValidator());
    }

    public MoveValidator get(PieceType type) {

        MoveValidator validator = validators.get(type);

        if (validator == null) {
            throw new IllegalArgumentException(
                    "Нет валидатора для " + type
            );
        }

        return validator;
    }
}