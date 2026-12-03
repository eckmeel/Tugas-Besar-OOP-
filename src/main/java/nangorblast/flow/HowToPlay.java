package nangorblast.flow;

import java.util.List;

/** Isi layar How to Play (F09.1.1): tujuan, kontrol, dan simbol penting. */
public final class HowToPlay {

    public static final String TITLE = "HOW TO PLAY";

    public static final List<String> LINES = List.of(
            "Tujuan:",
            "  Kalahkan seluruh Normal Enemy dan Boss, lalu capai pintu keluar (X)",
<<<<<<< HEAD
            "  sebelum waktu habis.",
            "",
            "Level (dipilih setelah Start Game):",
            "  Easy    5 nyawa, 7 menit, musuh lebih lambat, map lebih terbuka",
            "  Medium  3 nyawa, 5 menit, sesuai spesifikasi (map asli Blue Resort)",
            "  Hard    2 nyawa, 4 menit, musuh lebih cepat, map penuh peti",
            "",
=======
            "  sebelum waktu 300 detik habis. Nyawa awal 3.",
>>>>>>> origin/feat/B01-gui
            "Kontrol:",
            "  W A S D / panah   bergerak (jalan ke bomb = tendang bomb)",
            "  B / spasi         pasang bomb",
            "  N / E / R         pilih Normal / Pumped / Remote Bomb",
            "  Q                 ledakkan semua Remote Bomb",
            "  P / Esc           pause (lanjut, restart, menu utama)",
            "Simbol:",
            "  P player   2 player kedua   E musuh   B boss   X pintu keluar",
            "  # dinding  D block bisa hancur   W air   S switch   G/g gate",
            "  * ledakan  ! peringatan serangan boss",
            "  + f s r h  power-up: Bomb Up, Fire Up, Speed Up, Remote, Heart",
            "Bonus:",
            "  Local Multiplayer: 2 pemain co-op, kontrol dijelaskan sebelum mulai.",
            "  Map Maker: buat map sendiri, divalidasi, lalu simpan dan mainkan.",
            "",
            "Tekan tombol apa saja untuk kembali ke menu.");

    private HowToPlay() { }
}
