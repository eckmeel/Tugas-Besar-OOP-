package nangorblast.enemy;

import nangorblast.core.TickLoop;

/**
 * Enemy Loop (F09.3) yang dijalankan oleh Core lewat
 * {@code GameWorld.backgroundLoops()}.
 *
 * Adapter pattern: menghubungkan {@link EnemyController} ke {@link TickLoop}
 * milik Core, jadi pause, resume, dan stop enemy diatur Core bersama loop lain.
 * Pakai kelas ini SEBAGAI PENGGANTI {@link EnemyController#start()}, jangan
 * keduanya sekaligus (nanti enemy bergerak dua kali lebih cepat).
 *
 * Contoh di kelas GameWorld hasil integrasi:
 * <pre>
 *   public List&lt;TickLoop&gt; backgroundLoops() {
 *       return List.of(new EnemyLoop(enemyController));
 *   }
 * </pre>
 */
public class EnemyLoop extends TickLoop {

    public static final String THREAD_NAME = "enemy-loop";

    private final EnemyController controller;

    public EnemyLoop(EnemyController controller) {
        super(THREAD_NAME, EnemyController.TICK_MILLIS);
        this.controller = controller;
    }

    @Override
    protected void onTick(double dt) {
        controller.tick(dt);
    }
}
