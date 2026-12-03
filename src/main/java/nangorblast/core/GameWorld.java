package nangorblast.core;

import java.util.List;

import nangorblast.core.exception.GameInitException;

/**
 * Kontrak antara Core (F00, F08, F09) dan isi dunia permainan: map, player,
 * enemy, bomb, explosion, block, dan power-up.
 *
 * Core hanya bergantung pada interface ini, bukan pada kelas Player, Enemy,
 * GameMap, dan seterusnya (Dependency Inversion Principle). Saat integrasi,
 * satu kelas yang menggabungkan modul semua anggota meng-implement interface
 * ini. Sebelum itu, {@code nangorblast.demo.DemoWorld} dipakai untuk mencoba
 * Core.
 *
 * Aturan thread: {@link #handle}, {@link #update}, dan method pembacaan
 * dipanggil dari thread "game-loop". Loop di {@link #backgroundLoops()}
 * berjalan di thread masing-masing, jadi data yang dipakai bersama harus
 * aman diakses beberapa thread.
 */
public interface GameWorld {

    /**
     * Inisialisasi dunia (F00.2): muat map, validasi (F00.3), lalu buat
     * semua entitas di titik spawn-nya. Bomb dan explosion dimulai kosong.
     *
     * @throws GameInitException jika map tidak valid atau gagal dimuat
     */
    void initialize() throws GameInitException;

    default void setDifficulty(Difficulty difficulty) { }

    /** Kembalikan seluruh entitas dan mekanisme map ke kondisi awal (F00.4). */
    void reset();

    /** Jalankan aksi pemain (F09.3 Player Action). */
    void handle(GameCommand command);

    /** Perbarui bomb, explosion, dan mekanisme map (F09.3 Bomb & Map Loop). */
    void update(double dt);

    /**
     * Loop yang berjalan di thread sendiri, misalnya Enemy Loop (F09.3).
     * Core yang menjalankan, menjeda, dan menghentikan loop-loop ini.
     */
    List<TickLoop> backgroundLoops();

    /** Daftarkan pendengar kejadian, misalnya ScoreManager untuk skor musuh. */
    void addEventListener(GameEventListener listener);

    int playerLives();

    boolean isPlayerAtExit();

    /** True jika seluruh Normal Enemy dan Boss Enemy sudah dikalahkan. */
    boolean allEnemiesDefeated();

    /** Isi map per baris, memakai simbol legenda F07.2. */
    List<String> mapLines();

    /** Nama jenis bomb yang sedang dipilih, untuk ditampilkan di layar (F02.3). */
    String selectedBombLabel();
}
