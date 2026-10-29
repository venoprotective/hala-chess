package main.exception;

public class GameOverException extends RuntimeException {
    public GameOverException(String message) { super(message); }
}