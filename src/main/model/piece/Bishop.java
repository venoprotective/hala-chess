package main.model.piece;

public class Bishop extends Piece {
    public Bishop(Color color) { super(color, PieceType.BISHOP); }

    @Override
    public String shortName() {
        return getColor() == Color.WHITE ? "B" : "b";
    }
}