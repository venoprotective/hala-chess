package main.model.move;

import main.model.board.Position;
import main.model.piece.Piece;

public class Move {
    private final Position from;
    private final Position to;
    private final Piece moved;
    private final Piece captured;

    public Move(Position from, Position to, Piece moved, Piece captured) {
        this.from = from;
        this.to = to;
        this.moved = moved;
        this.captured = captured;
    }

    public Position getFrom() { return from; }
    public Position getTo() { return to; }
    public Piece getMoved() { return moved; }
    public Piece getCaptured() { return captured; }
    public boolean isCapture() { return captured != null; }

    @Override
    public String toString() {
        return moved.shortName() + from + (isCapture() ? "x" : "-") + to;
    }
}