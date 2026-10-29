package main.model.piece;

public class Rook extends Piece {
    public Rook(Color color) { super(color, PieceType.ROOK); }

    @Override
    public String shortName() {
        return getColor() == Color.WHITE ? "R" : "r";
    }
}