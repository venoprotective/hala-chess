package main.model.piece;

public class King extends Piece {
    public King(Color color) { super(color, PieceType.KING); }

    @Override
    public String shortName() {
        return getColor() == Color.WHITE ? "K" : "k";
    }
}