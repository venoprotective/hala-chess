package main.model.board;

import main.model.piece.Piece;

public class Cell {
    private final Position position;
    private final Zone zone;
    private Piece piece;

    public Cell(Position position, Zone zone) {
        this.position = position;
        this.zone = zone;
    }

    public Position getPosition() { return position; }
    public Zone getZone() { return zone; }
    public Piece getPiece() { return piece; }
    public boolean isEmpty() { return piece == null; }
    public void setPiece(Piece piece) { this.piece = piece; }
    public Piece removePiece() {
        Piece p = this.piece;
        this.piece = null;
        return p;
    }
}