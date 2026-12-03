package nangorblast.map;

/**
 * Simbol legenda F07.2 yang dipakai bersama oleh loader, validator, dan
 * renderer, supaya tidak ada huruf "ajaib" yang ditulis berulang.
 *
 * Simbol block ('#', 'D', 'R') ada di kelas Block masing-masing, simbol tile
 * ('.', 'X', 'W', 'S', 'G') ada di {@link TileType}.
 */
public final class MapSymbols {

    public static final char PLAYER = 'P';
    /** Player 2 pada Local Multiplayer (bonus B04). Tidak boleh ada di file layout. */
    public static final char PLAYER_TWO = '2';
    public static final char NORMAL_ENEMY = 'E';
    public static final char BOSS = 'B';
    public static final char BOSS_WEAK = 'b';
    public static final char GATE_OPEN = 'g';
    public static final char EXPLOSION = '*';
    public static final char WARNING = '!';

    public static final char POWER_UP_BOMB_UP = '+';
    public static final char POWER_UP_FIRE_UP = 'f';
    public static final char POWER_UP_SPEED_UP = 's';
    public static final char POWER_UP_REMOTE = 'r';
    public static final char POWER_UP_HEART = 'h';

    /** Seluruh simbol Power-Up. */
    public static final String POWER_UPS = "+fsrh";

    /** Simbol yang hanya muncul selama permainan, tidak boleh ada di file layout. */
    public static final String RUNTIME_ONLY = "*!";

    private MapSymbols() { }

    public static boolean isPowerUp(char c) {
        return POWER_UPS.indexOf(c) >= 0;
    }
}
