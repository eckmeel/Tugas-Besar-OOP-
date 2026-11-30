package nangorblast.core;

/**
 * Kondisi permainan (F09.2).
 *
 * Setiap state tahu ke state mana saja ia boleh berpindah. GameManager selalu
 * mengecek {@link #canTransitionTo(GameState)} sebelum mengganti state,
 * jadi perpindahan yang tidak masuk akal (misal MENU langsung ke WIN) ditolak.
 */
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
