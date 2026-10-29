package main.model.piece;


import main.model.board.Position;

public abstract class Piece {
    private final Color color;
    private final PieceType type;
    private Position position;
    private boolean hasMoved;

    protected Piece(Color color, PieceType type) {
        this.color = color;
        this.type = type;
        this.hasMoved = false;
    }

    public Color getColor() { return color; }
    public PieceType getType() { return type; }
    public Position getPosition() { return position; }
    public void setPosition(Position p) { this.position = p; }
    public boolean hasMoved() { return hasMoved; }
    public void markMoved() { this.hasMoved = true; }

    public abstract String shortName();

    @Override
    public String toString() {
        return color + " " + type + " @ " + position;
    }
}