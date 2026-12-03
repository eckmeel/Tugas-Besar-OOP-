package nangorblast.core;

import java.nio.file.Path;

public enum Difficulty {
    EASY("Easy", 5, 420, 0.7, "blue-resort-easy.txt"),
    MEDIUM("Medium", 3, GameConfig.INITIAL_TIME_SECONDS, 1.0, "blue-resort.txt"),
    HARD("Hard", 2, 240, 1.35, "blue-resort-hard.txt");

    private final String label;
    private final int lives;
    private final int timeSeconds;
    private final double enemySpeed;
    private final String mapFile;

    Difficulty(String label, int lives, int timeSeconds, double enemySpeed, String mapFile) {
        this.label = label;
        this.lives = lives;
        this.timeSeconds = timeSeconds;
        this.enemySpeed = enemySpeed;
        this.mapFile = mapFile;
    }

    public String label() {
        return label;
    }

    public int lives() {
        return lives;
    }

    public int timeSeconds() {
        return timeSeconds;
    }

    public double enemySpeed() {
        return enemySpeed;
    }

    public Path mapPath() {
        return Path.of("config", "maps", mapFile);
    }
}
