package nangorblast.powerup;

import java.util.Optional;
import java.util.Random;

import nangorblast.common.Position;

public final class PowerUpFactory {

    /** Peluang Destructible Block menghasilkan Power-Up saat hancur. */
    public static final double DROP_CHANCE = 0.30;

    private PowerUpFactory() { }

    public static PowerUp create(PowerUpType type, Position pos) {
        return switch (type) {
            case BOMB_UP -> new BombUp(pos);
            case FIRE_UP -> new FireUp(pos);
            case SPEED_UP -> new SpeedUp(pos);
            case REMOTE_DETONATOR -> new RemoteDetonator(pos);
            case HEART -> new Heart(pos);
        };
    }

    public static Optional<PowerUpType> rollType(Random rng) {
        if (rng.nextDouble() >= DROP_CHANCE) {
            return Optional.empty();
        }
        PowerUpType[] types = PowerUpType.values();
        return Optional.of(types[rng.nextInt(types.length)]);
    }

    /**
     * Dipanggil saat Destructible Block di {@code pos} hancur. Dengan peluang
     * 30%, hasilkan tepat satu Power-Up dengan jenis acak.
     *
     * @return Power-Up yang muncul, atau kosong jika tidak ada
     */
    public static Optional<PowerUp> rollDrop(Position pos, Random rng) {
        return rollType(rng).map(type -> create(type, pos));
    }
}