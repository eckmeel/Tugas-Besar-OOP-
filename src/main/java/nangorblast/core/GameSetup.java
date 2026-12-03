package nangorblast.core;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Pengaturan satu sesi permainan yang dipilih dari menu utama.
 *
 * @param players jumlah pemain: 1, atau 2 untuk Local Multiplayer (B04)
 * @param mapFile file layout map, bisa map bawaan atau map buatan Map Maker (B03)
 */
public record GameSetup(int players, Path mapFile, Difficulty difficulty) {

    public static final int MAX_PLAYERS = 2;

    public GameSetup {
        if (players < 1 || players > MAX_PLAYERS) {
            throw new IllegalArgumentException("Jumlah pemain harus 1 sampai " + MAX_PLAYERS + ": " + players);
        }
        Objects.requireNonNull(mapFile, "mapFile");
        Objects.requireNonNull(difficulty, "difficulty");
    }

    public GameSetup(int players, Path mapFile) {
        this(players, mapFile, Difficulty.MEDIUM);
    }

    public String scoreKey() {
        String base = difficulty.name() + "_" + players + "P";
        return mapFile.normalize().equals(difficulty.mapPath().normalize()) ? base : base + "_CUSTOM";
    }

    public boolean isMultiplayer() {
        return players > 1;
    }
}
