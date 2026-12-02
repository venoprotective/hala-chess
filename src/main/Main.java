package main;

import main.game.Game;
import main.model.board.Position;

public class Main {
    public static void main(String[] args) {
        Game game = new Game();
        System.out.println("=== Начальная позиция ===");
        game.printBoard();

        System.out.println("\n=== Ход белой пешкой b3 -> d5 ===");
        game.makeMove(new Position(2, 1), new Position(4, 3));
        game.printBoard();

        System.out.println("\n=== Легальные ходы для чёрного короля a10 ===");
        System.out.println(game.legalMoves(new Position(9, 0)));

        System.out.println("\nСтатус: " + game.getStatus());
        System.out.println("Ход: " + game.getCurrentPlayer());
        System.out.println("История: " + game.getHistory());
    }
}