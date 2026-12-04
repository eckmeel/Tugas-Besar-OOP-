package nangorblast.score;

import java.util.concurrent.atomic.AtomicInteger;

import nangorblast.core.GameEventListener;

public class ScoreManager implements GameEventListener {

    public static final int NORMAL_ENEMY_SCORE = 100;
    public static final int BOSS_SCORE = 500;
    public static final int CERBERUS_ALTAIR_SCORE = 250;
    public static final int BONUS_PER_LIFE = 100;
    public static final int BONUS_PER_SECOND = 10;

    private final AtomicInteger score = new AtomicInteger();
    private volatile int lastWinBonus;

    @Override
    public void onEnemyDefeated(int scoreValue) {
        addScore(scoreValue);
    }

    public void addScore(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Poin tidak boleh negatif: " + points);
        }
        score.addAndGet(points);
    }

    public int applyWinBonus(int livesLeft, int secondsLeft) {
        int bonus = Math.max(0, livesLeft) * BONUS_PER_LIFE + Math.max(0, secondsLeft) * BONUS_PER_SECOND;
        score.addAndGet(bonus);
        lastWinBonus = bonus;
        return bonus;
    }

    public int getScore() {
        return score.get();
    }

    public int getLastWinBonus() {
        return lastWinBonus;
    }

    public void reset() {
        score.set(0);
        lastWinBonus = 0;
    }
}
