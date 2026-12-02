package connectfour.model;

public enum GameStatus {
    IN_PROGRESS(false, true, "Game in progress"),
    WON(true, false, "%s wins!"),
    DRAW(true, false, "It is a draw: the board is full."),
    ABANDONED(true, true, "Game abandoned.");

    private final boolean over;
    private final boolean resumable;
    private final String message;

    GameStatus(boolean over, boolean resumable, String message) {
        this.over = over;
        this.resumable = resumable;
        this.message = message;
    }

    public boolean isOver() {
        return over;
    }

    public boolean canBeResumed() {
        return resumable;
    }

    public String describe(String winner) {
        return String.format(message, winner);
    }
}
