package nangorblast.map;

public final class MapSymbols {

    public static final char PLAYER = 'P';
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

    public static final String POWER_UPS = "+fsrh";
    public static final String RUNTIME_ONLY = "*!";

    private MapSymbols() { }

    public static boolean isPowerUp(char c) {
        return POWER_UPS.indexOf(c) >= 0;
    }
}
