package nangorblast.score;

import java.util.concurrent.atomic.AtomicInteger;

import nangorblast.core.GameEventListener;

/**
 * Pengelola skor (F08).
 *
 * Skor musuh ditambahkan lewat {@link #onEnemyDefeated(int)} (Observer),
 * sedangkan bonus nyawa dan sisa waktu hanya diberikan ketika WIN.
 * AtomicInteger dipakai karena skor bisa ditambah dari thread enemy-loop
 * maupun game-loop secara bersamaan.
 */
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

    /**
     * Tambahkan bonus akhir ketika WIN: 100 per nyawa tersisa dan 10 per detik tersisa.
     *
     * @return besar bonus yang ditambahkan
     */
    public int applyWinBonus(int livesLeft, int secondsLeft) {
        int bonus = Math.max(0, livesLeft) * BONUS_PER_LIFE + Math.max(0, secondsLeft) * BONUS_PER_SECOND;
        score.addAndGet(bonus);
        lastWinBonus = bonus;
        return bonus;
    }

    public int getScore() {
        return score.get();
    }

    /** Bonus WIN terakhir, 0 jika permainan berakhir LOSE. */
    public int getLastWinBonus() {
        return lastWinBonus;
    }

    /** Skor kembali ke 0 ketika permainan di-restart (F08.1). */
    public void reset() {
        score.set(0);
        lastWinBonus = 0;
    }
}
