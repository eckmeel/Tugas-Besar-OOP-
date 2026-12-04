package nangorblast.core;

public enum GameState {
    MENU,
    PLAYING,
    PAUSED,
    WIN,
    LOSE;

    public boolean canTransitionTo(GameState next) {
        return switch (this) {
            case MENU -> next == PLAYING;
            case PLAYING -> next == PAUSED || next == WIN || next == LOSE || next == MENU;
            case PAUSED -> next == PLAYING || next == MENU;
            case WIN, LOSE -> next == MENU;
        };
    }

    public boolean isGameOver() {
        return this == WIN || this == LOSE;
    }
}
