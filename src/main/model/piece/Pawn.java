package main.model.piece;

public class Pawn extends Piece {
    public Pawn(Color color) { super(color, PieceType.PAWN); }

    @Override
    public String shortName() {
        return getColor() == Color.WHITE ? "P" : "p";
    }
}