package nangorblast.enemy.boss;

/** Siklus serangan boss (State pattern versi enum). */
public enum BossState {
    /** Memilih serangan berikutnya. */
    IDLE,
    /** Menampilkan peringatan '!' selama 1 detik. */
    WARNING,
    /** Serangan aktif memberi damage. */
    ATTACKING,
    /** Jeda 5 detik; rentan di 4 detik pertama jika serangan sebelumnya memicu rentan. */
    COOLDOWN
}
