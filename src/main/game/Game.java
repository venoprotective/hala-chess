package main.game;


import main.exception.GameOverException;
import main.exception.InvalidMoveException;
import main.initial.InitialSetup;
import main.model.board.Board;
import main.model.board.Position;
import main.model.move.Move;
import main.model.piece.Color;
import main.model.piece.Piece;
import main.rules.MoveValidator;
import main.rules.MoveValidatorFactory;
import main.rules.WinConditionChecker;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Game {
    private final Board board;
    private final Set<Position> initialEmptySquares;
    private final MoveValidatorFactory validatorFactory;
    private final WinConditionChecker winChecker;

    private Color currentPlayer = Color.WHITE;
    private main.game.GameStatus status = GameStatus.IN_PROGRESS;
    private final List<Move> history = new ArrayList<>();

    public Game() {
        this.board = new Board();
        InitialSetup.applyTo(board);
        this.initialEmptySquares = InitialSetup.initialEmptySquares();
        this.validatorFactory = new MoveValidatorFactory(initialEmptySquares);
        this.winChecker = new WinConditionChecker();
    }

    public Board getBoard() { return board; }
    public Color getCurrentPlayer() { return currentPlayer; }
    public GameStatus getStatus() { return status; }
    public List<Move> getHistory() { return List.copyOf(history); }
    public WinConditionChecker getWinChecker() { return winChecker; }
    public MoveValidatorFactory getValidatorFactory() { return validatorFactory; }

    public List<Position> legalMoves(Position from) {
        Piece piece = board.getPiece(from);
        if (piece == null) return List.of();
        MoveValidator validator = validatorFactory.get(piece.getType());
        return validator.getLegalMoves(board, piece);
    }

    public Move makeMove(Position from, Position to) {
        if (status != GameStatus.IN_PROGRESS) {
            throw new GameOverException("Игра уже завершена: " + status);
        }
        Piece piece = board.getPiece(from);
        if (piece == null) throw new InvalidMoveException("Нет фигуры в " + from);
        if (piece.getColor() != currentPlayer)
            throw new InvalidMoveException("Ход " + currentPlayer + ", а фигура — " + piece.getColor());

        MoveValidator validator = validatorFactory.get(piece.getType());
        if (!validator.getLegalMoves(board, piece).contains(to)) {
            throw new InvalidMoveException("Недопустимый ход " + from + " -> " + to);
        }

        Piece captured = board.removePiece(to);
        board.removePiece(from);
        board.placePiece(piece, to);
        piece.markMoved();

        Move move = new Move(from, to, piece, captured);
        history.add(move);

        if (winChecker.isKingInCheck(board, currentPlayer.opposite(), validatorFactory)) {
            System.out.println("Гала! Король " + currentPlayer.opposite() + " под шахом.");
        }

        status = winChecker.check(board);
        if (status == GameStatus.IN_PROGRESS) {
            currentPlayer = currentPlayer.opposite();
        }
        return move;
    }

    public void printBoard() { board.print(); }
}